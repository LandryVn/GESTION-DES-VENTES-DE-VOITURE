package dao;

import models.Achat;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static utils.DBConnection.getConnection;

public class AchatDAO {
    private static final String INSERT_SQL = "INSERT INTO achat (numachat, idcli, idvoit, qte, date) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_ALL_SQL = "SELECT * FROM achat";
    private static final String SELECT_BY_NUM_SQL = "SELECT * FROM achat WHERE numachat = ?";
    private static final String DELETE_SQL = "DELETE FROM achat WHERE numachat = ?";
    private static final String UPDATE_SQL = "UPDATE achat SET idcli = ?, idvoit = ?, qte = ?, date = ? WHERE numachat = ?";
    private static final String CHECK_STOCK_SQL = "SELECT nombre FROM voiture WHERE idvoit = ?";
    private static final String DECREMENT_STOCK_SQL = "UPDATE voiture SET nombre = nombre - ? WHERE idvoit = ?";
    private static final String INCREMENT_STOCK_SQL = "UPDATE voiture SET nombre = nombre + ? WHERE idvoit = ?";

    public void create(Achat achat) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            verifyStockAvailability(conn, achat.getIdVoitures(), achat.getQuantites());
            insertAchat(conn, achat);
            updateStock(conn, achat.getIdVoitures(), achat.getQuantites(), false);
            
            conn.commit();
        } catch (SQLException ex) {
            throw new SQLException("Erreur lors de la création de l'achat: " + ex.getMessage(), ex);
        }
    }

    public List<Achat> findAll() throws SQLException {
        List<Achat> achats = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                achats.add(mapResultSetToAchat(rs));
            }
        }
        
        return achats;
    }

    public Achat findByNum(String numAchat) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_NUM_SQL)) {
            
            stmt.setString(1, numAchat);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAchat(rs);
                }
            }
        }
        return null;
    }

    public void delete(String numAchat) throws SQLException {
        Achat achat = findByNum(numAchat);
        if (achat == null) {
            throw new SQLException("Achat introuvable avec le numéro: " + numAchat);
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
           
            try (PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
                stmt.setString(1, numAchat);
                stmt.executeUpdate();
            }
            
            
            
            
            conn.commit();
        } catch (SQLException ex) {
            throw new SQLException("Erreur lors de la suppression de l'achat: " + ex.getMessage(), ex);
        }
    }

    public void update(Achat achat) throws SQLException {
        Achat ancienAchat = findByNum(achat.getNumAchat());
        if (ancienAchat == null) {
            throw new SQLException("Achat à modifier introuvable");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
           
            updateStock(conn, ancienAchat.getIdVoitures(), ancienAchat.getQuantites(), true);
            
            
            verifyStockAvailability(conn, achat.getIdVoitures(), achat.getQuantites());
            
            
            updateAchat(conn, achat);
            
            
            updateStock(conn, achat.getIdVoitures(), achat.getQuantites(), false);
            
            conn.commit();
        } catch (SQLException ex) {
            throw new SQLException("Erreur lors de la modification de l'achat: " + ex.getMessage(), ex);
        }
    }

    
    private Achat mapResultSetToAchat(ResultSet rs) throws SQLException {
        String[] idvoit = (String[]) rs.getArray("idvoit").getArray();
        Integer[] qteObj = (Integer[]) rs.getArray("qte").getArray();
        int[] qte = new int[qteObj.length];
        
        for (int i = 0; i < qteObj.length; i++) {
            qte[i] = qteObj[i];
        }

        return new Achat(
            rs.getString("numachat"),
            rs.getString("idcli"),
            idvoit,
            qte,
            rs.getDate("date")
        );
    }

    private void verifyStockAvailability(Connection conn, String[] idVoitures, int[] quantites) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(CHECK_STOCK_SQL)) {
            for (int i = 0; i < idVoitures.length; i++) {
                stmt.setString(1, idVoitures[i]);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int stock = rs.getInt("nombre");
                        if (stock < quantites[i]) {
                            throw new SQLException("Stock insuffisant pour la voiture " + idVoitures[i] + 
                                ". Stock disponible: " + stock + ", Quantité demandée: " + quantites[i]);
                        }
                    } else {
                        throw new SQLException("Voiture " + idVoitures[i] + " introuvable.");
                    }
                }
            }
        }
    }

    private void insertAchat(Connection conn, Achat achat) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)) {
            stmt.setString(1, achat.getNumAchat());
            stmt.setString(2, achat.getIdClient());
            stmt.setArray(3, conn.createArrayOf("VARCHAR", achat.getIdVoitures()));
            stmt.setArray(4, conn.createArrayOf("INTEGER", toObjectArray(achat.getQuantites())));
            stmt.setDate(5, achat.getDate());
            stmt.executeUpdate();
        }
    }

    private void updateAchat(Connection conn, Achat achat) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
            stmt.setString(1, achat.getIdClient());
            stmt.setArray(2, conn.createArrayOf("VARCHAR", achat.getIdVoitures()));
            stmt.setArray(3, conn.createArrayOf("INTEGER", toObjectArray(achat.getQuantites())));
            stmt.setDate(4, achat.getDate());
            stmt.setString(5, achat.getNumAchat());
            stmt.executeUpdate();
        }
    }
    
    
    
    private void updateStock(Connection conn, String[] idVoitures, int[] quantites, boolean increment) throws SQLException {
        String sql = increment ? INCREMENT_STOCK_SQL : DECREMENT_STOCK_SQL;
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < idVoitures.length; i++) {
                stmt.setInt(1, quantites[i]);
                stmt.setString(2, idVoitures[i]);
                stmt.executeUpdate();
            }
        }
    }

    //fanaovana recherche deux date 
    
    public List<Achat> findByDateRange(Date dateDebut, Date dateFin) throws SQLException {
    List<Achat> achats = new ArrayList<>();
    String sql = "SELECT * FROM achat WHERE date BETWEEN ? AND ? ORDER BY date";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setDate(1, new java.sql.Date(dateDebut.getTime()));
        stmt.setDate(2, new java.sql.Date(dateFin.getTime()));
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                
                achats.add(mapResultSetToAchat(rs));
            }
        }
    }
    return achats;
}
    
    
   public Map<String, Double> getRecettesParMois(int nbMois) throws SQLException {
    Map<String, Double> recettesParMois = new LinkedHashMap<>();
    
    
    String sql = "SELECT TO_CHAR(date, 'YYYY-MM') AS mois, "
               + "SUM((SELECT SUM(v.prix * a.qte[i]) "
               + "     FROM UNNEST(a.idvoit) WITH ORDINALITY AS ids(id, i) "
               + "     JOIN voiture v ON v.idvoit = ids.id)) AS total "
               + "FROM achat a "
               + "WHERE date >= CURRENT_DATE - INTERVAL '" + nbMois + " months' "
               + "GROUP BY mois "
               + "ORDER BY mois";
    
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            recettesParMois.put(rs.getString("mois"), rs.getDouble("total"));
        }
    }
    return recettesParMois;
}
    
    
    private Object[] toObjectArray(int[] array) {
        Object[] objArray = new Object[array.length];
        for (int i = 0; i < array.length; i++) {
            objArray[i] = array[i];
        }
        return objArray;
    }
}