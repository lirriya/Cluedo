package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;
import cluedo.util.CluedoException;

public class ExpertDemarrer extends Expert {

	private final String regexDEMARRER = "^@DEMARRER$";
	private final Pattern pattern = Pattern.compile(regexDEMARRER);

	public ExpertDemarrer(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		System.out.println("Demande de démarrage de la partie reçue.");

		try {
			superviseur.demarrerPartie();

			String messageDémarrage = "@CONFIRMATION_DEMARRAGE La partie commence !";
			String premierTour = "@TOUR Mademoiselle_Rose";

			if (connexion.getServeur() != null && connexion.getServeur().getUtilisateurs() != null) {

				for (ConnexionUtilisateur chaqueJoueur : connexion.getServeur().getUtilisateurs()) {
					chaqueJoueur.envoyerMessage(messageDémarrage);
					chaqueJoueur.envoyerMessage(premierTour);
				}

				for (cluedo.joueur.Joueur joueurLogique : superviseur.getJoueurs()) {

					String perso = joueurLogique.getPersonnage().name();
					int vraieLigne = joueurLogique.getPosition().getLigne();
					int vraieColonne = joueurLogique.getPosition().getColonne();

					String msgPosition = "@POSITION " + perso + " " + vraieLigne + " " + vraieColonne;

					for (ConnexionUtilisateur client : connexion.getServeur().getUtilisateurs()) {
						client.envoyerMessage(msgPosition);

						if (client.getPersonnage() != null && client.getPersonnage().equals(perso)) {
							for (cluedo.histoire.Carte carte : joueurLogique.getMain()) {
								client.envoyerMessage("@CARTE " + carte.name());
							}
						}
					}
				}
			}

		} catch (CluedoException e) {
			connexion.envoyerMessage("@ERROR Impossible de démarrer : " + e.getMessage());
		} catch (cluedo.plateau.PlateauCluedoException e) {
			e.printStackTrace();
		}
	}
}