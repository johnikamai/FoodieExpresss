package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UITheme {
    public static final Color PRIMARY        = new Color(230, 57, 70);
    public static final Color PRIMARY_DARK   = new Color(180, 30, 45);
    public static final Color SECONDARY      = new Color(29, 53, 87);
    public static final Color ACCENT         = new Color(252, 163, 17);
    public static final Color SUCCESS        = new Color(39, 174, 96);
    public static final Color INFO           = new Color(52, 152, 219);
    public static final Color DANGER         = new Color(231, 76, 60);
    public static final Color BG_MAIN        = new Color(248, 249, 250);
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color TEXT_PRIMARY   = new Color(33, 37, 41);
    public static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    public static final Color BORDER_COLOR   = new Color(222, 226, 230);
    public static final Color TABLE_HEADER   = new Color(52, 73, 94);
    public static final Color VEG_GREEN      = new Color(39, 174, 96);
    public static final Color NONVEG_RED     = new Color(231, 76, 60);
    public static final Color STAR_COLOR     = new Color(255, 193, 7);
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_H2     = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_H3     = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO   = new Font("Consolas", Font.PLAIN, 12);

    public static JButton primaryButton(String t)   { return makeBtn(t,PRIMARY,PRIMARY_DARK,Color.WHITE); }
    public static JButton secondaryButton(String t) { return makeBtn(t,SECONDARY,new Color(20,40,70),Color.WHITE); }
    public static JButton successButton(String t)   { return makeBtn(t,SUCCESS,new Color(25,135,84),Color.WHITE); }
    public static JButton dangerButton(String t)    { return makeBtn(t,DANGER,new Color(180,30,20),Color.WHITE); }
    public static JButton accentButton(String t)    { return makeBtn(t,ACCENT,new Color(200,130,10),Color.WHITE); }
    public static JButton infoButton(String t)      { return makeBtn(t,INFO,new Color(30,120,180),Color.WHITE); }

    private static JButton makeBtn(String text, Color bg, Color hover, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(fg); btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9,18,9,18));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    public static JTextField styledTextField(String placeholder) {
        JTextField tf = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(160,160,160));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 8, getHeight()/2+5);
                    g2.dispose();
                }
            }
        };
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR,1,true), new EmptyBorder(8,10,8,10)));
        return tf;
    }

    public static JPasswordField styledPasswordField(String placeholder) { return styledPasswordField(); }
    public static JPasswordField styledPasswordField() {
        JPasswordField pf = new JPasswordField(); pf.setFont(FONT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR,1,true), new EmptyBorder(8,10,8,10)));
        return pf;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(FONT_H3); l.setForeground(TEXT_PRIMARY); return l;
    }

    public static void styleTable(JTable t) {
        t.setFont(FONT_BODY); t.setRowHeight(36); t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0,0));
        t.setSelectionBackground(new Color(230,57,70,40));
        t.setSelectionForeground(TEXT_PRIMARY); t.setBackground(BG_CARD);
        t.getTableHeader().setBackground(TABLE_HEADER);
        t.getTableHeader().setForeground(Color.WHITE); t.getTableHeader().setFont(FONT_H3);
        t.getTableHeader().setPreferredSize(new Dimension(0,42));
        t.getTableHeader().setReorderingAllowed(false);
    }

    public static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
                if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); return; }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    public static JLabel badge(String text, Color bg) {
        JLabel l = new JLabel(" "+text+" ", SwingConstants.CENTER);
        l.setFont(FONT_SMALL); l.setForeground(Color.WHITE); l.setBackground(bg); l.setOpaque(true);
        return l;
    }
}
