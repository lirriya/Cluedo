package cluedo.joueur;

import java.util.ArrayList;
import java.util.List;

import cluedo.histoire.Carte;
import cluedo.histoire.EPersonnage;
import cluedo.plateau.CaseCluedo;

/**
 * Cette classe représente un joueur dans la partie. On garde ici son nom, son
 * personnage, les cartes qu'il a en main et sa position sur le plateau de jeu.
 */
public class Joueur {
	// Informations qui ne changent jamais
	private final String nom;
	private final EPersonnage personnageChoisi;

	// Informations qui changent pendant la partie
	private final List<Carte> cartesEnMain;
	private CaseCluedo positionActuelle;
	private int nombreDeDeplacementsPossibles;
	private boolean aDejaLanceLesDes;
	private boolean estElimine;

	/**
	 * On crée un joueur avec son nom et le personnage qu'il a choisi. Au début, il
	 * n'a pas de cartes et n'a pas encore lancé les dés.
	 */
	public Joueur(String nom, EPersonnage personnage) {
		this.nom = nom;
		this.personnageChoisi = personnage;

		this.cartesEnMain = new ArrayList<>();
		this.aDejaLanceLesDes = false;
		this.nombreDeDeplacementsPossibles = 0;
		this.estElimine = false;
	}

	// GETTERS (Pour lire les informations)

	public String getNom() {
		return nom;
	}

	public EPersonnage getPersonnage() {
		return personnageChoisi;
	}

	public List<Carte> getMain() {
		return cartesEnMain;
	}

	public CaseCluedo getPosition() {
		return positionActuelle;
	}

	public int getNombreDeDeplacementsPossibles() {
		return nombreDeDeplacementsPossibles;
	}

	/**
	 * @return true si le joueur a déjà lancé les dés pendant son tour.
	 */
	public boolean aLanceLesDes() {
		return aDejaLanceLesDes;
	}

	public boolean isElimine() {
		return estElimine;
	}

	// SETTERS ET METHODES (Pour modifier les informations)

	public void setPosition(CaseCluedo nouvellePosition) {
		this.positionActuelle = nouvellePosition;
	}

	public void setNombreDeDeplacementsPossibles(int points) {
		this.nombreDeDeplacementsPossibles = points;
	}

	/**
	 * Sert à donner une carte au joueur pendant la distribution du début.
	 */
	public void ajouterCarte(Carte carte) {
		this.cartesEnMain.add(carte);
	}

	/**
	 * Change l'état du joueur quand il lance les dés ou finit son tour.
	 */
	public void setALanceLesDes(boolean etat) {
		this.aDejaLanceLesDes = etat;
	}

	/**
	 * Si le joueur fait une mauvaise accusation, il est éliminé.
	 */
	public void setElimine(boolean valeur) {
		this.estElimine = valeur;
	}

	/**
	 * Cette méthode regarde si le joueur possède l'une des cartes du soupçon.
	 * 
	 * @param soupcon L'objet contenant le suspect, l'arme et le lieu proposés.
	 * @return La liste des cartes que le joueur peut montrer.
	 */
	public List<Carte> verifierCartes(cluedo.histoire.Soupcon soupcon) {
		List<Carte> cartesTrouvees = new ArrayList<>();

		for (Carte carte : cartesEnMain) {
			if (carte.equals(soupcon.getPersonnage()) || carte.equals(soupcon.getArme())
					|| carte.equals(soupcon.getLieu())) {
				cartesTrouvees.add(carte);
			}
		}
		return cartesTrouvees;
	}
}