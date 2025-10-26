package cz.sigsegv.jvlak.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class ListenThread extends Thread {
    private Server server;
    private ServerSocket listenSocket;

    public ServerSocket getListenSocket() {
        return listenSocket;
    }

    /**
     * Close the listening socket.
     */
    public void exit() {
        try {
            listenSocket.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Listening loop for incoming connections.
     */
    public void run() {
        while (true) {
            try {
                Socket socket = listenSocket.accept();

                ClientThread clientThread = new ClientThread(server, socket);
                clientThread.start();
            } catch (IOException ignored) {
            }
        }
    }

    public ListenThread(Server server, int port) throws IOException {
        this.server = server;

        listenSocket = new ServerSocket();
        listenSocket.setReuseAddress(true);
        listenSocket.bind(new InetSocketAddress(port));
    }
}
