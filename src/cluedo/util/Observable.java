package cluedo.util;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {
	private final List<Observateur> observateurs = new ArrayList<>();

	public void ajouterObservateur(Observateur o) {
		observateurs.add(o);
	}

	public void retirerObservateur(Observateur o) {
		observateurs.remove(o);
	}

	protected void notifierObservateurs() {
		for (Observateur o : observateurs) {
			o.actualiser();
		}
	}
}