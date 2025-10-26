package cz.sigsegv.jvlak.shared;

import java.util.*;
import java.util.function.Consumer;

public class PlayerPool implements Iterable<Player> {
    public final int MAX_PLAYERS = 4;
    private Player[] pool;

    /**
     * Get the number of players in the pool.
     */
    public int getPoolSize() {
        int size = 0;
        for (Player player : pool) {
            if (player != null) {
                size++;
            }
        }
        return size;
    }

    /**
     * Step all players present in the pool.
     */
    public void stepAll() {
        for (Player player : pool) {
            if (player != null && !player.isDestroyed()) {
                player.step();
            }
        }
    }

    /**
     * Add a player to the pool.
     *
     * @return Color of the new player or null if the pool is full.
     */
    public Color addPlayer() {
        for (int i = 0; i < pool.length; i++) {
            if (pool[i] == null) {
                Color color = Util.getColorByIndex(i);
                pool[i] = new Player(color);
                return color;
            }
        }

        return null;
    }

    /**
     * Add a player to the pool.
     *
     * @param color Desired color of the new player.
     * @return Color of the new player or null if the color is already taken.
     */
    public Color addPlayer(Color color) {
        int i = Util.getIndexByColor(color);

        if (pool[i] != null) {
            return null;
        }

        pool[i] = new Player(color);
        return color;
    }

    /**
     * Remove player from the pool.
     *
     * @param color Color of the player to be removed
     */
    public void removePlayer(Color color) {
        int i = Util.getIndexByColor(color);

        if (pool[i] != null) {
            pool[i] = null;
        }
    }

    /**
     * Get player specified by a color from the pool.
     *
     * @param color
     * @return Player instance if the player exists, null otherwise
     */
    public Player getPlayerByColor(Color color) {
        return pool[Util.getIndexByColor(color)];
    }

    public PlayerPool() {
        this.pool = new Player[MAX_PLAYERS];
    }

    @Override
    public Iterator<Player> iterator() {
        return Arrays.stream(pool).filter(Objects::nonNull).iterator();
    }

    @Override
    public void forEach(Consumer<? super Player> action) {
        Iterable.super.forEach(action);
    }

    @Override
    public Spliterator<Player> spliterator() {
        return Iterable.super.spliterator();
    }
}
