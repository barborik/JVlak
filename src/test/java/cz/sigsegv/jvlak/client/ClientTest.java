package cz.sigsegv.jvlak.client;

import cz.sigsegv.jvlak.server.Server;
import cz.sigsegv.jvlak.shared.Clock;
import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Facing;
import cz.sigsegv.jvlak.shared.PlayerPool;
import cz.sigsegv.jvlak.shared.Util;
import cz.sigsegv.jvlak.shared.net.Message;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ClientTest {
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
    public void testHandshake() throws IOException, InterruptedException {
        StringBuilder outError = new StringBuilder();
        Color colorSent = Color.GREEN;

        Thread thread = new Thread(() -> {
            try {
                client.sendHandshakeMessage(outError);
            } catch (IOException ignored) {
            }
        });
        thread.start();

        Message handshake = Message.receive(server);
        Assertions.assertNotNull(handshake);
        Assertions.assertEquals("HELLO", handshake.getId());
        Assertions.assertEquals(String.valueOf(Util.PROTOCOL_VERSION), handshake.getData());

        Message handshakeResponse = new Message("FAIL", "ERROR MESSAGE");
        handshakeResponse.send(server);

        Thread.sleep(100);
        thread.interrupt();

        Assertions.assertNull(client.getColor());

        thread = new Thread(() -> {
            try {
                client.sendHandshakeMessage(outError);
            } catch (IOException ignored) {
            }
        });
        thread.start();
        handshake = Message.receive(server);
        Assertions.assertNotNull(handshake);
        handshakeResponse = new Message("OK", Util.colorToString(colorSent));
        handshakeResponse.send(server);

        Thread.sleep(100);
        thread.interrupt();

        Assertions.assertEquals(colorSent, client.getColor());
    }

    @Test
    @Order(2)
    public void testReady() throws IOException, InterruptedException {
        client.sendReady(false);

        Message ready = Message.receive(server);
        Assertions.assertNotNull(ready);
        Assertions.assertEquals("READY", ready.getId());
        Assertions.assertEquals(Util.boolToString(false), ready.getData());

        client.sendReady(true);

        ready = Message.receive(server);
        Assertions.assertNotNull(ready);
        Assertions.assertEquals("READY", ready.getId());
        Assertions.assertEquals(Util.boolToString(true), ready.getData());
    }

    @Test
    @Order(3)
    public void testChangeDirection() throws IOException, InterruptedException {
        Facing received;
        Message changeDirection;
        Facing[] directions = new Facing[] { Facing.UP, Facing.DOWN, Facing.LEFT, Facing.RIGHT };

        for (Facing facing : directions) {
            client.sendChangeDirectionMessage(facing);
            changeDirection = Message.receive(server);
            Assertions.assertNotNull(changeDirection);
            Assertions.assertEquals("CHDIR", changeDirection.getId());
            received = Util.stringToFacing(changeDirection.getData());
            Assertions.assertEquals(facing, received);
        }
    }

    @Test
    @Order(4)
    public void testClock() {
        Clock clock = new Clock(10);
        long start = System.nanoTime();
        while (true) {
            if (clock.tick()) {
                break;
            }
        }
        long end = System.nanoTime();
        Assertions.assertTrue(end - start >= 100_000_000, "Clock tick should take at least 100ms for 10 TPS");
        Assertions.assertTrue(end - start < 200_000_000, "Clock tick should take less than 200ms for 10 TPS");
    }
}
