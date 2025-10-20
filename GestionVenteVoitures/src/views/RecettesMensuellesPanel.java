package views;

import dao.AchatDAO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.axis.NumberAxis;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class RecettesMensuellesPanel extends JPanel {
    
    public RecettesMensuellesPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
         
        
         JLabel titleLabel = new JLabel("Statistiques des Recettes Mensuelles", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        try {
            DefaultCategoryDataset dataset = loadData();
            JFreeChart chart = createChart(dataset);
            displayChart(chart);
        } catch (SQLException ex) {
            showError("Erreur de chargement: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Erreur inattendue: " + ex.getMessage());
        }
    }

    private DefaultCategoryDataset loadData() throws SQLException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        AchatDAO dao = new AchatDAO();
        Map<String, Double> data = dao.getRecettesParMois(5); // 5 derniers mois

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yy");
        Map<String, Double> sortedData = new LinkedHashMap<>();

        // Tri des données par date
        data.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEachOrdered(entry -> {
                YearMonth ym = YearMonth.parse(entry.getKey());
                String moisFormate = ym.format(formatter);
                sortedData.put(moisFormate, entry.getValue());
            });

        sortedData.forEach((mois, montant) -> {
            dataset.addValue(montant, "Recettes", mois);
        });

        return dataset;
    }

    private JFreeChart createChart(DefaultCategoryDataset dataset) {
        JFreeChart chart = ChartFactory.createBarChart(
            null, 
            null, 
            "Montant (Ar)", 
            dataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );

        CategoryPlot plot = chart.getCategoryPlot();
        
        
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(54, 162, 235));
        renderer.setShadowVisible(false);
        renderer.setDefaultItemLabelsVisible(true);
        
       
       NumberAxis rangeAxis = new NumberAxis("Montant (Ar)");
rangeAxis.setNumberFormatOverride(new DecimalFormat("#,##0"));
plot.setRangeAxis(rangeAxis);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));

        return chart;
    }

    private void displayChart(JFreeChart chart) {
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, 500);
            }
        };
        chartPanel.setDomainZoomable(false);
        chartPanel.setRangeZoomable(false);
        add(chartPanel, BorderLayout.CENTER);
    }

    private void showError(String message) {
        removeAll();
        JLabel lblError = new JLabel("<html><center>" + message + "</center></html>", JLabel.CENTER);
        lblError.setForeground(Color.RED);
        add(lblError, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}