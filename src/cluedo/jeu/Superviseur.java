package cluedo.jeu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import cluedo.histoire.Carte;
import cluedo.histoire.EArme;
import cluedo.histoire.ELieu;
import cluedo.histoire.EPersonnage;
import cluedo.histoire.Enigme;
import cluedo.joueur.Joueur;
import cluedo.plateau.CaseCluedo;
import cluedo.plateau.PlateauCluedo;
import cluedo.plateau.PlateauCluedoException;
import cluedo.util.CluedoException;
import cluedo.util.Observable;

/**
 * Cette classe est le "cerveau" du jeu. Elle contrôle tout : les joueurs, les
 * dés, le plateau et les règles pour gagner.
 */
public class Superviseur extends Observable {
	private final List<Joueur> joueurs;
	private final PlateauCluedo plateau;
	private boolean partieDemarree;
	private Enigme solution; // L'enveloppe secrète avec la solution
	private int indexJoueurCourant;
	private Joueur vainqueur = null;

	/**
	 * On crée le superviseur avec un plateau de jeu.
	 * 
	 * @param plateau Le plateau déjà initialisé.
	 */
	public Superviseur(PlateauCluedo plateau) {
		this.joueurs = new ArrayList<>();
		this.plateau = plateau;
		this.partieDemarree = false;
		this.indexJoueurCourant = 0;
	}

	/**
	 * Sert à ajouter un joueur à la liste avant de commencer la partie. On vérifie
	 * que le nom et le personnage ne sont pas déjà pris.
	 * 
	 * @throws CluedoException Si on essaie d'ajouter un joueur après le début.
	 */
	public void ajouterJoueur(String nom, EPersonnage personnage) throws CluedoException {
		if (partieDemarree) {
			throw new CluedoException("On ne peut plus ajouter de joueurs, la partie a commencé.");
		}
		for (Joueur joueur : joueurs) {
			if (joueur.getNom().equals(nom) || joueur.getPersonnage() == personnage) {
				throw new CluedoException("Le nom ou le personnage est déjà utilisé.");
			}
		}
		joueurs.add(new Joueur(nom, personnage));
		notifierObservateurs();
	}

	/**
	 * Cette méthode prépare tout pour lancer le jeu : mélange des cartes, création
	 * de la solution et distribution des mains. Elle place aussi les joueurs au bon
	 * endroit sur le plateau.
	 */
	public void demarrerPartie() throws CluedoException, PlateauCluedoException {
		// On vérifie qu'on a entre 3 et 6 joueurs
		if (joueurs.size() < 3 || joueurs.size() > 6) {
			throw new CluedoException("Il faut entre 3 et 6 joueurs pour jouer.");
		}

		// Préparation des cartes par type
		List<EPersonnage> personnages = new ArrayList<>(Arrays.asList(EPersonnage.values()));
		List<EArme> armes = new ArrayList<>(Arrays.asList(EArme.values()));
		List<ELieu> lieux = new ArrayList<>(Arrays.asList(ELieu.values()));

		// On mélange pour que ce soit aléatoire
		Collections.shuffle(personnages);
		Collections.shuffle(armes);
		Collections.shuffle(lieux);

		// On crée l'énigme (on prend la première carte de chaque liste mélangée)
		this.solution = new Enigme(personnages.remove(0), lieux.remove(0), armes.remove(0));

		// On crée la pioche avec toutes les cartes qui restent
		List<Carte> pioche = new ArrayList<>();
		pioche.addAll(personnages);
		pioche.addAll(armes);
		pioche.addAll(lieux);
		Collections.shuffle(pioche);

		// On distribue toutes les cartes aux joueurs
		int indexDistribution = 0;
		while (!pioche.isEmpty()) {
			joueurs.get(indexDistribution % joueurs.size()).ajouterCarte(pioche.remove(0));
			indexDistribution++;
		}

		// On place les joueurs sur leurs cases de départ officielles
		try {
			for (Joueur joueur : joueurs) {
				int ligneDepart = 0;
				int colonneDepart = 0;
				switch (joueur.getPersonnage()) {
				case Mademoiselle_Rose:
					ligneDepart = 7;
					colonneDepart = 23;
					break;
				case Colonel_Moutarde:
					ligneDepart = 0;
					colonneDepart = 16;
					break;
				case Madame_Leblanc:
					ligneDepart = 5;
					colonneDepart = 0;
					break;
				case Reverend_Olive:
					ligneDepart = 24;
					colonneDepart = 9;
					break;
				case Madame_Pervenche:
					ligneDepart = 24;
					colonneDepart = 14;
					break;
				case Professeur_Violet:
					ligneDepart = 18;
					colonneDepart = 0;
					break;
				default:
					throw new CluedoException("Personnage inconnu.");
				}
				joueur.setPosition(plateau.getCase(ligneDepart, colonneDepart));
			}
		} catch (Exception e) {
			throw new CluedoException("Erreur lors du placement des joueurs : " + e.getMessage());
		}

		// On active les passages secrets comme demandé dans le sujet
		try {
			// Bureau <-> Cuisine
			plateau.getCase(0, 0).ajouterVoisin(plateau.getCase(24, 23));
			// Salon <-> Véranda
			plateau.getCase(0, 23).ajouterVoisin(plateau.getCase(24, 0));
		} catch (Exception e) {
			// On ne bloque pas si le plateau est un plateau de test réduit
		}

		this.partieDemarree = true;
		this.indexJoueurCourant = 0;
		notifierObservateurs();
	}

	/**
	 * Simule le lancer de deux dés. Le résultat est entre 2 et 12.
	 * 
	 * @return Le score total obtenu.
	 */
	public int lancerDes() throws CluedoException {
		if (!partieDemarree) {
			throw new CluedoException("La partie n'est pas lancée !");
		}
		Joueur courant = getJoueurCourant();
		if (courant.aLanceLesDes()) {
			throw new CluedoException("Vous avez déjà lancé les dés.");
		}

		int de1 = (int) (Math.random() * 6) + 1;
		int de2 = (int) (Math.random() * 6) + 1;
		int total = de1 + de2;

		courant.setNombreDeDeplacementsPossibles(total);
		courant.setALanceLesDes(true);
		notifierObservateurs();
		return total;
	}

	/**
	 * Passe au joueur suivant et remet les compteurs de mouvement à zéro.
	 */
	public void terminerTour() {
		Joueur courant = getJoueurCourant();
		courant.setNombreDeDeplacementsPossibles(0);
		courant.setALanceLesDes(false);

		do {
			indexJoueurCourant = (indexJoueurCourant + 1) % joueurs.size(); // atleast one time
		} while (getJoueurCourant().isElimine());

		notifierObservateurs();
	}

	/**
	 * Déplace le joueur sur une case voisine.
	 * 
	 * @param x La ligne de destination.
	 * @param y La colonne de destination.
	 */
	/**
	 * Déplace le joueur sur une case voisine OU via un passage secret.
	 */
	/**
	 * Déplace le joueur sur une case voisine OU via un clic sur un passage secret.
	 */
	/**
	 * Déplace le joueur sur une case voisine OU via un clic sur un passage secret.
	 */
	/**
	 * Déplace le joueur sur une case voisine OU via un clic sur un passage secret.
	 */
	/**
	 * Déplace le joueur sur une case voisine OU gratuitement dans la même pièce.
	 */
	public void deplacerJoueur(int x, int y) throws CluedoException, PlateauCluedoException {
		Joueur courant = getJoueurCourant();
		if (!courant.aLanceLesDes()) {
			throw new CluedoException("Il faut lancer les dés avant de bouger.");
		}

		ELieu pieceActuelle = courant.getPosition().getPiece();
		CaseCluedo caseCible = plateau.getCase(x, y);
		ELieu pieceCible = caseCible.getPiece();

		// 🌟 RÈGLE 1 : Si on bouge À L'INTÉRIEUR de la même pièce, c'est gratuit (0
		// point consommé)
		if (pieceActuelle != null && pieceCible == pieceActuelle) {
			courant.setPosition(caseCible);
			notifierObservateurs();
			return; // On s'arrête ici, pas de retrait de point !
		}

		// --- LOGIQUE DE DÉPLACEMENT CLASSIQUE (Couloirs ou Entrée dans une pièce) ---
		if (courant.getNombreDeDeplacementsPossibles() <= 0) {
			throw new CluedoException("Vous n'avez plus de points de mouvement.");
		}

		if (!courant.getPosition().estVoisin(caseCible)) {
			throw new CluedoException("Cette case n'est pas voisine.");
		}

		if (caseCible.getPiece() == null) {
			for (Joueur joueur : joueurs) {
				if (!joueur.isElimine() && joueur.getPosition() == caseCible) {
					throw new CluedoException("Cette case est déjà occupée.");
				}
			}
		}

		// Application du déplacement
		courant.setPosition(caseCible);

		// Entrer dans une pièce réinitialise les pas à 0 (mais on peut encore y bouger
		// gratuitement grâce au bloc du dessus !)
		if (caseCible.getPiece() != null) {
			courant.setNombreDeDeplacementsPossibles(0);
		} else {
			int pointsRestants = courant.getNombreDeDeplacementsPossibles();
			courant.setNombreDeDeplacementsPossibles(pointsRestants - 1);
		}

		notifierObservateurs();
	}

	// 🌟 RÈGLE 2 : Nouvelle méthode pour appliquer le choix de la Pop-up
	public void appliquerChoixPassage(boolean utiliserPassage) throws PlateauCluedoException {
		Joueur courant = getJoueurCourant();
		ELieu pieceActuelle = courant.getPosition().getPiece();
		int x = courant.getPosition().getLigne();
		int y = courant.getPosition().getColonne();

		if (utiliserPassage) {
			// On téléporte le joueur directement sur une case centrale de la pièce de
			// destination
			if (pieceActuelle == ELieu.Salon && x == 5 && y == 23) {
				courant.setPosition(plateau.getCase(23, 2)); // Case confortable dans la Véranda
			} else if (pieceActuelle == ELieu.Veranda && x == 19 && y == 1) {
				courant.setPosition(plateau.getCase(2, 21)); // Case confortable dans le Salon
			} else if (pieceActuelle == ELieu.Bureau && x == 3 && y == 0) {
				courant.setPosition(plateau.getCase(23, 21)); // Case confortable dans la Cuisine
			} else if (pieceActuelle == ELieu.Cuisine && x == 23 && y == 18) {
				courant.setPosition(plateau.getCase(2, 2)); // Case confortable dans le Bureau
			}
			courant.setNombreDeDeplacementsPossibles(0); // Fin du déplacement
		} else {
			// Si NON : On pousse le pion un peu plus loin dans la pièce pour libérer la
			// case du Passage Secret
			if (pieceActuelle == ELieu.Salon) {
				courant.setPosition(plateau.getCase(3, 20));
			} else if (pieceActuelle == ELieu.Veranda) {
				courant.setPosition(plateau.getCase(21, 3));
			} else if (pieceActuelle == ELieu.Bureau) {
				courant.setPosition(plateau.getCase(3, 3));
			} else if (pieceActuelle == ELieu.Cuisine) {
				courant.setPosition(plateau.getCase(21, 20));
			}
		}
		notifierObservateurs();
	}

	/**
	 * Sert à faire l'accusation finale. Si on gagne, la partie s'arrête. Si on
	 * perd, le joueur est éliminé.
	 */
	public boolean accuser(EPersonnage suspect, EArme arme, ELieu lieu) throws CluedoException {
		if (!partieDemarree) {
			throw new CluedoException("La partie n'a pas commencé.");
		}

		Joueur courant = getJoueurCourant();
		if (courant.isElimine()) {
			throw new CluedoException("Un joueur elimine peut pas accuser.");
		}

		boolean estCorrect = solution.verifierAccusation(suspect, lieu, arme);

		if (estCorrect) {
			this.vainqueur = courant;
		} else {
			courant.setElimine(true);
			terminerTour();
		}
		notifierObservateurs();
		return estCorrect;
	}

	/**
	 * Sert à faire une suggestion quand on est dans une pièce.
	 * 
	 * @param soupcon L'objet contenant l'arme, le suspect et la pièce.
	 * @return Le Joueur qui doit montrer une carte, ou null si personne ne peut.
	 */
	/**
	 * Sert à faire une suggestion quand on est dans une pièce. * @param soupcon
	 * L'objet contenant l'arme, le suspect et la pièce.
	 * 
	 * @return Le Joueur qui doit montrer une carte, ou null si personne ne peut.
	 */
	/**
	 * Sert à faire une suggestion quand on est dans une pièce. * @param soupcon
	 * L'objet contenant l'arme, le suspect et la pièce.
	 * 
	 * @return Le Joueur qui doit montrer une carte, ou null si personne ne peut.
	 */
	public Joueur soupconner(cluedo.histoire.Soupcon soupcon) throws CluedoException {
		if (!partieDemarree) {
			throw new CluedoException("Le jeu n'est pas lancé.");
		}

		Joueur courant = getJoueurCourant();
		ELieu pieceActuelle = courant.getPosition().getPiece();

		// 1. On doit être dans la pièce qu'on soupçonne
		if (pieceActuelle == null || pieceActuelle != soupcon.getLieu()) {
			throw new CluedoException("Vous devez être dans la pièce que vous soupçonnez.");
		}

		// 🌟 CORRECTION ICI : On utilise bien getPersonnage() au lieu de getSuspect()
		for (Joueur joueurCible : joueurs) {
			if (joueurCible.getPersonnage() == soupcon.getPersonnage()) {
				// On téléporte le joueur accusé dans notre pièce
				joueurCible.setPosition(courant.getPosition());
				break; // On a trouvé le joueur, on arrête la recherche
			}
		}

		// 2. On fait le tour de table pour la réfutation
		int indexJoueurSuivant = (indexJoueurCourant + 1) % joueurs.size();

		while (indexJoueurSuivant != indexJoueurCourant) {
			Joueur joueurInterroge = joueurs.get(indexJoueurSuivant);
			List<Carte> cartesTrouvees = joueurInterroge.verifierCartes(soupcon);

			if (!cartesTrouvees.isEmpty()) {
				notifierObservateurs();
				return joueurInterroge;
			}
			indexJoueurSuivant = (indexJoueurSuivant + 1) % joueurs.size();
		}

		notifierObservateurs();
		return null;
	}

	public List<Joueur> getJoueurs() {
		return joueurs;
	}

	public boolean isPartieDemarree() {
		return partieDemarree;
	}

	public Enigme getSolution() {
		return solution;
	}

	public Joueur getJoueurCourant() {
		return joueurs.get(indexJoueurCourant);
	}

	public Joueur getVainqueur() {
		return vainqueur;
	}

	/**
	 * Réinitialise complètement le moteur de jeu pour permettre une nouvelle
	 * partie.
	 */
	public void resetLobby() {
		this.partieDemarree = false;
		this.joueurs.clear(); // On vide les joueurs pour libérer les rôles
		this.vainqueur = null;
		this.solution = null;
		notifierObservateurs();
		System.out.println("🧼 [Superviseur] Le moteur de jeu a été réinitialisé. Prêt pour un nouveau Lobby !");
	}
}