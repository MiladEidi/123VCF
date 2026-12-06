package pkg123vcf;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLEditorKit;

/**
 * The "Guide & tutorial" tab: a list of sections on the left and the
 * documentation (docs/guide.html) on the right.
 *
 * Links in the guide may point to a section ("#builder"), to a web page, or
 * to an application action ("app:builder" opens the Filter Builder).
 *
 * @author Milad Eidi
 */
public class GuidePanel extends JPanel {

    /** Section anchors in guide.html and their titles in the side list. */
    private static final String[][] SECTIONS = {
        {"start", "Welcome"},
        {"quick", "Quick start"},
        {"builder", "Tutorial: the Filter Builder"},
        {"types", "Filter types explained"},
        {"example-trio", "Example: de novo variants in a trio"},
        {"example-panel", "Example: a gene panel (BED)"},
        {"order", "Choosing the order of steps"},
        {"outputs", "Understanding the results"},
        {"syntax", "Filter file reference"},
        {"tips", "Tips & good practice"},
        {"trouble", "Troubleshooting & FAQ"},
    };

    private final JEditorPane content = new JEditorPane();
    private final JList<String[]> nav = new JList<>(SECTIONS);
    private final Consumer<String> appAction;
    private boolean adjusting = false;

    public GuidePanel(Consumer<String> appAction) {
        super(new BorderLayout());
        this.appAction = appAction;
        setBackground(Ui.BACKGROUND);

        // ---- side navigation
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(java.awt.Color.WHITE);
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Ui.BORDER));
        side.setPreferredSize(new Dimension(260, 10));
        JLabel title = Ui.label("CONTENTS", Font.BOLD, 11f, Ui.MUTED);
        title.setBorder(BorderFactory.createEmptyBorder(18, 20, 8, 10));
        side.add(title, BorderLayout.NORTH);
        nav.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        nav.setFixedCellHeight(34);
        nav.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, ((String[]) value)[1], index, sel, false);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, sel ? Ui.RED : java.awt.Color.WHITE),
                        BorderFactory.createEmptyBorder(0, 17, 0, 8)));
                l.setFont(Ui.font(sel ? Font.BOLD : Font.PLAIN, 13f));
                l.setForeground(sel ? Ui.RED_DARK : Ui.TEXT);
                return l;
            }
        });
        nav.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !adjusting && nav.getSelectedValue() != null) {
                scrollTo(nav.getSelectedValue()[0]);
            }
        });
        nav.setSelectedIndex(0);
        JScrollPane navScroll = new JScrollPane(nav);
        navScroll.setBorder(BorderFactory.createEmptyBorder());
        side.add(navScroll, BorderLayout.CENTER);
        add(side, BorderLayout.WEST);

        // ---- documentation
        content.setEditable(false);
        content.setContentType("text/html");
        content.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        content.setFont(Ui.font(Font.PLAIN, 14f));
        HTMLEditorKit kit = new HTMLEditorKit();
        content.setEditorKit(kit);
        content.setText(loadGuide());
        content.setCaretPosition(0);
        content.addHyperlinkListener(e -> {
            if (e.getEventType() != HyperlinkEvent.EventType.ACTIVATED) {return;}
            String href = e.getDescription();
            if (href == null) {return;}
            if (href.startsWith("#")) {
                showSection(href.substring(1));
            } else if (href.startsWith("app:")) {
                if (this.appAction != null) {this.appAction.accept(href.substring(4));}
            } else {
                try {
                    Desktop.getDesktop().browse(java.net.URI.create(href));
                } catch (IOException | UnsupportedOperationException | IllegalArgumentException ignored) {
                    // no browser available
                }
            }
        });
        JScrollPane contentScroll = new JScrollPane(content);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        contentScroll.getVerticalScrollBar().setUnitIncrement(24);
        add(contentScroll, BorderLayout.CENTER);
    }

    /** Scrolls to a section by its anchor name; null means the top. */
    public void showSection(String anchor) {
        String target = anchor == null ? SECTIONS[0][0] : anchor;
        adjusting = true;
        for (int i = 0; i < SECTIONS.length; i++) {
            if (SECTIONS[i][0].equals(target)) {nav.setSelectedIndex(i);}
        }
        adjusting = false;
        scrollTo(target);
    }

    private void scrollTo(String anchor) {
        SwingUtilities.invokeLater(() -> {
            if (anchor.equals(SECTIONS[0][0])) {
                content.scrollRectToVisible(new java.awt.Rectangle(0, 0, 1, 1));
            } else {
                content.scrollToReference(anchor);
            }
        });
    }

    private String loadGuide() {
        try (InputStream in = GuidePanel.class.getResourceAsStream("docs/guide.html")) {
            if (in == null) {return "<html><body><p>The guide couldn't be found.</p></body></html>";}
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {sb.append(line).append('\n');}
            }
            return sb.toString().replace("%FONT%", Ui.font(Font.PLAIN, 14f).getFamily());
        } catch (IOException e) {
            return "<html><body><p>The guide couldn't be loaded: " + e.getMessage() + "</p></body></html>";
        }
    }
}
