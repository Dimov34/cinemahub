package app;

import java.sql.SQLException;
import javax.swing.JOptionPane;

public class RegisterForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RegisterForm.class.getName());

    private final UserRepository userRepo;

    public RegisterForm(Connect db) {
        userRepo = new UserRepository(db);
        initComponents();
        setIconImage(Images.appIcon());
        getRootPane().setDefaultButton(btnSave);

        pack();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        pnlFields = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        pwdPass = new javax.swing.JPasswordField();
        lblPass2 = new javax.swing.JLabel();
        pwdPass2 = new javax.swing.JPasswordField();
        lblEmpty = new javax.swing.JLabel();
        chkTerms = new javax.swing.JCheckBox();
        pnlButtons = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Регистрация - CinemaHub");
        setResizable(false);

        lblTitle.setFont(lblTitle.getFont().deriveFont(lblTitle.getFont().getStyle() | java.awt.Font.BOLD, lblTitle.getFont().getSize()+5));
        lblTitle.setForeground(new java.awt.Color(30, 42, 58));
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Нов профил");
        lblTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 4, 0));
        getContentPane().add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 30, 12, 30));
        pnlFields.setLayout(new java.awt.GridLayout(6, 2, 10, 10));

        lblName.setForeground(new java.awt.Color(83, 84, 83));
        lblName.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblName.setText("Име и фамилия");
        pnlFields.add(lblName);

        txtName.setColumns(16);
        pnlFields.add(txtName);

        lblEmail.setForeground(new java.awt.Color(83, 84, 83));
        lblEmail.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblEmail.setText("Имейл");
        pnlFields.add(lblEmail);

        txtEmail.setColumns(16);
        pnlFields.add(txtEmail);

        lblUser.setForeground(new java.awt.Color(83, 84, 83));
        lblUser.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUser.setText("Логин");
        pnlFields.add(lblUser);

        txtUser.setColumns(16);
        pnlFields.add(txtUser);

        lblPass.setForeground(new java.awt.Color(83, 84, 83));
        lblPass.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblPass.setText("Парола");
        pnlFields.add(lblPass);

        pwdPass.setColumns(16);
        pnlFields.add(pwdPass);

        lblPass2.setForeground(new java.awt.Color(83, 84, 83));
        lblPass2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblPass2.setText("Повтори паролата");
        pnlFields.add(lblPass2);

        pwdPass2.setColumns(16);
        pnlFields.add(pwdPass2);

        lblEmpty.setForeground(new java.awt.Color(83, 84, 83));
        lblEmpty.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        pnlFields.add(lblEmpty);

        chkTerms.setForeground(new java.awt.Color(83, 83, 84));
        chkTerms.setText("Приемам общите условия");
        pnlFields.add(chkTerms);

        getContentPane().add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlButtons.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 30, 20, 30));
        pnlButtons.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        btnCancel.setForeground(new java.awt.Color(30, 42, 58));
        btnCancel.setText("Отказ");
        btnCancel.setPreferredSize(new java.awt.Dimension(150, 38));
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        pnlButtons.add(btnCancel);

        btnSave.setBackground(new java.awt.Color(30, 42, 58));
        btnSave.setFont(btnSave.getFont().deriveFont(btnSave.getFont().getStyle() | java.awt.Font.BOLD));
        btnSave.setForeground(new java.awt.Color(242, 177, 52));
        btnSave.setText("Регистрирай");
        btnSave.setBorderPainted(false);
        btnSave.setPreferredSize(new java.awt.Dimension(150, 38));
        btnSave.addActionListener(this::btnSaveActionPerformed);
        pnlButtons.add(btnSave);

        getContentPane().add(pnlButtons, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String username = txtUser.getText().trim();
        char[] pass = pwdPass.getPassword();
        char[] pass2 = pwdPass2.getPassword();

        if (name.isEmpty() || email.isEmpty() || username.isEmpty() || pass.length == 0) {
            JOptionPane.showMessageDialog(this, "Попълнете всички полета",
                    "Регистрация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Невалиден имейл",
                    "Регистрация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this, "Логинът трябва да е поне 3 символа",
                    "Регистрация", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.length < 4) {
            JOptionPane.showMessageDialog(this, "Паролата трябва да е поне 4 символа",
                    "Регистрация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!new String(pass).equals(new String(pass2))) {
            JOptionPane.showMessageDialog(this, "Паролите не съвпадат",
                    "Регистрация", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!chkTerms.isSelected()) {
            JOptionPane.showMessageDialog(this, "Трябва да приемете общите условия",
                    "Регистрация", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (userRepo.usernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Този логин вече е зает",
                        "Регистрация", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (userRepo.emailExists(email)) {
                JOptionPane.showMessageDialog(this, "Този имейл вече е регистриран",
                        "Регистрация", JOptionPane.WARNING_MESSAGE);
                return;
            }
            userRepo.insert(new User(name, email, username), pass);
            JOptionPane.showMessageDialog(this, "Регистрацията е успешна");
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка с базата:\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSaveActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JCheckBox chkTerms;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblEmpty;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblPass2;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPasswordField pwdPass;
    private javax.swing.JPasswordField pwdPass2;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
