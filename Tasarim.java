package uygulama;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Tasarim {

    public static final Color RENK_ARKA_PLAN = new Color(30, 32, 36);
    public static final Color RENK_PANEL = new Color(35, 38, 42);
    public static final Color RENK_KUTU = new Color(50, 53, 58);
    public static final Color RENK_YAZI = new Color(230, 230, 230);
    public static final Color RENK_KENARLIK = new Color(80, 80, 80);
    public static final Color RENK_BASLIK = new Color(45, 45, 45);
    public static final Color RENK_MAVI = new Color(0, 120, 215);
    public static final Color RENK_BTN_MAVI = new Color(0, 122, 204);
    public static final Color RENK_YESIL = new Color(40, 167, 69);
    public static final Color RENK_KIRMIZI = new Color(220, 53, 69);
    public static final Color RENK_MOR = new Color(138, 43, 226);
    public static final Color RENK_HOVER = new Color(60, 63, 68);
    public static final Color RENK_SOHBET_BG = new Color(30, 32, 36);


    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BASLIK = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_KART = new Font("Segoe UI", Font.BOLD, 22);


    public static void temaAyarlariniYap() {
        try {
            UIManager.put("Panel.background", RENK_ARKA_PLAN);
            UIManager.put("OptionPane.background", RENK_ARKA_PLAN);
            UIManager.put("OptionPane.messageForeground", RENK_YAZI);
            UIManager.put("Button.background", RENK_KUTU);
            UIManager.put("Button.foreground", RENK_YAZI);
            UIManager.put("Label.foreground", RENK_YAZI);
            UIManager.put("TextField.background", RENK_KUTU);
            UIManager.put("TextField.foreground", RENK_YAZI);
            UIManager.put("TextField.caretForeground", Color.WHITE);
            UIManager.put("PasswordField.background", RENK_KUTU);
            UIManager.put("PasswordField.foreground", RENK_YAZI);
            UIManager.put("PasswordField.caretForeground", Color.WHITE);
            UIManager.put("TextArea.background", RENK_KUTU);
            UIManager.put("TextArea.foreground", RENK_YAZI);
            UIManager.put("ComboBox.background", RENK_KUTU);
            UIManager.put("ComboBox.foreground", RENK_YAZI);
            UIManager.put("ComboBox.selectionBackground", RENK_MAVI);
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            UIManager.put("Table.background", RENK_ARKA_PLAN);
            UIManager.put("Table.foreground", RENK_YAZI);
            UIManager.put("TableHeader.background", RENK_BASLIK);
            UIManager.put("TableHeader.foreground", RENK_YAZI);
            UIManager.put("ScrollPane.background", RENK_ARKA_PLAN);
            UIManager.put("Viewport.background", RENK_ARKA_PLAN);
            UIManager.put("ComboBox.buttonBackground", RENK_KUTU);
            UIManager.put("ComboBox.buttonDarkShadow", RENK_ARKA_PLAN);
            UIManager.put("ComboBox.buttonHighlight", RENK_KUTU);
            UIManager.put("ComboBox.buttonShadow", RENK_ARKA_PLAN);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static JLabel etiketOlustur(String yazi) {
        JLabel l = new JLabel(yazi);
        l.setFont(FONT_NORMAL);
        l.setForeground(RENK_YAZI);
        return l;
    }

    public static JTextField textKutusuOlustur(int boyut) {
        JTextField t = new JTextField(boyut);
        t.setFont(FONT_NORMAL);
        t.setBackground(RENK_KUTU);
        t.setForeground(RENK_YAZI);
        t.setCaretColor(Color.WHITE);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RENK_KENARLIK),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return t;
    }

    public static JPasswordField sifreKutusuOlustur(int boyut) {
        JPasswordField p = new JPasswordField(boyut);
        p.setFont(FONT_NORMAL);
        p.setBackground(RENK_KUTU);
        p.setForeground(RENK_YAZI);
        p.setCaretColor(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RENK_KENARLIK),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return p;
    }

    public static void comboKutuDuzenle(JComboBox<?> kutu) {
        kutu.setFont(FONT_NORMAL);
        kutu.setBackground(RENK_KUTU);
        kutu.setForeground(RENK_YAZI);
        kutu.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton("▼");
                b.setBackground(RENK_KUTU);
                b.setForeground(RENK_YAZI);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
        kutu.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    setBackground(RENK_MAVI);
                } else {
                    setBackground(RENK_KUTU);
                }
                setForeground(RENK_YAZI);
                setBorder(new EmptyBorder(5, 5, 5, 5));
                return this;
            }
        });
    }


    public static class OzelButon extends JButton {
        private Color normalRenk;
        private Color hoverRenk;

        public OzelButon(String yazi, Color renk) {
            super(yazi);
            this.normalRenk = renk;
            this.hoverRenk = renk.darker();
            setBackground(normalRenk);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(120, 40));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { setBackground(hoverRenk); }
                public void mouseExited(MouseEvent e) { setBackground(normalRenk); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            super.paintComponent(g2);
            g2.dispose();
        }
    }
}