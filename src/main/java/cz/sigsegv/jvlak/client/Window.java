package cz.sigsegv.jvlak.client;

import org.lwjgl.glfw.*;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;

import static org.lwjgl.system.MemoryUtil.*;

public class Window {
    private final int width;
    private final int height;
    private final long handle;
    private static Window instance = null;
    public static int DESIRED_WIDTH = 0;
    public static int DESIRED_HEIGHT = 0;

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public long getHandle() {
        return handle;
    }

    public static Window getInstance() {
        if (instance == null) {
            instance = new Window();
        }

        return instance;
    }

    private Window() {
        GLFWErrorCallback.createPrint(System.err).set();

        if (!GLFW.glfwInit()) {
            throw new RuntimeException("ERROR: Could not initialize GLFW");
        }

        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_FALSE);

        if (DESIRED_WIDTH != 0 && DESIRED_HEIGHT != 0) {
            this.width = DESIRED_WIDTH;
            this.height = DESIRED_HEIGHT;
        } else {
            this.width = 800;
            this.height = 600;
        }

        handle = GLFW.glfwCreateWindow(width, height, "JVLAK", NULL, NULL);
        if (handle == NULL) {
            throw new RuntimeException("ERROR: GLFW window could not be created");
        }

        GLFW.glfwMakeContextCurrent(handle);
        GLFW.glfwShowWindow(handle);
        GL.createCapabilities();

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glOrtho(0, this.width, this.height, 0, 1, -1);
        GLFW.glfwSwapInterval(1);
    }
}
