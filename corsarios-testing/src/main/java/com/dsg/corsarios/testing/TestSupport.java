package com.dsg.corsarios.testing;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.core.config.ConfigLoader;

/**
 * Apoio a testes/cenarios: carrega a config real versionada no classpath e o layout_01.
 * Fixtures de regressao (vetores de dano/movimento, roteiros) entram a partir da F1-S2.
 */
public final class TestSupport {

    private TestSupport() {
    }

    public static ConfigLoader.LoadResult loadDefaultConfig() {
        return ConfigLoader.loadDefault();
    }

    public static ConfigLoader.LoadResult requireDefaultConfig() {
        ConfigLoader.LoadResult result = loadDefaultConfig();
        if (!result.ok()) {
            throw new IllegalStateException("game_config.json invalido: " + result.validation().errorSummary());
        }
        return result;
    }

    public static GameSession requireValidSession() {
        GameSession session = GameSession.bootstrap();
        if (!session.ok()) {
            throw new IllegalStateException("sessao invalida: " + session.errorSummary());
        }
        return session;
    }
}
