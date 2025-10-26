package cz.sigsegv.jvlak.server;

import cz.sigsegv.jvlak.shared.*;
import cz.sigsegv.jvlak.shared.net.Message;
import cz.sigsegv.jvlak.shared.scene.Scene;
import cz.sigsegv.jvlak.shared.train.TrainElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    private Scene scene;
    private String scenePath;
    private Thread serverThread;
    private final int port;
    private final ListenThread listenThread;
    private final List<ClientThread> clients;
    private final PlayerPool playerPool;
    private final boolean singlePlayer;

    private static final Logger LOG = LogManager.getLogger(Server.class);

    // packets:
    // HELLO - <PROTOCOL VERSION>, server replies with a color (serverbound)
    // SCENE - <SCENE FILE CONTENTS> send scene (clientbound)
    // CHDIR - <DIRECTION> change direction (serverbound)
    // STEP - <COLOR, DIRECTION> step in direction (clientbound)
    // ADDPLAYER - <COLOR>
    // REMPLAYER - <COLOR> - clientbound, when another clients disconnects
    // READY - serverbound, in lobby set ready status
    // START - clientbound
    // STOP - clientbound
    // SPLASH <MESSAGE> - clientbound

    public Scene getScene() {
        return scene;
    }

    public PlayerPool getPlayerPool() {
        return playerPool;
    }

    public List<ClientThread> getClients() {
        return clients;
    }

    public String getScenePath() {
        return scenePath;
    }

    public boolean isSinglePlayer() {
        return singlePlayer;
    }

    private int loadNextScene(File[] sceneRotation, int currentScene) {
        currentScene = (currentScene + 1) % sceneRotation.length;
        File sceneFile = sceneRotation[currentScene];

        this.scenePath = sceneFile.getAbsolutePath();
        this.scene = Scene.load(sceneFile);

        return currentScene;
    }

    private void sendStepMessage(Socket socket) throws IOException {
        boolean first = true;
        StringBuilder data = new StringBuilder();

        for (Player player : playerPool) {
            if (player.isDestroyed()) {
                continue;
            }

            Color color = player.getColor();
            Facing direction = player.getTrainEngine().getFacing();

            String colorString = Util.colorToString(color);
            String directionString = Util.facingToString(direction);

            if (!first) {
                data.append(" ");
            }
            first = false;

            data.append(colorString).append(" ").append(directionString);
        }

        Message msg = new Message("STEP", data.toString());
        // Message msg = new Message("STEP", "");
        // Message msg = new Message("STEP", "!!!!!! LEFT");
        // Message msg = new Message("STEP", "RED LEFT");
        msg.send(socket);
    }

    private void sendAllStartMessage() throws IOException {
        Message msg = new Message("START", "");

        for (ClientThread client : clients) {
            msg.send(client.getSocket());
        }
    }

    private void sendAllStopMessage() throws IOException {
        Message msg = new Message("STOP", "");

        for (ClientThread client : clients) {
            msg.send(client.getSocket());
        }
    }

    private void sendAllSceneMessage() throws IOException {
        for (ClientThread client : clients) {
            client.sendSceneMessage();
        }
    }

    private void sendCountdownSplash() throws InterruptedException, IOException {
        for (int i = 3; i >= 0; i--) {
            String text;

            if (i == 0) {
                text = "START";
            } else {
                text = String.valueOf(i);
            }

            for (ClientThread client : clients) {
                client.sendSplashMessage(text);
            }
            Thread.sleep(1000);
        }
    }

    private void sendWinSplash() throws InterruptedException, IOException {
        for (ClientThread client : clients) {
            client.sendSplashMessage("VYHRA!");
        }
        Thread.sleep(1000);
    }

    private void sendGameOverSplash() throws IOException, InterruptedException {
        for (ClientThread client : clients) {
            client.sendSplashMessage("KONEC HRY");
        }
        Thread.sleep(1000);
    }

    /**
     * Shutdown the server.
     */
    public void exit() {
        LOG.info("Server shutting down");
        listenThread.exit();
        serverThread.interrupt();
    }

    /**
     * Run the server.
     * This method can be called directly.
     *
     * @param scenePath Path of the scene or directory conaining scenes to run.
     * @throws IOException
     * @throws InterruptedException
     */
    public void run(String scenePath) throws IOException, InterruptedException {
        LOG.info("Listening on port " + port);
        listenThread.start();
        serverThread = Thread.currentThread();

        // set up scene rotation
        int sceneIndex = -1;
        File[] sceneRotation;
        File sceneFile = new File(scenePath);
        if (sceneFile.isDirectory()) {
            sceneRotation = sceneFile.listFiles();
        } else {
            sceneRotation = new File[] { sceneFile };
        }

        // run the main server-side game loop
        while (true) {
            sceneIndex = loadNextScene(sceneRotation, sceneIndex);

            waitForReady();
            LOG.info("All players ready");

            sendAllSceneMessage();

            // give multiplayer clients a second to receive and parse SCENE message
            if (!singlePlayer) {
                Thread.sleep(1000);
            }

            // set-up each player before game starts
            for (ClientThread client : clients) {
                Player player = client.getPlayer();

                if (!singlePlayer) {
                    player.setReady(false);
                }

                player.setPassed(false);
                player.createTrain();
            }

            // unset everyone's ready state
            for (ClientThread client : clients) {
                client.sendReadyMessage();
            }

            LOG.info("Starting game");
            boolean result = runGame();

            // repeat the scene if it was not completed by the players
            if (!result) {
                sceneIndex--;
            }
        }
    }

    private void waitForReady() {
        while (true) {
            boolean allReady = true;

            for (Player player : playerPool) {
                allReady = allReady && player.isReady();
            }

            if (allReady && !clients.isEmpty()) {
                break;
            }
        }
    }

    private void updateDirections() {
        for (ClientThread client : clients) {
            TrainElement trainEngine = client.getPlayer().getTrainEngine();
            Facing next = client.nextDirection();

            if (next != null && trainEngine != null) {
                trainEngine.setFacing(next);
            }
        }
    }

    private boolean runGame() throws IOException, InterruptedException {
        boolean allPassed = false;
        boolean allDestroyed = false;

        scene.spawnPlayers(playerPool);
        sendAllStartMessage();
        sendCountdownSplash();

        Clock clock = new Clock(2);

        while (!allPassed && !allDestroyed) {
            if (!clock.tick()) {
                continue;
            }
            
            LOG.trace("S Tick");

            allPassed = true;
            allDestroyed = true;

            updateDirections();

            for (ClientThread client : clients) {
                Player player = client.getPlayer();

                Socket socket = client.getSocket();
                sendStepMessage(socket);

                if (!player.isDestroyed()) {
                    allPassed = allPassed & player.isPassed();
                }
                allDestroyed = allDestroyed & player.isDestroyed();
            }

            scene.update(playerPool);
        }

        if (allPassed && !allDestroyed) {
            sendWinSplash();
        }

        if (allDestroyed) {
            sendGameOverSplash();
        }

        sendAllStopMessage();

        return allPassed && !allDestroyed;
    }

    public Server(int port, boolean singlePlayer) throws IOException {
        this.port = port;
        this.singlePlayer = singlePlayer;

        listenThread = new ListenThread(this, port);
        clients = new ArrayList<>();
        playerPool = new PlayerPool();
    }
}
