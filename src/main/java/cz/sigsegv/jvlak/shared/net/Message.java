package cz.sigsegv.jvlak.shared.net;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Arrays;

public class Message {
    private String id;
    private String data;

    private static final Logger LOG = LogManager.getLogger(Message.class);

    public String getId() {
        return id;
    }

    public String getData() {
        return data;
    }

    /**
     * Send message to socket.
     *
     * @param socket Socket to receive the message
     * @throws IOException
     */
    public void send(Socket socket) throws IOException {
        DataOutputStream outStream = new DataOutputStream(socket.getOutputStream());

        String initiator = Thread.currentThread().getStackTrace()[2].getFileName().replace(".java", "");
        LOG.debug(initiator.substring(0, 1) + " Sending message [{}, {}]", id,
                data);

        outStream.writeUTF(id + " " + data);
        outStream.flush();
    }

    /**
     * Receive message from socket.
     *
     * @param socket Socket to be received from
     * @return Received message
     * @throws IOException
     */
    public static Message receive(Socket socket) throws IOException {
        DataInputStream inStream = new DataInputStream(socket.getInputStream());
        String[] msg = inStream.readUTF().split(" ", 2);
        String initiator = Thread.currentThread().getStackTrace()[2].getFileName().replace(".java", "");
        LOG.debug(initiator.substring(0, 1) + " Receiving message [{}, {}]", msg[0], msg[1]);

        return new Message(msg[0], msg[1]);
    }

    public Message(String id, String data) {
        this.id = id;
        this.data = data;
    }
}
