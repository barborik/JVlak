package cz.sigsegv.jvlak.server;

import cz.sigsegv.jvlak.shared.*;
import cz.sigsegv.jvlak.shared.net.Message;
import cz.sigsegv.jvlak.shared.train.TrainElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.Queue;

public class ClientThread extends Thread {
    private final Server server;
    private final Socket socket;
    private final Queue<Facing> directionBuffer;
    private Player player;

    private static final Logger LOG = LogManager.getLogger(ClientThread.class);

    public Socket getSocket() {
        return socket;
    }

    public Player getPlayer() {
        return player;
    }

    public Facing nextDirection() {
        return directionBuffer.poll();
    }

    private void handleNextMessage() throws IOException {
        Message msg = Message.receive(socket);

        switch (msg.getId()) {
            case "HELLO":
                handleHandshakeMessage(msg);
                break;
            case "CHDIR":
                handleChangeDirectionMessage(msg);
                break;
            case "READY":
                handleReadyMessage(msg);
                break;
        }
    }

    private void handleReadyMessage(Message msg) throws IOException {
        player.setReady(Util.stringToBool(msg.getData()));

        for (ClientThread clientThread : server.getClients()) {
            clientThread.sendReadyMessage(player.getColor());
        }
    }

    private void handleHandshakeMessage(Message msg) throws IOException {
        PlayerPool playerPool = server.getPlayerPool();
        Color color = playerPool.addPlayer();

        // check protocol version
        int protocolVersion = Integer.parseInt(msg.getData());
        if (protocolVersion != Util.PROTOCOL_VERSION) {
            Message response = new Message("FAIL", "NESHODA VERZE PROTOKOLU");
            response.send(socket);

            socket.close();
            return;
        }

        // check player pool
        if (color == null) {
            Message response = new Message("FAIL", "PRILIS MNOHO HRACU");
            response.send(socket);

            socket.close();
            return;
        }

        player = playerPool.getPlayerByColor(color);

        // send response
        Message response = new Message("OK", Util.colorToString(color));
        response.send(socket);

        // send the connected client ADDPLAYER messages for every connected player
        for (Player player : server.getPlayerPool()) {
            sendAddPlayerMessage(player.getColor());
        }

        // add client to pool and send ADDPLAYER message to everyone
        server.getClients().add(this);

        for (ClientThread clientThread : server.getClients()) {
            clientThread.sendAddPlayerMessage(color);
        }

        // send ready status
        sendReadyMessage();
    }

    private void handleChangeDirectionMessage(Message msg) {
        Facing facing = Util.stringToFacing(msg.getData());
        TrainElement trainEngine = player.getTrainEngine();

        if (!player.isPassed() && trainEngine != null) {
            directionBuffer.add(facing);
        }
    }

    private void sendAddPlayerMessage(Color color) throws IOException {
        Message msg = new Message("ADDPLAYER", Util.colorToString(color));
        msg.send(socket);
    }

    /**
     * Send ready status of all connected clients.
     *
     * @throws IOException
     */
    public void sendReadyMessage() throws IOException {
        boolean first = true;
        StringBuilder data = new StringBuilder();

        for (Player player : server.getPlayerPool()) {
            Color color = player.getColor();
            String colorString = Util.colorToString(color);
            String readyString = Util.boolToString(player.isReady());

            if (!first) {
                data.append(" ");
            }
            first = false;

            data.append(colorString).append(" ").append(readyString);
        }

        Message msg = new Message("READY", data.toString());
        msg.send(socket);
    }

    private void sendReadyMessage(Color color) throws IOException {
        Player player = server.getPlayerPool().getPlayerByColor(color);
        String readyString = Util.boolToString(player.isReady());

        Message msg = new Message("READY", Util.colorToString(color) + " " + readyString);
        msg.send(socket);
    }

    /**
     * Send scene file contents.
     *
     * @throws IOException
     */
    public void sendSceneMessage() throws IOException {
        String scenePath = server.getScenePath();

        String sceneString;
        try {
            File file = new File(scenePath);
            FileInputStream finStream = new FileInputStream(file);
            byte[] data = new byte[(int) file.length()];
            finStream.read(data);
            finStream.close();

            sceneString = new String(data, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IOException("Scene file not found: " + scenePath);
        }

        Message msg = new Message("SCENE", sceneString);
        msg.send(socket);
    }

    private void sendRemplayerMessage(Color color) throws IOException {
        Message msg = new Message("REMPLAYER", Util.colorToString(color));
        msg.send(socket);
    }

    /**
     * Send a splash message. Waiting is handled client side.
     *
     * @param text Text of the splash message
     * @throws IOException
     */
    public void sendSplashMessage(String text) throws IOException {
        Message msg = new Message("SPLASH", text);
        msg.send(socket);
    }

    /**
     * Server side message handling loop.
     */
    public void run() {
        try {
            while (true) {
                handleNextMessage();
            }
        } catch (Exception e) {
            LOG.info("Client " + socket.getInetAddress().getHostAddress() + " disconnected");

            player.destroy();

            server.getClients().remove(this);
            server.getPlayerPool().removePlayer(player.getColor());

            // send REMPLAYER to all connected clients
            for (ClientThread clientThread : server.getClients()) {
                try {
                    clientThread.sendRemplayerMessage(player.getColor());
                } catch (Exception ignored) {
                }
            }

            // exit when singleplayer client disconnects
            if (server.isSinglePlayer()) {
                server.exit();
            }
        }
    }

    public ClientThread(Server server, Socket socket) {
        this.server = server;
        this.socket = socket;
        this.directionBuffer = new LinkedList<>();
    }
}
