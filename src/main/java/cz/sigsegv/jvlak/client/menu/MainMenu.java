package cz.sigsegv.jvlak.client.menu;

import cz.sigsegv.jvlak.client.Game;
import cz.sigsegv.jvlak.client.control.MenuKeyControl;
import cz.sigsegv.jvlak.client.sprite.Sprite;
import cz.sigsegv.jvlak.client.sprite.SpriteManager;
import cz.sigsegv.jvlak.client.sprite.TextUtil;
import cz.sigsegv.jvlak.shared.Facing;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;

public class MainMenu extends Menu {
    @Override
    public void select() {
        Game game = Game.getInstance();

        switch (super.option) {
            case 0:
                SinglePlayerMenu spMenu = new SinglePlayerMenu();
                game.setDrawable(spMenu);
                break;
            case 1:
                MultiPlayerConnectionMenu connMenu = new MultiPlayerConnectionMenu();
                game.setDrawable(connMenu);
                break;
        }
    }

    private void drawCursor() {
        TextUtil.drawText(">", 8, 100 + 28 * option);
    }

    @Override
    public void draw() {
        drawLogo(ItemType.RUBY);

        TextUtil.drawText("HRA JEDNOHO HRACE", 20, 100);
        TextUtil.drawText("HRA VICE HRACU", 20, 128);
        drawCursor();

        drawMenuTip(8, 200);
    }

    public MainMenu() {
        super.option = 0;
        super.numberOfOptions = 2;

        MenuKeyControl control = new MenuKeyControl(this);
        control.register();
    }
}
