package app;

import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ScreeningsForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ScreeningsForm.class.getName());

    private final ScreeningRepository screeningRepo;
    private final MovieRepository movieRepo;
    private final HallRepository hallRepo;
    private ArrayList<Hall> halls = new ArrayList<>();
    private ArrayList<Screening> screenings = new ArrayList<>();

    public ScreeningsForm(Connect db) {
        screeningRepo = new ScreeningRepository(db);
        movieRepo = new MovieRepository(db);
        hallRepo = new HallRepository(db);
        initComponents();
        setIconImage(Images.appIcon());
        loadStartData();
        pack();
        setLocationRelativeTo(null);
    }

    private void loadStartData() {
        try {
            halls = hallRepo.loadAll();
            cmbHallFilter.addItem("Всички");
            for (Hall h : halls) {
                cmbHallFilter.addItem(h.toString());
                cmbHall.addItem(h);
            }
            for (Movie m : movieRepo.loadAll()) {
                cmbMovie.addItem(m);
            }
            txtDate.setText(screeningRepo.nextDate());
            loadTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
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
            return year >= 2000 && month >= 1 && month <= 12 && day >= 1 && day <= 31 && text.equals(String.format("%04d-%02d-%02d", year, month, day));
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private void loadTable() {
        String date = txtDate.getText().trim();
        if (!isValidDate(date)) {
            JOptionPane.showMessageDialog(this, "Въведете дата във формат гггг-мм-дд.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int hallId = 0;
        int index = cmbHallFilter.getSelectedIndex();
        if (index > 0) {
            hallId = halls.get(index - 1).getId();
        }
        DefaultTableModel model = (DefaultTableModel) tblScreenings.getModel();
        model.setRowCount(0);
        try {
            screenings = screeningRepo.loadByDate(date, hallId);
            for (Screening s : screenings) {
                model.addRow(s.getProperties());
            }
            lblCount.setText("Прожекции: " + screenings.size());
            clearFields();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int toMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    private String toTime(int minutes) {
        return String.format("%02d:%02d", (minutes / 60) % 24, minutes % 60);
    }

    private void clearFields() {
        txtFormDate.setText("");
        txtTime.setText("");
        txtPrice.setText("");
        if (cmbMovie.getItemCount() > 0) {
            cmbMovie.setSelectedIndex(0);
        }
        if (cmbHall.getItemCount() > 0) {
            cmbHall.setSelectedIndex(0);
        }
        tblScreenings.clearSelection();
        lblStatus.setText("Няма избрана прожекция");
    }

    private void showSelected() {
        int row = tblScreenings.getSelectedRow();
        if (row == -1) {
            return;
        }
        Screening s = screenings.get(row);
        txtFormDate.setText(s.getDate());
        txtTime.setText(s.getTime());
        txtPrice.setText(String.valueOf(s.getPrice()));
        int duration = 0;
        for (int i = 0; i < cmbMovie.getItemCount(); i++) {
            Movie m = cmbMovie.getItemAt(i);
            if (m.getId() == s.getMovieId()) {
                cmbMovie.setSelectedIndex(i);
                duration = m.getDurationMin();
            }
        }
        for (int i = 0; i < cmbHall.getItemCount(); i++) {
            if (cmbHall.getItemAt(i).getId() == s.getHallId()) {
                cmbHall.setSelectedIndex(i);
            }
        }
        int start = toMinutes(s.getTime());
        lblStatus.setText("Избрана прожекция: " + s.getId() + " · " + s.getMovieTitle()
                + " · " + s.getTime() + "–" + toTime(start + duration));

    }

    private boolean isValidTime(String text) {
        String[] parts = text.split(":");
        if (parts.length != 2 || parts[0].length() != 2 || parts[1].length() != 2) {
            return false;
        }
        try {
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59
                    && text.equals(String.format("%02d:%02d", hour, minute));
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private int durationOf(int movieId) {
        for (int i = 0; i < cmbMovie.getItemCount(); i++) {
            Movie m = cmbMovie.getItemAt(i);
            if (m.getId() == movieId) {
                return m.getDurationMin();
            }
        }
        return 0;
    }

    private Screening readFields() {
        Movie movie = (Movie) cmbMovie.getSelectedItem();
        Hall hall = (Hall) cmbHall.getSelectedItem();
        if (movie == null || hall == null) {
            JOptionPane.showMessageDialog(this, "Няма избран филм или зала.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String date = txtFormDate.getText().trim();
        if (!isValidDate(date)) {
            JOptionPane.showMessageDialog(this, "Въведете дата във формат гггг-мм-дд.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String time = txtTime.getText().trim();
        if (!isValidTime(time)) {
            JOptionPane.showMessageDialog(this, "Въведете час във формат чч:мм.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        double price;
        try {
            price = Double.parseDouble(txtPrice.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Цената трябва да е число, например 9.90.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (Double.isNaN(price) || price <= 0 || price > 1000) {
            JOptionPane.showMessageDialog(this, "Цената трябва да е над 0 и до 1000.",
                    "Грешка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Screening(movie.getId(), hall.getId(), date, time, price);
    }

    private void showBusyMessage(Screening busy) {
        String end = toTime(toMinutes(busy.getTime()) + durationOf(busy.getMovieId()));
        JOptionPane.showMessageDialog(this, busy.getHallName() + " е заета от " + busy.getTime()
                + " до " + end + " („" + busy.getMovieTitle() + "“).\nИзберете друг час или зала.",
                "Залата е заета", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFields = new javax.swing.JPanel();
        lblMovie = new javax.swing.JLabel();
        cmbMovie = new javax.swing.JComboBox<>();
        lblHall = new javax.swing.JLabel();
        cmbHall = new javax.swing.JComboBox<>();
        lblFormDate = new javax.swing.JLabel();
        txtFormDate = new javax.swing.JTextField();
        lblTime = new javax.swing.JLabel();
        txtTime = new javax.swing.JTextField();
        lblPrice = new javax.swing.JLabel();
        txtPrice = new javax.swing.JTextField();
        pnlTop = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlFilter = new javax.swing.JPanel();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        lblHallFilter = new javax.swing.JLabel();
        cmbHallFilter = new javax.swing.JComboBox<>();
        btnShow = new javax.swing.JButton();
        lblCount = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblScreenings = new javax.swing.JTable();
        pnlBottom = new javax.swing.JPanel();
        pnlButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();

        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 20));
        pnlFields.setPreferredSize(new java.awt.Dimension(320, 220));
        pnlFields.setLayout(new java.awt.GridLayout(5, 2, 8, 12));

        lblMovie.setForeground(new java.awt.Color(83, 83, 84));
        lblMovie.setText("Филм:");
        pnlFields.add(lblMovie);
        pnlFields.add(cmbMovie);

        lblHall.setForeground(new java.awt.Color(83, 83, 84));
        lblHall.setText("Зала:");
        pnlFields.add(lblHall);
        pnlFields.add(cmbHall);

        lblFormDate.setForeground(new java.awt.Color(83, 83, 84));
        lblFormDate.setText("Дата:");
        pnlFields.add(lblFormDate);
        pnlFields.add(txtFormDate);

        lblTime.setForeground(new java.awt.Color(83, 83, 84));
        lblTime.setText("Час (чч:мм):");
        pnlFields.add(lblTime);
        pnlFields.add(txtTime);

        lblPrice.setForeground(new java.awt.Color(83, 83, 84));
        lblPrice.setText("Цена (€):");
        pnlFields.add(lblPrice);
        pnlFields.add(txtPrice);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Прожекции - CinemaHub");

        pnlTop.setLayout(new java.awt.BorderLayout());

        lblTitle.setFont(lblTitle.getFont().deriveFont(lblTitle.getFont().getStyle() | java.awt.Font.BOLD, lblTitle.getFont().getSize()+5));
        lblTitle.setForeground(new java.awt.Color(30, 42, 58));
        lblTitle.setText("Прожекции");
        lblTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 8, 20));
        pnlTop.add(lblTitle, java.awt.BorderLayout.PAGE_START);

        pnlFilter.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 8, 20));
        pnlFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));

        lblDate.setForeground(new java.awt.Color(83, 83, 84));
        lblDate.setText("Дата (гггг-мм-дд):");
        pnlFilter.add(lblDate);

        txtDate.setColumns(10);
        pnlFilter.add(txtDate);

        lblHallFilter.setForeground(new java.awt.Color(83, 83, 84));
        lblHallFilter.setText("Зала:");
        pnlFilter.add(lblHallFilter);

        cmbHallFilter.setPreferredSize(new java.awt.Dimension(160, 28));
        pnlFilter.add(cmbHallFilter);

        btnShow.setBackground(new java.awt.Color(0, 0, 153));
        btnShow.setForeground(new java.awt.Color(255, 255, 255));
        btnShow.setText("Покажи");
        btnShow.setPreferredSize(new java.awt.Dimension(120, 36));
        btnShow.addActionListener(this::btnShowActionPerformed);
        pnlFilter.add(btnShow);

        lblCount.setText("Прожекции: 0");
        pnlFilter.add(lblCount);

        pnlTop.add(pnlFilter, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlTop, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setPreferredSize(new java.awt.Dimension(640, 260));

        tblScreenings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Филм", "Зала", "Дата", "Час", "Цена", "Продадени"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblScreenings.setRowHeight(28);
        tblScreenings.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblScreenings.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblScreeningsMouseClicked(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblScreeningsMouseReleased(evt);
            }
        });
        tblScreenings.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblScreeningsKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(tblScreenings);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pnlBottom.setLayout(new java.awt.BorderLayout());

        pnlButtons.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 20, 0, 20));
        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 5));

        btnAdd.setBackground(new java.awt.Color(30, 42, 58));
        btnAdd.setFont(btnAdd.getFont().deriveFont(btnAdd.getFont().getStyle() | java.awt.Font.BOLD));
        btnAdd.setForeground(new java.awt.Color(242, 177, 52));
        btnAdd.setText("Добави");
        btnAdd.setBorderPainted(false);
        btnAdd.setPreferredSize(new java.awt.Dimension(120, 36));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        pnlButtons.add(btnAdd);

        btnEdit.setForeground(new java.awt.Color(30, 42, 58));
        btnEdit.setText("Промени");
        btnEdit.setPreferredSize(new java.awt.Dimension(120, 36));
        btnEdit.addActionListener(this::btnEditActionPerformed);
        pnlButtons.add(btnEdit);

        btnDelete.setForeground(new java.awt.Color(30, 42, 58));
        btnDelete.setText("Изтрий");
        btnDelete.setPreferredSize(new java.awt.Dimension(120, 36));
        btnDelete.addActionListener(this::btnDeleteActionPerformed);
        pnlButtons.add(btnDelete);

        pnlBottom.add(pnlButtons, java.awt.BorderLayout.PAGE_START);

        lblStatus.setText("Няма избрана прожекция");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 20, 8, 20));
        pnlBottom.add(lblStatus, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlBottom, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnShowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowActionPerformed
        loadTable();
    }//GEN-LAST:event_btnShowActionPerformed

    private void tblScreeningsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblScreeningsMouseClicked
        showSelected();
    }//GEN-LAST:event_tblScreeningsMouseClicked

    private void tblScreeningsMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblScreeningsMouseReleased
        showSelected();
    }//GEN-LAST:event_tblScreeningsMouseReleased

    private void tblScreeningsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblScreeningsKeyReleased
        showSelected();
    }//GEN-LAST:event_tblScreeningsKeyReleased

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        clearFields();
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, pnlFields, "Нова прожекция",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            Screening s = readFields();
            if (s == null) {
                continue;
            }
            try {
                Screening busy = screeningRepo.findConflict(s.getHallId(), s.getDate(), s.getTime(),
                        durationOf(s.getMovieId()), 0);
                if (busy != null) {
                    showBusyMessage(busy);
                    continue;
                }
                screeningRepo.insert(s);
                txtDate.setText(s.getDate());
                cmbHallFilter.setSelectedIndex(0);
                loadTable();
                JOptionPane.showMessageDialog(this, "Прожекцията е добавена.");
                return;
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                        "Грешка", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        int row = tblScreenings.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Изберете прожекция от таблицата.",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Screening old = screenings.get(row);
        showSelected();
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, pnlFields, "Промени прожекция",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            Screening s = readFields();
            if (s == null) {
                continue;
            }
            s.setId(old.getId());
            try {
                if (screeningRepo.hasTickets(old.getId())
                        && (s.getMovieId() != old.getMovieId() || s.getHallId() != old.getHallId())) {
                    JOptionPane.showMessageDialog(this,
                            "Има продадени билети - филмът и залата не могат да се сменят.",
                            "Внимание", JOptionPane.WARNING_MESSAGE);
                    continue;
                }
                Screening busy = screeningRepo.findConflict(s.getHallId(), s.getDate(), s.getTime(),
                        durationOf(s.getMovieId()), old.getId());
                if (busy != null) {
                    showBusyMessage(busy);
                    continue;
                }
                screeningRepo.update(s);
                txtDate.setText(s.getDate());
                cmbHallFilter.setSelectedIndex(0);
                loadTable();
                JOptionPane.showMessageDialog(this, "Прожекцията е променена.");
                return;
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                        "Грешка", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int row = tblScreenings.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Изберете прожекция от таблицата.",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Screening s = screenings.get(row);
        Object[] options = {"Да", "Не"};
        int answer = JOptionPane.showOptionDialog(this,
                "Сигурни ли сте, че искате да изтриете прожекцията на „" + s.getMovieTitle()
                + "“ на " + s.getDate() + " в " + s.getTime() + "?",
                "Изтриване", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[1]);
        if (answer != 0) {
            return;
        }
        try {
            if (screeningRepo.hasTickets(s.getId())) {
                JOptionPane.showMessageDialog(this,
                        "Има продадени билети - прожекцията не може да се изтрие.",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
                return;
            }
            screeningRepo.delete(s.getId());
            loadTable();
            JOptionPane.showMessageDialog(this, "Прожекцията е изтрита.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    public static void main(String[] args) {
        com.formdev.flatlaf.FlatLightLaf.setup();
        javax.swing.UIManager.put("Button.arc", 12);
        javax.swing.UIManager.put("Component.arc", 12);
        javax.swing.UIManager.put("TextComponent.arc", 12);
        java.awt.EventQueue.invokeLater(() -> {
            try {
                new ScreeningsForm(new Connect()).setVisible(true);
            } catch (java.sql.SQLException ex) {
                javax.swing.JOptionPane.showMessageDialog(null, "Няма връзка с базата.\n" + ex.getMessage());
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnShow;
    private javax.swing.JComboBox<Hall> cmbHall;
    private javax.swing.JComboBox<String> cmbHallFilter;
    private javax.swing.JComboBox<Movie> cmbMovie;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblFormDate;
    private javax.swing.JLabel lblHall;
    private javax.swing.JLabel lblHallFilter;
    private javax.swing.JLabel lblMovie;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTime;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JTable tblScreenings;
    private javax.swing.JTextField txtDate;
    private javax.swing.JTextField txtFormDate;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtTime;
    // End of variables declaration//GEN-END:variables
}
