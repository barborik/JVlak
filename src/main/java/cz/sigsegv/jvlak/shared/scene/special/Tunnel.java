package cz.sigsegv.jvlak.shared.scene.special;

import cz.sigsegv.jvlak.client.sprite.SpriteManager;
import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.Util;
import cz.sigsegv.jvlak.shared.scene.SceneElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Tunnel extends SceneElement {
    private Color color;
    private boolean open;

    private static final Logger LOG = LogManager.getLogger(Tunnel.class);

    /**
     * Open the tunnel.
     */
    public void open() {
        this.open = true;

        if (color == null) {
            this.sprite = SpriteManager.get("TUNNEL_OPEN_ANY");
        } else {
            this.sprite = SpriteManager.get("TUNNEL_OPEN_" + Util.colorToString(color));
        }
    }

    /**
     * Close the tunnel.
     */
    public void close() {
        this.open = false;

        if (color == null) {
            this.sprite = SpriteManager.get("TUNNEL_CLOSED_ANY");
        } else {
            this.sprite = SpriteManager.get("TUNNEL_CLOSED_" + Util.colorToString(color));
        }
    }

    @Override
    public void onCollide(Player collider) {
        String state = open ? "OPEN" : "CLOSED";
        LOG.info("Collision with Tunnel in state [" + state + "] at: [" + tile.getX() + ", " + tile.getY() + "]");

        if (open && color == null || ((collider.getColor() == color) && open)) {
            collider.passGate();
        } else {
            collider.destroy();
        }
    }

    public Tunnel(Color color) {
        super("TUNNEL_CLOSED_ANY");

        if (color != null) {
            this.sprite = SpriteManager.get("TUNNEL_CLOSED_" + Util.colorToString(color));
        }

        this.color = color;
        this.open = false;
    }
}
