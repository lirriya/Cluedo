package cluedo.serveur;

import java.net.Socket;

public class ConnexionUtilisateur {
	private ThreadConnexion threadConnexion;
	private ServeurCluedo serveur;
	private Socket socket;
	private String pseudo;
	private String personnage;

	public ConnexionUtilisateur(Socket socket, ServeurCluedo serveur) {
		this.socket = socket;
		this.serveur = serveur;
		this.threadConnexion = new ThreadConnexion(this, socket);
		this.threadConnexion.start();
	}

	public String getPseudo() {
		return pseudo;
	}

	public void setPseudo(String pseudo) {
		this.pseudo = pseudo;
	}

	public String getPersonnage() {
		return personnage;
	}

	public void setPersonnage(String personnage) {
		this.personnage = personnage;
	}

	public ServeurCluedo getServeur() {
		return serveur;
	}

	public void traiterMessage(String message) {
		if (message == null) {
			serveur.removeUtilisateur(this);
			return;
		}
		message = message.trim();
		if (message.isEmpty()) {
			return;
		}

		System.out.println("Message reçu du réseau : " + message);

		if (serveur.getPremierExpert() != null) {
			boolean traite = serveur.getPremierExpert().traiter(message, this, serveur.getSuperviseur());
			if (!traite) {
				envoyerMessage("@ERROR Commande non reconnue ou mal formatée.");
			}
		} else {
			envoyerMessage("@ERROR Le serveur est en cours de démarrage.");
		}
	}

	public void envoyerMessage(String message) {
		if (threadConnexion != null) {
			threadConnexion.envoyerMessage(message);
		}
	}

	public void deconnecter() {
		try {
			serveur.removeUtilisateur(this);
			socket.close();
			threadConnexion.fin();
		} catch (Exception e) {
			System.err.println("Erreur lors de la déconnexion : " + e.getMessage());
		}
	}
}