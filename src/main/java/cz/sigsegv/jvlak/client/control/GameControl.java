package cz.sigsegv.jvlak.client.control;

import cz.sigsegv.jvlak.client.Camera;
import cz.sigsegv.jvlak.client.Client;

public class GameControl {
    private Client client;
    private Camera camera;

    /**
     * Registers all game related callbacks.
     */
    public void register() {
        GameKeyControl keyControl = new GameKeyControl(client);
        keyControl.register();

        GameScrollControl scrollControl = new GameScrollControl(camera);
        scrollControl.register();

        GameMouseButtonControl mouseButtonControl = new GameMouseButtonControl(camera);
        mouseButtonControl.register();
    }

    public GameControl(Client client, Camera camera) {
        this.client = client;
        this.camera = camera;
    }
}
