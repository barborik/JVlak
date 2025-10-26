package cz.sigsegv.jvlak.server;

import cz.sigsegv.jvlak.shared.Util;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

import java.io.IOException;
import java.util.Arrays;

public class Main {
    private static int port = 17100;
    private static boolean singlePlayer = false;
    private static String scenePath = null;

    private static final Logger LOG = LogManager.getLogger(Main.class);

    private static void parseArgs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-x":
                case "--singleplayer":
                    singlePlayer = true;
                    break;
                case "-s":
                case "--scene":
                    scenePath = args[++i];
                    break;
                case "-n":
                case "--no-logging":
                    Configurator.setRootLevel(Level.OFF);
                    break;
                case "-p":
                case "--port":
                    port = Integer.parseInt(args[++i]);
                    break;
                default:
                    LOG.error("Unknown option: " + args[i]);
                    return;
            }
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        parseArgs(args);

        LOG.info("Starting server with args: " + Arrays.toString(args));

        if (scenePath == null) {
            scenePath = "scenes/Kampan01";
        }

        Server server = new Server(port, singlePlayer);
        server.run(scenePath);
    }
}
