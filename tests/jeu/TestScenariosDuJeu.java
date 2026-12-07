package jeu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import cluedo.histoire.EArme;
import cluedo.histoire.ELieu;
import cluedo.histoire.EPersonnage;
import cluedo.histoire.Enigme;
import cluedo.histoire.Soupcon;
import cluedo.jeu.Superviseur;
import cluedo.joueur.Joueur;
import cluedo.plateau.PlateauCluedo;
import cluedo.util.CluedoException;

public class TestScenariosDuJeu {
	private Superviseur superviseur;
	private PlateauCluedo plateau;

	@Before
	public void initialisation() throws Exception {
		plateau = new PlateauCluedo();
		superviseur = new Superviseur(plateau);
	}

	@Test
	public void testPartieComplete_DeLinscriptionALaVictoire() throws Exception {
		// insriptions. Les joueurs sont ajoute a la partie
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.ajouterJoueur("Denise", EPersonnage.Madame_Pervenche);

		assertEquals(4, superviseur.getJoueurs().size());
		// System.out.println("1: Joueurs inscrits.");

		// Commence de la partie et distribution de 6 cartes pour chaque joueur
		superviseur.demarrerPartie();
		assertTrue(superviseur.isPartieDemarree());
		assertNotNull(superviseur.getSolution());

		// Vérification du total des cartes (18 cartes distribuées pour 4 joueurs)
		int totalCartesEnMain = 0;
		for (Joueur j : superviseur.getJoueurs()) {
			totalCartesEnMain += j.getMain().size();
			assertTrue(j.getMain().size() == 4 || j.getMain().size() == 5);
		}
		assertEquals(18, totalCartesEnMain);
		// System.out.println("2: Cartes distribuées.");

		// Premier tour de jeu a'la premier jouer (alice)
		Joueur alice = superviseur.getJoueurCourant();
		assertEquals("Alice", alice.getNom());

		int scoreDes = superviseur.lancerDes();
		assertTrue(scoreDes >= 2 && scoreDes <= 12);
		assertTrue(alice.aLanceLesDes());

		// Deplacer test: Alice bouge d'une case (coordonnées de départ Rose : 7,
		// 23)
		// Elle tente d'aller en 7, 22 (case voisine - couloir)
		superviseur.deplacerJoueur(7, 22);
		assertEquals(7, alice.getPosition().getLigne());
		assertEquals(22, alice.getPosition().getColonne());
		// System.out.println("3: Lancer de des et deplacer marche.");

		// Soupconner (rumeur)
		// Changons le placement d'Alice (Couloir-Salon, parce que dans les regles un
		// joueur oeut faire une suggetion juste si il sont dans la piece)
		alice.setPosition(plateau.getCase(0, 23));

		// On donne la carte "Poignard" à Bob (Joueur apres Alice) pour vérifier si le
		// tour de table
		// le trouve
		Joueur bob = superviseur.getJoueurs().get(1);
		bob.ajouterCarte(EArme.Poignard);

		Soupcon rumeur = new Soupcon(ELieu.Salon, EPersonnage.Madame_Leblanc, EArme.Poignard);
		Joueur repondeur = superviseur.soupconner(rumeur);

		assertNotNull(repondeur); // qqun doit repondre
		assertEquals("Bob", repondeur.getNom()); // et cest doit etre Bob, parce que on a donne la carte Pognard alui
		// System.out.println("4: Le tour de table a troube la carte de Bob.");

		// fini de tour
		superviseur.terminerTour();

		// bob accuse et perd
		Joueur bobActuel = superviseur.getJoueurCourant();
		assertEquals("Bob", bobActuel.getNom());
		assertFalse(bobActuel.isElimine());
		assertFalse(alice.aLanceLesDes()); // Compteur d'Alice doit etre remis a 0
		// System.out.println("5: Changement de joueur actuel");

		// Bob fait une accuse mal
		EPersonnage fauxSuspect = EPersonnage.Mademoiselle_Rose;
		EArme fausseArme = EArme.Chandelier;
		ELieu fauxLieu = ELieu.Cuisine;

		boolean resultatBob = superviseur.accuser(fauxSuspect, fausseArme, fauxLieu);

		assertFalse(resultatBob); // Bob doit echouer
		assertTrue(bobActuel.isElimine()); // Bob doit etre elimine
		assertNull(superviseur.getVainqueur()); // Pas encore de vainqueur

		// charles accuse et gagne
		Joueur charles = superviseur.getJoueurCourant();
		assertEquals("Charles", charles.getNom());

		// Acuusation et finilisation du jeu
		// on trouve le solution reel pour etre sur dans la test
		Enigme sol = superviseur.getSolution();

		// Charles fait une accuse bon
		boolean victoire = superviseur.accuser(sol.getSuspect(), sol.getArme(), sol.getLieu());

		assertTrue(victoire);
		assertEquals(charles, superviseur.getVainqueur());
		// System.out.println("6: Charles a trouve la solution. Match a ete gagne");
	}

	@Test(expected = CluedoException.class)
	public void testSecurite_InterdireActionInterdite() throws Exception {
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.ajouterJoueur("Denise", EPersonnage.Madame_Pervenche);
		superviseur.demarrerPartie();

		// Alice tente de deplacer sans lancer les dés alors exception est la
		superviseur.deplacerJoueur(7, 22);
	}
}
