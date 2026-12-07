package cluedo.serveur.expert;

import java.util.regex.Pattern;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;
import cluedo.util.CluedoException;

public class ExpertLancerDes extends Expert {

	private final String regexLANCER = "^@LANCER_DES$";
	private final Pattern pattern = Pattern.compile(regexLANCER);

	public ExpertLancerDes(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return pattern.matcher(message).matches();
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		System.out.println("Demande de lancer de dés reçue de " + connexion.getPersonnage());

		try {
			int resultat = superviseur.lancerDes();

			String messageDes = "@RESULTAT_DE " + connexion.getPersonnage() + " " + resultat;

			if (connexion.getServeur() != null && connexion.getServeur().getUtilisateurs() != null) {
				for (ConnexionUtilisateur autreConnexion : connexion.getServeur().getUtilisateurs()) {
					autreConnexion.envoyerMessage(messageDes);
				}
			}

		} catch (CluedoException e) {
			connexion.envoyerMessage("@ERROR Impossible de lancer les dés : " + e.getMessage());
		}
	}
}