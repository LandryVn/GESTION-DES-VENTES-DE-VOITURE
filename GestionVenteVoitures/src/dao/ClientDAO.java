package dao;

import models.Client;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public void create(Client client) throws SQLException {
        String sql = "INSERT INTO client (idcli, nom, mail) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, client.getIdcli());
            stmt.setString(2, client.getNom());
            stmt.setString(3, client.getMail());
            stmt.executeUpdate();
        }
    }

    public List<Client> findAll() throws SQLException {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM client";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Client(
                    rs.getString("idcli"),
                    rs.getString("nom"),
                    rs.getString("mail")
                ));
            }
        }
        return list;
    }

    public void update(Client client) throws SQLException {
        String sql = "UPDATE client SET nom = ?, mail = ? WHERE idcli = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, client.getNom());
            stmt.setString(2, client.getMail());
            stmt.setString(3, client.getIdcli());
            stmt.executeUpdate();
        }
    }

    public void delete(String idcli) throws SQLException {
        String sql = "DELETE FROM client WHERE idcli = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idcli);
            stmt.executeUpdate();
        }
    }

     public Client findById(String idcli) throws SQLException {
        Client client = null;
        String sql = "SELECT idcli, nom, mail FROM client WHERE idcli = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idcli);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    client = new Client(
                        rs.getString("idcli"),
                        rs.getString("nom"),
                        rs.getString("mail")
                    );
                }
            }
        }
        return client;
    }

    public Client findByNom(String nom) throws SQLException {
    String sql = "SELECT * FROM client WHERE nom = ?";
    try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, nom);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new Client(
                rs.getString("idcli"),
                rs.getString("nom"),
                rs.getString("mail")
            );
        }
    }
    return null;
}

}
