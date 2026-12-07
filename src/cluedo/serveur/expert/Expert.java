package cluedo.serveur.expert;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public abstract class Expert {
	private Expert expertSuivant;

	public Expert(Expert expertSuivant) {
		this.expertSuivant = expertSuivant;
	}

	public boolean traiter(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		if (saitTraiter(message)) {
			executerLogique(message, connexion, superviseur);
			return true;
		} else if (expertSuivant != null) {
			return expertSuivant.traiter(message, connexion, superviseur);
		} else {
			return false;
		}
	}

	protected abstract boolean saitTraiter(String message);

	protected abstract void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur);
}