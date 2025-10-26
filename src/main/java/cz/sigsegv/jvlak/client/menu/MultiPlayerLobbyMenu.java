package cz.sigsegv.jvlak.client.menu;

import cz.sigsegv.jvlak.client.Client;
import cz.sigsegv.jvlak.client.Game;
import cz.sigsegv.jvlak.client.control.MenuKeyControl;
import cz.sigsegv.jvlak.client.sprite.TextUtil;
import cz.sigsegv.jvlak.shared.Color;
import cz.sigsegv.jvlak.shared.Player;
import cz.sigsegv.jvlak.shared.Util;
import cz.sigsegv.jvlak.shared.scene.item.ItemType;

public class MultiPlayerLobbyMenu extends Menu {
    private Client client;

    @Override
    public void select() {
        Player player = client.getPlayerPool().getPlayerByColor(client.getColor());

        switch (option) {
            case 0:
                try {
                    client.sendReady(!player.isReady());
                } catch (Exception ignored) {
                }
                break;
            case 1:
                client.disconnect();

                MultiPlayerConnectionMenu menu = new MultiPlayerConnectionMenu();
                Game.getInstance().setDrawable(menu);
                break;
        }
    }

    @Override
    public void draw() {
        drawLogo(ItemType.TACO);

        Player thisPlayer = client.getPlayerPool().getPlayerByColor(client.getColor());

        if (thisPlayer == null) {
            return;
        }

        if (thisPlayer.isReady()) {
            TextUtil.drawText("NEPRIPRAVEN", 20, 100);
        } else {
            TextUtil.drawText("PRIPRAVEN", 20, 100);
        }
        TextUtil.drawText("ODPOJIT SE", 20, 128);

        for (int i = 0; i < Color.values().length; i++) {
            Color color = Color.values()[i];
            Player player = client.getPlayerPool().getPlayerByColor(color);

            if (player != null) {
                int colorHex = Util.colorToHex(player.getColor());

                if (client.getColor() == color) {
                    TextUtil.drawText("(TY)", 8, 200 + 28 * i);
                }

                TextUtil.drawChar(9, 52, 198 + 28 * i, colorHex, 0xFF);
                TextUtil.drawText(Util.colorToStringCzech(color), 68, 200 + 28 * i);

                if (player.isReady()) {
                    TextUtil.drawText("PRIPRAVEN", 156, 200 + 28 * i, 0x00FF00, 0xFF);
                } else {
                    TextUtil.drawText("NEPRIPRAVEN", 156, 200 + 28 * i, 0xFF0000, 0xFF);
                }
            } else {
                TextUtil.drawChar(9, 52, 198 + 28 * i, 0xFFFFFF, 0xFF);
                TextUtil.drawText("--------", 68, 200 + 28 * i);
            }
        }

        drawCursor();
        drawMenuTip(8, 350);
    }

    private void drawCursor() {
        TextUtil.drawText(">", 8, 100 + 28 * option);
    }

    public MultiPlayerLobbyMenu(Client client) {
        super.option = 0;
        super.numberOfOptions = 2;

        this.client = client;

        MenuKeyControl control = new MenuKeyControl(this);
        control.register();
    }
}
