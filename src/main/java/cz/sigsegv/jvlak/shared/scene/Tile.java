package cz.sigsegv.jvlak.shared.scene;

import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.train.TrainElement;

import java.util.ArrayList;
import java.util.List;

public class Tile {
    private int x;
    private int y;
    private Scene scene;
    private List<SceneElement> elements;

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Scene getScene() {
        return scene;
    }

    public SceneElement getElement() {
        if (elements.isEmpty()) {
            return null;
        }

        return elements.getFirst();
    }

    public void addElement(SceneElement element) {
        elements.add(element);
        element.setTile(this);
    }

    public void removeElement(SceneElement element) {
        elements.remove(element);
    }

    public Tile(int x, int y, Scene scene) {
        this.x = x;
        this.y = y;
        this.scene = scene;
        this.elements = new ArrayList<>();
    }

    /**
     * Checks for collisions between SceneObjects present on the tile.
     */
    public void runCollisions() {
        if (elements.size() < 2) {
            return;
        }

        for (int i = 0; i < elements.size(); i++) {
            for (int j = i + 1; j < elements.size(); j++) {
                int size = elements.size();
                SceneElement element0 = elements.get(i);
                SceneElement element1 = elements.get(j);

                if (element0 instanceof TrainElement) {
                    TrainElement trainElement = (TrainElement) element0;
                    Player player = trainElement.getPlayer();

                    if (player.getTrainEngine() == trainElement) {
                        element1.onCollide(player);
                    }
                }

                if (element1 instanceof TrainElement) {
                    TrainElement trainElement = (TrainElement) element1;
                    Player player = trainElement.getPlayer();

                    if (player.getTrainEngine() == trainElement) {
                        element0.onCollide(player);
                    }
                }

                if (size != elements.size()) {
                    i--;
                }
            }
        }
    }

    public Tile(int x, int y, Scene scene, SceneElement element) {
        this(x, y, scene);

        this.elements.add(element);
        element.setTile(this);
    }
}
