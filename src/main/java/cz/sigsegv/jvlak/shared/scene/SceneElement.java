package cz.sigsegv.jvlak.shared.scene;

import cz.sigsegv.jvlak.client.sprite.Sprite;
import cz.sigsegv.jvlak.client.sprite.SpriteManager;
import cz.sigsegv.jvlak.shared.Player;

public abstract class SceneElement {
    protected Tile tile;
    protected Sprite sprite;

    public Tile getTile() {
        return tile;
    }

    public void setTile(Tile tile) {
        if (this.tile == null) {
            this.tile = tile;
        }
    }

    public Sprite getSprite() {
        return this.sprite;
    }

    /**
     * Called when a collision happens.
     *
     * @param collider Player who made the collision
     */
    public abstract void onCollide(Player collider);

    /**
     * Move to the specified tile.
     *
     * @param tile Tile to move to
     */
    public void move(Tile tile) {
        this.tile.removeElement(this);
        this.tile = tile;
        tile.addElement(this);
    }

    public SceneElement(String spriteIdent) {
        this.tile = null;
        sprite = SpriteManager.get(spriteIdent);
    }
}
