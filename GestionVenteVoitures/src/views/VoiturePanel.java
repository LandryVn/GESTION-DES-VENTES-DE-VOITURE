package views;

import models.Voiture;
import dao.VoitureDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class VoiturePanel extends JPanel {
    private JTable voitureTable;
    private DefaultTableModel model;
    private VoitureDAO voitureDAO = new VoitureDAO();

    public VoiturePanel() throws SQLException {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Liste des voitures", SwingConstants.LEFT);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JTextField searchField = new JTextField(15);
        searchPanel.add(new JLabel("Recherche :"));
        searchPanel.add(searchField);
        topPanel.add(searchPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Design", "Prix", "Stock"}, 0);
        voitureTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(voitureTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnAdd = new JButton("Ajouter Voiture");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);
        add(buttonPanel, BorderLayout.SOUTH);

       searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
    public void insertUpdate(javax.swing.event.DocumentEvent e) {
        search();
    }
    public void removeUpdate(javax.swing.event.DocumentEvent e) {
        search();
    }
    public void changedUpdate(javax.swing.event.DocumentEvent e) {
        search();
    }

    private void search() {
        String keyword = searchField.getText().trim();
        try {
            if (keyword.isEmpty()) {
                loadVoitures();
            } else {
                List<Voiture> resultats = voitureDAO.searchByIdOrDesign(keyword);
                model.setRowCount(0);
                for (Voiture v : resultats) {
                    model.addRow(new Object[]{v.getIdvoit(), v.getDesign(), v.getPrix(), v.getNombre()});
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(VoiturePanel.this, "Erreur lors de la recherche : " + ex.getMessage());
        }
    }
});

        btnAdd.addActionListener(e -> {
            try {
                showForm(null);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        btnModifier.addActionListener(e -> {
            int selectedRow = voitureTable.getSelectedRow();
            if (selectedRow >= 0) {
                String id = voitureTable.getValueAt(selectedRow, 0).toString();
                try {
                    Voiture v = voitureDAO.findById(id);
                    showForm(v);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner une voiture à modifier.");
            }
        });

        btnSupprimer.addActionListener(e -> {
            int selectedRow = voitureTable.getSelectedRow();
            if (selectedRow >= 0) {
                String id = voitureTable.getValueAt(selectedRow, 0).toString();
                int confirm = JOptionPane.showConfirmDialog(this, "Confirmer la suppression ?", "Supprimer", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        voitureDAO.delete(id);
                        loadVoitures();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner une voiture à supprimer.");
            }
        });

        loadVoitures();
    }

    private void loadVoitures() throws SQLException {
        model.setRowCount(0);
        List<Voiture> voitures = voitureDAO.findAll();
        for (Voiture v : voitures) {
            model.addRow(new Object[]{
                    v.getIdvoit(), v.getDesign(), v.getPrix(), v.getNombre()
            });
        }
    }

    private void showForm(Voiture voiture) throws SQLException {
        JTextField idField = new JTextField();
        JTextField designField = new JTextField();
        JTextField prixField = new JTextField();
        JTextField stockField = new JTextField();

        if (voiture != null) {
            idField.setText(voiture.getIdvoit());
            idField.setEditable(false);
            designField.setText(voiture.getDesign());
            prixField.setText(String.valueOf(voiture.getPrix()));
            stockField.setText(String.valueOf(voiture.getNombre()));
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("ID:")); panel.add(idField);
        panel.add(new JLabel("Design:")); panel.add(designField);
        panel.add(new JLabel("Prix:")); panel.add(prixField);
        panel.add(new JLabel("Stock:")); panel.add(stockField);

        int result = JOptionPane.showConfirmDialog(this, panel, voiture == null ? "Ajouter" : "Modifier", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Voiture v = new Voiture(idField.getText(), designField.getText(),
                    Integer.parseInt(prixField.getText()), Integer.parseInt(stockField.getText()));
            if (voiture == null) voitureDAO.create(v);
            else voitureDAO.update(v);
            loadVoitures();
        }
    }
}
