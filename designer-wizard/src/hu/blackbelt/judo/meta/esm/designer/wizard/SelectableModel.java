package hu.blackbelt.judo.meta.esm.designer.wizard;

/*-
 * #%L
 * Judo :: ESM :: Model :: Designer :: Wizard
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

import hu.blackbelt.judo.meta.esm.namespace.Model;

public class SelectableModel implements Comparable<SelectableModel> {

    private Model model;
    private int rank;

    @SuppressWarnings("restriction")
    public SelectableModel(Model model, String rank) {
        this.model = model;
        try {
            this.rank = Integer.decode(rank);
        } catch (NumberFormatException e) {
            Activator.log.error("Cannot decode template model's rank");
        }
    }

    public Model getModel() {
        return model;
    }

    public int getRank() {
        return rank;
    }

    @Override
    public int compareTo(SelectableModel o) {
        if(getRank() < o.getRank())
            return -1;
        if(getRank() > o.getRank())
            return 1;
        return 0;
    }

}
