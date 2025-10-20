package views;

import dao.VoitureDAO;
import models.Voiture;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JDateChooser;
import javax.swing.table.DefaultTableModel;

public class ListeVoitureNonVenduePanel extends JPanel {
    private JTable voitureTable;
    private DefaultTableModel model;
    private VoitureDAO voitureDAO;
    private JDateChooser dateDebutChooser;
    private JDateChooser dateFinChooser;

    public ListeVoitureNonVenduePanel() throws SQLException {
        setLayout(new BorderLayout());
        voitureDAO = new VoitureDAO();
        
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); 

        
        JLabel title = new JLabel("L", SwingConstants.LEFT);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.WEST);
        
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dateDebutChooser = new JDateChooser();
        dateDebutChooser.setDateFormatString("yyyy-MM-dd");
        dateFinChooser = new JDateChooser();
        dateFinChooser.setDateFormatString("yyyy-MM-dd");

        searchPanel.add(new JLabel("Du:"));
        searchPanel.add(dateDebutChooser);
        searchPanel.add(new JLabel("Au:"));
        searchPanel.add(dateFinChooser);

        JButton searchButton = new JButton("Rechercher");
        searchButton.addActionListener(e -> {
            try {
                searchVoituresNonVendues();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de la recherche");
            }
        });
        searchPanel.add(searchButton);

        
        topPanel.add(searchPanel, BorderLayout.EAST);

        
        add(topPanel, BorderLayout.NORTH);

        
        model = new DefaultTableModel(new String[]{"ID", "Design", "Prix", "Nombre"}, 0);
        voitureTable = new JTable(model);

       
        add(searchPanel, BorderLayout.NORTH);
        add(new JScrollPane(voitureTable), BorderLayout.CENTER);

        
        loadVoituresNonVendues();
    }

    private void loadVoituresNonVendues() throws SQLException {
        model.setRowCount(0);
        List<Voiture> voitures = voitureDAO.findAllNonVendues();
        
        for (Voiture v : voitures) {
            model.addRow(new Object[]{
                v.getId(),
                v.getDesign(),
                String.format("%,d Ar", v.getPrix()),
                v.getNombre()
            });
        }
    }

    private void searchVoituresNonVendues() throws SQLException {
        if (dateDebutChooser.getDate() == null || dateFinChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner les deux dates");
            return;
        }
        
        model.setRowCount(0);
        List<Voiture> voitures = voitureDAO.findNonVenduesEntreDates(
            new java.sql.Date(dateDebutChooser.getDate().getTime()),
            new java.sql.Date(dateFinChooser.getDate().getTime())
        );
        
        for (Voiture v : voitures) {
            model.addRow(new Object[]{
                v.getId(),
                v.getDesign(),
                String.format("%,d Ar", v.getPrix()),
                v.getNombre()
            });
        }
    }
}