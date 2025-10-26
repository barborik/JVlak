package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.Window;
import cz.sigsegv.jvlak.client.menu.Menu;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallbackI;

public class MenuCharControl implements GLFWCharCallbackI {
    private Menu menu;

    /**
     * Registers character input callback for menu navigation.
     */
    public void register() {
        Window window = Window.getInstance();
        GLFW.glfwSetCharCallback(window.getHandle(), this);
    }

    /**
     * Callback method, never call directly.
     */
    @Override
    public void invoke(long window, int c) {
        menu.handleKey((char) c);
    }

    public MenuCharControl(Menu menu) {
        this.menu = menu;
    }
}
