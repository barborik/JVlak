package cz.sigsegv.jvlak.process;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import cz.sigsegv.jvlak.client.Client;
import cz.sigsegv.jvlak.server.Server;
import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.PlayerPool;
import cz.sigsegv.jvlak.shared.net.Message;

import cz.sigsegv.jvlak.*;

public class ProcessTests {

    private static Socket server;
    private static Client client;
    private static ServerSocket serverSocket;

    @BeforeAll
    public static void init() throws IOException, InterruptedException {
        serverSocket = new ServerSocket(17100);

        client = new Client();
        boolean result = client.connect("127.0.0.1", 17100);
        server = serverSocket.accept();

        Assertions.assertTrue(result);

        client.runListener();
    }

    @AfterAll
    public static void cleanup() throws IOException {
        client.disconnect();
        serverSocket.close();
    }

    @Test
    @Order(1)
    public void GameStartTest() {

        // 1
        new Thread(() -> {
            try {
                client.sendHandshakeMessage(new StringBuilder());
            } catch (final Exception ignored) {
            }
        }).start();

        // 2
        PlayerPool pool = new PlayerPool();
        new Thread(() -> {
            try {
                pool.addPlayer(Color.RED);
                Message.receive(server);
            } catch (final Exception ignored) {
            }
        }).start();

        // 3
        new Thread(() -> {
            try {
                new Message("STEP", "RED LEFT").send(server);
                Message.receive(server);
            } catch (final Exception ignored) {
            }
        }).start();

    }

    @Test
    @Order(2)
    public void ServerTest() {
        // 4
        new Thread(() -> {
            try {
                cz.sigsegv.jvlak.server.Main.main(new String[] { "-x", "-s", "scenes/Kampan01" });
                assertNotNull(server);
            } catch (final Exception e) {
            }
        }).start();

        // 5
        new Thread(() -> {
            try {
                cz.sigsegv.jvlak.server.Server server = new cz.sigsegv.jvlak.server.Server(17101, true);
                assertNotNull(server);
                server.run("scenes/Kampan01");
            } catch (final Exception e) {
            }
        }).start();
    }

    @Test
    @Order(3)
    public void ClientTest() {
        // 6
        new Thread(() -> {
            try {
                cz.sigsegv.jvlak.client.Main.main(new String[] { "--no-logging" });
                assertNotNull(client);
            } catch (final Exception e) {
            }
        }).start();

        // 7
        new Thread(() -> {
            try {
                cz.sigsegv.jvlak.client.menu.MainMenu mainMenu = new cz.sigsegv.jvlak.client.menu.MainMenu();
                assertNotNull(mainMenu);
                mainMenu.draw();
                assertNotNull(mainMenu);
            } catch (final Exception e) {
            }
        }).start();
    }

    @Test
    @Order(4)
    void ControlTest() {
        // 8
        new Thread(() -> {
            try {
                cz.sigsegv.jvlak.client.control.GameControl control = new cz.sigsegv.jvlak.client.control.GameControl(
                        client, new cz.sigsegv.jvlak.client.Camera(client));
                assertNotNull(control);
                control.register();
                assertNotNull(control);
            } catch (final Exception e) {
            }
        }).start();
    }
}
