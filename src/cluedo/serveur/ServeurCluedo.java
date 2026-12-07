package cluedo.serveur;

import java.util.ArrayList;

import cluedo.jeu.Superviseur;
import cluedo.plateau.PlateauCluedo;
import cluedo.serveur.expert.Expert;
import cluedo.serveur.expert.ExpertAccuser;
import cluedo.serveur.expert.ExpertAllerVers;
import cluedo.serveur.expert.ExpertChoixPassage;
import cluedo.serveur.expert.ExpertConnexion;
import cluedo.serveur.expert.ExpertDemarrer;
import cluedo.serveur.expert.ExpertFinTour;
import cluedo.serveur.expert.ExpertLancerDes;
import cluedo.serveur.expert.ExpertMontrerCarte;
import cluedo.serveur.expert.ExpertRetourLobby;
import cluedo.serveur.expert.ExpertSoupconner;

public class ServeurCluedo {
	private int port;
	private ArrayList<ConnexionUtilisateur> utilisateurs = new ArrayList<>();
	private Superviseur superviseur;
	private Expert premierExpert;

	public ServeurCluedo(int port) {
		this.port = port;

		try {
			PlateauCluedo plateau = new PlateauCluedo();
			this.superviseur = new Superviseur(plateau);

			Expert chaine = new ExpertRetourLobby(new ExpertChoixPassage(
					new ExpertConnexion((new ExpertDemarrer(new ExpertAllerVers(new ExpertFinTour(new ExpertLancerDes(
							new ExpertSoupconner(new ExpertMontrerCarte(new ExpertAccuser(null)))))))))));
			this.premierExpert = chaine;

			new ThreadAcceptConnexion(this);
			System.out.println("Serveur Cluedo démarré sur le port " + port);

		} catch (Exception e) {
			System.err.println("ERREUR FATALE: Impossible de démarrer le jeu !");
			e.printStackTrace();
			System.exit(1);
		}
	}

	public int getPort() {
		return port;
	}

	public ArrayList<ConnexionUtilisateur> getUtilisateurs() {
		return this.utilisateurs;
	}

	public Superviseur getSuperviseur() {
		return superviseur;
	}

	public void addUtilisateur(ConnexionUtilisateur utilisateur) {
		utilisateurs.add(utilisateur);
	}

	public void removeUtilisateur(ConnexionUtilisateur utilisateur) {
		utilisateurs.remove(utilisateur);
	}

	public Expert getPremierExpert() {
		return premierExpert;
	}

	public static void main(String[] args) {
		new ServeurCluedo(8081);
	}
}