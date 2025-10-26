package cz.sigsegv.jvlak.shared;

import cz.sigsegv.jvlak.shared.scene.Tile;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;
import cz.sigsegv.jvlak.shared.train.TrainElement;
import cz.sigsegv.jvlak.shared.train.TrainFactory;

public class Player {
    private int points;
    private Color color;
    private TrainElement trainEngine;
    private TrainElement lastCart;
    private boolean ready;
    private boolean passed;

    public void addPoints(int points) {
        this.points += points;
    }

    public int getPoints() {
        return points;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public Color getColor() {
        return color;
    }

    public boolean isPassed() {
        return passed;
    }

    public boolean isDestroyed() {
        return trainEngine == null;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public TrainElement getTrainEngine() {
        return this.trainEngine;
    }

    /**
     * Step the players train set.
     */
    public void step() {
        TrainElement element = trainEngine;

        // another hack to achieve train destruction upon changing direction to the opposite even with one cart
        if (trainEngine.getFacing() == Util.oppositeFacing(element.getLastFacing())) {
            TrainElement next = trainEngine.getNext();
            if (next != null) {
                next.onCollide(this);
                return;
            }
        }

        while (element != null) {
            element.step();
            element = element.getNext();
        }
    }

    /**
     * Add a cart at the end of the train set.
     *
     * @param itemType Item associated with the new cart.
     */
    public void addCart(ItemType itemType) {
        TrainElement element = TrainFactory.createTrainCart(this, itemType, lastCart);

        element.setFacing(lastCart.getFacing());
        Tile last = lastCart.getLastTile();
        element.setTile(last);
        last.addElement(element);

        lastCart.setNext(element);
        lastCart = element;
    }

    /**
     * Destroy the players train set.
     */
    public void destroy() {
        TrainElement element = trainEngine;

        while (element != null) {
            TrainElement next = element.getNext();
            element.destroy(true);
            element = next;
        }

        trainEngine = null;
        lastCart = null;
    }

    /**
     * Pass through a gate, destroying the train engine and setting passed status.
     */
    public void passGate() {
        TrainElement first = trainEngine;

        trainEngine = first.getNext();

        if (trainEngine != null) {
            trainEngine.setFacing(first.getFacing());
        }

        first.destroy(false);
        passed = true;
    }

    /**
     * Create train engine for the player.
     */
    public void createTrain() {
        this.trainEngine = TrainFactory.createTrainEngine(this);
        this.lastCart = trainEngine;
    }

    public Player(Color color) {
        this.color = color;
        this.points = 0;
        this.ready = false;
        this.passed = false;
    }
}
