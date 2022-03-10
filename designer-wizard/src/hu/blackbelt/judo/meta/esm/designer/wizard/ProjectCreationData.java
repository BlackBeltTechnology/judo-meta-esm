package hu.blackbelt.judo.meta.esm.designer.wizard;

import hu.blackbelt.judo.meta.esm.namespace.Model;

/**
 * Class to store the data used for project creation.
 * 
 * @author bertalan
 *
 */
public class ProjectCreationData {

	private String projectName;
	private Model templateModel;
	private String groupId;
	private String artifactId;
	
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

}
