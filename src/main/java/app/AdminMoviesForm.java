package app;

import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminMoviesForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminMoviesForm.class.getName());

    private final Connect db;
    private final MovieRepository movieRepo;
    private final DefaultTableModel model;
    private ArrayList<Movie> movies = new ArrayList<>();

    public AdminMoviesForm(Connect db) {
        this.db = db;
        movieRepo = new MovieRepository(db);
        initComponents();
        setIconImage(Images.appIcon());
        setSize(1000, 650);
        setLocationRelativeTo(null);

        model = (DefaultTableModel) tblMovies.getModel();
        model.setColumnIdentifiers(new String[]{"ID", "Заглавие", "Жанр", "Минути", "Възраст", "Премиера"});
        tblMovies.setDefaultEditor(Object.class, null);
        tblMovies.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        loadGenres();
        loadTable();
    }

    private void loadGenres() {
        try {
            cmbGenre.removeAllItems();
            cmbGenre.addItem("Всички");
            for (String genre : movieRepo.loadGenres()) {
                cmbGenre.addItem(genre);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTable() {
        String genre = cmbGenre.getSelectedItem().toString();
        if (genre.equals("Всички")) {
            genre = "";
        }
        try {
            movies = movieRepo.search(txtSearch.getText().trim(), genre);
            model.setRowCount(0);
            for (Movie m : movies) {
                model.addRow(m.getProperties());
            }
            lblCount.setText("Филми: " + movies.size());
            lblPoster.setIcon(null);
            txtInfo.setText("");
            lblStatus.setText("Няма избран филм");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Movie askMovie(String dialogTitle, Movie old) {
        JTextField fldTitle = new JTextField(old == null ? "" : old.getTitle());
        JTextField fldGenre = new JTextField(old == null ? "" : old.getGenre());
        JTextField fldMinutes = new JTextField(old == null ? "" : String.valueOf(old.getDurationMin()));
        JTextField fldAge = new JTextField(old == null ? "" : String.valueOf(old.getAgeRating()));
        JTextField fldPremiere = new JTextField(old == null ? "" : old.getPremiere());
        JTextArea areaDesc = new JTextArea(4, 20);
        areaDesc.setLineWrap(true);
        areaDesc.setWrapStyleWord(true);
        if (old != null && old.getDescription() != null) {
            areaDesc.setText(old.getDescription());
        }
        JComboBox<String> cmbPoster = new JComboBox<>(new String[]{"(без постер)", "balon.jpg", "far.jpg",
            "nosht_vlak.jpg", "orion.jpg", "planina.jpg", "reka.jpg", "smyah.jpg", "zima.jpg"});
        if (old != null && old.getPoster() != null) {
            cmbPoster.setSelectedItem(old.getPoster());
        }

        Object[] message = {
            "Заглавие:", fldTitle,
            "Жанр:", fldGenre,
            "Минути:", fldMinutes,
            "Възраст (напр. 12):", fldAge,
            "Премиера (гггг-мм-дд):", fldPremiere,
            "Описание:", new JScrollPane(areaDesc),
            "Постер:", cmbPoster
        };

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, message, dialogTitle,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String title = fldTitle.getText().trim();
            String genre = fldGenre.getText().trim();
            String premiere = fldPremiere.getText().trim();
            String description = areaDesc.getText().trim();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Въведете заглавие.", "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            if (genre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Въведете жанр.", "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            int minutes;
            try {
                minutes = Integer.parseInt(fldMinutes.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Минутите трябва да са цяло число.", "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            if (minutes <= 0) {
                JOptionPane.showMessageDialog(this, "Минутите трябва да са повече от 0.", "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            int age;
            try {
                age = Integer.parseInt(fldAge.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Възрастта трябва да е цяло число.", "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            if (age < 0 || age > 21) {
                JOptionPane.showMessageDialog(this, "Възрастта трябва да е между 0 и 21.", "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            String[] parts = premiere.split("-");
            boolean dateOk = parts.length == 3 && parts[0].length() == 4
                    && parts[1].length() == 2 && parts[2].length() == 2;
            if (dateOk) {
                try {
                    Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);
                    int day = Integer.parseInt(parts[2]);
                    dateOk = month >= 1 && month <= 12 && day >= 1 && day <= 31;
                } catch (NumberFormatException ex) {
                    dateOk = false;
                }
            }
            if (!dateOk) {
                JOptionPane.showMessageDialog(this, "Премиерата трябва да е във формат гггг-мм-дд (напр. 2026-12-25).",
                        "Грешка", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            if (description.isEmpty()) {
                description = null;
            }
            String poster = null;
            if (cmbPoster.getSelectedIndex() > 0) {
                poster = cmbPoster.getSelectedItem().toString();
            }
            return new Movie(title, genre, minutes, age, premiere, description, poster);
        }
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
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMovies = new javax.swing.JTable();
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

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));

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
        btnSearch.setPreferredSize(new java.awt.Dimension(120, 36));
        btnSearch.addActionListener(this::btnSearchActionPerformed);
        jPanel1.add(btnSearch);

        btnRefresh.setText("Презареди");
        btnRefresh.setPreferredSize(new java.awt.Dimension(120, 36));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        jPanel1.add(btnRefresh);

        lblCount.setText("Филми: 0");
        jPanel1.add(lblCount);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 8, 12));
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

        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        jPanel3.setLayout(new java.awt.BorderLayout());

        lblStatus.setText("Няма избран филм");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12));
        jPanel3.add(lblStatus, java.awt.BorderLayout.PAGE_START);

        jPanel4.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnAdd.setBackground(new java.awt.Color(30, 42, 58));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(242, 177, 52));
        btnAdd.setText("Добави...");
        btnAdd.setBorderPainted(false);
        btnAdd.setPreferredSize(new java.awt.Dimension(120, 36));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        jPanel4.add(btnAdd);

        btnEdit.setText("Промени...");
        btnEdit.setPreferredSize(new java.awt.Dimension(120, 36));
        btnEdit.addActionListener(this::btnEditActionPerformed);
        jPanel4.add(btnEdit);

        btnDelete.setText("Изтрий");
        btnDelete.setPreferredSize(new java.awt.Dimension(120, 36));
        btnDelete.addActionListener(this::btnDeleteActionPerformed);
        jPanel4.add(btnDelete);

        jPanel3.add(jPanel4, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel3, java.awt.BorderLayout.PAGE_END);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        tblMovies.setModel(new javax.swing.table.DefaultTableModel(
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
        tblMovies.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMoviesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblMovies);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        menuFile.setText("Файл");

        itemFile.setText("Изход");
        itemFile.addActionListener(this::itemFileActionPerformed);
        menuFile.add(itemFile);

        jMenuBar1.add(menuFile);

        menuScreenings.setText("Прожекции");

        itemScreenings.setText("Управление на прожекциите");
        itemScreenings.addActionListener(this::itemScreeningsActionPerformed);
        menuScreenings.add(itemScreenings);

        jMenuBar1.add(menuScreenings);

        menuHalls.setText("Зали");

        itemHalls.setText("Управление на залите");
        itemHalls.addActionListener(this::itemHallsActionPerformed);
        menuHalls.add(itemHalls);

        jMenuBar1.add(menuHalls);

        menuReports.setText("Справки");

        itemReports.setText("Отвори справките");
        itemReports.addActionListener(this::itemReportsActionPerformed);
        menuReports.add(itemReports);

        jMenuBar1.add(menuReports);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jScrollPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane1MouseClicked

    }//GEN-LAST:event_jScrollPane1MouseClicked

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        loadTable();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtSearch.setText("");
        cmbGenre.setSelectedIndex(0);
        loadTable();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void tblMoviesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMoviesMouseClicked
        int row = tblMovies.getSelectedRow();
        if (row < 0) {
            return;
        }
        Movie m = movies.get(row);
        lblPoster.setIcon(Images.poster(m.getPoster(), 200, 298));
        String description = m.getDescription() == null ? "" : m.getDescription();
        txtInfo.setText(String.format("%s%n%s · %d мин · %d+%nПремиера: %s%n%n%s",
                m.getTitle(), m.getGenre(), m.getDurationMin(), m.getAgeRating(),
                m.getPremiere(), description));
        lblStatus.setText("Избран: " + m.getTitle() + " (ID " + m.getId() + ")");
    }//GEN-LAST:event_tblMoviesMouseClicked

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        Movie m = askMovie("Добави филм", null);
        if (m == null) {
            return;
        }
        try {
            movieRepo.insert(m);
            loadGenres();
            loadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void itemScreeningsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemScreeningsActionPerformed
        new ScreeningsForm(db).setVisible(true);
    }//GEN-LAST:event_itemScreeningsActionPerformed

    private void itemReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemReportsActionPerformed
        new ReportsForm(db).setVisible(true);
    }//GEN-LAST:event_itemReportsActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        int row = tblMovies.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Изберете филм от таблицата.", "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Movie old = movies.get(row);
        Movie m = askMovie("Промени филм", old);
        if (m == null) {
            return;
        }
        try {
            movieRepo.update(old.getId(), m);
            loadGenres();
            loadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int row = tblMovies.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Изберете филм от таблицата.", "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Movie m = movies.get(row);
        try {
            if (movieRepo.hasScreenings(m.getId())) {
                JOptionPane.showMessageDialog(this, "Филмът има прожекции и не може да бъде изтрит.",
                        "Грешка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int answer = JOptionPane.showConfirmDialog(this,
                    "Да изтрия ли филма \"" + m.getTitle() + "\"?", "Потвърждение",
                    JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            movieRepo.delete(m.getId());
            loadGenres();
            loadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void itemFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemFileActionPerformed
        new LoginForm(db).setVisible(true);
        dispose();
    }//GEN-LAST:event_itemFileActionPerformed

    private void itemHallsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemHallsActionPerformed
        new HallsForm(db).setVisible(true);
    }//GEN-LAST:event_itemHallsActionPerformed

    public static void main(String args[]) {
        com.formdev.flatlaf.FlatLightLaf.setup();
        javax.swing.UIManager.put("Button.arc", 12);
        javax.swing.UIManager.put("Component.arc", 12);
        javax.swing.UIManager.put("TextComponent.arc", 12);
        try {
            Connect db = new Connect();
            java.awt.EventQueue.invokeLater(() -> new AdminMoviesForm(db).setVisible(true));
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(null, "Грешка с базата:\n" + ex.getMessage());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbGenre;
    private javax.swing.JMenuItem itemFile;
    private javax.swing.JMenuItem itemHalls;
    private javax.swing.JMenuItem itemReports;
    private javax.swing.JMenuItem itemScreenings;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblGenre;
    private javax.swing.JLabel lblPoster;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JMenu menuFile;
    private javax.swing.JMenu menuHalls;
    private javax.swing.JMenu menuReports;
    private javax.swing.JMenu menuScreenings;
    private javax.swing.JTable tblMovies;
    private javax.swing.JTextArea txtInfo;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
