package jeu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import cluedo.histoire.EArme;
import cluedo.histoire.ELieu;
import cluedo.histoire.EPersonnage;
import cluedo.histoire.Enigme;
import cluedo.jeu.Superviseur;
import cluedo.joueur.Joueur;
import cluedo.plateau.PlateauCluedo;
import cluedo.plateau.PlateauCluedoException;
import cluedo.util.CluedoException;

/**
 * Cette classe contient tous les tests pour vérifier que le Superviseur
 * respecte bien les règles du jeu.
 */
public class TestSuperviseur {

	/**
	 * Teste si on peut ajouter un joueur correctement.
	 */
	@Test
	public void testAjoutJoueurValide() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);

		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);

		assertEquals("Il devrait y avoir 1 joueur dans la liste", 1, superviseur.getJoueurs().size());
		assertEquals("Le nom du premier joueur doit être Alice", "Alice", superviseur.getJoueurs().get(0).getNom());
	}

	/**
	 * Teste qu'on ne peut pas ajouter deux fois le même nom.
	 */
	@Test(expected = CluedoException.class)
	public void testAjoutJoueurNomDejaPris() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);

		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Alice", EPersonnage.Colonel_Moutarde);
	}

	/**
	 * Teste qu'on ne peut pas choisir un personnage déjà pris.
	 */
	@Test(expected = CluedoException.class)
	public void testAjoutJoueurPersonnageDejaPris() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);

		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Mademoiselle_Rose);
	}

	/**
	 * Vérifie que les cartes sont bien distribuées et que les joueurs sont placés.
	 */
	@Test
	public void testDemarragePartieDistribution() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);

		superviseur.demarrerPartie();

		// 18 cartes / 3 joueurs = 6 cartes chacun
		assertEquals("Alice doit avoir reçu 6 cartes", 6, superviseur.getJoueurs().get(0).getMain().size());
		assertNotNull("L'énigme doit être créée", superviseur.getSolution());
		assertNotNull("Alice doit avoir une position sur le plateau", superviseur.getJoueurs().get(0).getPosition());
	}

	/**
	 * Teste le lancer de dés et le changement de tour.
	 */
	@Test
	public void testLancerDesEtChangementTour() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.demarrerPartie();

		// Alice lance les dés
		int resultatDes = superviseur.lancerDes();
		assertTrue("Le score des dés doit être entre 2 et 12", resultatDes >= 2 && resultatDes <= 12);
		assertEquals("Alice doit pouvoir bouger du nombre de cases indiqué par les dés", resultatDes,
				superviseur.getJoueurCourant().getNombreDeDeplacementsPossibles());

		// Alice ne doit pas pouvoir relancer les dés
		try {
			superviseur.lancerDes();
			fail("Le joueur ne doit pas pouvoir relancer les dés deux fois !");
		} catch (CluedoException e) {
			// Test réussi
		}

		// On passe le tour à Bob
		superviseur.terminerTour();
		assertEquals("C'est maintenant le tour de Bob", "Bob", superviseur.getJoueurCourant().getNom());
		assertEquals("Bob commence son tour avec 0 déplacement", 0,
				superviseur.getJoueurCourant().getNombreDeDeplacementsPossibles());
	}

	/**
	 * Teste si le déplacement d'une case fonctionne.
	 */
	@Test
	public void testMoteurDeplacement() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.demarrerPartie();

		// Alice commence en (7, 23). On simule un lancer de dés.
		superviseur.getJoueurCourant().setALanceLesDes(true);
		superviseur.getJoueurCourant().setNombreDeDeplacementsPossibles(2);

		// On déplace Alice vers une case voisine (7, 22)
		superviseur.deplacerJoueur(7, 22);

		assertEquals("Alice doit être arrivée sur la case (7,22)", plateau.getCase(7, 22),
				superviseur.getJoueurCourant().getPosition());
		assertEquals("Il doit rester 1 point de mouvement à Alice", 1,
				superviseur.getJoueurCourant().getNombreDeDeplacementsPossibles());
	}

	/**
	 * Teste si on gagne quand on fait la bonne accusation.
	 */
	@Test
	public void testAccusationGagnante() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.demarrerPartie();

		// On triche pour connaître la solution
		Enigme solutionPiochee = superviseur.getSolution();

		// Alice fait l'accusation parfaite
		boolean aGagne = superviseur.accuser(solutionPiochee.getSuspect(), solutionPiochee.getArme(),
				solutionPiochee.getLieu());

		assertTrue("L'accusation devrait être correcte", aGagne);
		assertEquals("Le vainqueur de la partie doit être Alice", "Alice", superviseur.getVainqueur().getNom());
	}

	/**
	 * Teste si le système trouve bien le joueur qui peut contredire un soupçon.
	 */
	@Test
	public void testSoupconContredit() throws CluedoException, PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		Superviseur superviseur = new Superviseur(plateau);
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.demarrerPartie();

		// On donne la carte Cuisine à Bob
		superviseur.getJoueurs().get(1).ajouterCarte(ELieu.Cuisine);

		// On s'assure que la case (24, 23) est marquée comme Cuisine pour le test
		plateau.getCase(24, 23).setPiece(ELieu.Cuisine);

		// On place Alice dans la Cuisine et on simule le lancer de dés
		superviseur.getJoueurCourant().setPosition(plateau.getCase(24, 23));
		superviseur.getJoueurCourant().setALanceLesDes(true);

		// Alice crée son soupçon
		cluedo.histoire.Soupcon soupconAlice = new cluedo.histoire.Soupcon(ELieu.Cuisine, EPersonnage.Professeur_Violet,
				EArme.Poignard);

		// Alice lance le soupçon au superviseur
		Joueur joueurQuiRepond = superviseur.soupconner(soupconAlice);

		assertNotNull("Un joueur devrait pouvoir montrer une carte (Bob a la Cuisine)", joueurQuiRepond);
		assertEquals("Le joueur qui répond doit être Bob", "Bob", joueurQuiRepond.getNom());

		assertNotNull("Un joueur devrait pouvoir montrer une carte (Bob a la Cuisine)", joueurQuiRepond);
		assertEquals("Le joueur qui répond doit être Bob", "Bob", joueurQuiRepond.getNom());
	}
}