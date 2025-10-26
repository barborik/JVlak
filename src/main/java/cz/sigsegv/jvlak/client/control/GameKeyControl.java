package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.*;
import cz.sigsegv.jvlak.client.menu.MainMenu;
import cz.sigsegv.jvlak.client.menu.MultiPlayerConnectionMenu;
import cz.sigsegv.jvlak.shared.Facing;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWKeyCallbackI;

import java.io.IOException;

public class GameKeyControl implements GLFWKeyCallbackI {
    Client client;

    /**
     * Registers key callback during gameplay.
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
        if (action != GLFW.GLFW_PRESS) {
            return;
        }

        try {
            switch (key) {
                case GLFW.GLFW_KEY_UP:
                    client.sendChangeDirectionMessage(Facing.UP);
                    break;
                case GLFW.GLFW_KEY_DOWN:
                    client.sendChangeDirectionMessage(Facing.DOWN);
                    break;
                case GLFW.GLFW_KEY_LEFT:
                    client.sendChangeDirectionMessage(Facing.LEFT);
                    break;
                case GLFW.GLFW_KEY_RIGHT:
                    client.sendChangeDirectionMessage(Facing.RIGHT);
                    break;
                case GLFW.GLFW_KEY_SPACE:
                    Camera camera = (Camera) Game.getInstance().getDrawable();

                    if (camera.isLocked()) {
                        camera.unlock();
                    } else {
                        camera.lock(client.getPlayerPool().getPlayerByColor(client.getColor()));
                    }
                    break;
                case GLFW.GLFW_KEY_ESCAPE:
                    client.disconnect();

                    MainMenu menu = new MainMenu();
                    Game.getInstance().setDrawable(menu);
                    break;
            }
        } catch (IOException ignored) {
        }
    }

    public GameKeyControl(Client client) {
        this.client = client;
    }
}
