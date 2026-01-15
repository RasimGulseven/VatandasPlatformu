package uygulama;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Pattern;

public class KayipEsyaMain extends JFrame {

    private final String CONFIG_FILE = "user.properties";

    private int aktifKullaniciId = -1;
    private String aktifKullaniciRol = "user";
    private String secilenKategori = "ESYA";

    private JPanel mainPanel;
    private CardLayout cardLayout;
    private Map<String, String[]> sehirlerVeIlceler;

    private JTextField txtGirisTC;
    private JPasswordField txtGirisSifre;
    private JCheckBox chkBeniHatirla;

    public KayipEsyaMain() {
        Tasarim.temaAyarlariniYap();
        sehirleriDoldur();

        setTitle("Vatandaş Platformu");
        setSize(1250, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tasarim.RENK_ARKA_PLAN);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(Tasarim.RENK_ARKA_PLAN);

        mainPanel.add(girisEkraniOlustur(), "Login");
        mainPanel.add(kayitEkraniOlustur(), "Register");

        add(mainPanel);
        ayarlariYukle();
    }

    private void sehirleriDoldur() {
        sehirlerVeIlceler = new TreeMap<>();
        sehirlerVeIlceler.put("Adana", new String[]{"Seyhan", "Çukurova", "Yüreğir", "Sarıçam", "Ceyhan"});
        sehirlerVeIlceler.put("Ankara", new String[]{"Çankaya", "Keçiören", "Yenimahalle", "Mamak", "Etimesgut", "Sincan"});
        sehirlerVeIlceler.put("İstanbul", new String[]{"Kadıköy", "Beşiktaş", "Üsküdar", "Şişli", "Fatih", "Maltepe"});
        sehirlerVeIlceler.put("İzmir", new String[]{"Konak", "Karşıyaka", "Bornova", "Buca"});
    }

    // --- GİRİŞ EKRANI ---
    private JPanel girisEkraniOlustur() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tasarim.RENK_ARKA_PLAN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel ikonPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight()) - 20;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g2d.setColor(Tasarim.RENK_KUTU);
                g2d.fillOval(x, y, size, size);
                g2d.setColor(Tasarim.RENK_ARKA_PLAN);
                int kafaBoyutu = size / 3;
                g2d.fillOval(x + (size - kafaBoyutu) / 2, y + size / 5, kafaBoyutu, kafaBoyutu);
                int govdeGenislik = size * 2 / 3;
                int govdeYukseklik = size / 2;
                g2d.fillArc(x + (size - govdeGenislik) / 2, y + size / 2, govdeGenislik, govdeYukseklik, 0, 180);
            }
        };
        ikonPanel.setPreferredSize(new Dimension(160, 160));
        ikonPanel.setBackground(Tasarim.RENK_ARKA_PLAN);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridheight = 6;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(ikonPanel, gbc);

        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblBaslik = new JLabel("Vatandaş Girişi");
        lblBaslik.setFont(Tasarim.FONT_BASLIK);
        lblBaslik.setForeground(Tasarim.RENK_YAZI);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblBaslik, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        panel.add(Tasarim.etiketOlustur("TC Kimlik No:"), gbc);

        txtGirisTC = Tasarim.textKutusuOlustur(15);
        gbc.gridx = 2;
        panel.add(txtGirisTC, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(Tasarim.etiketOlustur("Şifre:"), gbc);

        txtGirisSifre = Tasarim.sifreKutusuOlustur(15);
        gbc.gridx = 2;
        panel.add(txtGirisSifre, gbc);

        JCheckBox chkSifreGoster = new JCheckBox("Şifreyi Göster");
        chkSifreGoster.setBackground(Tasarim.RENK_ARKA_PLAN);
        chkSifreGoster.setForeground(Tasarim.RENK_YAZI);

        chkSifreGoster.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    txtGirisSifre.setEchoChar((char) 0);
                } else {
                    txtGirisSifre.setEchoChar('●');
                }
            }
        });
        gbc.gridx = 2; gbc.gridy = 3;
        panel.add(chkSifreGoster, gbc);

        chkBeniHatirla = new JCheckBox("Beni Hatırla");
        chkBeniHatirla.setBackground(Tasarim.RENK_ARKA_PLAN);
        chkBeniHatirla.setForeground(Tasarim.RENK_YAZI);
        chkBeniHatirla.setFont(Tasarim.FONT_NORMAL);
        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(chkBeniHatirla, gbc);

        Tasarim.OzelButon btnGiris = new Tasarim.OzelButon("Giriş Yap", Tasarim.RENK_BTN_MAVI);
        Tasarim.OzelButon btnKayitOl = new Tasarim.OzelButon("Kayıt Ol", Tasarim.RENK_MAVI);
        btnKayitOl.setPreferredSize(new Dimension(100, 35));

        JPanel pnlButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlButonlar.setBackground(Tasarim.RENK_ARKA_PLAN);
        pnlButonlar.add(btnGiris);
        pnlButonlar.add(btnKayitOl);

        gbc.gridx = 1; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(pnlButonlar, gbc);

        btnGiris.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String tc = txtGirisTC.getText();
                String sifre = new String(txtGirisSifre.getPassword());

                if (girisKontrol(tc, sifre)) {
                    tercihleriKaydet(chkBeniHatirla.isSelected(), tc, sifre);
                    mainPanel.add(secimEkraniOlustur(), "Selection");
                    cardLayout.show(mainPanel, "Selection");
                } else {
                    JOptionPane.showMessageDialog(KayipEsyaMain.this, "Hatalı TC veya Şifre!", "Giriş Hatası", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnKayitOl.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "Register");
            }
        });

        return panel;
    }

    // --- KAYIT EKRANI ---
    private JPanel kayitEkraniOlustur() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tasarim.RENK_ARKA_PLAN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel lblBaslik = new JLabel("Yeni Kayıt");
        lblBaslik.setFont(Tasarim.FONT_BASLIK);
        lblBaslik.setForeground(Tasarim.RENK_YAZI);

        JTextField txtAd = Tasarim.textKutusuOlustur(15);
        JTextField txtSoyad = Tasarim.textKutusuOlustur(15);
        JTextField txtTC = Tasarim.textKutusuOlustur(15);
        JTextField txtSeriNo = Tasarim.textKutusuOlustur(15);
        JTextField txtEposta = Tasarim.textKutusuOlustur(15);
        JTextField txtTel = Tasarim.textKutusuOlustur(15);
        JPasswordField txtSifre = Tasarim.sifreKutusuOlustur(15);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblBaslik, gbc);

        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;

        formSatiriEkle(panel, gbc, 1, "Ad:", txtAd);
        formSatiriEkle(panel, gbc, 2, "Soyad:", txtSoyad);
        formSatiriEkle(panel, gbc, 3, "TC Kimlik No:", txtTC);
        formSatiriEkle(panel, gbc, 4, "Kimlik Seri No:", txtSeriNo);
        formSatiriEkle(panel, gbc, 5, "E-Posta:", txtEposta);
        formSatiriEkle(panel, gbc, 6, "Telefon:", txtTel);
        formSatiriEkle(panel, gbc, 7, "Şifre Belirle:", txtSifre);

        gbc.gridx = 1; gbc.gridy = 8;
        panel.add(new JLabel("<html><font size='3' color='#AAAAAA'>* Min 8 karakter, Güçlü Şifre.</font></html>"), gbc);

        JPanel pnlButon = new JPanel(new FlowLayout());
        pnlButon.setBackground(Tasarim.RENK_ARKA_PLAN);

        Tasarim.OzelButon btnKaydet = new Tasarim.OzelButon("Kaydet", Tasarim.RENK_YESIL);
        Tasarim.OzelButon btnGeri = new Tasarim.OzelButon("Geri", Tasarim.RENK_MAVI);

        pnlButon.add(btnKaydet);
        pnlButon.add(btnGeri);

        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(pnlButon, gbc);

        btnKaydet.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String parola = new String(txtSifre.getPassword());
                if (!sifreGucluMu(parola)) {
                    JOptionPane.showMessageDialog(null, "Şifre yeterince güçlü değil!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (kullaniciKaydet(txtTC.getText(), txtSeriNo.getText(), txtAd.getText(), txtSoyad.getText(), txtTel.getText(), txtEposta.getText(), parola)) {
                    JOptionPane.showMessageDialog(null, "Kayıt Başarılı! Giriş yapabilirsiniz.");
                    cardLayout.show(mainPanel, "Login");
                }
            }
        });

        btnGeri.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "Login");
            }
        });

        return panel;
    }

    // --- SEÇİM EKRANI (İSİM DÜZELTİLDİ: EVCİL HAYVAN) ---
    private JPanel secimEkraniOlustur() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tasarim.RENK_ARKA_PLAN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel lblHosgeldin = new JLabel("Lütfen Bir Modül Seçin");
        lblHosgeldin.setFont(Tasarim.FONT_BASLIK);
        lblHosgeldin.setForeground(Tasarim.RENK_YAZI);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblHosgeldin, gbc);

        JPanel kartEsya = kartOlustur("KAYIP ESYA", "Kayıp veya bulunan eşyaları bildirin.");
        kartEsya.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                secilenKategori = "ESYA";
                mainPanel.add(anaEkranOlustur(), "Dashboard");
                cardLayout.show(mainPanel, "Dashboard");
            }
        });

        // --- DEĞİŞİKLİK BURADA: İSİM "EVCİL HAYVAN" OLDU ---
        JPanel kartHayvan = kartOlustur("EVCİL HAYVAN", "Kayıp hayvanları bulun veya sahiplendirin.");
        kartHayvan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                secilenKategori = "HAYVAN";
                mainPanel.add(anaEkranOlustur(), "Dashboard");
                cardLayout.show(mainPanel, "Dashboard");
            }
        });

        gbc.gridwidth = 1; gbc.gridy = 1;
        gbc.gridx = 0; panel.add(kartEsya, gbc);
        gbc.gridx = 1; panel.add(kartHayvan, gbc);

        Tasarim.OzelButon btnCikis = new Tasarim.OzelButon("Çıkış Yap", Tasarim.RENK_KIRMIZI);
        btnCikis.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aktifKullaniciId = -1;
                cardLayout.show(mainPanel, "Login");
            }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(btnCikis, gbc);

        return panel;
    }

    private JPanel kartOlustur(String baslik, String aciklama) {
        JPanel kart = new JPanel(new BorderLayout());
        kart.setPreferredSize(new Dimension(300, 180));
        kart.setBackground(Tasarim.RENK_KUTU);
        kart.setBorder(BorderFactory.createLineBorder(Tasarim.RENK_KENARLIK, 2));
        kart.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblBaslik = new JLabel(baslik, SwingConstants.CENTER);
        lblBaslik.setFont(Tasarim.FONT_KART);
        lblBaslik.setForeground(Tasarim.RENK_MAVI);
        lblBaslik.setBorder(new EmptyBorder(20, 10, 10, 10));

        JTextArea txtAciklama = new JTextArea(aciklama);
        txtAciklama.setFont(Tasarim.FONT_NORMAL);
        txtAciklama.setForeground(Color.GRAY);
        txtAciklama.setBackground(Tasarim.RENK_KUTU);
        txtAciklama.setWrapStyleWord(true);
        txtAciklama.setLineWrap(true);
        txtAciklama.setEditable(false);
        txtAciklama.setBorder(new EmptyBorder(10, 20, 20, 20));

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(txtAciklama, BorderLayout.CENTER);

        kart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                kart.setBackground(Tasarim.RENK_HOVER);
                txtAciklama.setBackground(Tasarim.RENK_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                kart.setBackground(Tasarim.RENK_KUTU);
                txtAciklama.setBackground(Tasarim.RENK_KUTU);
            }
        });
        return kart;
    }

    // --- ANA EKRAN ---
    private JPanel anaEkranOlustur() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tasarim.RENK_ARKA_PLAN);

        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBackground(Tasarim.RENK_ARKA_PLAN);
        ustPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tasarim.RENK_KENARLIK));

        // --- DEĞİŞİKLİK BURADA: LİSTE BAŞLIĞI DA GÜNCELLENDİ ---
        String modYazisi = secilenKategori.equals("ESYA") ? " | KAYIP EŞYA LİSTESİ" : " | EVCİL HAYVAN LİSTESİ";
        JLabel lblMod = new JLabel(modYazisi);
        lblMod.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblMod.setForeground(secilenKategori.equals("ESYA") ? Tasarim.RENK_BTN_MAVI : Tasarim.RENK_YESIL);

        JPanel solPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        solPanel.setBackground(Tasarim.RENK_ARKA_PLAN);
        solPanel.add(lblMod);

        JComboBox<String> cmbSehir = new JComboBox<>();
        Tasarim.comboKutuDuzenle(cmbSehir);

        cmbSehir.addItem("Tümü");
        for (String s : sehirlerVeIlceler.keySet()) {
            cmbSehir.addItem(s);
        }

        JComboBox<String> cmbIlce = new JComboBox<>();
        Tasarim.comboKutuDuzenle(cmbIlce);

        cmbSehir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ilceleriGuncelle((String) cmbSehir.getSelectedItem(), cmbIlce, true);
            }
        });

        ilceleriGuncelle((String)cmbSehir.getSelectedItem(), cmbIlce, true);

        Tasarim.OzelButon btnListele = new Tasarim.OzelButon("Listele", Tasarim.RENK_MAVI);
        btnListele.setPreferredSize(new Dimension(90, 35));

        JTextField txtArama = Tasarim.textKutusuOlustur(10);
        Tasarim.OzelButon btnAra = new Tasarim.OzelButon("İsimle Ara", Tasarim.RENK_BTN_MAVI);
        btnAra.setPreferredSize(new Dimension(100, 35));

        solPanel.add(Tasarim.etiketOlustur("Şehir:")); solPanel.add(cmbSehir);
        solPanel.add(Tasarim.etiketOlustur("İlçe:")); solPanel.add(cmbIlce);
        solPanel.add(btnListele);
        solPanel.add(Tasarim.etiketOlustur("|"));
        solPanel.add(txtArama); solPanel.add(btnAra);

        JPanel sagPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        sagPanel.setBackground(Tasarim.RENK_ARKA_PLAN);

        Tasarim.OzelButon btnMesajlar = new Tasarim.OzelButon("Mesajlarım", new Color(255, 140, 0));
        btnMesajlar.setPreferredSize(new Dimension(110, 35));
        sagPanel.add(btnMesajlar);

        if (aktifKullaniciRol.equals("admin")) {
            Tasarim.OzelButon btnYonetim = new Tasarim.OzelButon("Kullanıcıları Yönet", Tasarim.RENK_MOR);
            btnYonetim.setPreferredSize(new Dimension(150, 35));
            btnYonetim.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    kullaniciYonetimEkraniAc();
                }
            });
            sagPanel.add(btnYonetim);
        }

        Tasarim.OzelButon btnAyarlar = new Tasarim.OzelButon("Ayarlar", new Color(108, 117, 125));
        btnAyarlar.setPreferredSize(new Dimension(90, 35));

        Tasarim.OzelButon btnGeri = new Tasarim.OzelButon("Ana Menü", Tasarim.RENK_KIRMIZI);
        btnGeri.setPreferredSize(new Dimension(100, 35));

        sagPanel.add(btnAyarlar);
        sagPanel.add(btnGeri);

        ustPanel.add(solPanel, BorderLayout.WEST);
        ustPanel.add(sagPanel, BorderLayout.EAST);

        String sutun1 = secilenKategori.equals("ESYA") ? "Eşya Adı" : "Hayvan Türü/Adı";
        String sutun4 = secilenKategori.equals("ESYA") ? "Bölge" : "Durum / Bölge";
        String[] kolonlar = {sutun1, "Açıklama", "Şehir", sutun4, "Tarih", "İşlem", "sahip_id", "ilan_id"};

        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tablo = new JTable(model);
        tablo.setFont(Tasarim.FONT_NORMAL);
        tablo.setRowHeight(35);
        tablo.setBackground(Tasarim.RENK_ARKA_PLAN);
        tablo.setForeground(Tasarim.RENK_YAZI);
        tablo.setGridColor(Tasarim.RENK_KENARLIK);
        tablo.setFillsViewportHeight(true);

        JTableHeader baslik = tablo.getTableHeader();
        baslik.setBackground(Tasarim.RENK_BASLIK);
        baslik.setForeground(Tasarim.RENK_YAZI);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        baslik.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tasarim.RENK_KENARLIK));

        TableColumnModel tcm = tablo.getColumnModel();
        tcm.removeColumn(tcm.getColumn(6));
        tcm.removeColumn(tcm.getColumn(6));

        tablo.getColumn("İşlem").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String btnText = (String) value;
                setHorizontalAlignment(CENTER);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                c.setForeground(Color.WHITE);
                if (btnText.contains("SİL")) {
                    c.setBackground(Tasarim.RENK_KIRMIZI);
                } else {
                    c.setBackground(Tasarim.RENK_MAVI);
                }
                return c;
            }
        });

        tablo.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int col = tablo.columnAtPoint(e.getPoint());
                int row = tablo.rowAtPoint(e.getPoint());
                if (col == 5 && row >= 0) {
                    int sahipId = Integer.parseInt(model.getValueAt(row, 6).toString());
                    int ilanId = Integer.parseInt(model.getValueAt(row, 7).toString());
                    String esyaAdi = model.getValueAt(row, 0).toString();

                    if (sahipId == aktifKullaniciId || aktifKullaniciRol.equals("admin")) {
                        int onay = JOptionPane.showConfirmDialog(null, "Silmek istediğine emin misin?", "Onay", JOptionPane.YES_NO_OPTION);
                        if (onay == JOptionPane.YES_OPTION) {
                            ilanSil(ilanId);
                            listeyiYenile(model, null, null, null);
                        }
                    } else {
                        SohbetEkrani sohbet = new SohbetEkrani(KayipEsyaMain.this, aktifKullaniciId, sahipId, ilanId, esyaAdi);
                        sohbet.setVisible(true);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablo);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Tasarim.RENK_ARKA_PLAN);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        altPanel.setBackground(Tasarim.RENK_ARKA_PLAN);
        String btnMetni = secilenKategori.equals("ESYA") ? "+ YENİ KAYIP EŞYA BİLDİR" : "+ YENİ HAYVAN İLANI";
        Tasarim.OzelButon btnEkle = new Tasarim.OzelButon(btnMetni, Tasarim.RENK_YESIL);
        btnEkle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnEkle.setPreferredSize(new Dimension(280, 45));
        altPanel.add(btnEkle);

        panel.add(ustPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(altPanel, BorderLayout.SOUTH);

        listeyiYenile(model, (String) cmbSehir.getSelectedItem(), (String) cmbIlce.getSelectedItem(), null);

        btnListele.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listeyiYenile(model, (String) cmbSehir.getSelectedItem(), (String) cmbIlce.getSelectedItem(), null);
            }
        });

        btnAra.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listeyiYenile(model, null, null, txtArama.getText());
            }
        });

        btnMesajlar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gelenKutusuAc();
            }
        });

        btnEkle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eklemePenceresiAc((String) cmbSehir.getSelectedItem());
            }
        });

        btnAyarlar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ayarlarPenceresiAc();
            }
        });

        btnGeri.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "Selection");
            }
        });

        return panel;
    }

    private void listeyiYenile(DefaultTableModel model, String sehir, String bolge, String arama) {
        model.setRowCount(0);
        String sql;

        if ("Tümü".equals(sehir)) sehir = null;
        if ("Tümü".equals(bolge)) bolge = null;

        if (arama != null && !arama.isEmpty()) {
            sql = "SELECT * FROM Ilanlar WHERE kategori=? AND esya_adi LIKE ?";
        } else {
            sql = "SELECT * FROM Ilanlar WHERE kategori=? AND (? IS NULL OR sehir = ?) AND (? IS NULL OR bolge LIKE ?)";
        }

        try {
            Connection conn = Veritabani.baglantiKur();
            if (conn == null) return;

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, secilenKategori);

            if (arama != null && !arama.isEmpty()) {
                ps.setString(2, "%" + arama + "%");
            } else {
                ps.setString(2, sehir);
                ps.setString(3, sehir);
                ps.setString(4, bolge == null ? null : "%" + bolge + "%");
                ps.setString(5, bolge == null ? null : "%" + bolge + "%");
            }

            ResultSet rs = ps.executeQuery();
            SimpleDateFormat tarihFormati = new SimpleDateFormat("dd.MM.yyyy HH:mm");

            while (rs.next()) {
                int sahibi = rs.getInt("kullanici_id");
                String btnYazisi;

                if (aktifKullaniciRol.equals("admin")) {
                    btnYazisi = "SİL (Admin)";
                } else {
                    if (sahibi == aktifKullaniciId) {
                        btnYazisi = "SİL (Benim)";
                    } else {
                        btnYazisi = "Mesaj Gönder";
                    }
                }

                Timestamp tarih = rs.getTimestamp("tarih");
                String tarihStr = (tarih != null) ? tarihFormati.format(tarih) : "";

                String bolgeYazisi = rs.getString("bolge");
                String altBaslik = rs.getString("alt_baslik");

                if (secilenKategori.equals("HAYVAN") && altBaslik != null && !altBaslik.isEmpty()) {
                    bolgeYazisi = "[" + altBaslik + "] " + bolgeYazisi;
                }

                model.addRow(new Object[]{
                        rs.getString("esya_adi"),
                        rs.getString("aciklama"),
                        rs.getString("sehir"),
                        bolgeYazisi,
                        tarihStr,
                        btnYazisi,
                        sahibi,
                        rs.getInt("id")
                });
            }
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void eklemePenceresiAc(String varsayilanSehir) {
        String baslik = secilenKategori.equals("ESYA") ? "Kayıp Eşya Ekle" : "Hayvan İlanı Ekle";
        JDialog dialog = new JDialog(this, baslik, true);
        dialog.setSize(450, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Tasarim.RENK_PANEL);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBackground(Tasarim.RENK_PANEL);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField txtAd = Tasarim.textKutusuOlustur(10);
        JTextArea txtAciklama = new JTextArea();
        txtAciklama.setBackground(Tasarim.RENK_KUTU);
        txtAciklama.setForeground(Tasarim.RENK_YAZI);
        txtAciklama.setCaretColor(Color.WHITE);
        txtAciklama.setBorder(BorderFactory.createLineBorder(Tasarim.RENK_KENARLIK));

        JComboBox<String> cmbSehir = new JComboBox<>(sehirlerVeIlceler.keySet().toArray(new String[0]));
        Tasarim.comboKutuDuzenle(cmbSehir);

        if ("Tümü".equals(varsayilanSehir)) {
            if (cmbSehir.getItemCount() > 0) cmbSehir.setSelectedIndex(0);
        } else {
            cmbSehir.setSelectedItem(varsayilanSehir);
        }

        JComboBox<String> cmbIlce = new JComboBox<>();
        Tasarim.comboKutuDuzenle(cmbIlce);

        cmbSehir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ilceleriGuncelle((String) cmbSehir.getSelectedItem(), cmbIlce, false);
            }
        });

        ilceleriGuncelle((String) cmbSehir.getSelectedItem(), cmbIlce, false);

        JComboBox<String> cmbDurum = new JComboBox<>(new String[]{"Kayıp", "Bulundu", "Sahiplendirme", "Yaralı/Acil"});
        Tasarim.comboKutuDuzenle(cmbDurum);

        Tasarim.OzelButon btnKaydet = new Tasarim.OzelButon("Kaydet", Tasarim.RENK_YESIL);

        panel.add(Tasarim.etiketOlustur(secilenKategori.equals("ESYA") ? "Eşya Adı:" : "Hayvan Türü/Adı:"));
        panel.add(txtAd);

        if(secilenKategori.equals("HAYVAN")) {
            panel.add(Tasarim.etiketOlustur("İlan Durumu:"));
            panel.add(cmbDurum);
        } else {
            panel.add(new JLabel("")); panel.add(new JLabel(""));
        }

        panel.add(Tasarim.etiketOlustur("Açıklama:"));
        JScrollPane sp = new JScrollPane(txtAciklama);
        sp.getViewport().setBackground(Tasarim.RENK_KUTU);
        sp.setBorder(null);
        panel.add(sp);

        panel.add(Tasarim.etiketOlustur("Şehir:")); panel.add(cmbSehir);
        panel.add(Tasarim.etiketOlustur("İlçe:")); panel.add(cmbIlce);

        dialog.add(panel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Tasarim.RENK_PANEL);
        btnPanel.add(btnKaydet);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        btnKaydet.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Connection conn = Veritabani.baglantiKur();
                    String sql = "INSERT INTO Ilanlar(kullanici_id, sehir, bolge, esya_adi, aciklama, kategori, alt_baslik) VALUES(?,?,?,?,?,?,?)";
                    PreparedStatement ps = conn.prepareStatement(sql);

                    ps.setInt(1, aktifKullaniciId);
                    ps.setString(2, (String) cmbSehir.getSelectedItem());
                    ps.setString(3, (String) cmbIlce.getSelectedItem());
                    ps.setString(4, txtAd.getText());
                    ps.setString(5, txtAciklama.getText());
                    ps.setString(6, secilenKategori);
                    ps.setString(7, secilenKategori.equals("HAYVAN") ? (String) cmbDurum.getSelectedItem() : "");

                    ps.executeUpdate();
                    conn.close();

                    dialog.dispose();
                    JOptionPane.showMessageDialog(null, "İlan Başarıyla Eklendi");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        dialog.setVisible(true);
    }

    private void gelenKutusuAc() {
        JDialog dialog = new JDialog(this, "Mesajlarım", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Tasarim.RENK_PANEL);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> liste = new JList<>(model);
        liste.setBackground(Tasarim.RENK_KUTU);
        liste.setForeground(Tasarim.RENK_YAZI);
        liste.setFixedCellHeight(40);

        java.util.List<int[]> sohbetVerileri = new java.util.ArrayList<>();
        java.util.List<String> ilanAdlari = new java.util.ArrayList<>();

        try {
            Connection conn = Veritabani.baglantiKur();
            String sql = "SELECT DISTINCT m.ilan_id, m.gonderen_id, i.esya_adi, u.ad, u.soyad FROM Mesajlar m JOIN Ilanlar i ON m.ilan_id = i.id JOIN Kullanicilar u ON m.gonderen_id = u.id WHERE m.alici_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, aktifKullaniciId);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                model.addElement("Kimden: " + rs.getString("ad") + " | Konu: " + rs.getString("esya_adi"));
                sohbetVerileri.add(new int[]{rs.getInt("gonderen_id"), rs.getInt("ilan_id")});
                ilanAdlari.add(rs.getString("esya_adi"));
            }
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }

        if (model.isEmpty()) model.addElement("Mesaj yok.");

        liste.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && !model.isEmpty() && !model.get(0).equals("Mesaj yok.")) {
                    int index = liste.getSelectedIndex();
                    SohbetEkrani sp = new SohbetEkrani(KayipEsyaMain.this, aktifKullaniciId, sohbetVerileri.get(index)[0], sohbetVerileri.get(index)[1], ilanAdlari.get(index));
                    sp.setVisible(true);
                }
            }
        });

        JScrollPane sp = new JScrollPane(liste);
        sp.getViewport().setBackground(Tasarim.RENK_PANEL);
        sp.setBorder(null);
        dialog.add(sp);
        dialog.setVisible(true);
    }

    private void formSatiriEkle(JPanel p, GridBagConstraints gbc, int satir, String etiket, Component bilesen) {
        gbc.gridx = 0; gbc.gridy = satir;
        p.add(Tasarim.etiketOlustur(etiket), gbc);
        gbc.gridx = 1;
        p.add(bilesen, gbc);
    }

    private void ayarlarPenceresiAc() {
        JDialog dialog = new JDialog(this, "Ayarlar", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Tasarim.RENK_PANEL);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tasarim.RENK_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField tAd = Tasarim.textKutusuOlustur(15);
        JTextField tSoyad = Tasarim.textKutusuOlustur(15);
        JTextField tTel = Tasarim.textKutusuOlustur(15);
        JTextField tMail = Tasarim.textKutusuOlustur(15);
        JPasswordField tSifre = Tasarim.sifreKutusuOlustur(15);

        try {
            Connection conn = Veritabani.baglantiKur();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Kullanicilar WHERE id=?");
            ps.setInt(1, aktifKullaniciId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                tAd.setText(rs.getString("ad"));
                tSoyad.setText(rs.getString("soyad"));
                tTel.setText(rs.getString("telefon"));
                tMail.setText(rs.getString("eposta"));
                tSifre.setText(rs.getString("sifre"));
            }
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }

        formSatiriEkle(p, gbc, 0, "Ad:", tAd);
        formSatiriEkle(p, gbc, 1, "Soyad:", tSoyad);
        formSatiriEkle(p, gbc, 2, "Telefon:", tTel);
        formSatiriEkle(p, gbc, 3, "E-Posta:", tMail);
        formSatiriEkle(p, gbc, 4, "Şifre:", tSifre);

        Tasarim.OzelButon btnGuncelle = new Tasarim.OzelButon("Güncelle", Tasarim.RENK_YESIL);
        btnGuncelle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Connection conn = Veritabani.baglantiKur();
                    String sql = "UPDATE Kullanicilar SET ad=?, soyad=?, telefon=?, eposta=?, sifre=? WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, tAd.getText());
                    ps.setString(2, tSoyad.getText());
                    ps.setString(3, tTel.getText());
                    ps.setString(4, tMail.getText());
                    ps.setString(5, new String(tSifre.getPassword()));
                    ps.setInt(6, aktifKullaniciId);
                    ps.executeUpdate();
                    conn.close();
                    JOptionPane.showMessageDialog(dialog, "Bilgiler Güncellendi");
                    dialog.dispose();
                } catch(Exception ex) { ex.printStackTrace(); }
            }
        });

        dialog.add(p, BorderLayout.CENTER);
        JPanel alt = new JPanel(); alt.setBackground(Tasarim.RENK_PANEL); alt.add(btnGuncelle);
        dialog.add(alt, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void ilanSil(int id) {
        try {
            Connection conn = Veritabani.baglantiKur();
            PreparedStatement ps1 = conn.prepareStatement("DELETE FROM Mesajlar WHERE ilan_id=?");
            ps1.setInt(1, id);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement("DELETE FROM Ilanlar WHERE id=?");
            ps2.setInt(1, id);
            ps2.executeUpdate();

            conn.close();
            JOptionPane.showMessageDialog(this, "İlan Silindi");
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void kullaniciYonetimEkraniAc() {
        JDialog d = new JDialog(this, "Yönetim", true);
        d.setSize(500, 400);
        d.setLocationRelativeTo(this);
        d.getContentPane().setBackground(Tasarim.RENK_PANEL);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> list = new JList<>(model);
        list.setBackground(Tasarim.RENK_KUTU);
        list.setForeground(Tasarim.RENK_YAZI);

        java.util.List<Integer> ids = new java.util.ArrayList<>();

        try {
            Connection conn = Veritabani.baglantiKur();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id, ad, soyad FROM Kullanicilar WHERE rol!='admin'");
            while(rs.next()) {
                model.addElement(rs.getString("ad") + " " + rs.getString("soyad"));
                ids.add(rs.getInt("id"));
            }
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }

        Tasarim.OzelButon btnSil = new Tasarim.OzelButon("Kullanıcıyı Sil", Tasarim.RENK_KIRMIZI);
        btnSil.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int idx = list.getSelectedIndex();
                if(idx != -1) {
                    if(JOptionPane.showConfirmDialog(d, "Kullanıcıyı silmek istediğine emin misin?", "Onay", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        kullaniciyiTamamenSil(ids.get(idx));
                        model.remove(idx);
                        ids.remove(idx);
                    }
                }
            }
        });

        d.add(new JScrollPane(list), BorderLayout.CENTER);
        JPanel p = new JPanel(); p.setBackground(Tasarim.RENK_PANEL); p.add(btnSil);
        d.add(p, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void kullaniciyiTamamenSil(int id) {
        try {
            Connection conn = Veritabani.baglantiKur();
            conn.prepareStatement("DELETE FROM Mesajlar WHERE ilan_id IN (SELECT id FROM Ilanlar WHERE kullanici_id="+id+")").executeUpdate();
            conn.prepareStatement("DELETE FROM Mesajlar WHERE gonderen_id="+id+" OR alici_id="+id).executeUpdate();
            conn.prepareStatement("DELETE FROM Ilanlar WHERE kullanici_id="+id).executeUpdate();
            conn.prepareStatement("DELETE FROM Kullanicilar WHERE id="+id).executeUpdate();
            conn.close();
            JOptionPane.showMessageDialog(this, "Kullanıcı Silindi");
        } catch(Exception e) { e.printStackTrace(); }
    }

    private boolean girisKontrol(String tc, String sifre) {
        try {
            Connection conn = Veritabani.baglantiKur();
            String sql = "SELECT id, rol FROM Kullanicilar WHERE tc_no = ? AND sifre = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tc);
            ps.setString(2, sifre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                aktifKullaniciId = rs.getInt("id");
                aktifKullaniciRol = rs.getString("rol");
                if (aktifKullaniciRol == null) aktifKullaniciRol = "user";
                conn.close();
                return true;
            }
            conn.close();
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private boolean kullaniciKaydet(String tc, String seri, String ad, String soyad, String tel, String eposta, String sifre) {
        try {
            Connection conn = Veritabani.baglantiKur();
            String sql = "INSERT INTO Kullanicilar(tc_no, kimlik_seri_no, ad, soyad, telefon, eposta, sifre) VALUES(?,?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tc); ps.setString(2, seri); ps.setString(3, ad);
            ps.setString(4, soyad); ps.setString(5, tel); ps.setString(6, eposta); ps.setString(7, sifre);
            ps.executeUpdate();
            conn.close();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Hata: " + e.getMessage());
            return false;
        }
    }

    private boolean sifreGucluMu(String sifre) {
        return Pattern.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-]).{8,}$", sifre);
    }

    private void tercihleriKaydet(boolean hatirla, String tc, String sifre) {
        try {
            Properties p = new Properties();
            if (hatirla) { p.setProperty("remember", "true"); p.setProperty("tc", tc); p.setProperty("password", sifre); }
            else { p.setProperty("remember", "false"); }
            FileOutputStream out = new FileOutputStream(CONFIG_FILE); p.store(out, "Ayarlar"); out.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void ayarlariYukle() {
        try {
            File f = new File(CONFIG_FILE);
            if (f.exists()) {
                FileInputStream in = new FileInputStream(f); Properties p = new Properties(); p.load(in);
                if ("true".equals(p.getProperty("remember"))) { txtGirisTC.setText(p.getProperty("tc")); txtGirisSifre.setText(p.getProperty("password")); chkBeniHatirla.setSelected(true); }
                in.close();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void ilceleriGuncelle(String sehir, JComboBox<String> cmb, boolean filtreModu) {
        cmb.removeAllItems();
        if (filtreModu) cmb.addItem("Tümü");
        if (sehir != null && !sehir.equals("Tümü") && sehirlerVeIlceler.containsKey(sehir)) {
            for (String ilce : sehirlerVeIlceler.get(sehir)) cmb.addItem(ilce);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new KayipEsyaMain().setVisible(true);
            }
        });
    }
}