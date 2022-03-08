package hu.blackbelt.judo.meta.esm.designer.wizard;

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
