package com.dsg.corsarios.gdx;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/**
 * Launcher desktop LWJGL3 (esqueleto compilavel; execucao/visual entra na F1-S6/F2).
 */
public final class Lwjgl3Launcher {

    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Corsários vs Bucaneiros");
        config.setWindowedMode(1280, 800);
        new Lwjgl3Application(new GdxMatchApp(), config);
    }
}
