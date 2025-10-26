package cz.sigsegv.jvlak.shared.train;

import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.Util;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;

public class TrainFactory {
    /**
     * Creates a train engine with a color of the specified player.
     *
     * @param player
     * @return Created train engine
     */
    public static TrainElement createTrainEngine(Player player) {
        return new TrainElement(player, "TRAIN_ENGINE_" + Util.colorToString(player.getColor()), null, null);
    }

    /**
     * Creates a train cart with a color of the specified player.
     *
     * @param player
     * @param type   Item associated with the train cart.
     * @param prev   Previous TrainElement in the train set.
     * @return Created train cart
     */
    public static TrainElement createTrainCart(Player player, ItemType type, TrainElement prev) {
        return new TrainElement(player, "TRAIN_CART_" + Util.colorToString(player.getColor()), prev, type);
    }
}
