package cluedo.serveur.expert;

import cluedo.jeu.Superviseur;
import cluedo.serveur.ConnexionUtilisateur;

public class ExpertSoupconner extends Expert {
	public ExpertSoupconner(Expert expertSuivant) {
		super(expertSuivant);
	}

	@Override
	protected boolean saitTraiter(String message) {
		return message.startsWith("@SOUPCONNER");
	}

	@Override
	protected void executerLogique(String message, ConnexionUtilisateur connexion, Superviseur superviseur) {
		String[] mots = message.split(" ");
		String strSuspect = mots[1];
		String strArme = mots[2];

		try {
			cluedo.histoire.ELieu pieceActuelle = superviseur.getJoueurCourant().getPosition().getPiece();
			if (pieceActuelle == null) {
				connexion.envoyerMessage("@ERROR Vous devez être dans une pièce pour faire une suggestion.");
				return;
			}

			cluedo.histoire.EPersonnage suspect = cluedo.histoire.EPersonnage.valueOf(strSuspect);
			cluedo.histoire.EArme arme = cluedo.histoire.EArme.valueOf(strArme);

			cluedo.histoire.Soupcon soupcon = new cluedo.histoire.Soupcon(pieceActuelle, suspect, arme);
			cluedo.joueur.Joueur joueurInterroge = superviseur.soupconner(soupcon);

			int suspectLigne = 0;
			int suspectColonne = 0;
			for (cluedo.joueur.Joueur j : superviseur.getJoueurs()) {
				if (j.getPersonnage() == suspect) {
					suspectLigne = j.getPosition().getLigne();
					suspectColonne = j.getPosition().getColonne();
					break;
				}
			}

			String messageTeleportation = "@POSITION " + strSuspect + " " + suspectLigne + " " + suspectColonne;
			String messageAnnonce = "@INFO 🔍 " + connexion.getPersonnage().replace("_", " ") + " soupçonne "
					+ strSuspect.replace("_", " ") + " dans le/la " + pieceActuelle.name().replace("_", " ") + " !";

			for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
				c.envoyerMessage(messageTeleportation);
				c.envoyerMessage(messageAnnonce);
			}

			if (joueurInterroge != null) {
				for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
					if (c.getPersonnage().equals(joueurInterroge.getPersonnage().name())) {
						c.envoyerMessage("@DEMANDE_PREUVE " + strSuspect + " " + strArme + " " + pieceActuelle.name());
						break;
					}
				}
			} else {
				String messagePasDePreuve = "@INFO 📝 Personne n'a pu contredire la suggestion !";
				for (ConnexionUtilisateur c : connexion.getServeur().getUtilisateurs()) {
					c.envoyerMessage(messagePasDePreuve);
				}
				connexion.envoyerMessage("@PREUVE_MONTREE PERSONNE AUCUNE");
			}

		} catch (IllegalArgumentException e) {
			connexion.envoyerMessage("@ERROR Données de suggestion invalides.");
		} catch (Exception e) {
			connexion.envoyerMessage("@ERROR Erreur lors du soupçon : " + e.getMessage());
		}
	}
}