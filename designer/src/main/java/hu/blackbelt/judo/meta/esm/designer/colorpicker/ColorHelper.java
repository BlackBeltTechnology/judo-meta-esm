package hu.blackbelt.judo.meta.esm.designer.colorpicker;

import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.RGBA;

/**
 * A color helper.
 * 
 */
public final class ColorHelper {
    /**
     * Key prefix.
     */
    private static final String KEY_PREFIX = ColorHelper.class.getCanonicalName() + "."; //$NON-NLS-1$

    /**
     * Private constructor.
     */
    private ColorHelper() {
        // Nothing
    }

    /**
     * Get color.
     * 
     * @param rgb
     *            RGB
     * @return The color
     */
    public static Color getColor(RGBA rgba) {
        return getColor(rgba.rgb.red, rgba.rgb.green, rgba.rgb.blue, rgba.alpha);
    }

    /**
     * Get color.
     * 
     * @param red
     *            Red
     * @param green
     *            Green
     * @param blue
     *            Blue
     * @param alpha
     *            Alpha
     * @return The color
     */
    
    public static Color getColor(int red, int green, int blue, int alpha) {
    	/*
        String key = getColorKey(red, green, blue, alpha);
        if (JFaceResources.getColorRegistry().hasValueFor(key)) {
            return JFaceResources.getColorRegistry().get(key);
        } else {
            JFaceResources.getColorRegistry().put(key, new RGB(red, green, blue));
            return getColor(key);
        } */
    	return new Color(new RGBA(red, green, blue, alpha));
    }

    /**
     * Get color.
     * 
     * @param key
     *            Key
     * @return The color.
     */
    private static Color getColor(String key) {
        return JFaceResources.getColorRegistry().get(key);
    }

    /**
     * Get the color key.
     * 
     * @param red
     *            Red
     * @param green
     *            Green
     * @param blue
     *            Blue
     * @param alpha
     *            Alpha
     * @return The color key
     */
    private static String getColorKey(int red, int green, int blue, int alpha) {
        return KEY_PREFIX + "_COLOR_" + red + "_" + green + "_" + blue + "_" + alpha; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
    }
}
