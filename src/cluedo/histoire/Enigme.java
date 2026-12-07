package cluedo.histoire;

/**
 * Cette classe représente l'enveloppe cachée au centre du plateau. Elle
 * contient la solution de la partie (le meurtrier, le lieu et l'arme). C'est
 * une classe immuable : une fois créée, on ne peut plus la modifier.
 */
public class Enigme {
	// On utilise 'final' car la solution ne change jamais pendant la partie
	private final EPersonnage suspectMeurtrier;
	private final ELieu lieuDuCrime;
	private final EArme armeDuCrime;

	/**
	 * Constructeur pour créer la solution au début de la partie.
	 */
	public Enigme(EPersonnage suspect, ELieu lieu, EArme arme) {
		this.suspectMeurtrier = suspect;
		this.lieuDuCrime = lieu;
		this.armeDuCrime = arme;
	}

	/**
	 * Vérifie si les trois cartes proposées sont les bonnes.
	 * 
	 * @param suspect Le suspect choisi par le joueur.
	 * @param lieu    Le lieu choisi par le joueur.
	 * @param arme    L'arme choisie par le joueur.
	 * @return true si c'est la bonne solution, sinon false.
	 */
	public boolean verifierAccusation(EPersonnage suspect, ELieu lieu, EArme arme) {
		return this.suspectMeurtrier == suspect && this.lieuDuCrime == lieu && this.armeDuCrime == arme;
	}

	// Getters simples pour pouvoir lire la solution à la fin du jeu
	public EPersonnage getSuspect() {
		return suspectMeurtrier;
	}

	public ELieu getLieu() {
		return lieuDuCrime;
	}

	public EArme getArme() {
		return armeDuCrime;
	}
}