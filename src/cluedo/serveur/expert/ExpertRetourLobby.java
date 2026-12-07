package cluedo.serveur.expert;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertRetourLobby extends Expert {

	public ExpertRetourLobby(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return message.equals("@RETOUR_LOBBY");
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		System.out.println("🔄 " + connexion.getPersonnage() + " demande à rejouer et retourne au lobby.");

		try {
			String strPerso = connexion.getPersonnage();
			cluedo.histoire.EPersonnage personnageEnum = cluedo.histoire.EPersonnage.valueOf(strPerso);

			superviseur.ajouterJoueur(strPerso.replace("_", " "), personnageEnum);

			connexion.envoyerMessage("@INFO Vous avez rejoint le nouveau Lobby. En attente des autres détectives...");

		} catch (Exception e) {
			connexion.envoyerMessage("@ERROR Impossible de vous ré-inscrire dans le lobby : " + e.getMessage());
		}
	}
}