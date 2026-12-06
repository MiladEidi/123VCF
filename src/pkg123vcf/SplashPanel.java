package pkg123vcf;

import java.awt.FlowLayout;
import java.awt.Toolkit;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * @author Milad Eidi
 */

public class SplashPanel extends JPanel {

    public SplashPanel() {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.CENTER));
        JLabel label = new JLabel();
        ImageIcon icon = new ImageIcon(Toolkit.getDefaultToolkit().getImage(getClass().getResource("Logo.png")));
        label.setIcon(icon);
        add(label);
    }
}
