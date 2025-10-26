package cz.sigsegv.jvlak.client.menu;

import cz.sigsegv.jvlak.client.Client;
import cz.sigsegv.jvlak.client.Game;
import cz.sigsegv.jvlak.client.control.MenuCharControl;
import cz.sigsegv.jvlak.client.control.MenuKeyControl;
import cz.sigsegv.jvlak.client.sprite.TextUtil;
import cz.sigsegv.jvlak.server.Main;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class SinglePlayerMenu extends Menu {
    private int scenePathIndex;
    private ArrayList<String> scenePathList;

    @Override
    public void select() {
        switch (super.option) {
            case 0:
                startServer();

                // allow the server to initialize before trying to connect
                try {
                    Thread.sleep(200);
                } catch (Exception ignored) {
                }

                Client client = new Client();

                try {
                    StringBuilder ignored = new StringBuilder();

                    client.connect("127.0.0.1", 17100);
                    client.sendHandshakeMessage(ignored);
                    client.sendReady(true);
                } catch (IOException ignored) {
                }

                client.runListener();
                break;
            case 1:
                MainMenu menu = new MainMenu();
                Game.getInstance().setDrawable(menu);
                break;
        }
    }

    @Override
    public void handleKey(char key) {
        int numberOfScenes = new File("scenes").listFiles().length;

        if (option != 0) {
            return;
        }

        switch (key) {
            case 'j':
                scenePathIndex--;

                if (scenePathIndex < 0) {
                    scenePathIndex = 0;
                }
                break;
            case 'k':
                scenePathIndex++;

                if (scenePathIndex >= numberOfScenes) {
                    scenePathIndex--;
                }
                break;
        }

        fillScenePathList();
    }

    private void startServer() {
        Thread server = new Thread(() -> {
            try {
                Main.main(new String[]{"--singleplayer", "--scene", scenePathList.get(scenePathIndex % 10)});
            } catch (Exception ignored) {
            }
        });
        server.start();
    }

    private void drawCursor() {
        if (option == 0) {
            TextUtil.drawText(">", 8, 100 + (scenePathIndex % 10) * 20);
        } else {
            TextUtil.drawText(">", 8, 336);
        }
    }

    @Override
    public void draw() {
        drawLogo(ItemType.GOLD);

        for (int i = 0; i < scenePathList.size(); i++) {
            File sceneFile = new File(scenePathList.get(i));

            if (scenePathList.get(i).equals(scenePathList.get(scenePathIndex % 10))) {
                TextUtil.drawRect(20, 100 + 20 * i, 256, 12, 0xFFFFFF, 0xFF);
                TextUtil.drawText(sceneFile.getName(), 20, 100 + 20 * i, 0x000000, 0xFF);
            } else {
                TextUtil.drawText(sceneFile.getName(), 20, 100 + 20 * i);
            }
        }

        TextUtil.drawText("ZPET", 20, 336);
        drawCursor();

        drawMenuTipExtended(8, 400);
    }

    private void fillScenePathList() {
        File scenes = new File("scenes");
        File[] files = scenes.listFiles();

        scenePathList.clear();

        int start = (scenePathIndex / 10) * 10;

        for (int i = start; i < start + 10; i++) {
            try {
                scenePathList.add(files[i].getAbsolutePath());
            } catch (Exception ignored) {
            }
        }
    }

    public SinglePlayerMenu() {
        super.option = 0;
        super.numberOfOptions = 2;

        this.scenePathIndex = 0;
        this.scenePathList = new ArrayList<>();

        fillScenePathList();

        MenuKeyControl keyControl = new MenuKeyControl(this);
        keyControl.register();

        MenuCharControl charControl = new MenuCharControl(this);
        charControl.register();
    }
}
