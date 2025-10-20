package views;

import models.Client;
import dao.ClientDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ClientPanel extends JPanel {
    private JTable clientTable;
    private DefaultTableModel model;
    private ClientDAO clientDAO = new ClientDAO();

    public ClientPanel() throws SQLException {
        setLayout(new BorderLayout());
        
         JPanel topPanel = new JPanel(new BorderLayout());

        // Titre
        JLabel title = new JLabel("Liste des client", SwingConstants.LEFT);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.CENTER);
                
         add(topPanel, BorderLayout.NORTH);
        
        model = new DefaultTableModel(new String[]{"ID", "Nom", "Email"}, 0);
        clientTable = new JTable(model);

        JButton btnAdd = new JButton("Ajouter Client");
        JButton btnEdit = new JButton("Modifier Client");
        JButton btnDelete = new JButton("Supprimer Client");

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnEdit);
        buttonsPanel.add(btnDelete);

        loadClients();

        add(new JScrollPane(clientTable), BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);

        // Actions
        btnAdd.addActionListener(e -> {
            try {
                showForm(null);
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout : " + ex.getMessage());
            }
        });

        btnEdit.addActionListener(e -> {
            int row = clientTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un client à modifier.");
                return;
            }
            try {
                String idcli = model.getValueAt(row, 0).toString();
                Client client = clientDAO.findById(idcli);
                if (client != null) {
                    showForm(client);
                } else {
                    JOptionPane.showMessageDialog(this, "Client introuvable.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de la modification : " + ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            int row = clientTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un client à supprimer.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce client ?", "Confirmer suppression", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String idcli = model.getValueAt(row, 0).toString();
                    clientDAO.delete(idcli);
                    loadClients();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage());
                }
            }
        });
    }

    private void loadClients() throws SQLException {
        model.setRowCount(0);
        List<Client> clients = clientDAO.findAll();
        for (Client c : clients) {
            model.addRow(new Object[]{c.getIdcli(), c.getNom(), c.getMail()});
        }
    }

    private void showForm(Client client) throws SQLException {
        JTextField idField = new JTextField();
        JTextField nomField = new JTextField();
        JTextField mailField = new JTextField();

        if (client != null) {
            idField.setText(client.getIdcli());
            idField.setEnabled(false); // ID non modifiable
            nomField.setText(client.getNom());
            mailField.setText(client.getMail());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("ID:")); panel.add(idField);
        panel.add(new JLabel("Nom:")); panel.add(nomField);
        panel.add(new JLabel("Email:")); panel.add(mailField);

        int result = JOptionPane.showConfirmDialog(this, panel, client == null ? "Ajouter Client" : "Modifier Client", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Client c = new Client(idField.getText(), nomField.getText(), mailField.getText());
            if (client == null) clientDAO.create(c);
            else clientDAO.update(c);
            loadClients();
        }
    }
}
