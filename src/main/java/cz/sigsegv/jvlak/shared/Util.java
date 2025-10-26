package cz.sigsegv.jvlak.shared;

public class Util {
    public static int PROTOCOL_VERSION = 1;

    /**
     * Get opposite Facing for a specified direction. eg: UP -> DOWN
     */
    public static Facing oppositeFacing(Facing facing) {
        if (facing == null) {
            return null;
        }

        switch (facing) {
            case Facing.UP:
                return Facing.DOWN;
            case Facing.DOWN:
                return Facing.UP;
            case Facing.LEFT:
                return Facing.RIGHT;
            case Facing.RIGHT:
                return Facing.LEFT;
            default:
                return null;
        }
    }

    /**
     * Get string representation of a color.
     */
    public static String colorToString(Color color) {
        switch (color) {
            case Color.BLUE:
                return "BLUE";
            case Color.RED:
                return "RED";
            case Color.GREEN:
                return "GREEN";
            case Color.YELLOW:
                return "YELLOW";
            default:
                return null;
        }
    }

    /**
     * Get string representation of a color in Czech.
     */
    public static String colorToStringCzech(Color color) {
        switch (color) {
            case Color.BLUE:
                return "MODRY";
            case Color.RED:
                return "CERVENY";
            case Color.GREEN:
                return "ZELENY";
            case Color.YELLOW:
                return "ZLUTY";
            default:
                return null;
        }
    }

    /**
     * Get color from a string.
     */
    public static Color stringToColor(String string) {
        switch (string) {
            case "BLUE":
                return Color.BLUE;
            case "RED":
                return Color.RED;
            case "GREEN":
                return Color.GREEN;
            case "YELLOW":
                return Color.YELLOW;
            default:
                return null;
        }
    }

    /**
     * Get a 24-bit integer representation of a specified color.
     */
    public static int colorToHex(Color color) {
        switch (color) {
            case Color.BLUE:
                return 0x0000FF;
            case Color.RED:
                return 0xFF0000;
            case Color.GREEN:
                return 0x00FF00;
            case Color.YELLOW:
                return 0xFFFF00;
            default:
                return 0xFFFFFF;
        }
    }

    /**
     * Get OpenGL format (0.0 - 1.0) RGBA color from a 24-bit color integer and an 8-bit alpha integer
     */
    public static float[] hexToRGBA(int color, int alpha) {
        float[] rgba = new float[4];

        rgba[0] = ((color & 0xFF0000) >> 16) / 255.0f;
        rgba[1] = ((color & 0x00FF00) >> 8) / 255.0f;
        rgba[2] = ((color & 0x0000FF)) / 255.0f;
        rgba[3] = alpha / 255.0f;

        return rgba;
    }

    /**
     * Get string representation of Facing.
     */
    public static String facingToString(Facing facing) {
        switch (facing) {
            case Facing.UP:
                return "UP";
            case Facing.DOWN:
                return "DOWN";
            case Facing.LEFT:
                return "LEFT";
            case Facing.RIGHT:
                return "RIGHT";
            default:
                return null;
        }
    }

    /**
     * Get Facing from a string.
     */
    public static Facing stringToFacing(String string) {
        switch (string) {
            case "UP":
                return Facing.UP;
            case "DOWN":
                return Facing.DOWN;
            case "LEFT":
                return Facing.LEFT;
            case "RIGHT":
                return Facing.RIGHT;
            default:
                return null;
        }
    }

    /**
     * Convert boolean to an UPPERCASE string representation.
     */
    public static String boolToString(boolean bool) {
        return bool ? "TRUE" : "FALSE";
    }

    /**
     * Convert UPPERCASE string to a boolean.
     */
    public static boolean stringToBool(String string) {
        return string.equals("TRUE");
    }

    /**
     * Convert facing to OpenGL texture coordinates.
     */
    public static double[] facingToTexCoords(Facing facing) {
        double[] textureCoords = new double[8];

        switch (facing) {
            case UP:
                textureCoords[0] = 1;
                textureCoords[1] = 0;
                textureCoords[2] = 1;
                textureCoords[3] = 1;
                textureCoords[4] = 0;
                textureCoords[5] = 1;
                textureCoords[6] = 0;
                textureCoords[7] = 0;
                break;
            case DOWN:
                textureCoords[0] = 0;
                textureCoords[1] = 1;
                textureCoords[2] = 0;
                textureCoords[3] = 0;
                textureCoords[4] = 1;
                textureCoords[5] = 0;
                textureCoords[6] = 1;
                textureCoords[7] = 1;
                break;
            case LEFT:
                textureCoords[0] = 1;
                textureCoords[1] = 0;
                textureCoords[2] = 0;
                textureCoords[3] = 0;
                textureCoords[4] = 0;
                textureCoords[5] = 1;
                textureCoords[6] = 1;
                textureCoords[7] = 1;
                break;
            case RIGHT:
                textureCoords[0] = 0;
                textureCoords[1] = 0;
                textureCoords[2] = 1;
                textureCoords[3] = 0;
                textureCoords[4] = 1;
                textureCoords[5] = 1;
                textureCoords[6] = 0;
                textureCoords[7] = 1;
                break;
        }

        return textureCoords;
    }

    /**
     * Get player pool index from a color.
     */
    public static int getIndexByColor(Color color) {
        switch (color) {
            case Color.BLUE:
                return 0;
            case Color.RED:
                return 1;
            case Color.GREEN:
                return 2;
            case Color.YELLOW:
                return 3;
        }

        return 0;
    }

    /**
     * Get color from a player pool index.
     */
    public static Color getColorByIndex(int i) {
        switch (i) {
            case 0:
                return Color.BLUE;
            case 1:
                return Color.RED;
            case 2:
                return Color.GREEN;
            case 3:
                return Color.YELLOW;
        }

        return Color.BLUE;
    }
}
