package app;

import com.formdev.flatlaf.FlatLightLaf;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class LoginForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginForm.class.getName());

    private final Connect db;
    private final UserRepository userRepo;
    private int attempts = 0;

    public LoginForm(Connect db) {
        this.db = db;
        userRepo = new UserRepository(db);
        initComponents();
        setIconImage(Images.appIcon());

        lblLogo.setIcon(Images.load("logo.png", 56, 56));
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLogo = new javax.swing.JLabel();
        pnlFields = new javax.swing.JPanel();
        pnlUser = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        pnlPass = new javax.swing.JPanel();
        lblPass = new javax.swing.JLabel();
        pwdPass = new javax.swing.JPasswordField();
        pnlButtons = new javax.swing.JPanel();
        btnLogin = new javax.swing.JButton();
        pnlLinks = new javax.swing.JPanel();
        btnRegister = new javax.swing.JButton();
        btnGuest = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Вход - CinemaHub");
        setResizable(false);

        lblLogo.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setText("CinemaHub");
        lblLogo.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 4, 0));
        lblLogo.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblLogo.setIconTextGap(8);
        lblLogo.setIgnoreRepaint(true);
        lblLogo.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        getContentPane().add(lblLogo, java.awt.BorderLayout.PAGE_START);

        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 30, 12, 30));
        pnlFields.setLayout(new java.awt.GridLayout(2, 1, 0, 10));

        pnlUser.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblUser.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblUser.setText("Потребител");
        pnlUser.add(lblUser);

        txtUser.setColumns(24);
        pnlUser.add(txtUser);

        pnlFields.add(pnlUser);

        pnlPass.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblPass.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblPass.setText("Парола");
        pnlPass.add(lblPass);

        pwdPass.setColumns(24);
        pnlPass.add(pwdPass);

        pnlFields.add(pnlPass);

        getContentPane().add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlButtons.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 30, 20, 30));
        pnlButtons.setLayout(new java.awt.GridLayout(2, 1, 0, 8));

        btnLogin.setText("Вход");
        btnLogin.setPreferredSize(new java.awt.Dimension(150, 36));
        btnLogin.addActionListener(this::btnLoginActionPerformed);
        pnlButtons.add(btnLogin);

        pnlLinks.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        btnRegister.setText("Регистрация");
        btnRegister.setPreferredSize(new java.awt.Dimension(150, 34));
        pnlLinks.add(btnRegister);

        btnGuest.setText("Влез като гост");
        btnGuest.setPreferredSize(new java.awt.Dimension(150, 34));
        pnlLinks.add(btnGuest);

        pnlButtons.add(pnlLinks);

        getContentPane().add(pnlButtons, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        String username = txtUser.getText().trim();
        char[] password = pwdPass.getPassword();

        try {
            User user = userRepo.login(username, password);
            if (user != null) {
                if (user.isAdmin()) {
                    JOptionPane.showMessageDialog(this, "Добре дошли, администратор!");
                    // new AdminMoviesForm(db).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Добре дошли, " + user.getFullName() + "!");
                    // new ClientForm(db, user).setVisible(true);
                }
                //  dispose();
            } else {
                pwdPass.setText("");
                attempts++;
                if (attempts >= 3) {
                    JOptionPane.showMessageDialog(this, "Достъпът е блокиран.",
                            "Грешка", JOptionPane.ERROR_MESSAGE);
                    btnLogin.setEnabled(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Грешно име или парола. Остават опити: " + (3 - attempts),
                            "Грешка", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);

        }    }//GEN-LAST:event_btnLoginActionPerformed

    public static void main(String[] args) {
        FlatLightLaf.setup();
        java.awt.EventQueue.invokeLater(() -> {
            Path file = Path.of("cinemahub.db");
            if (!Files.exists(file)) {
                JOptionPane.showMessageDialog(null,
                        "Няма файл с база:\n" + file.toAbsolutePath(),
                        "Грешка при стартиране", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Connect db;
            try {
                db = new Connect();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null,
                        "Няма връзка с базата.\n" + ex.getMessage(),
                        "Грешка при стартиране", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Runtime.getRuntime().addShutdownHook(new Thread(() -> db.close()));
            new LoginForm(db).setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuest;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnRegister;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlLinks;
    private javax.swing.JPanel pnlPass;
    private javax.swing.JPanel pnlUser;
    private javax.swing.JPasswordField pwdPass;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
