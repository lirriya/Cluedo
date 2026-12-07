package cluedo.client;

import java.io.IOException;
import java.net.URL;

import cluedo.util.Observateur;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Gère l'interface graphique de l'écran de connexion du Cluedo. Permet la
 * saisie du pseudonyme et la sélection du personnage.
 */
public class ControleurConnexion implements Observateur {

	@FXML
	private TextField champNom;
	@FXML
	private ComboBox<String> comboPersonnage;
	@FXML
	private Button boutonConnecter;
	@FXML
	private Label labelMessage;

	private ClientReseau reseau;

	/**
	 * Initialise les composants graphiques de la fenêtre. Remplit la liste
	 * déroulante avec les personnages disponibles.
	 */
	@FXML
	public void initialize() {
		comboPersonnage.getItems().addAll("Mademoiselle_Rose", "Colonel_Moutarde", "Madame_Leblanc", "Reverend_Olive",
				"Madame_Pervenche", "Professeur_Violet");
	}

	/**
	 * Assigne l'instance de connexion réseau au contrôleur. Enregistre le composant
	 * comme observateur des messages entrants.
	 * 
	 * @param reseau Instance réseau à utiliser.
	 */
	public void setReseau(ClientReseau reseau) {
		this.reseau = reseau;
		this.reseau.ajouterObservateur(this);
	}

	/**
	 * Valide les champs de saisie et transmet la demande de connexion au serveur.
	 * Désactive le bouton de connexion pour éviter les envois multiples.
	 */
	@FXML
	public void clicConnecter() {
		String nom = champNom.getText();
		String perso = comboPersonnage.getValue();

		if (nom.isEmpty() || perso == null) {
			labelMessage.getStyleClass().removeAll("text-success");
			labelMessage.getStyleClass().add("text-danger");
			labelMessage.setText("Veuillez remplir tous les champs.");
			return;
		}

		reseau.envoyerMessage("@CONNEXION " + nom + " " + perso);
		boutonConnecter.setDisable(true);
	}

	/**
	 * Traite les réponses du serveur concernant l'authentification. Charge
	 * l'interface du plateau en cas de validation ou affiche l'erreur obtenue.
	 */
	@Override
	public void actualiser() {
		String message = reseau.getDernierMessage();

		Platform.runLater(() -> {
			if (message == null) {
				return;
			}

			if (message.startsWith("@BIENVENUE")) {
				labelMessage.getStyleClass().removeAll("text-danger");
				labelMessage.getStyleClass().add("text-success");

				try {
					reseau.retirerObservateur(this);

					FXMLLoader loader = new FXMLLoader(getClass().getResource("VuePlateau.fxml"));
					Parent root = loader.load();

					ControleurPlateau plateauControleur = loader.getController();
					plateauControleur.setReseau(reseau);

					String nomPersonnage = comboPersonnage.getValue();
					plateauControleur.setMonPersonnage(nomPersonnage);

					Stage stage = (Stage) boutonConnecter.getScene().getWindow();
					Scene scene = new Scene(root);
					URL cssResource = getClass().getResource("/style.css");

					if (cssResource != null) {
						scene.getStylesheets().add(cssResource.toExternalForm());
					} else {
						System.err.println("style.css");
					}

					stage.setScene(scene);
					stage.setTitle("Cluedo");
					stage.centerOnScreen();

				} catch (IOException e) {
					e.printStackTrace();
					labelMessage.getStyleClass().add("text-danger");
					labelMessage.setText("Erreur lors du chargement du plateau.");
				}
			} else if (message.startsWith("@ERROR")) {
				labelMessage.getStyleClass().removeAll("text-success");
				labelMessage.getStyleClass().add("text-danger");
				labelMessage.setText(message.replace("@ERROR ", ""));
				boutonConnecter.setDisable(false);
			}
		});
	}
}