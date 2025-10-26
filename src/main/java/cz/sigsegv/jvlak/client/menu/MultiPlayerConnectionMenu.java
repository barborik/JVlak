package cz.sigsegv.jvlak.client.menu;

import cz.sigsegv.jvlak.client.Client;
import cz.sigsegv.jvlak.client.Game;
import cz.sigsegv.jvlak.client.control.MenuCharControl;
import cz.sigsegv.jvlak.client.control.MenuKeyControl;
import cz.sigsegv.jvlak.client.sprite.TextUtil;
import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.atomic.AtomicReference;

public class MultiPlayerConnectionMenu extends Menu {
    private StringBuilder hostname;
    private String lastError;

    private static final Logger LOG = LogManager.getLogger(MultiPlayerConnectionMenu.class);

    @Override
    public void handleKey(char c) {
        if (option != 0) {
            return;
        }

        if (c == '\0') {
            if (hostname.isEmpty()) {
                return;
            }
            hostname.deleteCharAt(hostname.length() - 1);
            return;
        }

        hostname.append(c);
    }

    @Override
    public void select() {
        Game game = Game.getInstance();

        switch (super.option) {
            case 0:
                Client client = connect();

                if (client != null) {
                    MultiPlayerLobbyMenu lobby = new MultiPlayerLobbyMenu(client);
                    game.setDrawable(lobby);
                }
                break;
            case 1:
                MainMenu menu = new MainMenu();
                game.setDrawable(menu);
                break;
        }
    }

    private Client connect() {
        // parse connection details hostname + port (if provided, if not default to 17100)
        String[] details = hostname.toString().split(":");

        String host = details[0];
        int port;

        if (details.length == 1) {
            port = 17100;
        } else {
            port = Integer.parseInt(details[1]);
        }

        LOG.info("Connecting to " + host + ":" + port);

        // try to connect
        Client client = new Client();
        boolean result = client.connect(host, port);
        if (!result) {
            this.lastError = "PRIPOJENI SE NEZDARILO";
            return null;
        }

        // wait for handshake to complete in a separate thread and block the current one
        // for a predetermined maximum time
        long now = System.currentTimeMillis();
        AtomicReference<Color> color = new AtomicReference<>();
        StringBuilder error = new StringBuilder();
        Thread handshakeThread = new Thread(() -> {
            try {
                color.set(client.sendHandshakeMessage(error));
            } catch (Exception ignored) {
            }
        });
        handshakeThread.start();

        // return with failure after 2 seconds of waiting
        while (true) {
            if (!handshakeThread.isAlive()) {
                break;
            }

            if (System.currentTimeMillis() - now > 2000) {
                handshakeThread.interrupt();
                return null;
            }
        }

        LOG.info("Handshake response received");

        // evaluate handshake response
        if (color.get() != null) {
            LOG.info("Connection success");
            client.runListener();
            return client;
        } else {
            this.lastError = error.toString();
            LOG.info("Connection failed with response " + lastError);
        }

        return null;
    }

    private void drawCursor() {
        TextUtil.drawText(">", 8, 100 + 28 * option);
    }

    @Override
    public void draw() {
        drawLogo(ItemType.JAVA);

        String hostnameString = hostname.length() > 16 ? hostname.substring(hostname.length() - 16) : hostname.toString();

        TextUtil.drawText("SERVER: |________________|", 20, 100);
        TextUtil.drawRect(20 + 9 * 8, 100, hostnameString.length() * 8, 16, 0x000000, 0xFF);
        TextUtil.drawText(hostnameString, 20 + 9 * 8, 100);
        TextUtil.drawText("ZPET", 20, 128);

        TextUtil.drawText(lastError, 248, 100, 0xFF0000);
        drawCursor();

        drawMenuTip(8, 200);
    }

    public MultiPlayerConnectionMenu() {
        this("");
    }

    public MultiPlayerConnectionMenu(String lastError) {
        super.option = 0;
        super.numberOfOptions = 2;
        this.hostname = new StringBuilder();
        this.lastError = lastError;

        MenuKeyControl kControl = new MenuKeyControl(this);
        kControl.register();

        MenuCharControl cControl = new MenuCharControl(this);
        cControl.register();
    }
}
