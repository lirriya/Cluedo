package cluedo.client;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import cluedo.client.jdbc.DaoCarnet;
import cluedo.plateau.PlateauCluedo;
import cluedo.util.Observateur;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * Controleur principal de l'interface graphique du plateau de jeu Cluedo.
 * Assure la gestion des deplacements, des actions de jeu et des mises a jour
 * visuelles
 */
public class ControleurPlateau implements Observateur {

	private ClientReseau reseau;
	private String monPersonnageActuel;
	private PlateauCluedo plateauLogique;

	private boolean deplacementAutorise = false;
	private boolean joueurEstElimine = false;

	private final StackPane[][] casesDuPlateau = new StackPane[PlateauCluedo.NOMBRE_LIGNES_PLATEAU][PlateauCluedo.NOMBRE_COLONNES_PLATEAU];
	private final Map<String, Circle> pionsDesJoueurs = new HashMap<>();

	@FXML
	private Label labelStatut;
	@FXML
	private GridPane grillePlateau;
	@FXML
	private TextArea zoneJournal;
	@FXML
	private VBox conteneurJoueurs;
	@FXML
	private VBox conteneurCartes;

	@FXML
	private Button boutonDemarrer;
	@FXML
	private Button boutonDe;
	@FXML
	private Button boutonSuggestion;
	@FXML
	private Button boutonAccusation;
	@FXML
	private Button boutonFinTour;
	@FXML
	private Button boutonCarnet;

	/**
	 * Initialise l'interface graphique du plateau au chargement de la fenetre.
	 * Configure l'etat initial des boutons et instancie le plateau logique.
	 */
	@FXML
	public void initialize() {
		ajouterTexteDansJournal("Interface prête. Chargement du plateau de jeu en cours...");

		boutonDe.setDisable(true);
		boutonSuggestion.setDisable(true);
		boutonFinTour.setDisable(true);
		boutonAccusation.setDisable(true);

		try {
			plateauLogique = new PlateauCluedo();
			genererPlateauVisuel();
		} catch (Exception e) {
			ajouterTexteDansJournal("Erreur lors du chargement du plateau : " + e.getMessage());
		}
	}

	/**
	 * Assigne l'instance reseau au controleur pour la communication avec le
	 * serveur. Configure l'inscription aux notifications du salon d'attente.
	 * 
	 * @param reseauClient Instance reseau active du client.
	 */
	public void setReseau(ClientReseau reseauClient) {
		this.reseau = reseauClient;
		for (String messageJoueur : this.reseau.getCacheLobby()) {
			String[] mots = messageJoueur.split(" ");
			ajouterJoueurDansLobby(mots[1], mots[2]);
		}
		this.reseau.ajouterObservateur(this);
		ajouterTexteDansJournal("Connexion au serveur établie.");
	}

	/**
	 * Definit le personnage attribue au joueur actuel. Initialise le carnet de
	 * notes de la base de donnees pour ce personnage.
	 * 
	 * @param nomPersonnage Identifiant du personnage selectionne.
	 */
	public void setMonPersonnage(String nomPersonnage) {
		this.monPersonnageActuel = nomPersonnage;
		ajouterTexteDansJournal("Vous incarnez : " + nomPersonnage.replace("_", " "));
		DaoCarnet.viderCarnet(this.monPersonnageActuel);
	}

	/**
	 * Receptionne et traite les messages reseau du serveur en temps reel. Analyse
	 * les commandes pour mettre a jour l'etat de la partie et l'affichage
	 * graphique.
	 */
	@Override
	public void actualiser() {
		String commandeReseau = reseau.getDernierMessage();

		Platform.runLater(() -> {
			if (commandeReseau == null) {
				return;
			}

			if (commandeReseau.startsWith("@ERROR")) {
				String texteErreur = commandeReseau.replace("@ERROR ", "");
				ajouterTexteDansJournal("Action refusée : " + texteErreur);
				Alert alert = new Alert(Alert.AlertType.WARNING);
				alert.setTitle("Action impossible");
				alert.setHeaderText("Le serveur a refusé votre action :");
				alert.setContentText(texteErreur);
				alert.show();
				return;
			}

			if (commandeReseau.startsWith("@LOBBY_UPDATE")) {
				String[] mots = commandeReseau.split(" ");
				if (conteneurJoueurs != null) {
					conteneurJoueurs.getChildren().clear();
					for (int i = 1; i < mots.length; i++) {
						ajouterJoueurDansLobby(mots[i].replace("_", " "), "");
					}
				}
				return;
			}

			if (commandeReseau.startsWith("@JOUEUR_REJOINT")) {
				String[] mots = commandeReseau.split(" ");
				ajouterJoueurDansLobby(mots[1], mots[2]);
			}

			if (commandeReseau.startsWith("@CONFIRMATION_DEMARRAGE")) {
				boutonDemarrer.setVisible(false);
				labelStatut.setText("La partie commence. En attente du premier tour...");
			}

			if (commandeReseau.startsWith("@INFO")) {
				String texteInfo = commandeReseau.replace("@INFO ", "");
				ajouterTexteDansJournal(texteInfo);

				if (texteInfo.contains("éliminé")) {
					for (String nomPerso : pionsDesJoueurs.keySet()) {
						String nomAvecEspaces = nomPerso.replace("_", " ");
						if (texteInfo.contains(nomAvecEspaces)) {
							Circle pionFantome = pionsDesJoueurs.get(nomPerso);
							if (pionFantome != null && pionFantome.getParent() instanceof StackPane) {
								((StackPane) pionFantome.getParent()).getChildren().remove(pionFantome);
							}
						}
					}
				}
			}

			if (commandeReseau.startsWith("@TOUR")) {
				String joueurActuel = commandeReseau.split(" ")[1];

				if (joueurActuel.equals(monPersonnageActuel)) {
					if (joueurEstElimine) {
						ajouterTexteDansJournal("Vous êtes éliminé. Votre tour est passé automatiquement.");
						reseau.envoyerMessage("@FIN_TOUR");
					} else {
						labelStatut.setText("C'est votre tour. Lancez les dés ou menez l'enquête.");
						if (boutonDe != null) {
							boutonDe.setDisable(false);
						}
						if (boutonAccusation != null) {
							boutonAccusation.setDisable(false);
						}
						if (boutonSuggestion != null) {
							boutonSuggestion.setDisable(false);
						}
						if (boutonFinTour != null) {
							boutonFinTour.setDisable(true);
						}
					}
				} else {
					labelStatut.setText("Tour en cours : " + joueurActuel.replace("_", " "));
					if (boutonDe != null) {
						boutonDe.setDisable(true);
					}
					if (boutonFinTour != null) {
						boutonFinTour.setDisable(true);
					}
					if (boutonSuggestion != null) {
						boutonSuggestion.setDisable(true);
					}
					if (boutonAccusation != null) {
						boutonAccusation.setDisable(true);
					}
				}
				deplacementAutorise = false;
			}

			if (commandeReseau.startsWith("@RESULTAT_DE")) {
				String[] mots = commandeReseau.split(" ");
				String lanceur = mots[1].replace("_", " ");
				String score = mots[2];

				ajouterTexteDansJournal(lanceur + " a obtenu " + score + " aux dés.");

				if (mots[1].equals(monPersonnageActuel)) {
					boutonDe.setDisable(true);
					deplacementAutorise = true;
					boutonFinTour.setDisable(false);
				}
			}

			if (commandeReseau.startsWith("@POSITION")) {
				String[] mots = commandeReseau.split(" ");
				String nomPersonnage = mots[1];
				int ligne = Integer.parseInt(mots[2]);
				int colonne = Integer.parseInt(mots[3]);
				deplacerPionSurGrille(nomPersonnage, ligne, colonne);
			}

			if (commandeReseau.startsWith("@PROPOSER_PASSAGE")) {
				GestionnaireDialogues.afficherPopupPassageSecret(this, reseau);
				return;
			}

			if (commandeReseau.startsWith("@DEMANDE_PREUVE")) {
				String[] mots = commandeReseau.split(" ");
				GestionnaireDialogues.afficherPopupPourContredire(this, reseau, mots[1], mots[2], mots[3]);
			}

			if (commandeReseau.startsWith("@GAGNE")) {
				GestionnaireDialogues.afficherPopupVictoire(this, reseau, commandeReseau.replace("@GAGNE ", ""));
			}

			if (commandeReseau.startsWith("@CARTE")) {
				recevoirNouvelleCarte(commandeReseau.replace("@CARTE ", ""));
			}

			if (commandeReseau.startsWith("@PREUVE_MONTREE")) {
				String[] mots = commandeReseau.split(" ");
				ajouterTexteDansJournal(
						mots[1].replace("_", " ") + " vous a montré la carte secrète : " + mots[2].replace("_", " "));
				if (boutonFinTour != null) {
					boutonFinTour.setDisable(false);
				}
				if (boutonSuggestion != null) {
					boutonSuggestion.setDisable(true);
				}
			}

			if (commandeReseau.startsWith("@PERDU") || commandeReseau.startsWith("@ELIMINE")) {
				String messageDefaite = commandeReseau.replace("@PERDU ", "").replace("@ELIMINE ", "");
				ajouterTexteDansJournal("Élimination : " + messageDefaite);

				joueurEstElimine = true;
				deplacementAutorise = false;
				griserTousLesBoutons();

				Circle pion = pionsDesJoueurs.get(monPersonnageActuel);
				((StackPane) pion.getParent()).getChildren().remove(pion);

				Platform.runLater(() -> {
					Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
					alert.setTitle("Élimination");
					alert.setHeaderText("Vos accusations sont incorrectes.");
					alert.setContentText(
							"Vous êtes définitivement éliminé de l'enquête.\nSouhaitez-vous rester pour observer la fin de la partie ou quitter le jeu ?");

					ButtonType btnRester = new ButtonType("Rester et observer");
					ButtonType btnQuitter = new ButtonType("Quitter le jeu");
					alert.getButtonTypes().setAll(btnRester, btnQuitter);

					alert.showAndWait().ifPresent(reponse -> {
						if (reponse == btnQuitter) {
							reseau.envoyerMessage("@FIN_TOUR");
							Platform.exit();
							System.exit(0);
						} else {
							ajouterTexteDansJournal("Vous passez en mode spectateur.");
						}
						reseau.envoyerMessage("@FIN_TOUR");
					});
				});
			}
		});
	}

	/**
	 * Declenche l'envoi de l'ordre de demarrage de la partie au serveur. Desactive
	 * le bouton d'initialisation du lancement.
	 */
	@FXML
	private void clicDemarrerPartie() {
		ajouterTexteDansJournal("Demande de lancement de la partie transmise.");
		reseau.envoyerMessage("@DEMARRER");
		boutonDemarrer.setDisable(true);
	}

	/**
	 * Transmet l'ordre de lancement des des au serveur de jeu.
	 */
	@FXML
	private void clicLancerDes() {
		reseau.envoyerMessage("@LANCER_DES");
	}

	/**
	 * Finalise le tour du joueur actuel et notifie le serveur reseau. Bloque les
	 * deplacements pour le tour en cours.
	 */
	@FXML
	private void clicFinTour() {
		deplacementAutorise = false;
		boutonFinTour.setDisable(true);
		reseau.envoyerMessage("@FIN_TOUR");
	}

	/**
	 * Ouvre la fenetre de formulation d'une suggestion via le gestionnaire de
	 * dialogues.
	 */
	@FXML
	private void clicSuggestion() {
		GestionnaireDialogues.afficherDialogueSuggestion(this, reseau);
	}

	/**
	 * Ouvre la fenetre de formulation d'une accusation definitive via le
	 * gestionnaire de dialogues.
	 */
	@FXML
	private void clicAccusation() {
		GestionnaireDialogues.afficherDialogueAccusation(this, reseau);
	}

	/**
	 * Instancie et affiche la fenetre graphique du carnet de notes personnel.
	 */
	@FXML
	private void clicVoirCarnet() {
		FenetreCarnet carnet = new FenetreCarnet(this.monPersonnageActuel);
		carnet.afficher();
	}

	/**
	 * Genere et dessine la superposition des cases cliquables invisibles sur le
	 * plateau. Configure le gestionnaire de clic pour l'envoi des requetes de
	 * deplacement.
	 */
	private void genererPlateauVisuel() {
		grillePlateau.getChildren().clear();
		int lignes = PlateauCluedo.NOMBRE_LIGNES_PLATEAU;
		int colonnes = PlateauCluedo.NOMBRE_COLONNES_PLATEAU;

		try {
			URL resourceUrl = getClass().getResource("/resources/PlateauCluedo.png");
			if (resourceUrl == null) {
				resourceUrl = getClass().getResource("/PlateauCluedo.png");
			}

			if (resourceUrl != null) {
				grillePlateau.setStyle("-fx-background-image: url('" + resourceUrl.toExternalForm() + "'); "
						+ "-fx-background-repeat: no-repeat; " + "-fx-background-size: 100% 100%; "
						+ "-fx-background-position: center center;");
			} else {
				ajouterTexteDansJournal("Le fichier d'image du plateau est introuvable.");
			}
		} catch (Exception e) {
			ajouterTexteDansJournal("Erreur lors du chargement de l'image du plateau.");
		}

		for (int r = 0; r < lignes; r++) {
			for (int c = 0; c < colonnes; c++) {
				StackPane caseCellule = new StackPane();
				Rectangle rect = new Rectangle(28, 28);
				rect.setFill(Color.TRANSPARENT);
				rect.setStroke(Color.rgb(160, 162, 161, 0.4));

				caseCellule.getChildren().add(rect);
				casesDuPlateau[r][c] = caseCellule;

				final int ligneCliquee = r;
				final int colonneCliquee = c;

				caseCellule.setOnMouseClicked(e -> {
					if (deplacementAutorise) {
						ajouterTexteDansJournal(
								"Déplacement vers la case [" + ligneCliquee + ", " + colonneCliquee + "].");
						reseau.envoyerMessage("@ALLER_VERS " + ligneCliquee + " " + colonneCliquee);
					} else {
						ajouterTexteDansJournal("Action impossible pour le moment.");
					}
				});

				grillePlateau.add(caseCellule, c, r);
			}
		}
	}

	/**
	 * Deplace ou cree le pion geometrique d'un joueur vers une case specifique de
	 * la grille.
	 * 
	 * @param personnage Identifiant du personnage cible.
	 * @param ligne      Indice de la ligne de destination.
	 * @param colonne    Indice de la colonne de destination.
	 */
	public void deplacerPionSurGrille(String personnage, int ligne, int colonne) {
		Platform.runLater(() -> {
			Circle pion = pionsDesJoueurs.get(personnage);
			if (pion != null) {
				if (pion.getParent() instanceof StackPane) {
					((StackPane) pion.getParent()).getChildren().remove(pion);
				}
			} else {
				pion = new Circle(10);
				pion.setStroke(Color.WHITE);
				pion.setStrokeWidth(1.5);
				pion.setFill(getCouleurPersonnage(personnage));
				pionsDesJoueurs.put(personnage, pion);
			}

			StackPane nouvelleCase = casesDuPlateau[ligne][colonne];
			if (nouvelleCase != null) {
				nouvelleCase.getChildren().add(pion);
			}
		});
	}

	/**
	 * Traite l'attribution d'une carte distribuee en debut de partie. Genere le
	 * badge graphique correspondant et enregistre l'information dans la base de
	 * donnees.
	 * 
	 * @param nomCarteBrut Identifiant textuel de la carte recue.
	 */
	private void recevoirNouvelleCarte(String nomCarteBrut) {
		String texteCartePropre = nomCarteBrut.replace("_", " ");
		Label badgeCarte = new Label(texteCartePropre);
		badgeCarte.getStyleClass().add("card-badge");
		badgeCarte.setMaxWidth(Double.MAX_VALUE);
		conteneurCartes.getChildren().add(badgeCarte);

		ajouterTexteDansJournal("Vous avez reçu la carte : " + texteCartePropre);
		DaoCarnet.enregistrerNote(this.monPersonnageActuel, this.monPersonnageActuel, nomCarteBrut, "POSSEDE");

		String[] tousLesPersos = { "Mademoiselle_Rose", "Colonel_Moutarde", "Madame_Leblanc", "Reverend_Olive",
				"Madame_Pervenche", "Professeur_Violet" };
		for (String perso : tousLesPersos) {
			if (!perso.equals(this.monPersonnageActuel)) {
				DaoCarnet.enregistrerNote(this.monPersonnageActuel, perso, nomCarteBrut, "NE_POSSEDE_PAS");
			}
		}
	}

	/**
	 * Nettoie les composants graphiques et reinitialise les structures de donnees
	 * locales. Prepare l'application client pour l'ouverture d'une session de jeu
	 * ulterieure.
	 */
	public void reinitialiserInterfaceApresPartie() {
		joueurEstElimine = false;
		deplacementAutorise = false;

		if (conteneurCartes != null) {
			conteneurCartes.getChildren().clear();
		}

		for (Circle pion : pionsDesJoueurs.values()) {
			if (pion.getParent() instanceof StackPane) {
				((StackPane) pion.getParent()).getChildren().remove(pion);
			}
		}
		pionsDesJoueurs.clear();

		labelStatut.setText("De retour au salon. En attente du lancement...");
		ajouterTexteDansJournal("Le plateau a été préparé pour une nouvelle partie.");

		if (boutonDemarrer != null) {
			boutonDemarrer.setVisible(true);
			boutonDemarrer.setDisable(false);
		}
		griserTousLesBoutons();
	}

	/**
	 * Desactive simultanement l'ensemble des boutons d'interaction de jeu du
	 * joueur.
	 */
	private void griserTousLesBoutons() {
		if (boutonDe != null) {
			boutonDe.setDisable(true);
		}
		if (boutonSuggestion != null) {
			boutonSuggestion.setDisable(true);
		}
		if (boutonFinTour != null) {
			boutonFinTour.setDisable(true);
		}
		if (boutonAccusation != null) {
			boutonAccusation.setDisable(true);
		}
	}

	/**
	 * Ajoute le badge d'un joueur connecte dans le panneau d'affichage du salon
	 * d'attente.
	 * 
	 * @param pseudo     Pseudonyme de l'utilisateur.
	 * 
	 * @param personnage Personnage Cluedo lie au joueur.
	 */
	public void ajouterJoueurDansLobby(String pseudo, String personnage) {
		String affichageRole = personnage.isEmpty() ? "" : " (" + personnage.replace("_", " ") + ")";
		Label badgeJoueur = new Label(pseudo + affichageRole);
		badgeJoueur.getStyleClass().add("player-badge");
		conteneurJoueurs.getChildren().add(badgeJoueur);
	}

	/**
	 * Associe un identifiant de couleur JavaFX a la chaine nominative d'un
	 * personnage.
	 * 
	 * @param personnage Identifiant textuel du suspect.
	 * 
	 * @return Instance Color associee au personnage.
	 */
	private Color getCouleurPersonnage(String personnage) {
		switch (personnage) {
		case "Mademoiselle_Rose":
			return Color.PINK;
		case "Colonel_Moutarde":
			return Color.YELLOW;
		case "Madame_Leblanc":
			return Color.WHITE;
		case "Reverend_Olive":
			return Color.LIMEGREEN;
		case "Madame_Pervenche":
			return Color.DEEPSKYBLUE;
		case "Professeur_Violet":
			return Color.MEDIUMPURPLE;
		default:
			return Color.GRAY;
		}
	}

	/**
	 * Insere une nouvelle ligne textuelle au sein du journal d'evenements
	 * graphique. Force le defilement automatique vers la derniere entree inseree.
	 * 
	 * @param texte Contenu textuel de la ligne de log.
	 */
	public void ajouterTexteDansJournal(String texte) {
		zoneJournal.appendText(texte + "\n");
		zoneJournal.selectEnd();
		zoneJournal.deselect();
	}
}