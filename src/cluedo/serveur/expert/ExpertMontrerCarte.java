package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertMontrerCarte extends Expert {
	private final String regexMontrer = "^@MONTRER_CARTE \\w+$";
	private final Pattern pattern = Pattern.compile(regexMontrer);

	public ExpertMontrerCarte(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		String[] mots = message.split(" ");
		String nomCarte = mots[1];

		String joueurQuiMontre = connexion.getPersonnage();
		String joueurQuiA_Suggere = superviseur.getJoueurCourant().getPersonnage().name();

		String messagePreuve = "@PREUVE_MONTREE " + joueurQuiMontre + " " + nomCarte;

		String messageInfo = "@INFO " + joueurQuiMontre.replace("_", " ") + " a montré une carte secrète à "
				+ joueurQuiA_Suggere.replace("_", " ") + ".";
		for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
			if (c.getPersonnage().equals(joueurQuiA_Suggere)) {
				c.envoyerMessage(messagePreuve);
			} else {
				c.envoyerMessage(messageInfo);
			}
		}
	}
}