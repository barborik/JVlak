package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.Camera;
import cz.sigsegv.jvlak.client.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCursorPosCallback;

public class GameMouseMoveControl extends GLFWCursorPosCallback {
    private Camera camera;
    private boolean mouseDown;
    private double lastX = 0.0;
    private double lastY = 0.0;
    private double xDelta = 0.0;
    private double yDelta = 0.0;

    /**
     * Registers mouse movement callback during gameplay.
     */
    public void register() {
        Window window = Window.getInstance();
        GLFW.glfwSetCursorPosCallback(window.getHandle(), this);
    }

    /**
     * Sets mouse down state for internal callback handling purposes.
     */
    public void mouseDown() {
        mouseDown = true;
    }

    /**
     * Sets mouse down state for internal callback handling purposes.
     */
    public void mouseUp() {
        mouseDown = false;
    }

    /**
     * Callback method, never call directly.
     */
    @Override
    public void invoke(long window, double x, double y) {
        xDelta = x - lastX;
        yDelta = y - lastY;

        lastX = x;
        lastY = y;

        if (mouseDown) {
            camera.setX(camera.getX() + (int) (xDelta));
            camera.setY(camera.getY() + (int) (yDelta));
        }
    }

    public GameMouseMoveControl(Camera camera) {
        this.camera = camera;
    }
}
