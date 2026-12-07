package cluedo.client.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gère les accès aux données persistantes du carnet de notes. Assure les
 * opérations d'insertion, de lecture et de suppression via JDBC.
 */
public class DaoCarnet {

	private static final String URL = "jdbc:mysql://localhost:3306/cluedo_db?useSSL=false&serverTimezone=UTC";
	private static final String USER = "root";
	private static final String PASSWORD = "";

	/**
	 * Établit une connexion avec la base de données MySQL.
	 *
	 * @return Instance de connexion active.
	 * @throws SQLException En cas d'erreur de connexion ou de pilote.
	 */
	private static Connection obtenirConnexion() throws SQLException {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			try {
				Class.forName("com.mysql.jdbc.Driver");
			} catch (Exception ignored) {
			}
		}
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}

	/**
	 * Insère ou met à jour une note dans la base de données. Utilise une requête
	 * d'insertion avec mise à jour en cas de doublon de clé.
	 *
	 * @param proprietaire    Personnage possédant le carnet.
	 * @param personnageCible Personnage suspecté.
	 * @param nomCarte        Nom de la carte concernée.
	 * @param statut          État de la carte.
	 */
	public static void enregistrerNote(String proprietaire, String personnageCible, String nomCarte, String statut) {
		String sql = "INSERT INTO carnet_notes (proprietaire, personnage, nom_carte, statut) VALUES (?, ?, ?, ?) "
				+ "ON DUPLICATE KEY UPDATE statut = ?";
		try (Connection conn = obtenirConnexion(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, proprietaire);
			pstmt.setString(2, personnageCible);
			pstmt.setString(3, nomCarte);
			pstmt.setString(4, statut);
			pstmt.setString(5, statut);
			pstmt.executeUpdate();

		} catch (SQLException e) {
			System.err.println("Erreur SQL Carnet : " + e.getMessage());
		}
	}

	/**
	 * Récupère l'intégralité des notes sous forme textuelle formatée.
	 *
	 * @return Chaîne de caractères représentant le compte-rendu.
	 */
	public static String obtenirNotesFormatees() {
		StringBuilder sb = new StringBuilder();
		sb.append("📋 COMPTE-RENDU DU CARNET DE DÉTECTIVE (MySQL) :\n");
		sb.append("===============================================\n\n");

		String sql = "SELECT personnage, nom_carte, statut FROM carnet_notes ORDER BY personnage, statut";

		try (Connection conn = obtenirConnexion();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			boolean aDesDonnees = false;
			while (rs.next()) {
				aDesDonnees = true;
				String perso = rs.getString("personnage").replace("_", " ");
				String carte = rs.getString("nom_carte").replace("_", " ");
				String statut = rs.getString("statut");

				String icone = statut.equals("POSSEDE") ? "✅ " : "❌ ";

				sb.append(icone).append("[").append(perso).append("] ")
						.append(statut.equals("POSSEDE") ? "POSSÈDE" : "NE POSSÈDE PAS").append(" la carte : ")
						.append(carte).append("\n");
			}

			if (!aDesDonnees) {
				sb.append("Le carnet est actuellement vide. Attendez le début de la partie. ");
			}

		} catch (SQLException e) {
			sb.append("Erreur: lecture de la bd : ").append(e.getMessage());
			e.printStackTrace();
		}

		return sb.toString();
	}

	/**
	 * Supprime les notes associées à un propriétaire spécifique.
	 *
	 * @param proprietaire Identifiant du joueur ciblé.
	 */
	public static void viderCarnet(String proprietaire) {
		String sql = "DELETE FROM carnet_notes WHERE proprietaire = ?";
		try (Connection conn = obtenirConnexion(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, proprietaire);
			pstmt.executeUpdate();

		} catch (SQLException e) {
			System.err.println("Erreur Nettoyage : " + e.getMessage());
		}
	}

	/**
	 * Réinitialise complètement la table des notes en vidant toutes les données.
	 */
	public static void viderCarnet() {
		String sql = "TRUNCATE TABLE carnet_notes";
		try (Connection conn = obtenirConnexion(); Statement stmt = conn.createStatement()) {
			stmt.executeUpdate(sql);

		} catch (SQLException e) {
			System.err.println("Erreur:nettoyage MySQL : " + e.getMessage());
		}
	}
}