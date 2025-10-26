package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.Camera;
import cz.sigsegv.jvlak.client.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWMouseButtonCallback;

public class GameMouseButtonControl extends GLFWMouseButtonCallback {
    private GameMouseMoveControl moveControl;

    /**
     * Registers mouse button callback during gameplay.
     */
    public void register() {
        Window window = Window.getInstance();
        GLFW.glfwSetMouseButtonCallback(window.getHandle(), this);

        moveControl.register();
    }

    /**
     * Callback method, never call directly.
     */
    @Override
    public void invoke(long window, int button, int action, int mods) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && action == GLFW.GLFW_PRESS) {
            moveControl.mouseDown();
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && action == GLFW.GLFW_RELEASE) {
            moveControl.mouseUp();
        }
    }

    public GameMouseButtonControl(Camera camera) {
        moveControl = new GameMouseMoveControl(camera);
    }
}
