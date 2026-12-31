package com.dsg.corsarios.plugin;

import com.dsg.corsarios.app.GameSession;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.ui.ScreenDefinition;
import org.junit.jupiter.api.Test;
import org.pf4j.Plugin;

import javax.swing.JPanel;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PluginContractTest {

    private static Properties pluginProperties() throws IOException {
        try (InputStream in = PluginContractTest.class.getClassLoader().getResourceAsStream("plugin.properties")) {
            assertNotNull(in, "plugin.properties no classpath");
            Properties p = new Properties();
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return p;
        }
    }

    @Test
    void descritorDoPluginValido() throws Exception {
        Properties p = pluginProperties();
        assertEquals("corsarios", p.getProperty("plugin.id"));
        assertEquals("Corsários vs Bucaneiros", p.getProperty("plugin.name"));
        assertFalse(p.getProperty("plugin.version", "").isBlank());
        assertFalse(p.getProperty("plugin.version").contains("${"), "placeholder de versao nao filtrado");
        assertEquals("com.dsg.corsarios.plugin.CorsariosPlugin", p.getProperty("plugin.class"));
        Class<?> cls = Class.forName(p.getProperty("plugin.class"));
        assertTrue(Plugin.class.isAssignableFrom(cls), "plugin.class deve estender org.pf4j.Plugin");
        assertNotNull(cls.getConstructor(org.pf4j.PluginWrapper.class));
    }

    @Test
    void extensionIndexContemProviderDeTela() throws IOException {
        // O indice de producao e gerado em target/classes pelo ExtensionAnnotationProcessor.
        Path idxPath = Path.of("target/classes/META-INF/extensions.idx");
        assertTrue(Files.isRegularFile(idxPath),
                "META-INF/extensions.idx deve ser gerado pelo ExtensionAnnotationProcessor");
        String idx = Files.readString(idxPath, StandardCharsets.UTF_8);
        assertTrue(idx.contains("com.dsg.corsarios.plugin.CorsariosScreenProvider"), idx);
    }

    @Test
    void sessaoCarregaConfigELayoutNoClasspathDoPlugin() {
        GameSession session = HostAdapter.of(null).session();
        assertTrue(session.ok(), session::errorSummary);
        assertEquals("1.2", session.config().gddVersion());
        assertNotNull(session.layout01());
    }

    @Test
    void providerRegistraTelaCentralCorsariosTela() {
        CorsariosScreenProvider provider = new CorsariosScreenProvider();
        List<ScreenDefinition> screens = provider.screens();
        assertEquals(1, screens.size());
        ScreenDefinition def = screens.get(0);
        assertEquals("corsarios.tela", def.id());
        assertEquals("Corsários vs Bucaneiros", def.title());
        assertEquals("Jogos", def.group());

        Object created = def.create();
        assertInstanceOf(ControllerContent.class, created);
        @SuppressWarnings("unchecked")
        ControllerContent<JPanel> controller = (ControllerContent<JPanel>) created;
        JPanel panel = controller.getPanel();
        assertNotNull(panel);
        assertInstanceOf(com.dsg.corsarios.java2d.CorsariosScreenController.class, controller);
        def.dispose(created);
    }

    @Test
    void controllerExecutaCicloDeVidaEmHeadless() {
        com.dsg.corsarios.java2d.CorsariosScreenController controller =
                new com.dsg.corsarios.java2d.CorsariosScreenController(HostAdapter.of(null).session());
        assertNotNull(controller.getPanel());
        controller.onInit(null);
        controller.onChange(null);
        controller.onHide();
        controller.onDispose();
        assertNotNull(controller.getPanel());
    }
}
