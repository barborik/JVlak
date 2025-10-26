package cz.sigsegv.jvlak.client;

import cz.sigsegv.jvlak.client.control.GameControl;
import cz.sigsegv.jvlak.client.menu.MainMenu;
import cz.sigsegv.jvlak.client.menu.MultiPlayerConnectionMenu;
import cz.sigsegv.jvlak.client.menu.MultiPlayerLobbyMenu;
import cz.sigsegv.jvlak.shared.*;
import cz.sigsegv.jvlak.shared.net.Message;
import cz.sigsegv.jvlak.shared.scene.Scene;
import cz.sigsegv.jvlak.shared.train.TrainElement;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client {
    private Scene scene;
    private Socket socket;
    private Color color;
    private PlayerPool playerPool;

    public Scene getScene() {
        return scene;
    }

    public PlayerPool getPlayerPool() {
        return playerPool;
    }

    public Color getColor() {
        return color;
    }

    /**
     * Start a listener thread with the current client instance.
     */
    public void runListener() {
        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    handleNextMessage();
                } catch (Exception e) {
                    if (!socket.isClosed()) {
                        MultiPlayerConnectionMenu menu = new MultiPlayerConnectionMenu("PRIPOJENI SE ZTRATILO");
                        Game.getInstance().setDrawable(menu);
                    }
                    break;
                }
            }
        });

        thread.start();
    }

    private void handleNextMessage() throws IOException {
        Message msg = Message.receive(socket);

        switch (msg.getId()) {
            case "SCENE":
                handleSceneMessage(msg);
                break;
            case "ADDPLAYER":
                handleAddPlayerMessage(msg);
                break;
            case "STEP":
                handleStepMessage(msg);
                break;
            case "READY":
                handleReadyMessage(msg);
                break;
            case "REMPLAYER":
                handleRemplayerMessage(msg);
                break;
            case "START":
                handleStartMessage(msg);
                break;
            case "STOP":
                handleStopMessage(msg);
                break;
            case "SPLASH":
                handleSplashMessage(msg);
                break;
        }
    }

    /**
     * Connect to host specified by either an ip address or hostname and a port.
     *
     * @param host IP address or hostname
     * @param port Remote port
     * @return True for a successful connection false otherwise
     */
    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
        } catch (Exception ignored) {
            return false;
        }

        return true;
    }

    /**
     * Disconnect client socket.
     */
    public void disconnect() {
        try {
            socket.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Send handshake message and receive response.
     *
     * @param outError StringBuilder instance filled with error message upon return or left empty if no error was encountered.
     * @return Color assigned by the server
     * @throws IOException
     */
    public Color sendHandshakeMessage(StringBuilder outError) throws IOException {
        Message handshake = new Message("HELLO", Integer.toString(Util.PROTOCOL_VERSION));
        handshake.send(socket);

        Message response = Message.receive(socket);

        if (response.getId().equals("OK")) {
            color = Util.stringToColor(response.getData());
            return color;
        }

        if (response.getId().equals("FAIL")) {
            outError.append(response.getData());
        }

        return null;
    }

    /**
     * Send ready message.
     *
     * @param ready Ready status
     * @throws IOException
     */
    public void sendReady(boolean ready) throws IOException {
        String data = Util.boolToString(ready);

        Message msg = new Message("READY", data);
        msg.send(socket);
    }

    /**
     * Send change direction message.
     *
     * @param facing Next direction
     * @throws IOException
     */
    public void sendChangeDirectionMessage(Facing facing) throws IOException {
        String facingString = Util.facingToString(facing);
        Message msg = new Message("CHDIR", facingString);
        msg.send(socket);
    }

    private void handleStartMessage(Message msg) {
        Game game = Game.getInstance();

        for (Player player : playerPool) {
            player.createTrain();
        }

        scene.spawnPlayers(playerPool);

        Camera camera = new Camera(this);
        game.setDrawable(camera);

        GameControl control = new GameControl(this, camera);
        control.register();
    }

    private void handleStopMessage(Message msg) {
        Game game = Game.getInstance();

        MultiPlayerLobbyMenu lobbyMenu = new MultiPlayerLobbyMenu(this);
        game.setDrawable(lobbyMenu);
    }

    private void handleSplashMessage(Message msg) {
        Game game = Game.getInstance();
        game.getDrawable().drawSplash(msg.getData());
    }

    private void handleReadyMessage(Message msg) {
        String[] data = msg.getData().split(" ");

        for (int i = 0; i < data.length; i += 2) {
            Color color = Util.stringToColor(data[i]);
            boolean ready = Util.stringToBool(data[i + 1]);

            Player player = playerPool.getPlayerByColor(color);
            player.setReady(ready);
        }
    }

    private void handleRemplayerMessage(Message msg) {
        Color color = Util.stringToColor(msg.getData());
        Player player = playerPool.getPlayerByColor(color);

        player.destroy();
        playerPool.removePlayer(color);
    }

    private void handleSceneMessage(Message msg) throws IOException {
        File tmp = File.createTempFile("jvlak_", ".scn");

        FileOutputStream foutStream = new FileOutputStream(tmp);
        foutStream.write(msg.getData().getBytes(StandardCharsets.UTF_8));
        foutStream.close();

        scene = Scene.load(tmp);
    }

    private void handleAddPlayerMessage(Message msg) {
        Color color = Util.stringToColor(msg.getData());
        playerPool.addPlayer(color);
    }

    private void handleStepMessage(Message msg) {
        if (msg.getData().equals("")) {
            return;
        }

        String[] data = msg.getData().split(" ");

        for (int i = 0; i < data.length; i += 2) {
            Color color = Util.stringToColor(data[i]);
            Facing direction = Util.stringToFacing(data[i + 1]);

            Player player = playerPool.getPlayerByColor(color);
            TrainElement trainEngine = player.getTrainEngine();

            // trainEngine is null when a player has joined a game late and is waiting in lobby
            // but still receiving STEP messages from the running game
            if (trainEngine == null) {
                return;
            }

            trainEngine.setLastFacing(trainEngine.getFacing());
            trainEngine.setFacing(direction);
        }

        scene.update(playerPool);
    }

    public Client() {
        playerPool = new PlayerPool();
    }
}
