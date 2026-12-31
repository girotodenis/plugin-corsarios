package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.java2d.screens.ArenaPanel;
import com.dsg.corsarios.java2d.screens.BoardPanel;
import com.dsg.corsarios.java2d.screens.ResultPanel;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Smoke de pintura headless: renderiza as 5 telas greybox em 1280x800 e 1920x1080 num
 * {@link BufferedImage} (sem display) e verifica que a pintura nao lanca e gera pixels variados.
 * Quando o sistema define {@code corsarios.screenshots.dir}, salva os PNGs para evidencia.
 */
class HeadlessPaintTest {

    private static final GameSession SESSION = GameSession.bootstrap();

    static BufferedImage render(JComponent component, int width, int height) {
        // Em headless o painel nao esta numa hierarquia "displayable": invalidate() manual garante
        // que caches de BoxLayout/BorderLayout sejam recalculados com os textos atuais.
        component.invalidate();
        invalidateDeep(component);
        component.setSize(width, height);
        layoutDeep(component);
        layoutDeep(component);
        component.doLayout();
        component.validate();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        component.paint(g);
        g.dispose();
        return image;
    }

    private static void invalidateDeep(Container container) {
        container.invalidate();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) {
                invalidateDeep(nested);
            }
        }
    }

    private static void layoutDeep(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) {
                layoutDeep(nested);
            }
        }
    }

    private static void assertPainted(BufferedImage image, String name) {
        int distinct = new HashSet<Integer>() {
            {
                for (int y = 0; y < image.getHeight(); y += Math.max(1, image.getHeight() / 60)) {
                    for (int x = 0; x < image.getWidth(); x += Math.max(1, image.getWidth() / 80)) {
                        add(image.getRGB(x, y));
                    }
                }
            }
        }.size();
        assertTrue(distinct > 5, name + " parece vazio (cores distintas=" + distinct + ")");
        String dir = System.getProperty("corsarios.screenshots.dir");
        if (dir != null && !dir.isBlank()) {
            try {
                File out = new File(dir);
                out.mkdirs();
                ImageIO.write(image, "png", new File(out, name + ".png"));
            } catch (Exception e) {
                throw new AssertionError("falha ao salvar screenshot " + name, e);
            }
        }
    }

    private static MatchState arenaTurnsState() {
        Map<String, Sector> pos = new HashMap<>();
        Map<String, Direction> bows = new HashMap<>();
        pos.put("p0_escuna_1", new Sector(4, 4));
        pos.put("p1_escuna_1", new Sector(4, 3));
        bows.put("p0_escuna_1", Direction.N);
        bows.put("p1_escuna_1", Direction.S);
        MatchState board = PresentationTestSupport.boardState(SESSION.config(), SESSION.layout01(),
                List.of(PresentationTestSupport.escunaWar()), List.of(PresentationTestSupport.escunaWar()),
                pos, bows);
        MatchState deploy = ActionResolver.resolve(board, new com.dsg.corsarios.core.command.DeclareEngagement("p0_escuna_1"),
                SESSION.config(), SESSION.layout01()).state();
        MatchState s = ActionResolver.resolve(deploy,
                new PlaceShip("p1_escuna_1", ArenaEdge.S, new Sector(5, 10), Direction.S),
                SESSION.config(), SESSION.layout01()).state();
        return ActionResolver.resolve(s,
                new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(5, 2), Direction.N),
                SESSION.config(), SESSION.layout01()).state();
    }

    @Test
    void pintaCincoTelasGreyboxHeadlessEmDuasResolucoes() {
        for (int[] res : new int[][]{{1280, 800}, {1920, 1080}}) {
            int w = res[0];
            int h = res[1];
            String suffix = w + "x" + h;

            // 1) Menu
            GameRootPanel root = new GameRootPanel(SESSION);
            assertPainted(render(root, w, h), "01_menu_" + suffix);

            // 2) Montagem (J1 com 2 navios em edicao)
            root.menuPanel().clickPlay();
            root.fleetBuilderPanel().addShip("escuna");
            root.fleetBuilderPanel().setWeapon(0, 0, "canhao_leve");
            root.fleetBuilderPanel().setSkill(0, 0, "manobra_evasao");
            root.fleetBuilderPanel().addShip("fragata");
            root.fleetBuilderPanel().setWeapon(1, 0, "morteiro");
            root.fleetBuilderPanel().setWeapon(1, 1, "canhao_leve");
            root.fleetBuilderPanel().update(root.controller().state(), "");
            assertPainted(render(root, w, h), "02_montagem_" + suffix);

            // 3) Tabuleiro com previa de engajamento e Mesa Aberta
            Map<String, Sector> pos = new HashMap<>();
            Map<String, Direction> bows = new HashMap<>();
            pos.put("p0_escuna_1", new Sector(4, 4));
            pos.put("p1_escuna_1", new Sector(4, 3));
            bows.put("p0_escuna_1", Direction.N);
            bows.put("p1_escuna_1", Direction.S);
            MatchState boardState = PresentationTestSupport.boardState(SESSION.config(), SESSION.layout01(),
                    List.of(PresentationTestSupport.escunaWar()), List.of(PresentationTestSupport.escunaWar()),
                    pos, bows);
            PresentationTestSupport.TestActions boardActions = new PresentationTestSupport.TestActions(boardState);
            BoardPanel boardPanel = new BoardPanel(boardActions);
            boardActions.stateListener = st -> boardPanel.update(st, boardActions.lastLog);
            boardActions.rejectListener = boardPanel::showRejection;
            boardPanel.update(boardState, "Rodada 1 — turno de Jogador 1 · Corsários");
            boardPanel.selectShip("p0_escuna_1");
            boardPanel.hoverCell(new Sector(4, 3));
            assertPainted(render(boardPanel, w, h), "03_tabuleiro_previas_" + suffix);

            // 4) Arena — implantacao (defensor escolhendo borda)
            MatchState deployState = ActionResolver.resolve(boardState,
                    new com.dsg.corsarios.core.command.DeclareEngagement("p0_escuna_1"),
                    SESSION.config(), SESSION.layout01()).state();
            PresentationTestSupport.TestActions deployActions = new PresentationTestSupport.TestActions(deployState);
            ArenaPanel deployPanel = new ArenaPanel(deployActions);
            deployActions.stateListener = st -> deployPanel.update(st, deployActions.lastLog);
            deployPanel.update(deployState, "Engajamento declarado em (5, 5)");
            deployPanel.chooseDeployEdge(ArenaEdge.S);
            deployPanel.chooseDeployProa(Direction.N);
            assertPainted(render(deployPanel, w, h), "04_arena_implantacao_" + suffix);

            // 5) Arena — turnos com previa de tiro (alcance, alvo, angulo, dano)
            MatchState turns = arenaTurnsState();
            PresentationTestSupport.TestActions arenaActions = new PresentationTestSupport.TestActions(turns);
            ArenaPanel arenaPanel = new ArenaPanel(arenaActions);
            arenaActions.stateListener = st -> arenaPanel.update(st, arenaActions.lastLog);
            arenaPanel.update(turns, "Rodada 1 — turno de Jogador 1 · Corsários");
            arenaPanel.selectShip("p0_escuna_1");
            arenaPanel.clickCell(new Sector(5, 5)); // move 3 celulas
            arenaPanel.chooseWeaponSlot(0);
            arenaPanel.hover(new Sector(5, 10));
            assertPainted(render(arenaPanel, w, h), "05_arena_previa_tiro_" + suffix);

            // 6) Resultado
            MatchState resultState = turns
                    .withOutcome(0, "FROTA_INIMIGA_ANULADA")
                    .withPhase(MatchPhase.RESULT, 3, 0, -1);
            PresentationTestSupport.TestActions resultActions = new PresentationTestSupport.TestActions(resultState);
            ResultPanel resultPanel = new ResultPanel(resultActions);
            resultPanel.update(resultState, "Partida encerrada");
            assertPainted(render(resultPanel, w, h), "06_resultado_" + suffix);
        }
    }
}
