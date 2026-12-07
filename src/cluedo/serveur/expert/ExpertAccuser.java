package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertAccuser extends Expert {
	private final String regexAccuser = "^@ACCUSER \\w+ \\w+ \\w+$";
	private final Pattern pattern = Pattern.compile(regexAccuser);

	public ExpertAccuser(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		String[] mots = message.split(" ");
		String strSuspect = mots[1];
		String strArme = mots[2];
		String strLieu = mots[3];

		try {
			cluedo.histoire.EPersonnage suspect = cluedo.histoire.EPersonnage.valueOf(strSuspect);
			cluedo.histoire.EArme arme = cluedo.histoire.EArme.valueOf(strArme);
			cluedo.histoire.ELieu lieu = cluedo.histoire.ELieu.valueOf(strLieu);

			boolean estCorrect = superviseur.accuser(suspect, arme, lieu);

			if (estCorrect) {
				String messageVictoire = "@GAGNE " + connexion.getPersonnage().replace("_", " ")
						+ " a résolu l'énigme ! Le coupable était bien " + strSuspect.replace("_", " ") + " avec le/la "
						+ strArme.replace("_", " ") + " dans le/la " + strLieu.replace("_", " ") + ".";

				for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
					c.envoyerMessage(messageVictoire);
				}

				superviseur.resetLobby();
			} else {
				connexion.envoyerMessage("@PERDU Vos accusations sont fausses... Vous êtes éliminé de l'enquête !");

				String messageInfo = "@INFO " + connexion.getPersonnage().replace("_", " ")
						+ " a fait une fausse accusation et est éliminé(e) !";
				for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
					if (!c.equals(connexion)) {
						c.envoyerMessage(messageInfo);
					}
				}
			}

		} catch (IllegalArgumentException e) {
			connexion.envoyerMessage("@ERROR Éléments de l'accusation invalides.");
		} catch (Exception e) {
			connexion.envoyerMessage("@ERROR Erreur lors de l'accusation : " + e.getMessage());
		}
	}
}