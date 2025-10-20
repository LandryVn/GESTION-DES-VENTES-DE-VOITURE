package dao;

import models.Voiture;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import static utils.DBConnection.getConnection;

public class VoitureDAO {

    public void create(Voiture voiture) throws SQLException {
        String sql = "INSERT INTO voiture (idvoit, design, prix, nombre) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, voiture.getIdvoit());
            stmt.setString(2, voiture.getDesign());
            stmt.setInt(3, voiture.getPrix());
            stmt.setInt(4, voiture.getNombre());
            stmt.executeUpdate();
        }
    }

    public List<Voiture> findAll() throws SQLException {
        List<Voiture> list = new ArrayList<>();
        String sql = "SELECT * FROM voiture";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Voiture(
                    rs.getString("idvoit"),
                    rs.getString("design"),
                    rs.getInt("prix"),
                    rs.getInt("nombre")
                ));
            }
        }
        return list;
    }

    public void update(Voiture voiture) throws SQLException {
        String sql = "UPDATE voiture SET design = ?, prix = ?, nombre = ? WHERE idvoit = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, voiture.getDesign());
            stmt.setInt(2, voiture.getPrix());
            stmt.setInt(3, voiture.getNombre());
            stmt.setString(4, voiture.getIdvoit());
            stmt.executeUpdate();
        }
    }

    public void delete(String idvoit) throws SQLException {
        String sql = "DELETE FROM voiture WHERE idvoit = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idvoit);
            stmt.executeUpdate();
        }
    }

    public void decrementStock(String idvoit, int qte) throws SQLException {
        String sql = "UPDATE voiture SET nombre = nombre - ? WHERE idvoit = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, qte);
            stmt.setString(2, idvoit);
            stmt.executeUpdate();
        }
    }

    public Voiture findById(String idvoit) throws SQLException {
    String sql = "SELECT * FROM voiture WHERE idvoit = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, idvoit);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new Voiture(
                rs.getString("idvoit"),
                rs.getString("design"),
                rs.getInt("prix"),
                rs.getInt("nombre")
            );
        }
    }
    return null;
}
    
    
    public List<Voiture> searchByIdOrDesign(String keyword) throws SQLException {
    List<Voiture> list = new ArrayList<>();
    String sql = "SELECT * FROM voiture WHERE idvoit LIKE ? OR design LIKE ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        String pattern = "%" + keyword + "%";
        stmt.setString(1, pattern);
        stmt.setString(2, pattern);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            list.add(new Voiture(
                rs.getString("idvoit"),
                rs.getString("design"),
                rs.getInt("prix"),
                rs.getInt("nombre")
            ));
        }
    }
    return list;
}
    
    public List<Voiture> findAllNonVendues() throws SQLException {
    List<Voiture> voitures = new ArrayList<>();
    String sql = "SELECT v.* FROM voiture v " +
                 "WHERE NOT EXISTS (" +
                 "    SELECT 1 FROM achat a " +
                 "    WHERE v.idvoit = ANY(a.idvoit)" +
                 ")";
    
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            voitures.add(mapResultSetToVoiture(rs));
        }
    }
    return voitures;
}

public List<Voiture> findNonVenduesEntreDates(Date dateDebut, Date dateFin) throws SQLException {
    List<Voiture> voitures = new ArrayList<>();
    String sql = "SELECT v.* FROM voiture v " +
                 "WHERE NOT EXISTS (" +
                 "    SELECT 1 FROM achat a " +
                 "    WHERE v.idvoit = ANY(a.idvoit) " +
                 "    AND a.date BETWEEN ? AND ?" +
                 ")";
    
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setDate(1, new java.sql.Date(dateDebut.getTime()));
        stmt.setDate(2, new java.sql.Date(dateFin.getTime()));
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                voitures.add(mapResultSetToVoiture(rs));
            }
        }
    }
    return voitures;
}
    
    public Voiture findByDesign(String design) throws SQLException {
    String sql = "SELECT * FROM voiture WHERE design = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, design);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new Voiture(
                rs.getString("idvoit"),
                rs.getString("design"),
                rs.getInt("prix"),
                rs.getInt("nombre")
            );
        }
    }
    return null;
}

    private Voiture mapResultSetToVoiture(ResultSet rs) throws SQLException {
    try {
        String id = rs.getString("idvoit");
        String design = rs.getString("design");
        double prix = rs.getInt("prix"); // ou getInt() si prix est un entier
        int nombre = rs.getInt("nombre");
        
        return new Voiture(id, design, (int) prix, nombre);
    } catch (SQLException e) {
        System.err.println("Erreur lors du mapping Voiture: " + e.getMessage());
        throw e; // Relance l'exception pour la gestion d'erreur supérieure
    }
}


}
