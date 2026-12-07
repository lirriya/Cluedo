package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.plateau.PlateauCluedoException;
import cluedo.serveur.ConnexionUtilisateur;
import cluedo.util.CluedoException;

public class ExpertAllerVers extends Expert {

	private final String regexALLER = "^@ALLER_VERS \\d+ \\d+$";
	private final Pattern pattern = Pattern.compile(regexALLER);

	public ExpertAllerVers(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		String[] mots = message.split(" ");
		int ligne = Integer.parseInt(mots[1]);
		int colonne = Integer.parseInt(mots[2]);

		try {
			superviseur.deplacerJoueur(ligne, colonne);

			int currentX = superviseur.getJoueurCourant().getPosition().getLigne();
			int currentY = superviseur.getJoueurCourant().getPosition().getColonne();
			cluedo.histoire.ELieu pieceActuelle = superviseur.getJoueurCourant().getPosition().getPiece();
			String messagePosition = "@POSITION " + connexion.getPersonnage() + " " + currentX + " " + currentY;
			for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
				c.envoyerMessage(messagePosition);
			}
			boolean surPassage = (pieceActuelle == cluedo.histoire.ELieu.Salon && currentX == 5 && currentY == 23)
					|| (pieceActuelle == cluedo.histoire.ELieu.Veranda && currentX == 19 && currentY == 1)
					|| (pieceActuelle == cluedo.histoire.ELieu.Bureau && currentX == 3 && currentY == 0)
					|| (pieceActuelle == cluedo.histoire.ELieu.Cuisine && currentX == 23 && currentY == 18);

			if (surPassage) {
				connexion.envoyerMessage("@PROPOSER_PASSAGE");
			} else if (pieceActuelle != null) {
				String messageInfo = "@INFO " + connexion.getPersonnage().replace("_", " ") + " est entré(e) dans : "
						+ pieceActuelle.name();
				for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
					c.envoyerMessage(messageInfo);
				}
			}

		} catch (CluedoException | PlateauCluedoException e) {
			connexion.envoyerMessage("@ERROR Déplacement impossible : " + e.getMessage());
		}
	}
}