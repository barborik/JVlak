package cz.sigsegv.jvlak.client;

import cz.sigsegv.jvlak.client.sprite.SpriteManager;
import cz.sigsegv.jvlak.server.Server;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

public class Main {
    private static final Logger LOG = LogManager.getLogger(Server.class);

    private static void parseArgs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-r":
                case "--resolution":
                    try {
                        String[] resolution = args[i + 1].split("x");
                        Window.DESIRED_WIDTH = Integer.parseInt(resolution[0]);
                        Window.DESIRED_HEIGHT = Integer.parseInt(resolution[1]);
                    } catch (Exception ignored) {
                        LOG.error("Wrong usage of --resolution flag");
                    }
                    break;
                case "-n":
                case "--no-logging":
                    Configurator.setRootLevel(Level.OFF);
                    break;
                default:
                    LOG.error("Unknown option: " + args[i]);
                    return;
            }
        }
    }

    public static void main(String[] args) {
        parseArgs(args);

        Window window = Window.getInstance();
        SpriteManager.loadSprites();

        Game game = Game.getInstance();

        // main draw loop
        while (!GLFW.glfwWindowShouldClose(window.getHandle())) {
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

            if (game.getDrawable() != null) {
                game.getDrawable().draw();
            }

            GLFW.glfwSwapBuffers(window.getHandle());
            GLFW.glfwPollEvents();
        }

        System.exit(0);
    }
}