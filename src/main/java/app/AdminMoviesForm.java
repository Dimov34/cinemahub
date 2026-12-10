package app;

public class AdminMoviesForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminMoviesForm.class.getName());

    public AdminMoviesForm() {
        initComponents();
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblGenre = new javax.swing.JLabel();
        cmbGenre = new javax.swing.JComboBox<>();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblCount = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblPoster = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtInfo = new javax.swing.JTextArea();
        jPanel3 = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuFile = new javax.swing.JMenu();
        itemFile = new javax.swing.JMenuItem();
        menuScreenings = new javax.swing.JMenu();
        itemScreenings = new javax.swing.JMenuItem();
        menuHalls = new javax.swing.JMenu();
        itemHalls = new javax.swing.JMenuItem();
        menuReports = new javax.swing.JMenu();
        itemReports = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Администратор - CinemaHub");

        lblGenre.setText("Жанр:");
        jPanel1.add(lblGenre);

        cmbGenre.setPreferredSize(new java.awt.Dimension(160, 28));
        jPanel1.add(cmbGenre);

        lblSearch.setText("Заглавие:");
        jPanel1.add(lblSearch);

        txtSearch.setColumns(20);
        jPanel1.add(txtSearch);

        btnSearch.setBackground(new java.awt.Color(0, 0, 153));
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setText("Търси");
        jPanel1.add(btnSearch);

        btnRefresh.setText("Презареди");
        jPanel1.add(btnRefresh);

        lblCount.setText("Филми: 0");
        jPanel1.add(lblCount);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setPreferredSize(new java.awt.Dimension(230, 400));
        jPanel2.setLayout(new java.awt.BorderLayout());

        lblPoster.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPoster.setPreferredSize(new java.awt.Dimension(200, 298));
        jPanel2.add(lblPoster, java.awt.BorderLayout.PAGE_START);

        jScrollPane2.setPreferredSize(new java.awt.Dimension(230, 400));

        txtInfo.setEditable(false);
        txtInfo.setColumns(20);
        txtInfo.setLineWrap(true);
        txtInfo.setRows(5);
        txtInfo.setWrapStyleWord(true);
        txtInfo.setPreferredSize(new java.awt.Dimension(230, 400));
        jScrollPane2.setViewportView(txtInfo);

        jPanel2.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel2, java.awt.BorderLayout.LINE_END);

        jPanel3.setLayout(new java.awt.BorderLayout());

        lblStatus.setText("Няма избран филм");
        jPanel3.add(lblStatus, java.awt.BorderLayout.PAGE_START);

        jPanel4.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        jButton1.setText("Добави...");
        jPanel4.add(jButton1);

        jButton2.setText("Промени...");
        jPanel4.add(jButton2);

        jButton3.setText("Изтрий");
        jPanel4.add(jButton3);

        jPanel3.add(jPanel4, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel3, java.awt.BorderLayout.PAGE_END);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        menuFile.setText("Файл");

        itemFile.setText("Изход");
        menuFile.add(itemFile);

        jMenuBar1.add(menuFile);

        menuScreenings.setText("Прожекции");

        itemScreenings.setText("Управление на прожекциите");
        menuScreenings.add(itemScreenings);

        jMenuBar1.add(menuScreenings);

        menuHalls.setText("Зали");

        itemHalls.setText("Управление на залите");
        menuHalls.add(itemHalls);

        jMenuBar1.add(menuHalls);

        menuReports.setText("Справки");

        itemReports.setText("Отвори справките");
        menuReports.add(itemReports);

        jMenuBar1.add(menuReports);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents


    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new AdminMoviesForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbGenre;
    private javax.swing.JMenuItem itemFile;
    private javax.swing.JMenuItem itemHalls;
    private javax.swing.JMenuItem itemReports;
    private javax.swing.JMenuItem itemScreenings;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblGenre;
    private javax.swing.JLabel lblPoster;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JMenu menuFile;
    private javax.swing.JMenu menuHalls;
    private javax.swing.JMenu menuReports;
    private javax.swing.JMenu menuScreenings;
    private javax.swing.JTextArea txtInfo;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
