package cluedo.client;

import java.net.URL;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application cliente du Cluedo. Initialise
 * l'interface graphique et configure la connexion initiale.
 */
public class MainClient extends Application {

	private ClientReseau reseau;

	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void start(Stage primaryStage) {
		try {
			reseau = new ClientReseau("localhost", 8081);

			FXMLLoader loader = new FXMLLoader(getClass().getResource("VueConnexion.fxml"));
			Parent root = loader.load();

			ControleurConnexion controleur = loader.getController();
			if (controleur != null) {
				controleur.setReseau(reseau);
			}

			Scene scene = new Scene(root);
			URL cssResource = getClass().getResource("/style.css");
			if (cssResource != null) {
				scene.getStylesheets().add(cssResource.toExternalForm());
			}

			primaryStage.setTitle("Cluedo");
			primaryStage.setScene(scene);
			primaryStage.show();

		} catch (Exception e) {
			System.err.println("Erreur lors du démarrage du client :");
			e.printStackTrace();
		}
	}

	@Override
	public void stop() throws Exception {
		if (reseau != null) {
			System.out.println("Fermeture du client...");
		}
		super.stop();
		System.exit(0);
	}
}