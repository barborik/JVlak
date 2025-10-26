package cz.sigsegv.jvlak.client;

import cz.sigsegv.jvlak.client.menu.MainMenu;

public class Game {
    private Drawable drawable;
    private static Game instance;

    public static Game getInstance() {
        if (instance == null) {
            instance = new Game();
        }

        return instance;
    }

    public Drawable getDrawable() {
        return drawable;
    }

    public void setDrawable(Drawable drawable) {
        this.drawable = drawable;
    }

    private Game() {
        drawable = new MainMenu();
    }
}
