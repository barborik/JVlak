package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.Window;
import cz.sigsegv.jvlak.client.menu.Menu;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallbackI;

public class MenuKeyControl implements GLFWKeyCallbackI {
    private Menu menu;

    /**
     * Registers key callback for menu navigation.
     */
    public void register() {
        Window window = Window.getInstance();
        GLFW.glfwSetKeyCallback(window.getHandle(), this);
    }

    /**
     * Callback method, never call directly.
     */
    @Override
    public void invoke(long window, int key, int scancode, int action, int modifiers) {
        if (action == GLFW.GLFW_PRESS) {
            switch (key) {
                case GLFW.GLFW_KEY_UP:
                    menu.cursorUp();
                    break;
                case GLFW.GLFW_KEY_DOWN:
                    menu.cursorDown();
                    break;
                case GLFW.GLFW_KEY_ENTER:
                    menu.select();
                    break;
            }
        }

        if (key == GLFW.GLFW_KEY_BACKSPACE && (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_REPEAT)) {
            menu.handleKey('\0');
        }
    }

    public MenuKeyControl(Menu menu) {
        this.menu = menu;
    }
}
