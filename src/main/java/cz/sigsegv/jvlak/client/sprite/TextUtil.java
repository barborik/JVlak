package cz.sigsegv.jvlak.client.sprite;

import cz.sigsegv.jvlak.shared.Util;
import org.lwjgl.opengl.GL11;

public class TextUtil {
    public final static int FONT_WIDTH = 8;
    public final static int FONT_HEIGHT = 12;

    /**
     * Draw text at coordinates.
     *
     * @param text Text to draw
     * @param x    X coordinate
     * @param y    Y coordinate
     */
    public static void drawText(String text, int x, int y) {
        drawText(text, x, y, 1.0f, 0xFFFFFF, 0xFF);
    }

    /**
     * Draw text at coordinates.
     *
     * @param text  Text to draw
     * @param x     X coordinate
     * @param y     Y coordinate
     * @param scale Scale
     */
    public static void drawText(String text, int x, int y, float scale) {
        drawText(text, x, y, scale, 0xFFFFFF, 0xFF);
    }

    /**
     * Draw text at coordinates.
     *
     * @param text  Text to draw
     * @param x     X coordinate
     * @param y     Y coordinate
     * @param color 24-bit color integer. eg: 0x7C28A1
     * @param alpha 8-bit alpha integer. eg: 0xFF
     */
    public static void drawText(String text, int x, int y, int color, int alpha) {
        drawText(text, x, y, 1.0f, color, alpha);
    }

    /**
     * Draw text at coordinates.
     *
     * @param text  Text to draw
     * @param x     X coordinate
     * @param y     Y coordinate
     * @param color 24-bit color integer. eg: 0x7C28A1
     */
    public static void drawText(String text, int x, int y, int color) {
        drawText(text, x, y, 1.0f, color, 0xFF);
    }

    /**
     * Draw text at coordinates.
     *
     * @param text  Text to draw
     * @param x     X coordinates
     * @param y     Y coordinates
     * @param scale Scale
     * @param color 24-bit color integer. eg: 0x7C28A1
     * @param alpha 8-bit alpha integer. eg: 0xFF
     */
    public static void drawText(String text, int x, int y, float scale, int color, int alpha) {
        Sprite font = SpriteManager.get("FONT");

        for (int i = 0; i < text.length(); i++) {
            double offsetStart = (1.0d / 128) * text.charAt(i);
            double offsetEnd = offsetStart + (1.0d / 128);

            double[] texCoords = new double[]{offsetStart, 0, offsetEnd, 0, offsetEnd, 1, offsetStart, 1};

            font.draw((int) (x + i * FONT_WIDTH * scale), y, scale, FONT_WIDTH, FONT_HEIGHT + 2, texCoords, color, alpha);
        }
    }

    /**
     * Draw character at coordinates.
     *
     * @param c     Character to draw
     * @param x     X coordinate
     * @param y     Y coordinate
     * @param color 24-bit color integer. eg: 0x7C28A1
     * @param alpha 8-bit alpha integer. eg: 0xFF
     */
    public static void drawChar(int c, int x, int y, int color, int alpha) {
        double offsetStart = (1.0d / 128) * c;
        double offsetEnd = offsetStart + (1.0d / 128);

        double[] texCoords = new double[]{offsetStart, 0, offsetEnd, 0, offsetEnd, 1, offsetStart, 1};

        Sprite font = SpriteManager.get("FONT");
        font.draw(x, y, 1.0f, FONT_WIDTH, FONT_HEIGHT, texCoords, color, alpha);
    }

    /**
     * Draw a colored rectangle at coordinates.
     *
     * @param x      X coordinate
     * @param y      Y coordinate
     * @param width  Rectangle width
     * @param height Rectangle height
     * @param color  24-bit color integer. eg: 0x7C28A1
     * @param alpha  8-bit alpha integer. eg: 0xFF
     */
    public static void drawRect(int x, int y, int width, int height, int color, int alpha) {
        float[] rgba = Util.hexToRGBA(color, alpha);

        GL11.glColor4f(rgba[0], rgba[1], rgba[2], rgba[3]);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x + width, y);
        GL11.glVertex2f(x + width, y + height);
        GL11.glVertex2f(x, y + height);
        GL11.glEnd();

        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
