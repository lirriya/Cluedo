package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertFinTour extends Expert {

	private final String regexFIN = "^@FIN_TOUR$";
	private final Pattern pattern = Pattern.compile(regexFIN);

	public ExpertFinTour(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		System.out.println("Fin du tour demandée par : " + connexion.getPersonnage());

		superviseur.terminerTour();
		String nouveauJoueur = superviseur.getJoueurCourant().getPersonnage().name();

		String messageTour = "@TOUR " + nouveauJoueur;

		if (connexion.getServeur() != null && connexion.getServeur().getUtilisateurs() != null) {
			for (ConnexionUtilisateur client : connexion.getServeur().getUtilisateurs()) {
				client.envoyerMessage(messageTour);
			}
		}
	}
}