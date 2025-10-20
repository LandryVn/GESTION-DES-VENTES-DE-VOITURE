package views;

import dao.AchatDAO;
import dao.ClientDAO;
import dao.VoitureDAO;
import models.Achat;
import models.Client;
import models.Voiture;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import com.toedter.calendar.JDateChooser;
import models.Facture;
import models.LigneFacture;
import utils.EmailSender;
import utils.FacturePDFGenerator;


public class AchatPanel extends JPanel {
    private JTable achatTable;
    private DefaultTableModel model;
    private AchatDAO achatDAO = new AchatDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private VoitureDAO voitureDAO = new VoitureDAO();
    private JDateChooser dateDebutChooser;
    private JDateChooser dateFinChooser;

    public AchatPanel() throws SQLException {
        setLayout(new BorderLayout());

JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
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
        searchAchats();
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Erreur lors de la recherche");
    }
});
searchPanel.add(searchButton);

JButton resetButton = new JButton("Raffraichir");
resetButton.addActionListener(e -> {
    try {
        loadAchats();
    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Erreur lors du chargement");
    }
});
searchPanel.add(resetButton);


JLabel titleLabel = new JLabel("Liste des achats", SwingConstants.CENTER);
titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

JPanel northPanel = new JPanel(new BorderLayout());
northPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // marges internes


northPanel.add(titleLabel, BorderLayout.WEST);


northPanel.add(searchPanel, BorderLayout.EAST);



add(northPanel, BorderLayout.NORTH);
        
        model = new DefaultTableModel(new String[]{"Num Achat", "Client", "Voiture", "Quantité", "Prix unitaire", "Date", "Prix total"}, 0);
        achatTable = new JTable(model);

        add(new JScrollPane(achatTable), BorderLayout.CENTER);

        
JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

JButton addButton = new JButton("➕ Nouvel achat");
JButton editButton = new JButton("✏️ Modifier");
JButton deleteButton = new JButton("🗑️ Supprimer");
JButton btnFacture = new JButton("Facture");

buttonPanel.add(addButton);
buttonPanel.add(editButton);
buttonPanel.add(deleteButton);
buttonPanel.add(btnFacture);

add(buttonPanel, BorderLayout.SOUTH);


addButton.addActionListener(e -> {
    try {
        showForm();
    } catch (SQLException ex) {
        ex.printStackTrace();
    }
});


 
btnFacture.addActionListener(e -> {
    int row = achatTable.getSelectedRow();
    if (row >= 0) {
        try {
            String numAchat = (String) achatTable.getValueAt(row, 0);
            Achat achat = achatDAO.findByNum(numAchat);
            if (achat != null) {
                genererEtAfficherFacture(achat);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    } else {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un achat");
    }
});




editButton.addActionListener(e -> {
    int row = achatTable.getSelectedRow();
    if (row >= 0) {
        String numAchat = (String) achatTable.getValueAt(row, 0);
        if (numAchat == null || numAchat.isEmpty()) {
            for (int i = row - 1; i >= 0; i--) {
                String value = (String) achatTable.getValueAt(i, 0);
                if (value != null && !value.isEmpty()) {
                    numAchat = value;
                    break;
                }
            }
        }

        try {
            Achat achat = achatDAO.findByNum(numAchat);
            if (achat != null) {
                showEditForm(achat);
            } else {
                JOptionPane.showMessageDialog(this, "Achat introuvable.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de la récupération de l'achat.");
        }
    } else {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un achat à modifier.");
    }
});

deleteButton.addActionListener(e -> {
    int row = achatTable.getSelectedRow();
    if (row >= 0) {
        String numAchat = (String) achatTable.getValueAt(row, 0);
        if (numAchat == null || numAchat.isEmpty()) {
            for (int i = row - 1; i >= 0; i--) {
                String value = (String) achatTable.getValueAt(i, 0);
                if (value != null && !value.isEmpty()) {
                    numAchat = value;
                    break;
                }
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer l'achat " + numAchat + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                achatDAO.delete(numAchat); // Tu dois avoir cette méthode dans AchatDAO
                loadAchats();
                JOptionPane.showMessageDialog(this, "Achat supprimé avec succès.");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression.");
            }
        }
    } else {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un achat à supprimer.");
    }
});


add(buttonPanel, BorderLayout.SOUTH);


        loadAchats();
    }

   private void loadAchats() throws SQLException {
    model.setRowCount(0);
    List<Achat> achats = achatDAO.findAll();

    for (Achat a : achats) {
        Client client = clientDAO.findById(a.getIdClient());
        String nomClient = (client != null) ? client.getNom() : "Inconnu";

        String[] idVoits = a.getIdVoitures();
        int[] quantites = a.getQuantites();

        double prixTotal = 0.0;

        for (int i = 0; i < idVoits.length; i++) {
            Voiture v = voitureDAO.findById(idVoits[i]);
            String design = (v != null) ? v.getDesign() : "Inconnu";
            int qte = quantites[i];
            double prixUnitaire = (v != null) ? v.getPrix() : 0.0;
            prixTotal += prixUnitaire * qte;
        }

        
        for (int i = 0; i < idVoits.length; i++) {
            Voiture v = voitureDAO.findById(idVoits[i]);
            String design = (v != null) ? v.getDesign() : "Inconnu";
            int qte = quantites[i];
            double prixUnitaire = (v != null) ? v.getPrix() : 0.0;

            
            model.addRow(new Object[]{
                (i == 0 ? a.getNumAchat() : ""),
                (i == 0 ? nomClient : ""),
                design,
                qte,
                String.format("%,.0f Ar", prixUnitaire),
                (i == 0 ? new SimpleDateFormat("yyyy-MM-dd").format(a.getDate()) : ""),
                (i == 0 ? String.format("%,.0f Ar", prixTotal) : "")
            });
        }
    }
}
 
   
     
   
   
private void genererEtAfficherFacture(Achat achat) throws SQLException {
    Client client = clientDAO.findById(achat.getIdClient());
    List<LigneFacture> lignes = new ArrayList<>();

    for (int i = 0; i < achat.getIdVoitures().length; i++) {
        Voiture v = voitureDAO.findById(achat.getIdVoitures()[i]);
        lignes.add(new LigneFacture(
            v.getDesignation(),
            achat.getQuantites()[i],
            v.getPrix()
        ));
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
    String numFacture = "FAC-" + sdf.format(achat.getDate()) + "-" + achat.getNumAchat();

    Facture facture = new Facture(numFacture, client, lignes, achat.getDate());

   
    String cheminPDF = "factures/" + numFacture + ".pdf";
    FacturePDFGenerator.genererFacturePDF(facture, cheminPDF); 

    
    new FactureDialog((JFrame) SwingUtilities.getWindowAncestor(this), facture).setVisible(true);

    
    try {
        EmailSender.envoyerEmailAvecFacture(client.getMail(), cheminPDF);
        JOptionPane.showMessageDialog(this, "Facture envoyée à " + client.getMail());
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Échec de l'envoi de la facture par mail.");
    }
}

   
   
   
   private void showEditForm(Achat achat) throws SQLException {
    JTextField numField = new JTextField(achat.getNumAchat());
    numField.setEditable(false);

    
    List<Client> clients = clientDAO.findAll();
    List<String> nomsClients = new ArrayList<>();
    for (Client c : clients) nomsClients.add(c.getNom());
    JComboBox<String> clientBox = new JComboBox<>(nomsClients.toArray(new String[0]));
    clientBox.setEditable(true);
    AutoCompleteDecorator.decorate(clientBox);

    Client currentClient = clientDAO.findById(achat.getIdClient());
    if (currentClient != null) {
        clientBox.setSelectedItem(currentClient.getNom());
    }

    
    List<Voiture> voitures = voitureDAO.findAll();
    List<String> designs = new ArrayList<>();
    for (Voiture v : voitures) designs.add(v.getDesign());

   
    JPanel voitureQtePanel = new JPanel(new GridLayout(0, 2, 5, 5));
    
    int[] existingQuantites = achat.getQuantites();
    
    String[] idVoits = achat.getIdVoitures();
    
    for (int i = 0; i < idVoits.length; i++) {
        Voiture v = voitureDAO.findById(idVoits[i]);
        if (v != null) {
            JComboBox<String> voitureBox = new JComboBox<>(designs.toArray(new String[0]));
            voitureBox.setSelectedItem(v.getDesign());
            JTextField qteField = new JTextField(String.valueOf(existingQuantites[i]));
            
            voitureQtePanel.add(new JLabel("Voiture (design):"));
            voitureQtePanel.add(voitureBox);
            voitureQtePanel.add(new JLabel("Quantité:"));
            voitureQtePanel.add(qteField);
        }
    }

    JLabel dateLabel = new JLabel(new SimpleDateFormat("yyyy-MM-dd").format(achat.getDate()));

    JPanel panel = new JPanel(new BorderLayout(5, 5));
    JPanel topPanel = new JPanel(new GridLayout(0, 2, 5, 5));
    topPanel.add(new JLabel("Num Achat:")); topPanel.add(numField);
    topPanel.add(new JLabel("Nom Client:")); topPanel.add(clientBox);
    topPanel.add(new JLabel("Date:")); topPanel.add(dateLabel);
    
    panel.add(topPanel, BorderLayout.NORTH);
    panel.add(new JScrollPane(voitureQtePanel), BorderLayout.CENTER);

    Object[] options = {"OK", "Annuler", "Plus d'achat"};

    int result;
    do {
        result = JOptionPane.showOptionDialog(this, panel, "Modifier Achat",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                options, options[0]);

        if (result == 2) { 
            JComboBox<String> voitureBox = new JComboBox<>(designs.toArray(new String[0]));
            JTextField qteField = new JTextField();
            voitureQtePanel.add(new JLabel("Voiture (design):"));
            voitureQtePanel.add(voitureBox);
            voitureQtePanel.add(new JLabel("Quantité:"));
            voitureQtePanel.add(qteField);
            voitureQtePanel.revalidate();
            voitureQtePanel.repaint();
        }

    } while (result == 2);

    if (result == 0) { 
        String num = numField.getText();
        String clientNom = (String) clientBox.getSelectedItem();

        Component[] components = voitureQtePanel.getComponents();

        List<String> selectedVoitures = new ArrayList<>();
        List<Integer> newQuantites = new ArrayList<>(); 

        for (int i = 1; i < components.length; i += 4) {
            JComboBox<?> voitureBox = (JComboBox<?>) components[i];
            JTextField qteField = (JTextField) components[i + 2];

            String design = (String) voitureBox.getSelectedItem();
            int qte;
            try {
                qte = Integer.parseInt(qteField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantité invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            selectedVoitures.add(design);
            newQuantites.add(qte);
        }

        Client client = clientDAO.findByNom(clientNom);
        if (client == null) {
            JOptionPane.showMessageDialog(this, "Client introuvable", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> idVoit = new ArrayList<>();
        for (String design : selectedVoitures) {
            Voiture v = voitureDAO.findByDesign(design);
            if (v == null) {
                JOptionPane.showMessageDialog(this, "Voiture introuvable: " + design, "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            idVoit.add(v.getId());
        }

        int[] quantitesArray = newQuantites.stream().mapToInt(Integer::intValue).toArray();

        achat.setIdClient(client.getId());
        achat.setIdVoitures(idVoit.toArray(new String[0]));
        achat.setQuantites(quantitesArray);

        try {
            achatDAO.update(achat);
            loadAchats();
            JOptionPane.showMessageDialog(this, "Achat modifié avec succès !");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la modification : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
   
         private void searchAchats() throws SQLException {
    if (dateDebutChooser.getDate() == null || dateFinChooser.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner les deux dates");
        return;
    }
    
    try {
        Date dateDebut = dateDebutChooser.getDate();
        Date dateFin = dateFinChooser.getDate();
        
        java.sql.Date sqlDateDebut = new java.sql.Date(dateDebut.getTime());
        java.sql.Date sqlDateFin = new java.sql.Date(dateFin.getTime());
        
        List<Achat> achats = achatDAO.findByDateRange(sqlDateDebut, sqlDateFin);
        displayAchats(achats);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        throw ex;
    }
}              
   
   
                  

private void displayAchats(List<Achat> achats) throws SQLException {
    model.setRowCount(0);
    for (Achat a : achats) {
        Client client = clientDAO.findById(a.getIdClient());
        String nomClient = (client != null) ? client.getNom() : "Inconnu";

        String[] idVoits = a.getIdVoitures();
        int[] quantites = a.getQuantites();

        double prixTotal = 0.0;

        for (int i = 0; i < idVoits.length; i++) {
            Voiture v = voitureDAO.findById(idVoits[i]);
            String design = (v != null) ? v.getDesign() : "Inconnu";
            int qte = quantites[i];
            double prixUnitaire = (v != null) ? v.getPrix() : 0.0;
            prixTotal += prixUnitaire * qte;
        }

        for (int i = 0; i < idVoits.length; i++) {
            Voiture v = voitureDAO.findById(idVoits[i]);
            String design = (v != null) ? v.getDesign() : "Inconnu";
            int qte = quantites[i];
            double prixUnitaire = (v != null) ? v.getPrix() : 0.0;

            model.addRow(new Object[]{
                (i == 0 ? a.getNumAchat() : ""),
                (i == 0 ? nomClient : ""),
                design,
                qte,
                String.format("%,.0f Ar", prixUnitaire),
                (i == 0 ? new SimpleDateFormat("yyyy-MM-dd").format(a.getDate()) : ""),
                (i == 0 ? String.format("%,.0f Ar", prixTotal) : "")
            });
        }
    }
}
   
   
   
   
                                                
   
   

    private void showForm() throws SQLException {
        JTextField numField = new JTextField();

        List<Client> clients = clientDAO.findAll();
        List<String> nomsClients = new ArrayList<>();
        for (Client c : clients) nomsClients.add(c.getNom());
        JComboBox<String> clientBox = new JComboBox<>(nomsClients.toArray(new String[0]));
        clientBox.setEditable(true);
        AutoCompleteDecorator.decorate(clientBox);

        List<Voiture> voitures = voitureDAO.findAll();
        List<String> designs = new ArrayList<>();
        for (Voiture v : voitures) designs.add(v.getDesign());
        
        JPanel voitureQtePanel = new JPanel(new GridLayout(0, 2, 5, 5));
        
        Runnable addVoitureQteRow = () -> {
            JComboBox<String> voitureBox = new JComboBox<>(designs.toArray(new String[0]));
            JTextField qteField = new JTextField();
            voitureQtePanel.add(new JLabel("Voiture (design):"));
            voitureQtePanel.add(voitureBox);
            voitureQtePanel.add(new JLabel("Quantité:"));
            voitureQtePanel.add(qteField);
            voitureQtePanel.revalidate();
            voitureQtePanel.repaint();
        };
        
        addVoitureQteRow.run();

        JLabel dateLabel = new JLabel(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel topPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        topPanel.add(new JLabel("Num Achat:")); topPanel.add(numField);
        topPanel.add(new JLabel("Nom Client:")); topPanel.add(clientBox);
        topPanel.add(new JLabel("Date:")); topPanel.add(dateLabel);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(voitureQtePanel), BorderLayout.CENTER);

        Object[] options = {"OK", "Annuler", "Plus d'achat"};

        int result;
        do {
            result = JOptionPane.showOptionDialog(this, panel, "Nouvel Achat",
                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                    options, options[0]);

            if (result == 2) { 
                addVoitureQteRow.run();
            }

        } while (result == 2);

        if (result == 0) { 
            String num = numField.getText();
            String clientNom = (String) clientBox.getSelectedItem();

            Component[] components = voitureQtePanel.getComponents();

            List<String> selectedVoitures = new ArrayList<>();
            List<Integer> quantites = new ArrayList<>();

            for (int i = 1; i < components.length; i += 4) { // voitureBox est à i, qteField est i+2
                JComboBox<?> voitureBox = (JComboBox<?>) components[i];
                JTextField qteField = (JTextField) components[i + 2];

                String design = (String) voitureBox.getSelectedItem();
                int qte;
                try {
                    qte = Integer.parseInt(qteField.getText());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Quantité invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                selectedVoitures.add(design);
                quantites.add(qte);
            }

            // Trouver ID client et voitures
            Client client = clientDAO.findByNom(clientNom);
            if (client == null) {
                JOptionPane.showMessageDialog(this, "Client introuvable", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<String> idVoits = new ArrayList<>();
            for (String design : selectedVoitures) {
                Voiture v = voitureDAO.findByDesign(design);
                if (v == null) {
                    JOptionPane.showMessageDialog(this, "Voiture introuvable: " + design, "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                idVoits.add(v.getId());
            }

            // Convertir quantités List<Integer> en int[]
            int[] qtes = quantites.stream().mapToInt(Integer::intValue).toArray();

            Achat achat = new Achat(num, client.getId(), idVoits.toArray(new String[0]), qtes, new java.sql.Date(new java.util.Date().getTime()));

            try {
                achatDAO.create(achat);
                loadAchats();
                JOptionPane.showMessageDialog(this, "Achats ajoutés avec succès !");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
}
 