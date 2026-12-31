package com.dsg.corsarios.app;

import com.dsg.corsarios.core.config.ConfigLoader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {

    @Test
    void bootstrapCarregaConfigELayout01Validos() {
        GameSession session = GameSession.bootstrap();
        assertTrue(session.ok(), session::errorSummary);
        assertNotNull(session.config());
        assertNotNull(session.layout01());
        assertNotNull(session.layout01().board().lighthouseSector());
        assertEquals(4, session.layout01().board().lighthouseSector().x());
        assertEquals(4, session.layout01().board().lighthouseSector().y());
        assertTrue(session.configResult().configHash().length() == 64);
        assertTrue(session.statusSummary().contains("10 blueprints"), session.statusSummary());
    }

    @Test
    void configInvalidaNaoProduzSessaoOk() {
        ConfigLoader.LoadResult r = ConfigLoader.loadJson("{\"schemaVersion\":\"1.0\"}");
        assertFalse(r.ok());
        assertFalse(r.configHash().isEmpty());
        assertFalse(r.validation().errors().isEmpty());
    }

    @Test
    void configCarregadaDeStreamTemMesmoHashDaClasspath() {
        ConfigLoader.LoadResult classpath = ConfigLoader.loadDefault();
        assertTrue(classpath.ok(), () -> classpath.validation().errorSummary());
        try (java.io.InputStream in = getClass().getClassLoader().getResourceAsStream("game_config.json")) {
            assertNotNull(in);
            ConfigLoader.LoadResult stream = ConfigLoader.load(in);
            assertTrue(stream.ok(), () -> stream.validation().errorSummary());
            assertEquals(classpath.configHash(), stream.configHash());
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
    }
}
