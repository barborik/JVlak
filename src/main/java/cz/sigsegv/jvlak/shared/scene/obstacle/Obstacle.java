package cz.sigsegv.jvlak.shared.scene.obstacle;

import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.scene.SceneElement;
import cz.sigsegv.jvlak.shared.scene.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Obstacle extends SceneElement {
    private ObstacleType type;

    private static final Logger LOG = LogManager.getLogger(Obstacle.class);

    @Override
    public void onCollide(Player collider) {
        LOG.info("Collision with Obstacle: " + type + " at: [" + tile.getX() + ", " + tile.getY() + "]");
        collider.destroy();
    }

    public Obstacle(String spriteIdent, ObstacleType type) {
        super(spriteIdent);
        this.type = type;
    }
}
