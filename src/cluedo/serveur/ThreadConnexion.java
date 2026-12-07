package cluedo.serveur;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ThreadConnexion extends Thread {
	private Socket socket;
	private BufferedReader in;
	private PrintWriter out;
	private ConnexionUtilisateur connexion;
	private boolean fin = false;

	public ThreadConnexion(ConnexionUtilisateur connexion, Socket socket) {
		this.connexion = connexion;
		this.socket = socket;

		try {
			this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			this.out = new PrintWriter(socket.getOutputStream(), true);
		} catch (IOException e) {
			System.err.println("Erreur initialisation des flux : " + e.getMessage());
		}
	}

	@Override
	public void run() {
		try {
			while (!fin) {
				String message = in.readLine();
				connexion.traiterMessage(message);

				if (message == null) {
					fin = true;
				}
			}
		} catch (IOException e) {
			System.out.println("Connexion réseau interrompue.");
		} finally {
			try {
				socket.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public void envoyerMessage(String message) {
		if (out != null) {
			out.println(message);
		}
	}

	public void fin() {
		fin = true;
	}
}