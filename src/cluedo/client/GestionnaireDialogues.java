package cluedo.client;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Centralise la création et l'affichage des boîtes de dialogue et fenêtres
 * d'alerte du jeu. Regroupe les formulaires de suggestion, d'accusation et les
 * notifications de fin de partie.
 */
public class GestionnaireDialogues {

	/**
	 * Affiche l'alerte de fin de partie lorsqu'un joueur gagne. Propose de
	 * retourner au salon d'attente ou de quitter l'application.
	 * 
	 * @param controleur      Contrôleur de l'interface du plateau.
	 * @param reseau          Instance de gestion des communications réseau.
	 * @param messageVictoire Texte décrivant les détails de la résolution de
	 *                        l'énigme.
	 */
	public static void afficherPopupVictoire(ControleurPlateau controleur, ClientReseau reseau,
			String messageVictoire) {
		controleur.ajouterTexteDansJournal("L'enquête est terminée. " + messageVictoire);
		Platform.runLater(() -> {
			Alert alertEndGame = new Alert(Alert.AlertType.CONFIRMATION);
			alertEndGame.setTitle("Fin de la partie");
			alertEndGame.setHeaderText("Le mystère a été résolu.");
			alertEndGame.setContentText(messageVictoire + "\n\nQue souhaitez-vous faire à présent ?");

			ButtonType btnLobby = new ButtonType("Retourner au salon");
			ButtonType btnQuitter = new ButtonType("Quitter le jeu");
			alertEndGame.getButtonTypes().setAll(btnLobby, btnQuitter);

			alertEndGame.showAndWait().ifPresent(reponse -> {
				if (reponse == btnQuitter) {
					controleur.ajouterTexteDansJournal("Fermeture du programme.");
					Platform.exit();
					System.exit(0);
				} else if (reponse == btnLobby) {
					controleur.reinitialiserInterfaceApresPartie();
					reseau.envoyerMessage("@RETOUR_LOBBY");
				}
			});
		});
	}

	/**
	 * Affiche une boîte de confirmation lors de la découverte d'un passage secret.
	 * Transmet instantanément la décision du joueur au serveur de jeu.
	 * 
	 * @param controleur Contrôleur de l'interface du plateau.
	 * @param reseau     Instance de gestion des communications réseau.
	 */
	public static void afficherPopupPassageSecret(ControleurPlateau controleur, ClientReseau reseau) {
		controleur.ajouterTexteDansJournal("Vous vous trouvez devant un passage secret.");
		Platform.runLater(() -> {
			Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
			alert.setTitle("Passage secret");
			alert.setHeaderText("Un raccourci est disponible.");
			alert.setContentText(
					"Souhaitez-vous emprunter le passage secret vers la pièce opposée ?\n(Sélectionnez 'Non' pour rester dans votre pièce actuelle).");

			ButtonType btnOui = new ButtonType("Oui, utiliser le passage");
			ButtonType btnNon = new ButtonType("Non, rester ici");
			alert.getButtonTypes().setAll(btnOui, btnNon);

			alert.showAndWait().ifPresent(reponse -> {
				reseau.envoyerMessage((reponse == btnOui) ? "@CHOIX_PASSAGE OUI" : "@CHOIX_PASSAGE NON");
			});
		});
	}

	/**
	 * Affiche un formulaire forçant le joueur à sélectionner une carte pour réfuter
	 * une suggestion. Transmet la preuve validée au serveur de jeu.
	 * 
	 * @param controleur Contrôleur de l'interface du plateau.
	 * @param reseau     Instance de gestion des communications réseau.
	 * @param suspect    Nom du suspect évoqué dans la suggestion.
	 * @param arme       Nom de l'arme évoquée dans la suggestion.
	 * @param lieu       Nom du lieu évoqué dans la suggestion.
	 */
	public static void afficherPopupPourContredire(ControleurPlateau controleur, ClientReseau reseau, String suspect,
			String arme, String lieu) {
		controleur.ajouterTexteDansJournal("Un joueur vous demande de réfuter sa suggestion.");
		Platform.runLater(() -> {
			Dialog<String> dialogPreuve = new Dialog<>();
			dialogPreuve.setTitle("Preuve formelle");
			dialogPreuve.setHeaderText("Veuillez sélectionner l'une de vos cartes pour contredire l'hypothèse :");

			ButtonType btnMontrer = new ButtonType("Révéler la carte", ButtonData.OK_DONE);
			dialogPreuve.getDialogPane().getButtonTypes().addAll(btnMontrer);

			ChoiceBox<String> choixCarte = new ChoiceBox<>();
			choixCarte.getItems().addAll(suspect, arme, lieu);
			choixCarte.setValue(suspect);

			VBox vbox = new VBox(10, new Label("Carte à présenter :"), choixCarte);
			vbox.setPadding(new Insets(15));
			dialogPreuve.getDialogPane().setContent(vbox);

			dialogPreuve
					.setResultConverter(btn -> (btn == btnMontrer) ? "@MONTRER_CARTE " + choixCarte.getValue() : null);

			dialogPreuve.showAndWait().ifPresent(msgEnvoye -> {
				controleur.ajouterTexteDansJournal(
						"Vous avez révélé la carte : " + choixCarte.getValue().replace("_", " "));
				reseau.envoyerMessage(msgEnvoye);
			});
		});
	}

	/**
	 * Affiche l'interface de sélection pour formuler une suggestion d'enquête.
	 * Restreint automatiquement le lieu à la pièce actuelle du joueur.
	 * 
	 * @param controleur Contrôleur de l'interface du plateau.
	 * @param reseau     Instance de gestion des communications réseau.
	 */
	public static void afficherDialogueSuggestion(ControleurPlateau controleur, ClientReseau reseau) {
		Dialog<String> dialog = new Dialog<>();
		dialog.setTitle("Formuler une Suggestion");
		dialog.setHeaderText(
				"Votre suggestion sera basée sur la pièce où vous vous trouvez.\nVeuillez choisir un suspect et une arme :");

		ButtonType btnSoupconner = new ButtonType("Interroger", ButtonData.OK_DONE);
		dialog.getDialogPane().getButtonTypes().addAll(btnSoupconner, ButtonType.CANCEL);

		GridPane grid = creerGrilleFormulaire();
		ChoiceBox<String> choixSuspect = creerChoixSuspect();
		ChoiceBox<String> choixArme = creerChoixArme();

		grid.add(new Label("Suspect :"), 0, 0);
		grid.add(choixSuspect, 1, 0);
		grid.add(new Label("Arme :"), 0, 1);
		grid.add(choixArme, 1, 1);

		dialog.getDialogPane().setContent(grid);
		dialog.setResultConverter(dialogButton -> {
			if (dialogButton == btnSoupconner) {
				return "@SOUPCONNER " + choixSuspect.getValue() + " " + choixArme.getValue();
			}
			return null;
		});

		dialog.showAndWait().ifPresent(msg -> {
			controleur.ajouterTexteDansJournal("Vous interrogez les autres joueurs...");
			reseau.envoyerMessage(msg);
		});
	}

	/**
	 * Affiche le formulaire de saisie pour porter une accusation finale et
	 * définitive. Prévient des risques d'élimination immédiate avant la
	 * transmission des données.
	 * 
	 * @param controleur Contrôleur de l'interface du plateau.
	 * @param reseau     Instance de gestion des communications réseau.
	 */
	public static void afficherDialogueAccusation(ControleurPlateau controleur, ClientReseau reseau) {
		Dialog<String> dialog = new Dialog<>();
		dialog.setTitle("Formuler une Accusation");
		dialog.setHeaderText(
				"Attention : Une accusation incorrecte entraîne votre élimination définitive.\nVeuillez choisir le coupable, l'arme et le lieu du crime :");

		ButtonType btnAccuser = new ButtonType("Accuser", ButtonData.OK_DONE);
		dialog.getDialogPane().getButtonTypes().addAll(btnAccuser, ButtonType.CANCEL);

		GridPane grid = creerGrilleFormulaire();
		ChoiceBox<String> choixSuspect = creerChoixSuspect();
		ChoiceBox<String> choixArme = creerChoixArme();

		ChoiceBox<String> choixLieu = new ChoiceBox<>();
		choixLieu.getItems().addAll("Bureau", "Cuisine", "Hall", "Salle_a_manger", "Salle_de_bal", "Salle_de_billard",
				"Salon", "Veranda", "Bibliotheque");
		choixLieu.setValue("Bureau");

		grid.add(new Label("Suspect :"), 0, 0);
		grid.add(choixSuspect, 1, 0);
		grid.add(new Label("Arme :"), 0, 1);
		grid.add(choixArme, 1, 1);
		grid.add(new Label("Lieu :"), 0, 2);
		grid.add(choixLieu, 1, 2);

		dialog.getDialogPane().setContent(grid);
		dialog.setResultConverter(dialogButton -> {
			if (dialogButton == btnAccuser) {
				return "@ACCUSER " + choixSuspect.getValue() + " " + choixArme.getValue() + " " + choixLieu.getValue();
			}
			return null;
		});

		dialog.showAndWait().ifPresent(msg -> {
			controleur.ajouterTexteDansJournal("Vous réunissez les preuves et lancez votre accusation...");
			reseau.envoyerMessage(msg);
		});
	}

	/**
	 * Crée une grille de disposition standardisée pour l'agencement des éléments du
	 * formulaire.
	 * 
	 * @return Instance de GridPane configurée avec les espacements requis.
	 */
	private static GridPane creerGrilleFormulaire() {
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(20, 150, 10, 10));
		return grid;
	}

	/**
	 * Génère une liste déroulante pré-remplie avec l'intégralité des suspects du
	 * jeu.
	 * 
	 * @return Instance de ChoiceBox contenant les chaînes d'identification des
	 *         personnages.
	 */
	private static ChoiceBox<String> creerChoixSuspect() {
		ChoiceBox<String> choix = new ChoiceBox<>();
		choix.getItems().addAll("Mademoiselle_Rose", "Colonel_Moutarde", "Madame_Leblanc", "Reverend_Olive",
				"Madame_Pervenche", "Professeur_Violet");
		choix.setValue("Mademoiselle_Rose");
		return choix;
	}

	/**
	 * Génère une liste déroulante pré-remplie avec l'intégralité des armes du jeu.
	 * 
	 * @return Instance de ChoiceBox contenant les chaînes d'identification des
	 *         armes.
	 */
	private static ChoiceBox<String> creerChoixArme() {
		ChoiceBox<String> choix = new ChoiceBox<>();
		choix.getItems().addAll("Poignard", "Chandelier", "Revolver", "Corde", "Matraque", "Cle_anglaise");
		choix.setValue("Poignard");
		return choix;
	}
}