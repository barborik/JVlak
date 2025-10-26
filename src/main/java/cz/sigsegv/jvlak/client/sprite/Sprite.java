package cz.sigsegv.jvlak.client.sprite;

import cz.sigsegv.jvlak.shared.Facing;
import cz.sigsegv.jvlak.shared.Util;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.stb.STBImage;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class Sprite {
    private int textureID;
    private IntBuffer width;
    private IntBuffer height;
    private IntBuffer channels;

    private int getWidth() {
        return width.get(0);
    }

    private int getHeight() {
        return height.get(0);
    }

    /**
     * Load resource image as a sprite.
     *
     * @param resourcePath Path to the resource
     * @param blackAsAlpha Change black pixels to transparent at load time
     */
    public Sprite(String resourcePath, boolean blackAsAlpha) {
        ByteBuffer bb;
        width = BufferUtils.createIntBuffer(1);
        height = BufferUtils.createIntBuffer(1);
        channels = BufferUtils.createIntBuffer(1);

        // load raw file data into a byte buffer
        try {
            byte[] bytes = getClass().getResourceAsStream(resourcePath).readAllBytes();
            bb = ByteBuffer.allocateDirect(bytes.length);
            bb.put(bytes);
            bb.rewind();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // call stb to load the original byte buffer as an image and get the pixel data
        bb = STBImage.stbi_load_from_memory(bb, width, height, channels, 4);

        // turn all black pixels to transparent if blackAsAlpha set to true
        for (int i = 0; i < width.get(0) * height.get(0) * 4; i += 4) {
            byte red = bb.get(i);
            byte green = bb.get(i + 1);
            byte blue = bb.get(i + 2);

            if (red == 0 && green == 0 && blue == 0 && blackAsAlpha) {
                bb.put(i + 3, (byte) 0);
            }
        }

        // set up the opengl texture
        textureID = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureID);

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, getWidth(), getHeight(), 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, bb);

        STBImage.stbi_image_free(bb);
    }

    /**
     * Draw sprite.
     *
     * @param x     X coordinate
     * @param y     Y coordinate
     * @param scale Scale
     */
    public void draw(int x, int y, float scale) {
        draw(x, y, scale, Facing.RIGHT);
    }

    /**
     * Draw sprite.
     *
     * @param x      X coordinate
     * @param y      Y coordinate
     * @param scale  Scale
     * @param facing Direction the sprite will be drawn in
     */
    public void draw(int x, int y, float scale, Facing facing) {
        double[] texCoords = Util.facingToTexCoords(facing);
        draw(x, y, scale, getWidth(), getHeight(), texCoords, 0xFFFFFF, 0xFF);
    }

    /**
     * Draw sprite.
     *
     * @param x         X coordinate
     * @param y         Y coordinate
     * @param scale     Scale
     * @param width     Desired width
     * @param height    Desired height
     * @param texCoords OpenGL texture coordinates
     * @param color     24-bit color integer. eg: 0x7C28A1
     * @param alpha     8-bit alpha integer. eg: 0xFF
     */
    public void draw(int x, int y, float scale, int width, int height, double[] texCoords, int color, int alpha) {
        float[] rgba = Util.hexToRGBA(color, alpha);

        GL11.glEnable(GL11.GL_TEXTURE_2D);

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureID);
        GL11.glColor4f(rgba[0], rgba[1], rgba[2], rgba[3]);

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2d(texCoords[0], texCoords[1]);
        GL11.glVertex2d(x, y);
        GL11.glTexCoord2d(texCoords[2], texCoords[3]);
        GL11.glVertex2d(x + width * scale, y);
        GL11.glTexCoord2d(texCoords[4], texCoords[5]);
        GL11.glVertex2d(x + width * scale, y + height * scale);
        GL11.glTexCoord2d(texCoords[6], texCoords[7]);
        GL11.glVertex2d(x, y + height * scale);
        GL11.glEnd();

        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }
}
