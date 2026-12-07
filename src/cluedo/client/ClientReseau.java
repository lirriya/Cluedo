package cluedo.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import cluedo.util.Observable;

/**
 * Gère la connexion réseau côté client pour le jeu Cluedo. Assure l'envoi et la
 * réception asynchrone des messages avec le serveur.
 */
public class ClientReseau extends Observable {

	private Socket socket;
	private BufferedReader in;
	private PrintWriter out;
	private Thread threadEcoute;
	private String dernierMessage;
	private final List<String> cacheLobby = new CopyOnWriteArrayList<>();

	/**
	 * Initialise la connexion au serveur et démarre le fil d'écoute.
	 * 
	 * @param ip   Adresse IP du serveur.
	 * 
	 * @param port Port de connexion du serveur.
	 */
	public ClientReseau(String ip, int port) {
		try {
			socket = new Socket(ip, port);
			in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			out = new PrintWriter(socket.getOutputStream(), true);

			threadEcoute = new Thread(this::ecouterServeur);
			threadEcoute.setDaemon(true);
			threadEcoute.start();
		} catch (IOException e) {
			System.err.println("Impossible de se connecter au serveur.");
		}
	}

	/**
	 * Envoie un message textuel au serveur via le flux de sortie.
	 * 
	 * @param message Message à transmettre.
	 */
	public void envoyerMessage(String message) {
		if (out != null) {
			out.println(message);
		}
	}

	/**
	 * Écoute en boucle les messages entrants du serveur. Enregistre les
	 * notifications du salon et alerte les observateurs.
	 */
	private void ecouterServeur() {
		try {
			while ((dernierMessage = in.readLine()) != null) {
				if (dernierMessage.startsWith("@JOUEUR_REJOINT")) {
					cacheLobby.add(dernierMessage);
				}
				notifierObservateurs();
			}
		} catch (IOException e) {
			System.out.println("Connexion perdue.");
		}
	}

	/**
	 * Retourne le dernier message reçu depuis le serveur.
	 * 
	 * @return Chaîne de caractères du message.
	 */
	public String getDernierMessage() {
		return dernierMessage;
	}

	/**
	 * Retourne la liste des messages stockés pour le salon d'attente.
	 * 
	 * @return Liste des joueurs du salon.
	 */
	public List<String> getCacheLobby() {
		return cacheLobby;
	}
}