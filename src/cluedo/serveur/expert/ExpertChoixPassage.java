package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertChoixPassage extends Expert {
	private final String regexChoix = "^@CHOIX_PASSAGE (OUI|NON)$";
	private final Pattern pattern = Pattern.compile(regexChoix);

	public ExpertChoixPassage(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		String[] mots = message.split(" ");
		boolean utiliser = mots[1].equals("OUI");

		try {
			superviseur.appliquerChoixPassage(utiliser);

			int newX = superviseur.getJoueurCourant().getPosition().getLigne();
			int newY = superviseur.getJoueurCourant().getPosition().getColonne();
			String messagePosition = "@POSITION " + connexion.getPersonnage() + " " + newX + " " + newY;

			String messageInfo = utiliser
					? "@INFO 🌀 " + connexion.getPersonnage().replace("_", " ") + " a pris un passage secret !"
					: "@INFO 🚶‍♂️ " + connexion.getPersonnage().replace("_", " ") + " reste dans la pièce.";

			for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
				c.envoyerMessage(messagePosition);
				c.envoyerMessage(messageInfo);
			}
		} catch (Exception e) {
			connexion.envoyerMessage("@ERROR " + e.getMessage());
		}
	}
}