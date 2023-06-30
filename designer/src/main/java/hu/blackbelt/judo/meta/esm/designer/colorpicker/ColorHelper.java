package hu.blackbelt.judo.meta.esm.designer.colorpicker;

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
}
