package joueur;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import cluedo.histoire.EArme;
import cluedo.histoire.ELieu;
import cluedo.histoire.EPersonnage;
import cluedo.joueur.Joueur;

/**
 * Cette classe sert à tester que l'objet Joueur fonctionne bien. On vérifie
 * qu'il est bien créé et que ses méthodes de base marchent.
 */
public class TestJoueur {

	/**
	 * On vérifie que quand on crée un joueur, toutes ses infos de départ sont
	 * correctes.
	 */
	@Test
	public void testInitialisationJoueur() {
		// ARRANGE
		String nomAttendu = "Alice";
		EPersonnage personnageAttendu = EPersonnage.Mademoiselle_Rose;

		// ACT
		Joueur alice = new Joueur(nomAttendu, personnageAttendu);

		// ASSERT

		// Vérification de l'identité
		assertEquals("Le nom doit être Alice", nomAttendu, alice.getNom());
		assertEquals("Le personnage doit être Mademoiselle Rose", personnageAttendu, alice.getPersonnage());

		// Vérification de l'inventaire
		assertNotNull("La main du joueur ne doit pas être null", alice.getMain());
		assertTrue("La main du joueur doit être vide au début", alice.getMain().isEmpty());

		// Vérification de l'état de départ
		assertEquals("Le joueur doit commencer avec 0 point de mouvement", 0, alice.getNombreDeDeplacementsPossibles());
		assertNull("Le joueur ne doit pas avoir de position au début", alice.getPosition());
		assertTrue("Le joueur ne doit pas être éliminé au début", !alice.isElimine());
	}

	/**
	 * On teste si le joueur reconnaît bien les cartes qu'il a en main quand on fait
	 * un soupçon.
	 */
	@Test
	public void testVerificationDesCartes() {
		// ARRANGE
		Joueur bob = new Joueur("Bob", EPersonnage.Colonel_Moutarde);

		// On donne des cartes à Bob
		bob.ajouterCarte(EArme.Poignard);
		bob.ajouterCarte(ELieu.Cuisine);

		// ACT
		// On crée l'objet Soupcon
		cluedo.histoire.Soupcon monSoupcon = new cluedo.histoire.Soupcon(ELieu.Cuisine, EPersonnage.Mademoiselle_Rose,
				EArme.Poignard);

		// On teste avec l'objet
		java.util.List<cluedo.histoire.Carte> cartesTrouvees = bob.verifierCartes(monSoupcon);

		// ASSERT
		assertEquals("Bob devrait avoir trouvé 2 cartes correspondant au soupçon", 2, cartesTrouvees.size());
		assertTrue("Bob devrait avoir le Poignard", cartesTrouvees.contains(EArme.Poignard));
		assertTrue("Bob devrait avoir la Cuisine", cartesTrouvees.contains(ELieu.Cuisine));
	}
}