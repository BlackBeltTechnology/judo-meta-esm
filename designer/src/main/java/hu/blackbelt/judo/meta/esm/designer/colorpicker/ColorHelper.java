package hu.blackbelt.judo.meta.esm.designer.colorpicker;

import java.util.Optional;

/*-
 * #%L
 * Judo :: Esm :: Model :: Sirius Designer eclipse plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;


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
	 * Default color code.
	 */
	private static final int DEFAULT_COLOR_CODE = 255;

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
    public static Color getColor(RGB rgb) {
        return getColor(rgb.red, rgb.green, rgb.blue);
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
    
    public static Color getColor(int red, int green, int blue) {
        String key = getColorKey(red, green, blue);
        if (JFaceResources.getColorRegistry().hasValueFor(key)) {
            return JFaceResources.getColorRegistry().get(key);
        } else {
            JFaceResources.getColorRegistry().put(key, new RGB(red, green, blue));
            return getColor(key);
        }
        
    	//return new Color(new RGB(red, green, blue));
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
    private static String getColorKey(int red, int green, int blue) {
        return KEY_PREFIX + "_COLOR_" + red + "_" + green + "_" + blue; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
    }
    
    
    public static Color parseColor(String value) {
		int red = DEFAULT_COLOR_CODE;
		int green = DEFAULT_COLOR_CODE;
		int blue = DEFAULT_COLOR_CODE;

		if (value != null) {
			try {
	
		        if (value.matches("^#([A-Fa-f0-9]{8}|[A-Fa-f0-9]{6})$")) {
		            // We have a hex value with either 6 (rgb) or 8 (rgba) digits
		            red = Integer.parseInt(value.substring(1, 3), 16);
		            green = Integer.parseInt(value.substring(3, 5), 16);
		            blue = Integer.parseInt(value.substring(5, 7), 16);
	
		            final Color color;
		            if (value.length() > 7) {
		                int a = Integer.parseInt(value.substring(7, 9), 16);
		                color = new Color(red, green, blue, a);
		            } else {
		                color = new Color(red, green, blue);
		            }
		            return color;
		        }
			} catch (@SuppressWarnings("unused") NumberFormatException e) {
				// TODO Log warning about unexpected result format from the expression.
			}
		}
    	return null;
    }
    
    public static String toColor(Color color) {
    	return "#" + Integer.toHexString(color.getRed()) + 
		Integer.toHexString(color.getGreen()) + 
		Integer.toHexString(color.getBlue()) + 
		Integer.toHexString(color.getAlpha());
    }
}
