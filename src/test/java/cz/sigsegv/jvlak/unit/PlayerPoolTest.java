package cz.sigsegv.jvlak.unit;

import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.PlayerPool;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PlayerPoolTest {
    @Test
    public void testAddPlayer() {
        PlayerPool pool = new PlayerPool();

        pool.addPlayer();
        Assertions.assertEquals(1, pool.getPoolSize());

        Player blue = pool.getPlayerByColor(Color.BLUE);
        Assertions.assertNotNull(blue);
        Assertions.assertEquals(Color.BLUE, blue.getColor());

        pool.addPlayer();
        Assertions.assertEquals(2, pool.getPoolSize());

        Player red = pool.getPlayerByColor(Color.RED);
        Assertions.assertNotNull(red);
        Assertions.assertEquals(Color.RED, red.getColor());

        pool.addPlayer();
        Assertions.assertEquals(3, pool.getPoolSize());
        Player green = pool.getPlayerByColor(Color.GREEN);
        Assertions.assertNotNull(green);
        Assertions.assertEquals(Color.GREEN, green.getColor());

        pool.addPlayer();
        Assertions.assertEquals(4, pool.getPoolSize());
        Player yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNotNull(yellow);
        Assertions.assertEquals(Color.YELLOW, yellow.getColor());

        Player blue1 = pool.getPlayerByColor(Color.BLUE);
        Assertions.assertNotNull(blue1);

        Player red1 = pool.getPlayerByColor(Color.RED);
        Assertions.assertNotNull(red1);

        Player green1 = pool.getPlayerByColor(Color.GREEN);
        Assertions.assertNotNull(green1);

        Player yellow1 = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNotNull(yellow1);

        Assertions.assertEquals(blue, blue1);
        Assertions.assertEquals(red, red1);
        Assertions.assertEquals(green, green1);
        Assertions.assertEquals(yellow, yellow1);
    }

    @Test
    public void testAddPlayerByColor() {
        PlayerPool pool = new PlayerPool();
        Player blue, red, green, yellow;

        pool.addPlayer(Color.GREEN);
        Assertions.assertEquals(1, pool.getPoolSize());
        pool.addPlayer(Color.GREEN);
        Assertions.assertEquals(1, pool.getPoolSize());

        green = pool.getPlayerByColor(Color.GREEN);
        Assertions.assertNotNull(green);
        Assertions.assertEquals(Color.GREEN, green.getColor());

        blue = pool.getPlayerByColor(Color.BLUE);
        Assertions.assertNull(blue);
        red = pool.getPlayerByColor(Color.RED);
        Assertions.assertNull(red);
        yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNull(yellow);

        pool.addPlayer(Color.RED);
        Assertions.assertEquals(2, pool.getPoolSize());

        red = pool.getPlayerByColor(Color.RED);
        Assertions.assertNotNull(red);
        Assertions.assertEquals(Color.RED, red.getColor());

        blue = pool.getPlayerByColor(Color.BLUE);
        Assertions.assertNull(blue);
        yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNull(yellow);

        pool.addPlayer(Color.BLUE);
        Assertions.assertEquals(3, pool.getPoolSize());

        blue = pool.getPlayerByColor(Color.BLUE);
        Assertions.assertNotNull(blue);
        Assertions.assertEquals(Color.BLUE, blue.getColor());

        yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNull(yellow);

        pool.addPlayer(Color.YELLOW);
        Assertions.assertEquals(4, pool.getPoolSize());

        yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNotNull(yellow);
        Assertions.assertEquals(Color.YELLOW, yellow.getColor());
    }

    @Test
    public void testRemovePlayerByColor() {
        PlayerPool pool = new PlayerPool();
        Player blue, red, green, yellow;

        pool.addPlayer(Color.BLUE);
        Assertions.assertEquals(1, pool.getPoolSize());
        pool.removePlayer(Color.BLUE);
        Assertions.assertEquals(0, pool.getPoolSize());
        blue = pool.getPlayerByColor(Color.BLUE);
        Assertions.assertNull(blue);

        pool.addPlayer(Color.RED);
        pool.addPlayer(Color.BLUE);
        pool.removePlayer(Color.BLUE);
        pool.removePlayer(Color.GREEN);
        Assertions.assertEquals(1, pool.getPoolSize());
        blue = pool.getPlayerByColor(Color.BLUE);
        red = pool.getPlayerByColor(Color.RED);
        green = pool.getPlayerByColor(Color.GREEN);
        yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNull(blue);
        Assertions.assertNotNull(red);
        Assertions.assertNull(green);
        Assertions.assertNull(yellow);

        pool.removePlayer(Color.BLUE);
        pool.removePlayer(Color.RED);
        pool.removePlayer(Color.YELLOW);
        pool.removePlayer(Color.GREEN);

        pool.addPlayer(Color.BLUE);
        pool.addPlayer(Color.RED);
        pool.addPlayer(Color.GREEN);
        pool.addPlayer(Color.YELLOW);
        pool.removePlayer(Color.RED);
        pool.removePlayer(Color.GREEN);
        Assertions.assertEquals(2, pool.getPoolSize());

        blue = pool.getPlayerByColor(Color.BLUE);
        red = pool.getPlayerByColor(Color.RED);
        green = pool.getPlayerByColor(Color.GREEN);
        yellow = pool.getPlayerByColor(Color.YELLOW);
        Assertions.assertNotNull(blue);
        Assertions.assertNull(red);
        Assertions.assertNull(green);
        Assertions.assertNotNull(yellow);
    }

    @Test
    public void doubleAddTest() {
        PlayerPool pool = new PlayerPool();
        Player player, player1;

        for (Color color : Color.values()) {
            pool.addPlayer(color);
            player1 = pool.getPlayerByColor(color);
            pool.addPlayer(color);

            player = pool.getPlayerByColor(color);
            Assertions.assertNotNull(player);
            Assertions.assertEquals(player1, player);
            Assertions.assertEquals(1, pool.getPoolSize());

            pool.removePlayer(color);
        }
    }

    @Test
    public void doubleRemoveTest() {
        PlayerPool pool = new PlayerPool();
        Player player;

        for (Color color : Color.values()) {
            pool.addPlayer(color);
            pool.removePlayer(color);
            pool.removePlayer(color);

            player = pool.getPlayerByColor(color);
            Assertions.assertNull(player);
            Assertions.assertEquals(0, pool.getPoolSize());
        }
    }
}
