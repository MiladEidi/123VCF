package pkg123vcf;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

/**
 * Colours, fonts and small components shared by the 123VCF windows, so the
 * whole application has one consistent, modern look.
 *
 * @author Milad Eidi
 */
public final class Ui {

    // Colours taken from the 123VCF logo (navy and red) plus neutral greys
    public static final Color NAVY = new Color(0x1D2939);
    public static final Color RED = new Color(0xE0312B);
    public static final Color RED_DARK = new Color(0xB9261F);
    public static final Color BACKGROUND = new Color(0xF3F5F8);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E6EC);
    public static final Color TEXT = new Color(0x1D2939);
    public static final Color MUTED = new Color(0x667085);
    public static final Color SUCCESS = new Color(0x12805C);
    public static final Color ERROR = new Color(0xB42318);
    public static final Color SUBTLE_FILL = new Color(0xF7F8FA);

    private Ui() {}

    /** Sets up the FlatLaf look and feel, falling back to Nimbus if it isn't available. */
    public static void installLookAndFeel() {
        UIManager.put("Button.arc", 10);
        UIManager.put("Button.margin", new java.awt.Insets(5, 14, 5, 14));
        UIManager.put("Component.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 11);
        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("TabbedPane.underlineColor", RED);
        UIManager.put("TabbedPane.inactiveUnderlineColor", RED);
        UIManager.put("TabbedPane.tabSelectionHeight", 3);
        UIManager.put("ProgressBar.foreground", RED);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("ProgressBar.selectionBackground", TEXT);
        UIManager.put("Component.accentColor", RED);
        UIManager.put("Component.focusColor", new Color(0xF4A09C));
        UIManager.put("CheckBox.icon.selectedBackground", RED);
        UIManager.put("CheckBox.icon.selectedBorderColor", RED);
        UIManager.put("CheckBox.icon.checkmarkColor", Color.WHITE);
        UIManager.put("List.selectionBackground", new Color(0xFDECEB));
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("List.selectionInactiveBackground", new Color(0xF2F4F7));
        UIManager.put("List.selectionInactiveForeground", TEXT);
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception | LinkageError e) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // keep the default look and feel
            }
        }
    }

    public static Font font(int style, float size) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {base = new Font(Font.SANS_SERIF, Font.PLAIN, 13);}
        return base.deriveFont(style, size);
    }

    public static Font mono(float size) {
        return new Font(Font.MONOSPACED, Font.PLAIN, Math.round(size));
    }

    public static ImageIcon icon(String resource, int size) {
        Image img = Toolkit.getDefaultToolkit().getImage(Ui.class.getResource(resource));
        return new ImageIcon(new ImageIcon(img).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /** A filled, red call-to-action button. */
    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(RED);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 14f));
        b.setFocusPainted(false);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.putClientProperty("FlatLaf.style", "hoverBackground: #C92B25; pressedBackground: #B9261F; "
                + "disabledBackground: #F1B5B2; disabledText: #FFFFFF; borderWidth: 0; focusWidth: 0");
        return b;
    }

    /** A normal (white, outlined) button. */
    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        return b;
    }

    /** A white panel with rounded corners and a thin border. */
    public static class Card extends JPanel {
        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A round badge showing a step number, or a check mark once the step is done. */
    public static class StepBadge extends JComponent {
        private final String number;
        private boolean done;

        public StepBadge(int number) {
            this.number = String.valueOf(number);
            setPreferredSize(new Dimension(30, 30));
            setMinimumSize(new Dimension(30, 30));
        }

        public void setDone(boolean done) {
            this.done = done;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight()) - 1;
            g2.setColor(done ? SUCCESS : NAVY);
            g2.fillOval(0, 0, d, d);
            g2.setColor(Color.WHITE);
            if (done) {
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{d * 28 / 100, d * 44 / 100, d * 72 / 100},
                        new int[]{d * 52 / 100, d * 68 / 100, d * 36 / 100}, 3);
            } else {
                g2.setFont(font(Font.BOLD, 14f));
                int w = g2.getFontMetrics().stringWidth(number);
                int a = g2.getFontMetrics().getAscent();
                g2.drawString(number, (d - w) / 2 + 1, (d + a) / 2 - 2);
            }
            g2.dispose();
        }
    }

    public static <T extends JComponent> T leftAligned(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}
