package plateau;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import cluedo.histoire.ELieu;
import cluedo.plateau.PlateauCluedo;
import cluedo.plateau.PlateauCluedoException;

public class TestPlateau {

	@Test
	public void testInitialisationPlateau() throws PlateauCluedoException {
		// ACT : s'il n'y a pas eu d'exception,on vérifie quelques cases au cas où
		PlateauCluedo plateau = new PlateauCluedo();

		// On vérifie les 4 coins
		assertEquals(ELieu.Bureau, plateau.getCase(0, 0).getPiece());
		assertEquals(ELieu.Salon, plateau.getCase(0, PlateauCluedo.NOMBRE_COLONNES_PLATEAU - 1).getPiece());
		assertEquals(ELieu.Veranda, plateau.getCase(PlateauCluedo.NOMBRE_LIGNES_PLATEAU - 2, 0).getPiece());
		assertEquals(ELieu.Cuisine,
				plateau.getCase(PlateauCluedo.NOMBRE_LIGNES_PLATEAU - 2, PlateauCluedo.NOMBRE_COLONNES_PLATEAU - 1)
						.getPiece());

		// Une porte
		assertNull(plateau.getCase(4, 6).getPiece());
		assertTrue(plateau.getCase(4, 6).estVoisin(plateau.getCase(3, 6)));

		// Un passage secret (du bureau vers la cuisine)
		assertTrue(plateau.getCase(3, 0).estVoisin(
				plateau.getCase(PlateauCluedo.NOMBRE_LIGNES_PLATEAU - 2, PlateauCluedo.NOMBRE_COLONNES_PLATEAU - 1)));
	}

	@Test(expected = PlateauCluedoException.class)
	public void testPlateauExceptionLigneTropGrande() throws PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		plateau.getCase(25, 0); // Va lever une exception car 25 est hors limite
	}

	@Test(expected = PlateauCluedoException.class)
	public void testPlateauExceptionLigneNegative() throws PlateauCluedoException {
		PlateauCluedo plateau = new PlateauCluedo();
		plateau.getCase(-1, 0); // Va lever une exception car -1 est hors limite
	}
}