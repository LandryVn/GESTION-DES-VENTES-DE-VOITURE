package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class MainWindow extends JFrame {

    private JPanel contentPanel;

    public MainWindow() {
        setTitle("Gestion de Vente de Voitures");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

       
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(30, 40, 60));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(200, getHeight()));

        JLabel title = new JLabel("MENU");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        sidebar.add(title);

    
    ImageIcon iconClient = getScaledIcon("/img/user.png", 24, 24);
    JButton btnClients = createSidebarButton("Clients", iconClient);
    ImageIcon iconVoit = getScaledIcon("/img/car.png", 24, 24);
    JButton btnVoitures = createSidebarButton("Voitures", iconVoit);
    ImageIcon iconAchats = getScaledIcon("/img/shopping.png",24,24);
    JButton btnAchats = createSidebarButton("Achats", iconAchats);
    ImageIcon iconlist = getScaledIcon("/img/list.png",24,24);
    JButton btnVoituresNonVendues = createSidebarButton("Non vendues", iconlist);
    ImageIcon iconStat = getScaledIcon("/img/statistics.png",24,24);
    JButton btnStats = createSidebarButton("Statistiques", iconStat);


    sidebar.add(btnClients);
    sidebar.add(btnVoitures);
    sidebar.add(btnAchats);
    sidebar.add(btnVoituresNonVendues);
    sidebar.add(btnStats);

        
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);

        btnClients.addActionListener((ActionEvent e) -> {
            contentPanel.removeAll();
            try {
                contentPanel.add(new ClientPanel(), BorderLayout.CENTER);
            } catch (SQLException ex) {
                System.getLogger(MainWindow.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        btnVoitures.addActionListener((ActionEvent e) -> {
            contentPanel.removeAll();
            try {
                contentPanel.add(new VoiturePanel(), BorderLayout.CENTER);
            } catch (SQLException ex) {
                System.getLogger(MainWindow.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        btnAchats.addActionListener((ActionEvent e) -> {
            contentPanel.removeAll();
            try {
                contentPanel.add(new AchatPanel(), BorderLayout.CENTER);
            } catch (SQLException ex) {
                System.getLogger(MainWindow.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
            contentPanel.revalidate();
            contentPanel.repaint();
        });
        
        btnVoituresNonVendues.addActionListener((ActionEvent e) -> {
    contentPanel.removeAll();
    try {
        contentPanel.add(new ListeVoitureNonVenduePanel(), BorderLayout.CENTER);
    } catch (SQLException ex) {
        System.getLogger(MainWindow.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
    contentPanel.revalidate();
    contentPanel.repaint();
});
        
        
        
          btnStats.addActionListener((ActionEvent e) -> {
    contentPanel.removeAll();
    contentPanel.add(new RecettesMensuellesPanel (), BorderLayout.CENTER);
    contentPanel.revalidate();
    contentPanel.repaint();
});
        
        
     
       
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        
        try {
    contentPanel.add(new ClientPanel(), BorderLayout.CENTER);
} catch (SQLException ex) {
    System.getLogger(MainWindow.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
}

setVisible(true);
        setVisible(true);
    }
    
    private ImageIcon getScaledIcon(String path, int width, int height) {
    ImageIcon icon = new ImageIcon(getClass().getResource(path));
    Image image = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
    return new ImageIcon(image);
}

    private JButton createSidebarButton(String text, Icon icon) {
    JButton button = new JButton(text, icon);
    button.setAlignmentX(Component.CENTER_ALIGNMENT);
    button.setMaximumSize(new Dimension(180, 40));
    button.setFocusPainted(false);
    button.setForeground(Color.WHITE);
    button.setBackground(new Color(45, 60, 80));
    button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setIconTextGap(10);
    button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return button;
}

} 