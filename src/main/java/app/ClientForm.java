package app;

import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ClientForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ClientForm.class.getName());

    private final Connect db;
    private final User user;
    private final MovieRepository movieRepo;
    private final DefaultListModel<Movie> listModel;
    private final DefaultTableModel screeningsModel;
    private ArrayList<Screening> screenings = new ArrayList<>();
    private final javax.swing.Timer timer;
    private int secondsLeft;

    public ClientForm(Connect db, User user) {
        this.db = db;
        this.user = user;
        movieRepo = new MovieRepository(db);
        listModel = new DefaultListModel<>();
        initComponents();
        lblCountdown.setVisible(false);
        timer = new javax.swing.Timer(1000, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                tick();
            }
        });
        screeningsModel = (DefaultTableModel) tblScreenings.getModel();
        screeningsModel.setColumnIdentifiers(new String[]{"Дата", "Час", "Зала", "Цена"});
        tblScreenings.setDefaultEditor(Object.class, null);
        tblScreenings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setIconImage(Images.appIcon());
        lblLogo.setIcon(Images.load("logo.png", 30, 30));
        lstMovies.setModel(listModel);

        if (user == null) {
            lblGreeting.setText("Здравей, гост!");
            lblPoints.setVisible(false);
            itemTickets.setVisible(false);
        } else {
            lblGreeting.setText("Здравей, " + user.getFullName() + "!");
            lblPoints.setText(user.getPoints() + " точки");
            itemLogin.setVisible(false);
            itemRegister.setVisible(false);
        }

        cmbShow.removeAllItems();
        cmbShow.addItem("Сега в кино");
        cmbShow.addItem("Скоро в кино");
        loadGenres();
        loadMovies();
        setSize(1000, 650);
        setLocationRelativeTo(null);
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

    private void loadMovies() {
        if (cmbShow.getSelectedItem() == null || cmbGenre.getSelectedItem() == null) {
            return;
        }
        String genre = cmbGenre.getSelectedItem().toString();
        if (genre.equals("Всички")) {
            genre = "";
        }
        try {
            ArrayList<Movie> movies;
            if (cmbShow.getSelectedIndex() == 0) {
                movies = movieRepo.loadNow(genre);
            } else {
                movies = movieRepo.loadSoon(genre);
            }
            listModel.clear();
            for (Movie m : movies) {
                listModel.addElement(m);
            }
            if (!listModel.isEmpty()) {
                lstMovies.setSelectedIndex(0);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadScreenings(Movie m) {
        screeningsModel.setRowCount(0);
        screenings = new ArrayList<>();
        if (m == null) {
            return;
        }
        try {
            screenings = new ScreeningRepository(db).loadByMovie(m.getId());
            for (Screening s : screenings) {
                screeningsModel.addRow(new Object[]{
                    s.getDate(), s.getTime(), s.getHallName(),
                    String.format("%.2f €", s.getPrice())
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startCountdown(Movie m) {
        timer.stop();
        lblCountdown.setText("");
        lblCountdown.setVisible(false);
        if (m == null || cmbShow.getSelectedIndex() != 1) {
            return;
        }
        try {
            secondsLeft = movieRepo.secondsToPremiere(m.getId());
            showTime();
            lblCountdown.setVisible(true);
            timer.start();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(), "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tick() {
        if (secondsLeft > 0) {
            secondsLeft--;
        }
        showTime();
        if (secondsLeft == 0) {
            timer.stop();
        }
    }

    private void showTime() {
        if (secondsLeft == 0) {
            lblCountdown.setText("Премиерата започна!");
            return;
        }
        int days = secondsLeft / 86400;
        int hours = secondsLeft % 86400 / 3600;
        int minutes = secondsLeft % 3600 / 60;
        int seconds = secondsLeft % 60;
        lblCountdown.setText(String.format("До премиерата: %d дни %02d:%02d:%02d", days, hours, minutes, seconds));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        pnlHeader2 = new javax.swing.JPanel();
        lblGreeting = new javax.swing.JLabel();
        lblPoints = new javax.swing.JLabel();
        pnlLeft = new javax.swing.JPanel();
        pnlLeft2 = new javax.swing.JPanel();
        lblShow = new javax.swing.JLabel();
        cmbShow = new javax.swing.JComboBox<>();
        lblGenre = new javax.swing.JLabel();
        cmbGenre = new javax.swing.JComboBox<>();
        jspMovies = new javax.swing.JScrollPane();
        lstMovies = new javax.swing.JList<>();
        pnlCenter = new javax.swing.JPanel();
        pnlInfo = new javax.swing.JPanel();
        lblPoster = new javax.swing.JLabel();
        pnlText = new javax.swing.JPanel();
        lblCountdown = new javax.swing.JLabel();
        jspDescription = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        pnlTop = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblDetails = new javax.swing.JLabel();
        lblScreenings = new javax.swing.JLabel();
        jspScreenings = new javax.swing.JScrollPane();
        tblScreenings = new javax.swing.JTable();
        pnlCenter2 = new javax.swing.JPanel();
        lblBuy = new javax.swing.JLabel();
        btnBuy = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuMain = new javax.swing.JMenu();
        itemTickets = new javax.swing.JMenuItem();
        itemLogin = new javax.swing.JMenuItem();
        itemRegister = new javax.swing.JMenuItem();
        itemExit = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CinemaHub");
        setBackground(new java.awt.Color(30, 42, 58));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent evt) {
                formWindowActivated(evt);
            }
        });

        pnlHeader.setBackground(new java.awt.Color(30, 42, 58));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(242, 177, 52));
        lblLogo.setText("CinemaHub");
        pnlHeader.add(lblLogo, java.awt.BorderLayout.WEST);

        pnlHeader2.setBackground(new java.awt.Color(30, 42, 58));

        lblGreeting.setForeground(new java.awt.Color(255, 255, 255));
        lblGreeting.setText("jLabel1");
        pnlHeader2.add(lblGreeting);

        lblPoints.setForeground(new java.awt.Color(255, 255, 255));
        lblPoints.setText("jLabel2");
        pnlHeader2.add(lblPoints);

        pnlHeader.add(pnlHeader2, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlLeft.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 8));
        pnlLeft.setPreferredSize(new java.awt.Dimension(250, 400));
        pnlLeft.setLayout(new java.awt.BorderLayout(8, 8));

        pnlLeft2.setLayout(new java.awt.GridLayout(4, 1));

        lblShow.setText("Показвай");
        pnlLeft2.add(lblShow);

        cmbShow.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbShow.addActionListener(this::cmbShowActionPerformed);
        pnlLeft2.add(cmbShow);

        lblGenre.setText("Жанр");
        pnlLeft2.add(lblGenre);

        cmbGenre.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbGenre.addActionListener(this::cmbGenreActionPerformed);
        pnlLeft2.add(cmbGenre);

        pnlLeft.add(pnlLeft2, java.awt.BorderLayout.NORTH);

        lstMovies.addListSelectionListener(this::lstMoviesValueChanged);
        jspMovies.setViewportView(lstMovies);

        pnlLeft.add(jspMovies, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        pnlCenter.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 8, 12, 8));
        pnlCenter.setLayout(new java.awt.BorderLayout(8, 8));

        pnlInfo.setLayout(new java.awt.BorderLayout(8, 8));

        lblPoster.setPreferredSize(new java.awt.Dimension(150, 224));
        pnlInfo.add(lblPoster, java.awt.BorderLayout.WEST);

        pnlText.setLayout(new java.awt.BorderLayout(0, 8));

        lblCountdown.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCountdown.setForeground(new java.awt.Color(30, 42, 58));
        pnlText.add(lblCountdown, java.awt.BorderLayout.SOUTH);

        txtDescription.setEditable(false);
        txtDescription.setColumns(20);
        txtDescription.setLineWrap(true);
        txtDescription.setRows(5);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setOpaque(false);
        jspDescription.setViewportView(txtDescription);

        pnlText.add(jspDescription, java.awt.BorderLayout.CENTER);

        pnlTop.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(30, 42, 58));
        lblTitle.setText("jLabel1");
        pnlTop.add(lblTitle);

        lblDetails.setForeground(new java.awt.Color(83, 83, 84));
        lblDetails.setText("jLabel2");
        pnlTop.add(lblDetails);

        pnlText.add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlInfo.add(pnlText, java.awt.BorderLayout.CENTER);

        pnlCenter.add(pnlInfo, java.awt.BorderLayout.NORTH);

        lblScreenings.setText("Прожекции");
        pnlCenter.add(lblScreenings, java.awt.BorderLayout.CENTER);

        tblScreenings.setModel(new javax.swing.table.DefaultTableModel(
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
        jspScreenings.setViewportView(tblScreenings);

        pnlCenter.add(jspScreenings, java.awt.BorderLayout.CENTER);

        pnlCenter2.setLayout(new java.awt.BorderLayout());

        lblBuy.setText("+10 точки за всеки билет");
        pnlCenter2.add(lblBuy, java.awt.BorderLayout.LINE_START);

        btnBuy.setBackground(new java.awt.Color(30, 42, 58));
        btnBuy.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBuy.setForeground(new java.awt.Color(242, 177, 52));
        btnBuy.setText("Купи билет...");
        btnBuy.setBorderPainted(false);
        btnBuy.setPreferredSize(new java.awt.Dimension(120, 36));
        btnBuy.addActionListener(this::btnBuyActionPerformed);
        pnlCenter2.add(btnBuy, java.awt.BorderLayout.LINE_END);

        pnlCenter.add(pnlCenter2, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlCenter, java.awt.BorderLayout.CENTER);

        lblStatus.setText("Няма избран филм.");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        menuMain.setText("Меню");

        itemTickets.setText("Моите билети");
        itemTickets.addActionListener(this::itemTicketsActionPerformed);
        menuMain.add(itemTickets);

        itemLogin.setText("Вход");
        itemLogin.addActionListener(this::itemLoginActionPerformed);
        menuMain.add(itemLogin);

        itemRegister.setText("Регистрация");
        itemRegister.addActionListener(this::itemRegisterActionPerformed);
        menuMain.add(itemRegister);

        itemExit.setText("Изход");
        itemExit.addActionListener(this::itemExitActionPerformed);
        menuMain.add(itemExit);

        jMenuBar1.add(menuMain);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lstMoviesValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_lstMoviesValueChanged
        Movie m = lstMovies.getSelectedValue();
        if (m == null) {
            lblPoster.setIcon(null);
            lblTitle.setText("");
            lblDetails.setText("");
            txtDescription.setText("");
            lblStatus.setText("Няма избран филм");
            loadScreenings(null);
            startCountdown(null);
            return;
        }
        lblPoster.setIcon(Images.poster(m.getPoster(), 150, 224));
        lblTitle.setText(m.getTitle());
        lblDetails.setText(String.format("%s · %d мин · %d+ · Премиера: %s",
                m.getGenre(), m.getDurationMin(), m.getAgeRating(), m.getPremiere()));
        txtDescription.setText(m.getDescription() == null ? "" : m.getDescription());
        lblStatus.setText("Избран филм: " + m.getTitle());
        loadScreenings(m);
        startCountdown(m);
    }//GEN-LAST:event_lstMoviesValueChanged

    private void cmbShowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbShowActionPerformed
        loadMovies();
    }//GEN-LAST:event_cmbShowActionPerformed

    private void cmbGenreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGenreActionPerformed
        loadMovies();
    }//GEN-LAST:event_cmbGenreActionPerformed

    private void btnBuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuyActionPerformed
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Влезте в профила си, за да купите билет",
                    "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (cmbShow.getSelectedIndex() == 1) {
            JOptionPane.showMessageDialog(this, "За филми от „Скоро в кино“ не могат да се купуват билети.",
                    "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int row = tblScreenings.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Изберете прожекция от таблицата.",
                    "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Screening s = screenings.get(row);
        boolean bought = BuyTicketDialog.show(this, db, user, s);
        if (bought) {
            loadScreenings(lstMovies.getSelectedValue());
            lblPoints.setText(user.getPoints() + " точки");
        }
    }//GEN-LAST:event_btnBuyActionPerformed

    private void itemTicketsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemTicketsActionPerformed
        new TicketsForm(db, user).setVisible(true);
    }//GEN-LAST:event_itemTicketsActionPerformed

    private void itemLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemLoginActionPerformed
        new LoginForm(db).setVisible(true);
        timer.stop();
        dispose();
    }//GEN-LAST:event_itemLoginActionPerformed

    private void itemRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemRegisterActionPerformed
        new LoginForm(db).setVisible(true);
        new RegisterForm(db).setVisible(true);
        timer.stop();
        dispose();
    }//GEN-LAST:event_itemRegisterActionPerformed

    private void itemExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemExitActionPerformed
        new LoginForm(db).setVisible(true);
        timer.stop();
        dispose();
    }//GEN-LAST:event_itemExitActionPerformed

    private void formWindowActivated(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowActivated
        if (user != null) {
            lblPoints.setText(user.getPoints() + " точки");
        }
    }//GEN-LAST:event_formWindowActivated

    public static void main(String args[]) {
        com.formdev.flatlaf.FlatLightLaf.setup();
        javax.swing.UIManager.put("Button.arc", 12);
        javax.swing.UIManager.put("Component.arc", 12);
        javax.swing.UIManager.put("TextComponent.arc", 12);
        try {
            Connect db = new Connect();
            new ClientForm(db, null).setVisible(true);
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(null, "Грешка с базата:\n" + ex.getMessage());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuy;
    private javax.swing.JComboBox<String> cmbGenre;
    private javax.swing.JComboBox<String> cmbShow;
    private javax.swing.JMenuItem itemExit;
    private javax.swing.JMenuItem itemLogin;
    private javax.swing.JMenuItem itemRegister;
    private javax.swing.JMenuItem itemTickets;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JScrollPane jspDescription;
    private javax.swing.JScrollPane jspMovies;
    private javax.swing.JScrollPane jspScreenings;
    private javax.swing.JLabel lblBuy;
    private javax.swing.JLabel lblCountdown;
    private javax.swing.JLabel lblDetails;
    private javax.swing.JLabel lblGenre;
    private javax.swing.JLabel lblGreeting;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPoints;
    private javax.swing.JLabel lblPoster;
    private javax.swing.JLabel lblScreenings;
    private javax.swing.JLabel lblShow;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JList<Movie> lstMovies;
    private javax.swing.JMenu menuMain;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlCenter2;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeader2;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlLeft2;
    private javax.swing.JPanel pnlText;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JTable tblScreenings;
    private javax.swing.JTextArea txtDescription;
    // End of variables declaration//GEN-END:variables
}
