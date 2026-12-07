package cluedo.client;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import cluedo.client.jdbc.DaoCarnet;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/**
 * Gère la fenêtre graphique du carnet de notes personnel du joueur. Permet de
 * suivre l'avancement de l'enquête en marquant les cartes possédées ou
 * éliminées.
 */
public class FenetreCarnet {

	private final String proprietaireCarnet;

	/**
	 * Initialise le carnet de notes pour un personnage spécifique.
	 *
	 * @param personnageActuel Identifiant du personnage possédant ce carnet.
	 */
	public FenetreCarnet(String personnageActuel) {
		this.proprietaireCarnet = personnageActuel;
	}

	/**
	 * Construit la grille graphique du carnet et affiche la fenêtre à l'écran.
	 * Charge les données de statut depuis la base de données pour chaque case.
	 */
	public void afficher() {
		Stage fenetre = new Stage();
		fenetre.setTitle("Carnet d'enquête - " + this.proprietaireCarnet.replace("_", " "));

		GridPane grille = new GridPane();
		grille.getStyleClass().add("notebook-grid");
		grille.setGridLinesVisible(true);

		String[] entetesColonnes = { "CARTES", "Mlle Rose", "Col. Moutarde", "Mme Leblanc", "Rév. Olive",
				"Mme Pervenche", "Prof. Violet" };

		for (int i = 0; i < entetesColonnes.length; i++) {
			Label labelEntete = new Label(entetesColonnes[i]);
			labelEntete.getStyleClass().add("notebook-header");

			if (i == 0) {
				labelEntete.setMinWidth(180);
				labelEntete.setAlignment(Pos.CENTER_LEFT);
			} else {
				labelEntete.setMinWidth(115);
				labelEntete.setAlignment(Pos.CENTER);
			}

			grille.add(labelEntete, i, 0);
		}

		String[] nomsDeToutesLesCartes = { "Mademoiselle Rose", "Colonel Moutarde", "Madame Leblanc", "Reverend Olive",
				"Madame Pervenche", "Professeur Violet", "Poignard", "Chandelier", "Revolver", "Corde", "Matraque",
				"Cle anglaise", "Bureau", "Cuisine", "Hall", "Salle a manger", "Salle de bal", "Salle de billard",
				"Salon", "Veranda", "Bibliotheque" };

		for (int ligne = 0; ligne < nomsDeToutesLesCartes.length; ligne++) {
			String nomCarte = nomsDeToutesLesCartes[ligne];
			Label labelCarte = new Label(" " + nomCarte);
			labelCarte.getStyleClass().add("notebook-card-label");
			grille.add(labelCarte, 0, ligne + 1);

			for (int col = 1; col < entetesColonnes.length; col++) {
				String proprietaireCible = entetesColonnes[col].replace("Mlle ", "Mademoiselle_")
						.replace("Col. ", "Colonel_").replace("Mme ", "Madame_").replace("Rév. ", "Reverend_")
						.replace("Prof. ", "Professeur_");
				String carteFormatBDD = nomCarte.replace(" ", "_");

				String statutDepuisBDD = "VIDE";
				String sql = "SELECT statut FROM carnet_notes WHERE proprietaire = '" + this.proprietaireCarnet
						+ "' AND personnage = '" + proprietaireCible + "' AND nom_carte = '" + carteFormatBDD + "'";

				try (Connection conn = DriverManager.getConnection(
						"jdbc:mysql://localhost:3306/cluedo_db?useSSL=false&serverTimezone=UTC", "root", "");
						Statement stmt = conn.createStatement();
						ResultSet rs = stmt.executeQuery(sql)) {
					if (rs.next()) {
						statutDepuisBDD = rs.getString("statut");
					}
				} catch (Exception e) {
					// Ignorer les erreurs de connexion pour l'affichage visuel
				}

				String texteSymbole = " ";
				if (statutDepuisBDD.equals("POSSEDE")) {
					texteSymbole = "V";
				}
				if (statutDepuisBDD.equals("NE_POSSEDE_PAS")) {
					texteSymbole = "X";
				}

				Label labelCoche = new Label(texteSymbole);
				labelCoche.getStyleClass().add("notebook-symbol");
				labelCoche.setMaxWidth(Double.MAX_VALUE);
				labelCoche.setAlignment(Pos.CENTER);

				if (texteSymbole.equals("V")) {
					labelCoche.getStyleClass().add("text-success");
				}
				if (texteSymbole.equals("X")) {
					labelCoche.getStyleClass().add("text-danger");
				}

				labelCoche.setOnMouseClicked(e -> {
					labelCoche.getStyleClass().removeAll("text-success", "text-danger");
					if (labelCoche.getText().equals(" ")) {
						labelCoche.setText("X");
						labelCoche.getStyleClass().add("text-danger");
						DaoCarnet.enregistrerNote(this.proprietaireCarnet, proprietaireCible, carteFormatBDD,
								"NE_POSSEDE_PAS");
					} else if (labelCoche.getText().equals("X")) {
						labelCoche.setText("V");
						labelCoche.getStyleClass().add("text-success");
						DaoCarnet.enregistrerNote(this.proprietaireCarnet, proprietaireCible, carteFormatBDD,
								"POSSEDE");
					} else {
						labelCoche.setText(" ");
						DaoCarnet.enregistrerNote(this.proprietaireCarnet, proprietaireCible, carteFormatBDD, "VIDE");
					}
				});

				grille.add(labelCoche, col, ligne + 1);
			}
		}

		ScrollPane defilement = new ScrollPane(grille);
		defilement.setFitToWidth(true);
		defilement.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

		Scene scene = new Scene(defilement, 850, 750);
		fenetre.setScene(scene);
		fenetre.show();
	}
}