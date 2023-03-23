package hu.blackbelt.judo.meta.esm.designer.eclipse.runtime;

/*-
 * #%L
 * Judo :: Esm :: Model :: Designer eclipse runtime plugin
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

/**
 * Class to store the data used for project creation.
 *
 */
public class ProjectCreationData {

    private String projectName;
    private Model templateModel;
    private String groupId;
    private String artifactId;
    private String version;

    public static class Builder {

        private ProjectCreationData data = new ProjectCreationData();

        public Builder withProjectName(String projectName) {
            data.projectName = projectName;
            return this;
        }

        public Builder withTemplateModel(Model model) {
            data.templateModel = model;
            return this;
        }

        public Builder withGroupId(String groupId) {
            data.groupId = groupId;
            return this;
        }

        public Builder withArtifactId(String artifactId) {
            data.artifactId = artifactId;
            return this;
        }

        public Builder withVersion(String version) {
            data.version = version;
            return this;
        }

        public ProjectCreationData build() {
            return data;
        }
    }

    public String getProjectName() {
        return projectName;
    }

    public Model getTemplateModel() {
        return templateModel;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public String getVersion() {
        return version;
    }

    public static Builder builder() {
        return new Builder();
    }

}
