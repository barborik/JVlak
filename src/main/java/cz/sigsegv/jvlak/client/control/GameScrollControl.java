package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.Camera;
import cz.sigsegv.jvlak.client.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWScrollCallbackI;

public class GameScrollControl implements GLFWScrollCallbackI {
    Camera camera;

    /**
     * Registers mouse scroll callback during gameplay.
     */
    public void register() {
        Window window = Window.getInstance();
        GLFW.glfwSetScrollCallback(window.getHandle(), this);
    }

    /**
     * Callback method, never call directly.
     */
    @Override
    public void invoke(long window, double dx, double dy) {
        camera.setZoom((float) (camera.getZoom() + dy * 0.16d));
    }

    public GameScrollControl(Camera camera) {
        this.camera = camera;
    }
}
