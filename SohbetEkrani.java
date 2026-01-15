package uygulama;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SohbetEkrani extends JDialog {
    private JTextArea txtSohbetAlani;
    private JTextField txtMesajGiris;
    private int benId, oId, ilanId;

    public SohbetEkrani(JFrame ebeveyn, int ben, int o, int ilan, String baslik) {
        super(ebeveyn, "Sohbet: " + baslik, true);
        this.benId = ben;
        this.oId = o;
        this.ilanId = ilan;

        setSize(450, 550);
        setLocationRelativeTo(ebeveyn);
        getContentPane().setBackground(Tasarim.RENK_PANEL);

        txtSohbetAlani = new JTextArea();
        txtSohbetAlani.setBackground(Tasarim.RENK_SOHBET_BG);
        txtSohbetAlani.setForeground(Tasarim.RENK_YAZI);
        txtSohbetAlani.setFont(Tasarim.FONT_NORMAL);
        txtSohbetAlani.setEditable(false);

        txtMesajGiris = new JTextField();
        txtMesajGiris.setBackground(Tasarim.RENK_KUTU);
        txtMesajGiris.setForeground(Tasarim.RENK_YAZI);
        txtMesajGiris.setCaretColor(Color.WHITE);

        String[] hazirMesajlar = {"Hızlı Mesaj Seçiniz...", "Merhaba, bu ilan güncel mi?", "Nerede buldunuz?", "Teslim almak istiyorum.", "Teşekkürler."};
        JComboBox<String> cmbHazir = new JComboBox<>(hazirMesajlar);
        Tasarim.comboKutuDuzenle(cmbHazir);

        cmbHazir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(cmbHazir.getSelectedIndex() > 0) {
                    txtMesajGiris.setText((String) cmbHazir.getSelectedItem());
                }
            }
        });

        JButton btnGonder = new JButton("Gönder");
        btnGonder.setBackground(Tasarim.RENK_MAVI);
        btnGonder.setForeground(Color.WHITE);

        btnGonder.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mesajGonder(txtMesajGiris.getText());
            }
        });

        JScrollPane sp = new JScrollPane(txtSohbetAlani);
        sp.getViewport().setBackground(Tasarim.RENK_SOHBET_BG);
        sp.setBorder(null);

        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBackground(Tasarim.RENK_PANEL);
        altPanel.add(cmbHazir, BorderLayout.NORTH);

        JPanel girisPanel = new JPanel(new BorderLayout());
        girisPanel.setBackground(Tasarim.RENK_PANEL);
        girisPanel.add(txtMesajGiris, BorderLayout.CENTER);
        girisPanel.add(btnGonder, BorderLayout.EAST);

        altPanel.add(girisPanel, BorderLayout.CENTER);

        add(sp, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);

        mesajlariYukle();

        new Timer(2000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mesajlariYukle();
            }
        }).start();
    }

    private void mesajGonder(String mesaj) {
        try {
            Connection conn = Veritabani.baglantiKur();
            String sql = "INSERT INTO Mesajlar(gonderen_id, alici_id, ilan_id, mesaj) VALUES(?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, benId);
            ps.setInt(2, oId);
            ps.setInt(3, ilanId);
            ps.setString(4, mesaj);
            ps.executeUpdate();
            conn.close();

            txtMesajGiris.setText("");
            mesajlariYukle();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mesajlariYukle() {
        try {
            Connection conn = Veritabani.baglantiKur();
            String sql = "SELECT gonderen_id, mesaj FROM Mesajlar WHERE ilan_id=? ORDER BY tarih";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ilanId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                int gonderen = rs.getInt("gonderen_id");
                String metin = rs.getString("mesaj");

                if (gonderen == benId) {
                    sb.append("Ben: ").append(metin).append("\n\n");
                } else {
                    sb.append("O: ").append(metin).append("\n\n");
                }
            }
            conn.close();

            if (!txtSohbetAlani.getText().equals(sb.toString())) {
                txtSohbetAlani.setText(sb.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}