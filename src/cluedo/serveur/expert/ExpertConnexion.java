package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertConnexion extends Expert {

	private final String regexCONNEXION = "^@CONNEXION \\p{Alnum}+ [\\p{Alpha}_]+$";
	private final Pattern pattern = Pattern.compile(regexCONNEXION);

	public ExpertConnexion(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		String[] mots = message.split(" ");
		String nomJoueur = mots[1];
		String nomPersonnage = mots[2];

		try {
			cluedo.histoire.EPersonnage personnage = cluedo.histoire.EPersonnage.valueOf(nomPersonnage);

			superviseur.ajouterJoueur(nomJoueur, personnage);

			connexion.setPseudo(nomJoueur);
			connexion.setPersonnage(nomPersonnage);

			connexion.envoyerMessage("@BIENVENUE " + nomPersonnage);

			if (connexion.getServeur() != null && connexion.getServeur().getUtilisateurs() != null) {

				String alerteNouveau = "@JOUEUR_REJOINT " + nomJoueur + " " + nomPersonnage;
				for (ConnexionUtilisateur autreConnexion : connexion.getServeur().getUtilisateurs()) {
					if (autreConnexion != connexion && autreConnexion.getPseudo() != null) {
						autreConnexion.envoyerMessage(alerteNouveau);
					}
				}

				for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
					if (c.getPseudo() != null) {
						connexion.envoyerMessage("@JOUEUR_REJOINT " + c.getPseudo() + " " + c.getPersonnage());
					}
				}
			}

		} catch (IllegalArgumentException e) {
			connexion.envoyerMessage("@ERROR Personnage inconnu.");
		} catch (cluedo.util.CluedoException e) {
			connexion.envoyerMessage("@ERROR " + e.getMessage());
		}
	}
}