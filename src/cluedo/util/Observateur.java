package cluedo.util;

/**
 * Cette interface permet aux objets de surveiller le jeu. "Surveiller" signifie
 * qu'ils attendent un signal du Superviseur pour savoir exactement quand le jeu
 * change et mettre à jour l'affichage ou les données.
 */
public interface Observateur {
	void actualiser();
}
