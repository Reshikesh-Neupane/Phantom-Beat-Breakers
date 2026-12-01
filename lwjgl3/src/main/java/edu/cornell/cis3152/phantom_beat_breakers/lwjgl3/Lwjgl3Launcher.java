package edu.cornell.cis3152.phantom_beat_breakers.lwjgl3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import edu.cornell.cis3152.phantom_beat_breakers.GDXRoot;
import edu.cornell.gdiac.backend.*;
import org.lwjgl.glfw.GLFW;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    /** Default window width for the desktop build */
    private static final int WINDOW_WIDTH = 1280;
    /** Default window height for the desktop build */
    private static final int WINDOW_HEIGHT = 720;

    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) {
            return;
        }
        new GDXApp(new FixedAspectRatioRoot(), configureApplication());
    }


    private static GDXAppSettings configureApplication() {
        GDXAppSettings config = new GDXAppSettings();
        config.pauseWhenBackground = true;
        config.pauseWhenMinimized = true;

        config.rawHDPI = true;
        config.title = "Phantom Beat Breakers";
        config.fullscreen = false;
        config.width = WINDOW_WIDTH;
        config.height = WINDOW_HEIGHT;
        config.resizable = true;

        return config;
    }

    private static class FixedAspectRatioRoot extends GDXRoot {
        @Override
        public void create() {
            super.create();
            long windowHandle = ((Lwjgl3Graphics)Gdx.graphics).getWindow().getWindowHandle();
            GLFW.glfwSetWindowAspectRatio(windowHandle, WINDOW_WIDTH, WINDOW_HEIGHT);
        }
    }
}
