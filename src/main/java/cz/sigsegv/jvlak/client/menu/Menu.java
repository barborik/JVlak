package cz.sigsegv.jvlak.client.menu;

import cz.sigsegv.jvlak.client.Drawable;
import cz.sigsegv.jvlak.client.sprite.Sprite;
import cz.sigsegv.jvlak.client.sprite.SpriteManager;
import cz.sigsegv.jvlak.client.sprite.TextUtil;
import cz.sigsegv.jvlak.shared.Facing;
import cz.sigsegv.jvlak.shared.scene.item.Item;
import cz.sigsegv.jvlak.shared.scene.item.ItemFactory;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;

public abstract class Menu implements Drawable {
    protected int option;
    protected int numberOfOptions;

    /**
     * Handle character input.
     *
     * @param c character to handle
     */
    public void handleKey(char c) {
    }

    /**
     * Move cursor position up or underflow to the last menu item.
     */
    public void cursorUp() {
        if (option == 0) {
            option = numberOfOptions - 1;
            return;
        }

        option--;
    }

    /**
     * Move cursor position down or overflow to the first menu item.
     */
    public void cursorDown() {
        if (option == numberOfOptions - 1) {
            option = 0;
            return;
        }

        option++;
    }

    /**
     * Handle action performed on the selected menu item.
     */
    public abstract void select();

    @Override
    public void drawSplash(String text) {
    }

    protected void drawLogo(ItemType itemType) {
        TextUtil.drawText("JVLAK verze 1.0", 8, 8);
        TextUtil.drawText("(c) Adam Barborik 2025 FREEWARE", 8, 24);

        Sprite trainEngine = SpriteManager.get("TRAIN_ENGINE_RED");
        Sprite cart = SpriteManager.get("TRAIN_CART_RED");

        Item item = ItemFactory.createItem(itemType);

        cart.draw(8, 48, 2.0f, Facing.LEFT);
        cart.draw(40, 48, 2.0f, Facing.LEFT);
        trainEngine.draw(72, 48, 2.0f, Facing.RIGHT);
        item.getSprite().draw(136, 48, 2.0f);
    }

    protected void drawMenuTip(int startX, int startY) {
        TextUtil.drawText("NAPOVEDA:", startX, startY);
        TextUtil.drawText("NAHORU/DOLU: SIPKY", startX, startY + 24);
        TextUtil.drawText("POTVRDIT:    ENTER", startX, startY + 40);
    }

    protected void drawMenuTipExtended(int startX, int startY) {
        TextUtil.drawText("NAPOVEDA:", startX, startY);
        TextUtil.drawText("NAHORU/DOLU: SIPKY", startX, startY + 24);
        TextUtil.drawText("POTVRDIT:    ENTER", startX, startY + 40);
        TextUtil.drawText("VYBER SCENY: J a K", startX, startY + 56);
    }
}
