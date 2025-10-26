package cz.sigsegv.jvlak.unit;

import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.PlayerPool;
import cz.sigsegv.jvlak.shared.scene.Scene;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;
import cz.sigsegv.jvlak.shared.train.TrainElement;
import org.junit.jupiter.api.*;

import java.io.File;

public class PlayerTest {
    private static PlayerPool playerPool;
    private static Player player;
    private static Scene scene;

    public static void initPlayer() {
        playerPool = new PlayerPool();
        playerPool.addPlayer(Color.BLUE);

        player = playerPool.getPlayerByColor(Color.BLUE);

        Assertions.assertNull(player.getTrainEngine());
        player.createTrain();
        Assertions.assertNotNull(player.getTrainEngine());
        Assertions.assertNull(player.getTrainEngine().getPrev());
        Assertions.assertNull(player.getTrainEngine().getNext());

        scene = Scene.load(new File("scenes/TestScene.scn"));
        Assertions.assertNotNull(scene);

        scene.spawnPlayers(playerPool);
    }

    @Test
    public void testCartAdditionAndDestruction() {
        initPlayer();
        scene.update(playerPool);
        player.addCart(ItemType.RUBY);

        Assertions.assertNotNull(player.getTrainEngine().getNext());
        Assertions.assertNull(player.getTrainEngine().getNext().getNext());
        Assertions.assertEquals(player.getTrainEngine(), player.getTrainEngine().getNext().getPrev());

        player.destroy();

        Assertions.assertNull(player.getTrainEngine());

        initPlayer();
        scene.update(playerPool);
        player.addCart(ItemType.RUBY);
        scene.update(playerPool);
        player.addCart(ItemType.RUBY);
        scene.update(playerPool);
        player.addCart(ItemType.RUBY);
        TrainElement element = player.getTrainEngine().getNext().getNext();

        player.destroy();

        Assertions.assertNull(player.getTrainEngine());
        Assertions.assertNull(element.getNext());
        Assertions.assertNull(element.getPrev());
    }

    @Test
    public void testGatePassing() {
        initPlayer();

        for (int i = 0; i < 10; i++) { // create 10 carts
            scene.update(playerPool);
            player.addCart(ItemType.RUBY);
        }

        for (int i = 0; i < 11; i++) { // 10 + 1 for the first train engine which is already present
            TrainElement element = player.getTrainEngine().getNext();
            player.passGate();
            Assertions.assertEquals(player.getTrainEngine(), element);
        }

        Assertions.assertNull(player.getTrainEngine());
    }
}
