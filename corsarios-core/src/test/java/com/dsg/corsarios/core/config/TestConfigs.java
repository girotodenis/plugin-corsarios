package com.dsg.corsarios.core.config;

/** Carrega a config real versionada do classpath para os testes de config/layout. */
public final class TestConfigs {

    private TestConfigs() {
    }

    public static String json() {
        try (java.io.InputStream in = TestConfigs.class.getClassLoader().getResourceAsStream("game_config.json")) {
            if (in == null) {
                throw new IllegalStateException("game_config.json nao encontrado no classpath");
            }
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static GameConfig load() {
        ConfigLoader.LoadResult r = ConfigLoader.loadDefault();
        if (!r.ok()) {
            throw new IllegalStateException("config invalida: " + r.validation().errorSummary());
        }
        return r.config();
    }
}
