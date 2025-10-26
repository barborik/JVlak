package cz.sigsegv.jvlak.client.sprite;

import java.util.HashMap;
import java.util.Map;

public class SpriteManager {
    private static final Map<String, Sprite> sprites = new HashMap<>();

    /**
     * Get sprite by a string identifier.
     *
     * @param ident Identifier of the returned sprite
     * @return Sprite for an existing identifier, null otherwise
     */
    public static Sprite get(String ident) {
        if (sprites.containsKey(ident)) {
            return sprites.get(ident);
        }

        return null;
    }

    /**
     * Load all sprites and assign them a unique identifier.
     */
    public static void loadSprites() {
        sprites.put("FONT", new Sprite("/dsc8x12.png", true));

        sprites.put("ITEM_COIN", new Sprite("/Coin.png", false));
        sprites.put("ITEM_DUKE", new Sprite("/Duke.png", false));
        sprites.put("ITEM_TACO", new Sprite("/Taco.png", false));
        sprites.put("ITEM_WOOD", new Sprite("/Wood.png", false));
        sprites.put("ITEM_GOLD", new Sprite("/Gold.png", false));
        sprites.put("ITEM_RUBY", new Sprite("/Ruby.png", false));
        sprites.put("ITEM_JAVA", new Sprite("/Java.png", false));

        sprites.put("OBSTACLE_WALL", new Sprite("/Wall.png", false));

        sprites.put("TRAIN_ENGINE_BLUE", new Sprite("/Train_BLUE.png", false));
        sprites.put("TRAIN_ENGINE_RED", new Sprite("/Train_RED.png", false));
        sprites.put("TRAIN_ENGINE_GREEN", new Sprite("/Train_GREEN.png", false));
        sprites.put("TRAIN_ENGINE_YELLOW", new Sprite("/Train_YELLOW.png", false));

        sprites.put("TRAIN_CART_BLUE", new Sprite("/Cart_BLUE.png", false));
        sprites.put("TRAIN_CART_RED", new Sprite("/Cart_RED.png", false));
        sprites.put("TRAIN_CART_GREEN", new Sprite("/Cart_GREEN.png", false));
        sprites.put("TRAIN_CART_YELLOW", new Sprite("/Cart_YELLOW.png", false));

        sprites.put("TUNNEL_OPEN_ANY", new Sprite("/Tunnel_Open.png", false));
        sprites.put("TUNNEL_CLOSED_ANY", new Sprite("/Tunnel_Closed.png", false));
        sprites.put("TUNNEL_OPEN_BLUE", new Sprite("/Tunnel_Open_BLUE.png", false));
        sprites.put("TUNNEL_CLOSED_BLUE", new Sprite("/Tunnel_Closed_BLUE.png", false));
        sprites.put("TUNNEL_OPEN_RED", new Sprite("/Tunnel_Open_RED.png", false));
        sprites.put("TUNNEL_CLOSED_RED", new Sprite("/Tunnel_Closed_RED.png", false));
        sprites.put("TUNNEL_OPEN_GREEN", new Sprite("/Tunnel_Open_GREEN.png", false));
        sprites.put("TUNNEL_CLOSED_GREEN", new Sprite("/Tunnel_Closed_GREEN.png", false));
        sprites.put("TUNNEL_OPEN_YELLOW", new Sprite("/Tunnel_Open_YELLOW.png", false));
        sprites.put("TUNNEL_CLOSED_YELLOW", new Sprite("/Tunnel_Closed_YELLOW.png", false));
    }
}
