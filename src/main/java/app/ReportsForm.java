package app;

import com.formdev.flatlaf.FlatLightLaf;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ReportsForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ReportsForm.class.getName());
    private final ScreeningRepository screeningRepo;

    public ReportsForm(Connect db) {
        screeningRepo = new ScreeningRepository(db);
        initComponents();
        setIconImage(Images.appIcon());
        tblReport.setModel(new DefaultTableModel(new String[]{"Филм", "Прожекции", "Продадени билети", "Приходи €"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        loadStartData();
        pack();
        setLocationRelativeTo(null);
    }
    
    private void loadStartData() {
        try {
            String[] range = screeningRepo.dateRange();
            txtFrom.setText(range[0]);
            txtTo.setText(range[1]);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        loadReport();
    }

    private boolean isValidDate(String text) {
        String[] parts = text.split("-");
        if (parts.length != 3 || parts[0].length() != 4
                || parts[1].length() != 2 || parts[2].length() != 2) {
            return false;
        }
        try {
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);
            return year >= 2000 && month >= 1 && month <= 12 && day >= 1 && day <= 31
                    && text.equals(String.format("%04d-%02d-%02d", year, month, day));
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private void loadReport() {
        String from = txtFrom.getText().trim();
        String to = txtTo.getText().trim();
        if (!isValidDate(from)) {
            JOptionPane.showMessageDialog(this, "Въведете начална дата във формат гггг-мм-дд.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidDate(to)) {
            JOptionPane.showMessageDialog(this, "Въведете крайна дата във формат гггг-мм-дд.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (from.compareTo(to) > 0) {
            JOptionPane.showMessageDialog(this, "Началната дата не може да е след крайната.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (cmbReport.getSelectedIndex() == 0) {
                loadSales(from, to);
            } else {
                loadOccupancy(from, to);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSales(String from, String to) throws SQLException {
        ArrayList<Object[]> rows = screeningRepo.salesByMovie(from, to);
        DefaultTableModel model = (DefaultTableModel) tblReport.getModel();
        model.setColumnIdentifiers(new String[]{"Филм", "Прожекции", "Продадени билети", "Приходи €"});
        model.setRowCount(0);
        int tickets = 0;
        double revenue = 0;
        for (Object[] row : rows) {
            model.addRow(new Object[]{row[0], row[1], row[2], String.format("%.2f", row[3])});
            tickets += (Integer) row[2];
            revenue += (Double) row[3];
        }
        lblTotalTickets.setText("Общо билети: " + tickets);
        lblTotalRevenue.setText(String.format("Общо приходи: %.2f €", revenue));
    }
    
    private void loadOccupancy(String from, String to) throws SQLException {
        ArrayList<Object[]> rows = screeningRepo.occupancyByHall(from, to);
        double revenue = screeningRepo.totalRevenue(from, to);
        DefaultTableModel model = (DefaultTableModel) tblReport.getModel();
        model.setColumnIdentifiers(new String[]{"Зала", "Места", "Прожекции", "Продадени", "Заетост %"});
        model.setRowCount(0);
        int tickets = 0;
        for (Object[] row : rows) {
            model.addRow(new Object[]{row[0], row[1], row[2], row[3], String.format("%.1f", row[4])});
            tickets += (Integer) row[3];
        }
        lblTotalTickets.setText("Общо билети: " + tickets);
        lblTotalRevenue.setText(String.format("Общо приходи: %.2f €", revenue));
    }
    
    private String csvValue(Object value) {
        String text = String.valueOf(value);
        if (text.contains(";") || text.contains("\"")) {
            text = "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlFilter = new javax.swing.JPanel();
        lblReport = new javax.swing.JLabel();
        cmbReport = new javax.swing.JComboBox<>();
        lblFrom = new javax.swing.JLabel();
        txtFrom = new javax.swing.JTextField();
        lblTo = new javax.swing.JLabel();
        txtTo = new javax.swing.JTextField();
        btnShow = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblReport = new javax.swing.JTable();
        pnlBottom = new javax.swing.JPanel();
        lblTotalTickets = new javax.swing.JLabel();
        lblTotalRevenue = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Справки - CinemaHub");

        pnlTop.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(lblTitle.getFont().deriveFont(lblTitle.getFont().getStyle() | java.awt.Font.BOLD, lblTitle.getFont().getSize()+5));
        lblTitle.setForeground(new java.awt.Color(30, 42, 58));
        lblTitle.setText("Справки");
        lblTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 8, 20));
        pnlTop.add(lblTitle, java.awt.BorderLayout.PAGE_START);

        pnlFilter.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 8, 12));
        pnlFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));

        lblReport.setForeground(new java.awt.Color(83, 83, 84));
        lblReport.setText("Справка:");
        pnlFilter.add(lblReport);

        cmbReport.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Продажби по филми", "Заетост по зали" }));
        cmbReport.setPreferredSize(new java.awt.Dimension(190, 28));
        cmbReport.addActionListener(this::cmbReportActionPerformed);
        pnlFilter.add(cmbReport);

        lblFrom.setForeground(new java.awt.Color(83, 83, 84));
        lblFrom.setText("От:");
        pnlFilter.add(lblFrom);

        txtFrom.setColumns(9);
        pnlFilter.add(txtFrom);

        lblTo.setForeground(new java.awt.Color(83, 83, 84));
        lblTo.setText("До:");
        pnlFilter.add(lblTo);

        txtTo.setColumns(9);
        pnlFilter.add(txtTo);

        btnShow.setBackground(new java.awt.Color(30, 42, 58));
        btnShow.setFont(btnShow.getFont().deriveFont(btnShow.getFont().getStyle() | java.awt.Font.BOLD));
        btnShow.setForeground(new java.awt.Color(242, 177, 52));
        btnShow.setText("Покажи");
        btnShow.setBorderPainted(false);
        btnShow.setPreferredSize(new java.awt.Dimension(120, 36));
        btnShow.addActionListener(this::btnShowActionPerformed);
        pnlFilter.add(btnShow);

        btnCsv.setForeground(new java.awt.Color(30, 42, 58));
        btnCsv.setText("Запази CSV");
        btnCsv.setPreferredSize(new java.awt.Dimension(130, 36));
        btnCsv.addActionListener(this::btnCsvActionPerformed);
        pnlFilter.add(btnCsv);

        pnlTop.add(pnlFilter, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlTop, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setPreferredSize(new java.awt.Dimension(820, 320));

        tblReport.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Филм", "Прожекции", "Продадени билети", "Приходи €"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblReport.setRowHeight(28);
        jScrollPane1.setViewportView(tblReport);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pnlBottom.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 14, 12));
        pnlBottom.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));

        lblTotalTickets.setFont(lblTotalTickets.getFont().deriveFont(lblTotalTickets.getFont().getStyle() | java.awt.Font.BOLD));
        lblTotalTickets.setForeground(new java.awt.Color(30, 42, 58));
        lblTotalTickets.setText("Общо билети: 0");
        pnlBottom.add(lblTotalTickets);

        lblTotalRevenue.setFont(lblTotalRevenue.getFont().deriveFont(lblTotalRevenue.getFont().getStyle() | java.awt.Font.BOLD));
        lblTotalRevenue.setForeground(new java.awt.Color(30, 42, 58));
        lblTotalRevenue.setText("Общо приходи: 0.00 €");
        lblTotalRevenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));
        pnlBottom.add(lblTotalRevenue);

        getContentPane().add(pnlBottom, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnShowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowActionPerformed
        loadReport();
    }//GEN-LAST:event_btnShowActionPerformed

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCsvActionPerformed
        DefaultTableModel model = (DefaultTableModel) tblReport.getModel();
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Няма данни за запис. Покажете справка с поне един ред.",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String text = "";
        for (int c = 0; c < model.getColumnCount(); c++) {
            if (c > 0) {
                text += ";";
            }
            text += csvValue(model.getColumnName(c));
        }
        text += "\n";
        for (int r = 0; r < model.getRowCount(); r++) {
            for (int c = 0; c < model.getColumnCount(); c++) {
                if (c > 0) {
                    text += ";";
                }
                text += csvValue(model.getValueAt(r, c));
            }
            text += "\n";
        }
        try {
            Path file = Path.of("report.csv");
            Files.writeString(file, "\uFEFF" + text);
            JOptionPane.showMessageDialog(this, "Справката е записана в report.csv\n" + file.toAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при запис на файла:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCsvActionPerformed

    private void cmbReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbReportActionPerformed
        loadReport();
    }//GEN-LAST:event_cmbReportActionPerformed

    /**
     * @param args the command line arguments
     */

    public static void main(String[] args) {
        FlatLightLaf.setup();
        javax.swing.UIManager.put("Button.arc", 12);
        javax.swing.UIManager.put("Component.arc", 12);
        javax.swing.UIManager.put("TextComponent.arc", 12);
        java.awt.EventQueue.invokeLater(() -> {
            try {
                new ReportsForm(new Connect()).setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Няма връзка с базата.\n" + ex.getMessage());
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnShow;
    private javax.swing.JComboBox<String> cmbReport;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblFrom;
    private javax.swing.JLabel lblReport;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTo;
    private javax.swing.JLabel lblTotalRevenue;
    private javax.swing.JLabel lblTotalTickets;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JTable tblReport;
    private javax.swing.JTextField txtFrom;
    private javax.swing.JTextField txtTo;
    // End of variables declaration//GEN-END:variables
}
