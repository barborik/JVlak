package cz.sigsegv.jvlak.shared.scene;

import cz.sigsegv.jvlak.shared.*;
import cz.sigsegv.jvlak.shared.scene.item.Item;
import cz.sigsegv.jvlak.shared.scene.item.ItemFactory;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;
import cz.sigsegv.jvlak.shared.scene.obstacle.Obstacle;
import cz.sigsegv.jvlak.shared.scene.obstacle.ObstacleFactory;
import cz.sigsegv.jvlak.shared.scene.obstacle.ObstacleType;
import cz.sigsegv.jvlak.shared.scene.special.Tunnel;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Scene {
    private int width;
    private int height;
    private Tile[] tiles;
    private Stack<Tile> spawnTiles;
    private List<Tunnel> tunnels;
    private boolean coloredTunnels;

    private Scene() {
        spawnTiles = new Stack<>();
        tunnels = new ArrayList<>();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Get tile at coordinates.
     *
     * @param x X coordinate
     * @param y Y coordinate
     */
    public Tile getTileAt(int x, int y) {
        return this.tiles[y * width + x];
    }

    /**
     * Get neighboring tile to a specific tile in a specified direction.
     *
     * @param tile      Middle tile
     * @param direction Direction of the neighboring tile
     * @return Neighboring tile
     */
    public Tile getNeighboringTile(Tile tile, Facing direction) {
        if (direction == null) {
            return null;
        }

        switch (direction) {
            case Facing.UP:
                if (tile.getY() == 0) {
                    return getTileAt(tile.getX(), this.height - 1);
                } else {
                    return getTileAt(tile.getX(), tile.getY() - 1);
                }
            case Facing.DOWN:
                if (tile.getY() == this.height - 1) {
                    return getTileAt(tile.getX(), 0);
                } else {
                    return getTileAt(tile.getX(), tile.getY() + 1);
                }
            case Facing.LEFT:
                if (tile.getX() == 0) {
                    return getTileAt(this.width - 1, tile.getY());
                } else {
                    return getTileAt(tile.getX() - 1, tile.getY());
                }
            case Facing.RIGHT:
                if (tile.getX() == this.width - 1) {
                    return getTileAt(0, tile.getY());
                } else {
                    return getTileAt(tile.getX() + 1, tile.getY());
                }
        }

        return null;
    }

    /**
     * Spawn players (their trains) in scene on spawn tiles.
     *
     * @param playerPool
     */
    public void spawnPlayers(PlayerPool playerPool) {
        for (Player player : playerPool) {
            Tile tile = spawnTiles.pop();
            tile.addElement(player.getTrainEngine());
        }
    }

    /**
     * Update (or step) the scene.
     *
     * @param playerPool
     */
    public void update(PlayerPool playerPool) {
        boolean itemsLeft = false;

        playerPool.stepAll();

        // check for collisions and evaluate if there are item left in the scene
        for (Tile tile : tiles) {
            tile.runCollisions();

            if (tile.getElement() instanceof Item) {
                itemsLeft = true;
            }
        }

        // open/close tunnels
        for (Tunnel tunnel : tunnels) {
            if (itemsLeft) {
                tunnel.close();
            } else {
                tunnel.open();
            }
        }
    }

    /**
     * Load scene from a file.
     *
     * @param sceneFile File containing scene data
     * @return Scene instance of the loaded scene
     */
    public static Scene load(File sceneFile) {
        List<String> lines;

        try {
            lines = Files.readAllLines(sceneFile.toPath());
        } catch (Exception ignored) {
            return null;
        }

        Scene scene = new Scene();

        scene.width = Integer.parseInt(lines.get(0));
        scene.height = Integer.parseInt(lines.get(1));
        scene.coloredTunnels = Boolean.parseBoolean(lines.get(2));
        scene.tiles = new Tile[scene.width * scene.height];

        for (int y = 0; y < scene.height; y++) {
            String row = lines.get(y + 3);

            if (row.length() != scene.width) {
                throw new RuntimeException("Scene file parse error.");
            }

            for (int x = 0; x < scene.width; x++) {
                switch (row.charAt(x)) {
                    case 'X':
                        Obstacle wall = ObstacleFactory.createObstacle(ObstacleType.WALL);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, wall);
                        break;
                    case '.':
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene);
                        break;
                    case 'C':
                        Item coin = ItemFactory.createItem(ItemType.COIN);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, coin);
                        break;
                    case 'T':
                        Item taco = ItemFactory.createItem(ItemType.TACO);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, taco);
                        break;
                    case 'W':
                        Item wood = ItemFactory.createItem(ItemType.WOOD);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, wood);
                        break;
                    case 'G':
                        Item gold = ItemFactory.createItem(ItemType.GOLD);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, gold);
                        break;
                    case 'R':
                        Item ruby = ItemFactory.createItem(ItemType.RUBY);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, ruby);
                        break;
                    case 'J':
                        Item java = ItemFactory.createItem(ItemType.JAVA);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, java);
                        break;
                    case 'S':
                        Tile tile = new Tile(x, y, scene);
                        scene.tiles[y * scene.width + x] = tile;
                        scene.spawnTiles.add(tile);
                        break;
                    case 'O':
                        Color color = scene.coloredTunnels ? Util.getColorByIndex(scene.tunnels.size()) : null;
                        Tunnel tunnel = new Tunnel(color);
                        scene.tiles[y * scene.width + x] = new Tile(x, y, scene, tunnel);
                        scene.tunnels.add(tunnel);
                        break;
                }
            }
        }

        if (scene.coloredTunnels && scene.tunnels.size() != scene.spawnTiles.size()) {
            throw new RuntimeException("Number of spawns and tunnels mismatch for colored tunnels = TRUE");
        }

        if (scene.spawnTiles.isEmpty()) {
            throw new RuntimeException("No spawn tiles in scene.");
        }

        if (scene.tunnels.isEmpty()) {
            throw new RuntimeException("No tunnels in scene.");
        }

        return scene;
    }
}
