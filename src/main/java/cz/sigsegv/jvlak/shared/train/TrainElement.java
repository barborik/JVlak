package cz.sigsegv.jvlak.shared.train;

import cz.sigsegv.jvlak.shared.Facing;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.scene.SceneElement;
import cz.sigsegv.jvlak.shared.scene.Tile;
import cz.sigsegv.jvlak.shared.scene.item.Item;
import cz.sigsegv.jvlak.shared.scene.item.ItemFactory;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TrainElement extends SceneElement {
    Player player;
    private Facing facing;
    private TrainElement prev;
    private TrainElement next;
    private Tile lastTile;
    private Facing lastFacing;
    private ItemType type;

    private static final Logger LOG = LogManager.getLogger(TrainElement.class);

    public Player getPlayer() {
        return player;
    }

    public Facing getFacing() {
        return this.facing;
    }

    public void setFacing(Facing facing) {
        this.facing = facing;
    }

    public Facing getLastFacing() {
        return this.lastFacing;
    }

    public void setLastFacing(Facing lastFacing) {
        this.lastFacing = lastFacing;
    }

    public TrainElement getNext() {
        return next;
    }

    public void setNext(TrainElement next) {
        this.next = next;
    }

    public TrainElement getPrev() {
        return prev;
    }

    public void setPrev(TrainElement prev) {
        this.prev = prev;
    }

    public Tile getLastTile() {
        return lastTile;
    }

    /**
     * Step TrainElement forward.
     */
    public void step() {
        this.lastTile = this.tile;

        // hack to achieve cart movement like in the original game
        if (this != player.getTrainEngine()) {
            this.lastFacing = this.facing;
        } else {
            this.lastFacing = this.facing;
        }

        if (prev == null) {
            Tile tile = this.tile.getScene().getNeighboringTile(this.tile, facing);
            this.move(tile);
            return;
        }

        this.move(prev.lastTile);
        this.facing = prev.lastFacing;
    }

    /**
     * Destroy TrainElement and remove its references from its neighbors.
     *
     * @param dropItem Drops item associated with the TrainElement if true.
     */
    public void destroy(boolean dropItem) {
        Item item = ItemFactory.createItem(type);

        tile.removeElement(this);

        if (item != null && dropItem) {
            tile.addElement(item);
        }

        if (prev != null) {
            prev.setNext(null);
        }

        if (next != null) {
            next.setPrev(null);
        }


        tile = null;
        next = null;
        prev = null;
    }

    @Override
    public void onCollide(Player collider) {
        LOG.info("Collision with TrainElement");
        collider.destroy();
    }

    public TrainElement(Player player, String spriteIdent, TrainElement prev, ItemType type) {
        super(spriteIdent);
        this.player = player;
        this.prev = prev;
        this.facing = Facing.UP;
        this.type = type;

        this.lastTile = null;
        this.lastFacing = null;
    }
}
