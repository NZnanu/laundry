package view;

import java.awt.*;
import javax.swing.*;
import model.*;

public class LoginFrame extends JFrame {
    private JTextField txtEmail = new JTextField(20);
    private JPasswordField txtPass = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Login - Sistem Informasi Laundry");
        setSize(400, 290);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblJudul = new JLabel("LAUNDRY BERKAH", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(4, 1, 5, 5));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 35, 10, 35));
        panelForm.add(new JLabel("Email:"));
        panelForm.add(txtEmail);
        panelForm.add(new JLabel("Password:"));
        panelForm.add(txtPass);
        add(panelForm, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        JButton btnLogin = new JButton("Masuk");
        JButton btnDaftar = new JButton("Daftar Pelanggan");

        btnLogin.addActionListener(e -> prosesLogin());
        btnDaftar.addActionListener(e -> bukaDialogDaftar());

        panelTombol.add(btnLogin);
        panelTombol.add(btnDaftar);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void prosesLogin() {
        User user = User.login(txtEmail.getText(), new String(txtPass.getPassword()));
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Login Berhasil!\n" + user.getInfoAkses());
            dispose();
            if (user instanceof Admin) {
                new AdminFrame((Admin) user).setVisible(true);
            } else if (user instanceof Kasir) {
                new KasirFrame((Kasir) user).setVisible(true);
            } else {
                new PelangganFrame((Pelanggan) user).setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Email atau password salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bukaDialogDaftar() {
        JTextField fNama = new JTextField(), fEmail = new JTextField(), fHp = new JTextField(), fAlamat = new JTextField();
        JPasswordField fPass = new JPasswordField();
        Object[] form = {"Nama:", fNama, "Email:", fEmail, "Password:", fPass, "No HP:", fHp, "Alamat:", fAlamat};

        if (JOptionPane.showConfirmDialog(this, form, "Registrasi Pelanggan", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (Pelanggan.registrasi(fNama.getText(), fEmail.getText(), new String(fPass.getPassword()), fHp.getText(), fAlamat.getText())) {
                JOptionPane.showMessageDialog(this, "Registrasi berhasil! Silakan login.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal daftar (Email sudah terpakai).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}