package cz.sigsegv.jvlak.client;


public interface Drawable {
    /**
     * Main draw method for a given context set in Game class.
     */
    void draw();

    /**
     * Draw an informative message in the middle of the screen, unused in menus.
     *
     * @param text Text of splash message
     */
    void drawSplash(String text);
}
