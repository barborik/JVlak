package cz.sigsegv.jvlak.shared.scene.item;

import cz.sigsegv.jvlak.server.Server;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.scene.SceneElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Item extends SceneElement {
    private ItemType type;
    private int points;

    private static final Logger LOG = LogManager.getLogger(Item.class);

    @Override
    public void onCollide(Player collider) {
        LOG.info("Collision with Item: " + this.type + " at: [" + tile.getX() + ", " + tile.getY() + "]");

        collider.addPoints(points);

        this.tile.removeElement(this);
        this.tile = null;

        collider.addCart(type);
    }

    public Item(String spriteIdent, ItemType type, int points) {
        super(spriteIdent);
        this.type = type;
        this.points = points;
    }
}
