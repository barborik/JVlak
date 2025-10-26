package cz.sigsegv.jvlak.unit;

import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.scene.Tile;
import cz.sigsegv.jvlak.shared.scene.item.Item;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;
import cz.sigsegv.jvlak.shared.scene.obstacle.Obstacle;
import cz.sigsegv.jvlak.shared.scene.obstacle.ObstacleType;
import cz.sigsegv.jvlak.shared.scene.special.Tunnel;
import cz.sigsegv.jvlak.shared.train.TrainElement;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

public class TileTest {
    @Test
    public void testTrainItemCollision() {
        Tile tile;
        Player mockPlayer;
        Item item, item1, item2;
        TrainElement trainElement;

        // single item collision
        for (ItemType itemType : ItemType.values()) {
            mockPlayer = mock(Player.class);
            tile = new Tile(0, 0, null);

            item = new Item(null, itemType, 100);
            trainElement = new TrainElement(mockPlayer, null, null, null);
            when(mockPlayer.getTrainEngine()).thenReturn(trainElement);

            tile.addElement(item);
            tile.addElement(trainElement);

            tile.runCollisions();

            verify(mockPlayer).addCart(itemType);
            verify(mockPlayer).addPoints(100);
        }

        // two items on a single tile
        mockPlayer = mock(Player.class);
        tile = new Tile(0, 0, null);

        item1 = new Item(null, ItemType.GOLD, 100);
        item2 = new Item(null, ItemType.RUBY, 100);
        trainElement = new TrainElement(mockPlayer, null, null, null);
        when(mockPlayer.getTrainEngine()).thenReturn(trainElement);

        tile.addElement(item1);
        tile.addElement(item2);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(mockPlayer).addCart(ItemType.GOLD);
        verify(mockPlayer).addCart(ItemType.RUBY);
        verify(mockPlayer, times(2)).addPoints(100);

        // different order of SceneElements on Tile
        mockPlayer = mock(Player.class);
        tile = new Tile(0, 0, null);

        item1 = new Item(null, ItemType.GOLD, 100);
        item2 = new Item(null, ItemType.RUBY, 100);
        trainElement = new TrainElement(mockPlayer, null, null, null);
        when(mockPlayer.getTrainEngine()).thenReturn(trainElement);

        tile.addElement(item1);
        tile.addElement(trainElement);
        tile.addElement(item2);

        tile.runCollisions();

        verify(mockPlayer).addCart(ItemType.GOLD);
        verify(mockPlayer).addCart(ItemType.RUBY);
        verify(mockPlayer, times(2)).addPoints(100);
    }

    @Test
    public void testTrainObstacleCollision() {
        Tile tile = new Tile(0, 0, null);
        Player mockPlayer = mock(Player.class);
        Obstacle obstacle = new Obstacle(null, ObstacleType.WALL);
        TrainElement trainElement = new TrainElement(mockPlayer, null, null, null);
        when(mockPlayer.getTrainEngine()).thenReturn(trainElement);

        tile.addElement(obstacle);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(mockPlayer).destroy();
    }

    @Test
    public void testTrainTunnelCollision() {
        Tile tile;
        Player realPlayer, spyPlayer;
        Tunnel tunnel;
        TrainElement trainElement;

        // (any color) tunnel closed
        tile = new Tile(0, 0, null);
        realPlayer = new Player(Color.GREEN);
        spyPlayer = spy(realPlayer);


        tunnel = new Tunnel(null);
        spyPlayer.createTrain();
        trainElement = spyPlayer.getTrainEngine();

        tunnel.close();

        tile.addElement(tunnel);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(spyPlayer).destroy();

        // (any color) tunnel open
        tile = new Tile(0, 0, null);
        realPlayer = new Player(Color.GREEN);
        spyPlayer = spy(realPlayer);


        tunnel = new Tunnel(null);
        spyPlayer.createTrain();
        trainElement = spyPlayer.getTrainEngine();

        tunnel.open();

        tile.addElement(tunnel);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(spyPlayer).passGate();

        // open tunnel-player color match
        tile = new Tile(0, 0, null);
        realPlayer = new Player(Color.YELLOW);
        spyPlayer = spy(realPlayer);


        tunnel = new Tunnel(Color.YELLOW);
        spyPlayer.createTrain();
        trainElement = spyPlayer.getTrainEngine();

        tunnel.open();

        tile.addElement(tunnel);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(spyPlayer).passGate();

        // open tunnel-player color mismatch
        tile = new Tile(0, 0, null);
        realPlayer = new Player(Color.RED);
        spyPlayer = spy(realPlayer);


        tunnel = new Tunnel(Color.BLUE);
        spyPlayer.createTrain();
        trainElement = spyPlayer.getTrainEngine();

        tunnel.open();

        tile.addElement(tunnel);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(spyPlayer).destroy();

        // closed tunnel color match
        tile = new Tile(0, 0, null);
        realPlayer = new Player(Color.YELLOW);
        spyPlayer = spy(realPlayer);


        tunnel = new Tunnel(Color.YELLOW);
        spyPlayer.createTrain();
        trainElement = spyPlayer.getTrainEngine();

        tunnel.close();

        tile.addElement(tunnel);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(spyPlayer).destroy();

        // closed tunnel color mismatch
        tile = new Tile(0, 0, null);
        realPlayer = new Player(Color.RED);
        spyPlayer = spy(realPlayer);


        tunnel = new Tunnel(Color.BLUE);
        spyPlayer.createTrain();
        trainElement = spyPlayer.getTrainEngine();

        tunnel.close();

        tile.addElement(tunnel);
        tile.addElement(trainElement);

        tile.runCollisions();

        verify(spyPlayer).destroy();
    }

    @Test
    public void testTwoTrainEnginesCollision() {
        Tile tile;
        Player mockPlayer1, mockPlayer2;
        TrainElement trainElement1, trainElement2;

        // trains only
        tile = new Tile(0, 0, null);
        mockPlayer1 = mock(Player.class);
        mockPlayer2 = mock(Player.class);
        trainElement1 = new TrainElement(mockPlayer1, null, null, null);
        trainElement2 = new TrainElement(mockPlayer2, null, null, null);
        when(mockPlayer1.getTrainEngine()).thenReturn(trainElement1);
        when(mockPlayer2.getTrainEngine()).thenReturn(trainElement2);

        tile.addElement(trainElement1);
        tile.addElement(trainElement2);

        tile.runCollisions();

        verify(mockPlayer1).destroy();
        verify(mockPlayer2).destroy();

        // trains with item
        tile = new Tile(0, 0, null);
        mockPlayer1 = mock(Player.class);
        mockPlayer2 = mock(Player.class);
        trainElement1 = new TrainElement(mockPlayer1, null, null, null);
        trainElement2 = new TrainElement(mockPlayer2, null, null, null);
        Item item = new Item(null, ItemType.GOLD, 100);
        when(mockPlayer1.getTrainEngine()).thenReturn(trainElement1);
        when(mockPlayer2.getTrainEngine()).thenReturn(trainElement2);

        tile.addElement(item);
        tile.addElement(trainElement1);
        tile.addElement(trainElement2);

        tile.runCollisions();

        verify(mockPlayer1).addCart(ItemType.GOLD);
        verify(mockPlayer1).destroy();
        verify(mockPlayer2).destroy();

        // trains with obstacle
        tile = new Tile(0, 0, null);
        mockPlayer1 = mock(Player.class);
        mockPlayer2 = mock(Player.class);
        trainElement1 = new TrainElement(mockPlayer1, null, null, null);
        trainElement2 = new TrainElement(mockPlayer2, null, null, null);
        Obstacle obstacle = new Obstacle(null, ObstacleType.WALL);
        when(mockPlayer1.getTrainEngine()).thenReturn(trainElement1);
        when(mockPlayer2.getTrainEngine()).thenReturn(trainElement2);

        tile.addElement(obstacle);
        tile.addElement(trainElement1);
        tile.addElement(trainElement2);

        tile.runCollisions();

        verify(mockPlayer1, times(2)).destroy();
        verify(mockPlayer2, times(2)).destroy();
    }

    @Test
    public void testEngineCartCollision() {
        Tile tile = new Tile(0, 0, null);

        Player realPlayer1 = new Player(Color.RED), realPlayer2 = new Player(Color.BLUE);
        Player spyPlayer1 = spy(realPlayer1), spyPlayer2 = spy(realPlayer2);

        spyPlayer1.createTrain();
        spyPlayer2.createTrain();

        TrainElement engine = spyPlayer1.getTrainEngine();
        TrainElement cart = new TrainElement(spyPlayer1, null, spyPlayer1.getTrainEngine(), null);

        tile.addElement(engine);
        tile.addElement(cart);

        tile.runCollisions();

        verify(spyPlayer1).destroy();
        verify(spyPlayer2, never()).destroy();
    }
}
