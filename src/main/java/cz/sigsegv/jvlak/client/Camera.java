package cz.sigsegv.jvlak.client;

import cz.sigsegv.jvlak.client.sprite.Sprite;
import cz.sigsegv.jvlak.client.sprite.TextUtil;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.Util;
import cz.sigsegv.jvlak.shared.scene.Scene;
import cz.sigsegv.jvlak.shared.scene.SceneElement;
import cz.sigsegv.jvlak.shared.scene.Tile;
import cz.sigsegv.jvlak.shared.train.TrainElement;

public class Camera implements Drawable {
    private int x;
    private int y;
    private float zoom;
    private Player player;
    private Client client;

    private long splashStartTime;
    private String splashText;

    public int getX() {
        return this.x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public float getZoom() {
        return this.zoom;
    }

    public void setZoom(float zoom) {
        if (zoom > 0) {
            this.zoom = zoom;
        }
    }

    public boolean isLocked() {
        return this.player != null;
    }

    /**
     * Lock onto a player.
     *
     * @param player Player to lock on
     */
    public void lock(Player player) {
        this.player = player;
    }

    /**
     * Unlock camera view.
     */
    public void unlock() {
        this.player = null;
    }

    /**
     * Create camera centered on the current player.
     *
     * @param client Local client instance
     */
    public Camera(Client client) {
        Window window = Window.getInstance();
        Tile tile = client.getPlayerPool().getPlayerByColor(client.getColor()).getTrainEngine().getTile();

        this.zoom = 3.0f;
        this.client = client;

        this.x = (int) (tile.getX() * -16 * zoom) + window.getWidth() / 2;
        this.y = (int) (tile.getY() * -16 * zoom) + window.getHeight() / 2;

        this.player = null;
    }

    private void drawStats() {
        float scale = 2.0f;

        TextUtil.drawText("SKORE", 8, 8, scale);
        TextUtil.drawText("_____", 8, 10, scale);

        int i = 0;
        for (Player player : client.getPlayerPool()) {
            TextUtil.drawText(Util.colorToStringCzech(player.getColor()), 8, (int) ((24 + 16 * i) * scale), scale);
            TextUtil.drawText(String.valueOf(player.getPoints()), 136, (int) ((24 + 16 * i) * scale), scale);

            i++;
        }
    }

    @Override
    public void draw() {
        Window window = Window.getInstance();
        Scene scene = client.getScene();

        // lock onto a player
        if (player != null && player.getTrainEngine() != null) {
            Tile tile = player.getTrainEngine().getTile();
            x = (int) (tile.getX() * -16 * zoom) + window.getWidth() / 2;
            y = (int) (tile.getY() * -16 * zoom) + window.getHeight() / 2;
        }

        // draw scene
        for (int i = 0; i < scene.getHeight(); i++) {
            for (int j = 0; j < scene.getWidth(); j++) {
                if (scene.getTileAt(j, i).getElement() == null) {
                    continue;
                }

                SceneElement element = scene.getTileAt(j, i).getElement();
                Sprite sprite = element.getSprite();

                if (sprite != null) {
                    if (element instanceof TrainElement) {
                        TrainElement trainElement = (TrainElement) element;
                        sprite.draw((int) (j * 16 * zoom + x), (int) (i * 16 * zoom + y), 1 * zoom, trainElement.getFacing());
                    } else {
                        sprite.draw((int) (j * 16 * zoom + x), (int) (i * 16 * zoom + y), 1 * zoom);
                    }
                }
            }
        }

        // draw splash text
        if (System.currentTimeMillis() - splashStartTime < 1200) {
            int splashX = (int) (window.getWidth() / 2.0f - splashText.length() * (TextUtil.FONT_WIDTH / 2.0f) * 4.0f);
            int splashY = (int) (window.getHeight() / 2.0f - (TextUtil.FONT_HEIGHT / 2.0f) * 4.0f);

            TextUtil.drawText(splashText, splashX, splashY, 4.0f);
        }

        drawStats();
    }

    @Override
    public void drawSplash(String text) {
        this.splashText = text;
        this.splashStartTime = System.currentTimeMillis();
    }
}
