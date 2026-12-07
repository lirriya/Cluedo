package jeu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import cluedo.histoire.ELieu;
import cluedo.histoire.EPersonnage;
import cluedo.jeu.Superviseur;
import cluedo.plateau.CaseCluedo;
import cluedo.plateau.PlateauCluedo;
import cluedo.plateau.PlateauCluedoException;

public class TestPassageSecret {

	private PlateauCluedo plateau;
	private Superviseur superviseur;

	@Before
	public void setUp() throws Exception {
		plateau = new PlateauCluedo();
		superviseur = new Superviseur(plateau);

		// debut de partie pour "reveiller" les ps
		superviseur.ajouterJoueur("Alice", EPersonnage.Mademoiselle_Rose);
		superviseur.ajouterJoueur("Bob", EPersonnage.Colonel_Moutarde);
		superviseur.ajouterJoueur("Charles", EPersonnage.Reverend_Olive);
		superviseur.demarrerPartie();
	}

	@Test
	public void testPresenceDesPiecesDansLesCases() throws PlateauCluedoException {
		assertEquals("HG doit être le Bureau", ELieu.Bureau, plateau.getCase(1, 1).getPiece());
		assertEquals("HD doit être le Salon", ELieu.Salon, plateau.getCase(1, 22).getPiece());
		assertEquals("BG doit être la Véranda", ELieu.Veranda, plateau.getCase(23, 1).getPiece());
		assertEquals("BD doit être la Cuisine", ELieu.Cuisine, plateau.getCase(23, 22).getPiece());
	}

	@Test
	public void testPassageSecretCuisineBureau() throws PlateauCluedoException {
		// On récupère une case de chaque pièce
		CaseCluedo uneCaseBureau = plateau.getCase(1, 1);
		CaseCluedo uneCaseCuisine = plateau.getCase(23, 22);

		// Le Superviseur doit avoir lié TOUTES les cases du Bureau à TOUTES celles de
		// la Cuisine
		assertTrue("Le ps Bureau -> Cuisine doit être actif", uneCaseBureau.estVoisin(uneCaseCuisine));
		assertTrue("Le ps Cuisine -> Bureau doit être actif", uneCaseCuisine.estVoisin(uneCaseBureau));
	}

	@Test
	public void testCasesCouloir() throws PlateauCluedoException {
		// Une case de couloir typique au milieu du plateau
		CaseCluedo couloir = plateau.getCase(7, 7);
		assertNull("La case (7,7) ne doit pas avoir de pièce (couloir)", couloir.getPiece());
	}
}