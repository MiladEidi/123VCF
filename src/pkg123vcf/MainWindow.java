package pkg123vcf;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipInputStream;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import org.itadaki.bzip2.BZip2InputStream;
import org.itadaki.bzip2.BZip2OutputStream;

/**
 * The main 123VCF window: a "Filter" tab with the three steps (filter file,
 * input VCF, output file) and a results panel, and a "Guide" tab with the
 * documentation and tutorials.
 *
 * @author Milad Eidi
 */
public class MainWindow extends JFrame {

    private static final String VERSION = "v1.1";
    private static final String WEBSITE = "https://sourceforge.net/projects/project123vcf/";
    private static final String READY_TEXT = "Ready";
    private static final String DONE_TEXT = "All the processes finished successfully!";

    // ------------------------------------------------------------ widgets
    private final JTabbedPane tabs = new JTabbedPane();
    private final StepCard cardFilters = new StepCard(1, "Filter steps",
            "Which variants to keep: build them, or use a saved file.");
    private final StepCard cardInput = new StepCard(2, "Input VCF file",
            "Your annotated variants: .vcf, .vcf.gz, .vcf.bz2 or .zip");
    private final StepCard cardOutput = new StepCard(3, "Output file",
            "Where to write the filtered variants: .vcf, .vcf.gz or .vcf.bz2");
    private final JButton btnFilterBuilder = Ui.button("Create / edit filters...");
    private final JButton btnFilterFileSelection = Ui.button("Choose file...");
    private final JButton btnAnnFileSelection = Ui.button("Choose file...");
    private final JButton btnOutPutSelection = Ui.button("Save as...");
    private final JCheckBox chkboxRemoveVariants = new JCheckBox("Remove filtered variants from the output", true);
    private final JCheckBox chkboxMakeTSV = new JCheckBox("Also create tab-delimited (TSV) tables", true);
    private final JButton btnLetsFilter = Ui.primaryButton("Let's Filter");
    private final JButton btnStop = Ui.button("Stop");
    private final JButton btnOpenFolder = Ui.button("Open output folder");
    private final JButton btnCopyLog = Ui.button("Copy log");
    private final JTextArea textArea = new JTextArea();
    private final JProgressBar progBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel(" ");
    private final GuidePanel guidePanel = new GuidePanel(this::handleGuideAction);

    // -------------------------------------------------------------- state
    File annotatedFile;
    File outFile;
    String lastDirectory;
    BufferedReader reader;
    PositionTrackingInputStream posTrackInputStream;
    volatile boolean atEOF = false;
    long fileLength;
    File filterOrderFile;
    VcfFilter[] filters;
    LinkedList<String> listOfAnnotations;
    LinkedList<Sample> samples;
    LinkedList<String> headerVCF;
    LinkedList<String> listOfAnnotsForTSV;
    BufferedWriter streamTSV;
    Thread mainThread;
    volatile boolean stopRequested = false;

    public MainWindow() {
        initComponents();
        refreshFileCards();
    }

    // ================================================================= UI

    private void initComponents() {
        setTitle("123VCF");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("Logo.png")));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);

        tabs.setFont(Ui.font(Font.BOLD, 13.5f));
        tabs.putClientProperty("JTabbedPane.tabAreaInsets", new Insets(0, 18, 0, 0));
        tabs.putClientProperty("JTabbedPane.showContentSeparator", Boolean.TRUE);
        tabs.addTab("Filter", buildFilterTab());
        tabs.addTab("Guide & tutorial", guidePanel);
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        setSize(1080, 740);
        setMinimumSize(new Dimension(920, 640));
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        JLabel logo = new JLabel(Ui.icon("Logo.png", 52));
        logo.setToolTipText("Visit the 123VCF website");
        logo.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        logo.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {openWebsite();}
        });

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);
        titleRow.add(Ui.label("123VCF", Font.BOLD, 22f, Ui.NAVY));
        titleRow.add(Box.createHorizontalStrut(8));
        titleRow.add(Ui.label(VERSION, Font.BOLD, 11f, Ui.RED));
        titles.add(Ui.leftAligned(titleRow));
        titles.add(Ui.leftAligned(Ui.label("Filter annotated VCF files in three simple steps", Font.PLAIN, 13f, Ui.MUTED)));
        JPanel titlesHolder = new JPanel(new GridBagLayout());
        titlesHolder.setOpaque(false);
        titlesHolder.add(titles);
        JPanel west = new JPanel(new BorderLayout(14, 0));
        west.setOpaque(false);
        west.add(logo, BorderLayout.WEST);
        west.add(titlesHolder, BorderLayout.CENTER);
        header.add(west, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton help = Ui.button("How does it work?");
        help.addActionListener(e -> showGuide(null));
        JButton site = Ui.button("Website & updates");
        site.addActionListener(e -> openWebsite());
        actions.add(help);
        actions.add(site);
        JPanel actionsHolder = new JPanel(new GridBagLayout());
        actionsHolder.setOpaque(false);
        actionsHolder.add(actions);
        header.add(actionsHolder, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFilterTab() {
        JPanel tab = new JPanel(new GridBagLayout());
        tab.setBackground(Ui.BACKGROUND);
        tab.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // ---- left column: the three steps, options and the run button
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        btnFilterBuilder.setFont(Ui.font(Font.BOLD, 13f));
        btnFilterBuilder.setToolTipText("Build the filter steps in a simple window and save them as a filter file.");
        btnFilterBuilder.addActionListener(e -> openFilterBuilder());
        btnFilterFileSelection.setToolTipText("Use a filter file you made before.");
        btnFilterFileSelection.addActionListener(e -> chooseFilterFile());
        cardFilters.addButton(btnFilterBuilder);
        cardFilters.addButton(btnFilterFileSelection);
        btnAnnFileSelection.addActionListener(e -> chooseInputFile());
        cardInput.addButton(btnAnnFileSelection);
        btnOutPutSelection.addActionListener(e -> chooseOutputFile());
        cardOutput.addButton(btnOutPutSelection);

        left.add(Ui.leftAligned(cardFilters));
        left.add(Box.createVerticalStrut(12));
        left.add(Ui.leftAligned(cardInput));
        left.add(Box.createVerticalStrut(12));
        left.add(Ui.leftAligned(cardOutput));
        left.add(Box.createVerticalStrut(12));
        left.add(Ui.leftAligned(buildOptionsCard()));
        left.add(Box.createVerticalGlue());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.weightx = 0; c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 16);
        // Scrolls only when the window is too short to show every card.
        JScrollPane leftScroll = new JScrollPane(left,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.setBorder(BorderFactory.createEmptyBorder());
        leftScroll.setOpaque(false);
        leftScroll.getViewport().setOpaque(false);
        leftScroll.getVerticalScrollBar().setUnitIncrement(16);
        leftScroll.setPreferredSize(new Dimension(440, 10));
        leftScroll.setMinimumSize(new Dimension(420, 10));
        tab.add(leftScroll, c);

        // ---- right column: progress and results
        c.gridx = 1; c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        tab.add(buildResultsCard(), c);
        return tab;
    }

    private JPanel buildOptionsCard() {
        Ui.Card card = new Ui.Card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(Ui.leftAligned(Ui.label("Options", Font.BOLD, 14f, Ui.TEXT)));
        card.add(Box.createVerticalStrut(6));
        chkboxRemoveVariants.setOpaque(false);
        chkboxRemoveVariants.setToolTipText("If unchecked, every variant is written and the FILTER column says which step removed it.");
        chkboxMakeTSV.setOpaque(false);
        chkboxMakeTSV.setToolTipText("Writes a .txt table of the kept variants (and a same-feature table when a BED step is used).");
        card.add(Ui.leftAligned(chkboxRemoveVariants));
        card.add(Ui.leftAligned(Ui.label("      Unchecked: keep all, and label the failed step in FILTER.",
                Font.PLAIN, 11.5f, Ui.MUTED)));
        card.add(Box.createVerticalStrut(4));
        card.add(Ui.leftAligned(chkboxMakeTSV));
        card.add(Ui.leftAligned(Ui.label("      Easy to open in Excel or R.",
                Font.PLAIN, 11.5f, Ui.MUTED)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    /** The "Let's Filter" and "Stop" buttons, shown right above the progress bar. */
    private JPanel buildRunRow() {
        JPanel runRow = new JPanel(new BorderLayout(10, 0));
        runRow.setOpaque(false);
        btnLetsFilter.setFont(Ui.font(Font.BOLD, 17f));
        btnLetsFilter.setPreferredSize(new Dimension(200, 46));
        btnLetsFilter.setToolTipText("Run the filter steps on the input file and write the output file.");
        btnLetsFilter.addActionListener(e -> startFiltering());
        btnStop.setFont(Ui.font(Font.BOLD, 14f));
        btnStop.setPreferredSize(new Dimension(110, 46));
        btnStop.setEnabled(false);
        btnStop.setToolTipText("Stop the running filtration.");
        btnStop.addActionListener(e -> stopFiltering());
        runRow.add(btnLetsFilter, BorderLayout.CENTER);
        runRow.add(btnStop, BorderLayout.EAST);
        return runRow;
    }

    private JPanel buildResultsCard() {
        Ui.Card card = new Ui.Card(new BorderLayout(0, 10));
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Ui.label("Results", Font.BOLD, 15f, Ui.TEXT), BorderLayout.WEST);
        statusLabel.setFont(Ui.font(Font.PLAIN, 12f));
        statusLabel.setForeground(Ui.MUTED);
        titleRow.add(statusLabel, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);
        progBar.setStringPainted(true);
        progBar.setString(READY_TEXT);
        progBar.setFont(Ui.font(Font.BOLD, 12f));
        progBar.setPreferredSize(new Dimension(10, 24));
        top.add(progBar, BorderLayout.SOUTH);
        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.setOpaque(false);
        north.add(buildRunRow(), BorderLayout.NORTH);
        north.add(top, BorderLayout.CENTER);
        card.add(north, BorderLayout.NORTH);

        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(Ui.mono(12f));
        textArea.setForeground(Ui.TEXT);
        textArea.setBackground(Ui.SUBTLE_FILL);
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        textArea.setText(welcomeText());
        JPopupMenu popup = new JPopupMenu();
        JMenuItem menuCopy = new JMenuItem("Copy selected text", Ui.icon("copy.png", 15));
        menuCopy.addActionListener(e -> copyToClipboard(textArea.getSelectedText()));
        JMenuItem menuSelectAll = new JMenuItem("Select all");
        menuSelectAll.addActionListener(e -> textArea.selectAll());
        popup.add(menuCopy);
        popup.add(menuSelectAll);
        textArea.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                if (evt.isPopupTrigger() || SwingUtilities.isRightMouseButton(evt)) {
                    menuCopy.setEnabled(textArea.getSelectedText() != null);
                    popup.show(textArea, evt.getX(), evt.getY());
                }
            }
        });
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
        card.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setOpaque(false);
        btnCopyLog.addActionListener(e -> copyToClipboard(textArea.getText()));
        btnOpenFolder.setEnabled(false);
        btnOpenFolder.addActionListener(e -> openOutputFolder());
        bottom.add(btnCopyLog);
        bottom.add(btnOpenFolder);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private static String welcomeText() {
        return "Welcome to 123VCF!\n\n"
                + "1. Filter steps:   build them, or choose a\n"
                + "                   saved filter file.\n"
                + "2. Input VCF file: your annotated variants.\n"
                + "3. Output file:    where to save the result.\n\n"
                + "Then press \"Let's Filter\" above. A summary of\n"
                + "how many variants passed each step appears here.\n\n"
                + "New to 123VCF? See the \"Guide & tutorial\" tab\n"
                + "for a step-by-step walkthrough.";
    }

    /** One of the three numbered step cards on the left. */
    private static class StepCard extends Ui.Card {
        private final Ui.StepBadge badge;
        private final JLabel valueLabel = new JLabel();
        private final JLabel detailLabel = new JLabel();
        private final String hint;
        private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        StepCard(int number, String title, String hint) {
            super(new BorderLayout(12, 0));
            this.hint = hint;
            badge = new Ui.StepBadge(number);
            JPanel badgeHolder = new JPanel(new BorderLayout());
            badgeHolder.setOpaque(false);
            badgeHolder.add(badge, BorderLayout.NORTH);
            add(badgeHolder, BorderLayout.WEST);

            JPanel body = new JPanel();
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.add(Ui.leftAligned(Ui.label(title, Font.BOLD, 14.5f, Ui.TEXT)));
            body.add(Box.createVerticalStrut(3));
            valueLabel.setFont(Ui.font(Font.BOLD, 13f));
            detailLabel.setFont(Ui.font(Font.PLAIN, 11.5f));
            detailLabel.setForeground(Ui.MUTED);
            body.add(Ui.leftAligned(valueLabel));
            body.add(Ui.leftAligned(detailLabel));
            body.add(Box.createVerticalStrut(9));
            buttons.setOpaque(false);
            body.add(Ui.leftAligned(buttons));
            add(body, BorderLayout.CENTER);
            setChosen(null, null);
        }

        void addButton(JButton b) {
            if (buttons.getComponentCount() > 0) {buttons.add(Box.createHorizontalStrut(8));}
            buttons.add(b);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
        }

        void setChosen(File file, String extra) {
            badge.setDone(file != null);
            if (file == null) {
                valueLabel.setText("Nothing chosen yet");
                valueLabel.setForeground(Ui.MUTED);
                detailLabel.setText(hint);
            } else {
                valueLabel.setText(file.getName() + (extra == null ? "" : "   ·  " + extra));
                valueLabel.setForeground(Ui.TEXT);
                detailLabel.setText(file.getAbsoluteFile().getParent() == null ? " " : file.getAbsoluteFile().getParent());
            }
            String tip = file == null ? null : file.getAbsolutePath();
            valueLabel.setToolTipText(tip);
            detailLabel.setToolTipText(tip);
        }
    }

    // ===================================================== file choosing

    private JFileChooser fileChooser(String title) {
        JFileChooser fc = lastDirectory == null ? new JFileChooser() : new JFileChooser(lastDirectory);
        fc.setDialogTitle(title);
        fc.setMultiSelectionEnabled(false);
        return fc;
    }

    private void chooseFilterFile() {
        JFileChooser fc = fileChooser("Open a filter file");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            filterOrderFile = fc.getSelectedFile();
            lastDirectory = filterOrderFile.getParent();
            refreshFileCards();
        }
    }

    private void chooseInputFile() {
        JFileChooser fc = fileChooser("Open a VCF file");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            annotatedFile = fc.getSelectedFile();
            lastDirectory = annotatedFile.getParent();
            refreshFileCards();
        }
    }

    private void chooseOutputFile() {
        JFileChooser fc = fileChooser("Choose where to save the filtered variants");
        if (outFile != null) {
            fc.setSelectedFile(outFile);
        } else if (annotatedFile != null) {
            String base = annotatedFile.getName().replaceAll("(?i)(\\.vcf)?(\\.gz|\\.bz2|\\.zip)?$", "");
            fc.setSelectedFile(new File(fc.getCurrentDirectory(), base + "_filtered.vcf"));
        }
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            outFile = fc.getSelectedFile();
            String name = outFile.getName().toLowerCase();
            if (!name.endsWith(".txt") && !name.endsWith(".vcf") && !name.endsWith(".vcf.bz2") && !name.endsWith(".vcf.gz")) {
                outFile = new File(outFile.getAbsolutePath() + ".vcf");
            }
            lastDirectory = outFile.getParent();
            refreshFileCards();
        }
    }

    private void openFilterBuilder() {
        FilterBuilderDialog dialog = new FilterBuilderDialog(this, annotatedFile, filterOrderFile, lastDirectory, file -> {
            filterOrderFile = file;
            lastDirectory = file.getParent();
            statusLabel.setText("Filter file saved and selected");
        });
        dialog.setVisible(true);
        refreshFileCards();
    }

    private void refreshFileCards() {
        cardFilters.setChosen(filterOrderFile, filterOrderFile == null ? null : describeFilterFile(filterOrderFile));
        cardInput.setChosen(annotatedFile, annotatedFile == null ? null : humanSize(annotatedFile.length()));
        cardOutput.setChosen(outFile, outFile != null && outFile.exists() ? "exists, will be replaced" : null);
    }

    private static String describeFilterFile(File f) {
        int steps = 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.startsWith("#")) {steps++;}
            }
        } catch (IOException e) {
            return "can't be read";
        }
        return steps == 1 ? "1 step" : steps + " steps";
    }

    private static String humanSize(long bytes) {
        if (bytes < 1024) {return bytes + " B";}
        if (bytes < 1024 * 1024) {return String.format("%.1f KB", bytes / 1024.0);}
        if (bytes < 1024L * 1024 * 1024) {return String.format("%.1f MB", bytes / (1024.0 * 1024));}
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    // ===================================================== small helpers

    private void copyToClipboard(String text) {
        if (text == null || text.isEmpty()) {return;}
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        statusLabel.setText("Copied to the clipboard");
    }

    private void openWebsite() {
        try {
            Desktop.getDesktop().browse(java.net.URI.create(WEBSITE));
        } catch (IOException | UnsupportedOperationException ex) {
            Logger.getLogger(MainWindow.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void openOutputFolder() {
        File dir = outFile == null ? null : outFile.getAbsoluteFile().getParentFile();
        if (dir == null) {return;}
        try {
            Desktop.getDesktop().open(dir);
        } catch (IOException | UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, "The folder couldn't be opened:\n" + dir.getAbsolutePath(), "Open folder", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Shows the Guide tab, scrolled to a section (or the top when null). */
    public void showGuide(String section) {
        tabs.setSelectedComponent(guidePanel);
        guidePanel.showSection(section);
    }

    /** Handles the "app:" links in the guide, such as app:builder. */
    private void handleGuideAction(String action) {
        switch (action) {
            case "builder":
                tabs.setSelectedIndex(0);
                openFilterBuilder();
                break;
            case "filter":
                tabs.setSelectedIndex(0);
                break;
            default:
                break;
        }
    }

    // ============================================================ running

    private void setRunning(boolean running) {
        btnLetsFilter.setEnabled(!running);
        btnLetsFilter.setText(running ? "Filtering..." : "Let's Filter");
        btnStop.setEnabled(running);
        btnFilterBuilder.setEnabled(!running);
        btnFilterFileSelection.setEnabled(!running);
        btnAnnFileSelection.setEnabled(!running);
        btnOutPutSelection.setEnabled(!running);
        if (running) {btnOpenFolder.setEnabled(false);}
    }

    private void startFiltering() {
        if (filterOrderFile == null) {
            JOptionPane.showMessageDialog(this, "Step 1 is missing: create the filter steps or choose a filter file.", "Filter steps needed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (annotatedFile == null) {
            JOptionPane.showMessageDialog(this, "Step 2 is missing: choose the input VCF file.", "Input file needed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (outFile == null) {
            JOptionPane.showMessageDialog(this, "Step 3 is missing: choose where to save the output file.", "Output file needed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (outFile.getAbsoluteFile().equals(annotatedFile.getAbsoluteFile())) {
            JOptionPane.showMessageDialog(this, "The output file can't be the same as the input file.", "Output file", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (outFile.exists() && JOptionPane.showConfirmDialog(this, outFile.getName() + " already exists. Replace it?",
                "Replace output file", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        textArea.setText("");
        statusLabel.setText(" ");
        progBar.setValue(0);
        progBar.setString("Starting...");
        stopRequested = false;
        atEOF = false;
        setRunning(true);
        mainThread = new Thread(this::runFilterProcess, "123VCF-filter");
        mainThread.start();
    }

    private void stopFiltering() {
        int dialogResult = JOptionPane.showConfirmDialog(this, "Do you want to stop the process?\nThe output file will be incomplete.", "Stop?", JOptionPane.YES_NO_OPTION);
        if (dialogResult != JOptionPane.YES_OPTION) {return;}
        stopRequested = true;
        btnStop.setEnabled(false);
        progBar.setString("Stopping...");
    }

    /** Called on the filter thread when it ends, whatever the reason. */
    private void finishRun(boolean success) {
        SwingUtilities.invokeLater(() -> {
            setRunning(false);
            refreshFileCards();
            if (success) {
                btnOpenFolder.setEnabled(true);
                statusLabel.setText("Finished");
            } else if (stopRequested) {
                statusLabel.setText("Stopped");
            } else {
                statusLabel.setText("Not finished - see the message");
                if (progBar.getString().startsWith("Starting") || progBar.getString().startsWith("Reading")) {
                    progBar.setValue(0);
                    progBar.setString(READY_TEXT);
                }
            }
        });
    }

    public int getProgress() {
        if (atEOF) {return 100;}
        long bytesRead = posTrackInputStream.getPosition();
        return (int) (((float) bytesRead / fileLength) * 100);
    }

    public boolean validateVcfHeader(BufferedReader inputReader) throws IOException {
        headerVCF = new LinkedList<>();
        listOfAnnotations = new LinkedList<>();
        samples = null;
        String line;
        while ((line = inputReader.readLine()) != null && line.startsWith("#")) {
            headerVCF.add(line);
            if (!line.startsWith("##")) {
                String[] aLineBeforeFirstOneComponents = line.split("\t");
                if (aLineBeforeFirstOneComponents.length < 8) {
                    JOptionPane.showMessageDialog(this, "The input variants file isn't in the standard VCF format.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                samples = new LinkedList<>();
                if (aLineBeforeFirstOneComponents.length >= 10) {
                    for (int j = 9; j < aLineBeforeFirstOneComponents.length; j++) {
                        samples.add(new Sample(aLineBeforeFirstOneComponents[j]));
                    }
                }
                break;
            }
            if (line.toUpperCase().startsWith("##INFO=<ID=")) {listOfAnnotations.add(line.substring(11, line.indexOf(",")));}
            else if (line.toUpperCase().startsWith("##FORMAT=<ID=")) {listOfAnnotations.add("FORMAT" + line.substring(13, line.indexOf(",")));}
        }
        if (headerVCF.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The input file appears to be empty or not a VCF file.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (samples == null) {
            JOptionPane.showMessageDialog(this, "The input VCF file is missing the column header line (#CHROM POS ...).", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!headerVCF.get(0).toLowerCase().startsWith("##fileformat=vcf")) {
            JOptionPane.showMessageDialog(this, "It seems that the input variants are not in the standard VCF format.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public boolean writeTsvHeader(int type) throws FileNotFoundException, IOException {
        String outTSVname;
        if (type == 1) {
            outTSVname = outFile.getName().replaceAll("\\.vcf\\.gz$|\\.vcf\\.bz2$|\\.vcf$", ".txt");
        } else {
            outTSVname = outFile.getName().replaceAll("\\.vcf\\.gz$|\\.vcf\\.bz2$|\\.vcf$", "_SameFeatureVariants.txt");
        }
        OutputStream gStream = new FileOutputStream(new File(outFile.getAbsoluteFile().getParentFile(), outTSVname));
        streamTSV = new BufferedWriter(new OutputStreamWriter(gStream), 32768);
        StringBuilder sb = new StringBuilder(500);
        String[] headerLine = headerVCF.get(headerVCF.size() - 1).split("\t");
        for (int i = 0; i < headerLine.length; i++) {
            String string = headerLine[i];
            if (i == 0 && !string.trim().toUpperCase().equals("#CHROM")) {return false;}
            else if (i == 1 && !string.trim().toUpperCase().equals("POS")) {return false;}
            else if (i == 2 && !string.trim().toUpperCase().equals("ID")) {return false;}
            else if (i == 3 && !string.trim().toUpperCase().equals("REF")) {return false;}
            else if (i == 4 && !string.trim().toUpperCase().equals("ALT")) {return false;}
            else if (i == 5 && !string.trim().toUpperCase().equals("QUAL")) {return false;}
            else if (i == 6 && !string.trim().toUpperCase().equals("FILTER")) {return false;}
            else if (i == 7 && !string.trim().toUpperCase().equals("INFO")) {return false;}
            else if (i == 8 && !string.trim().toUpperCase().equals("FORMAT")) {return false;}
            switch (i) {
                case 0: sb.append("Chr").append("\t"); break;
                case 1: sb.append("Position").append("\t"); break;
                case 2: sb.append("ID").append("\t"); break;
                case 3: sb.append("REF").append("\t"); break;
                case 4: sb.append("ALT").append("\t"); break;
                case 5: sb.append("QUAL").append("\t"); break;
                case 6: sb.append("FILTER").append("\t"); break;
                default: break;
            }
        }
        listOfAnnotsForTSV = new LinkedList<>();
        for (int i = 0; i < listOfAnnotations.size(); i++) {
            String get = listOfAnnotations.get(i);
            if (!get.startsWith("FORMAT")) {
                listOfAnnotsForTSV.add(get);
                sb.append(get).append("\t");
            }
        }
        for (int i = 0; i < samples.size(); i++) {
            String sampleName = samples.get(i).getSampleName();
            for (int j = 0; j < listOfAnnotations.size(); j++) {
                String get = listOfAnnotations.get(j);
                if (get.startsWith("FORMAT")) {
                    get = get.replace("FORMAT", "");
                    listOfAnnotsForTSV.add(sampleName + "%" + get + "%FORMAT");
                    sb.append(sampleName).append("_").append(get).append("\t");
                }
            }
        }
        sb.append("\n");
        streamTSV.write(sb.toString());
        return true;
    }

    public boolean writeVariantToTsv(VcfVariant variant) throws IOException {
        StringBuilder sb = new StringBuilder(500);
        sb.append(variant.getChr()).append("\t");
        sb.append(variant.getPos()).append("\t");
        sb.append(variant.getID()).append("\t");
        sb.append(variant.getRef()).append("\t");
        sb.append(variant.getAlt()).append("\t");
        sb.append(variant.getQual().get(0)).append("\t");
        sb.append(variant.getFilter()).append("\t");
        for (int i = 0; i < listOfAnnotsForTSV.size(); i++) {
            String get = listOfAnnotsForTSV.get(i);
            if (!get.endsWith("FORMAT")) {
                LinkedList<String> toWrite = variant.searchForInfo(get.toUpperCase());
                if (toWrite == null) {toWrite = new LinkedList<>(); toWrite.add("NA");}
                if (toWrite.size() == 1) {
                    sb.append(toWrite.get(0)).append("\t");
                } else {
                    for (int j = 0; j < toWrite.size(); j++) {
                        if (j != 0) {sb.append(",");}
                        sb.append(toWrite.get(j));
                    }
                    sb.append("\t");
                }
            } else {
                get = get.replace("%FORMAT", "");
                String toWrite = variant.searchForFormat(get, samples);
                sb.append(toWrite).append("\t");
            }
        }
        sb.append("\n");
        streamTSV.write(sb.toString());
        return true;
    }

    private void runFilterProcess() {
        long startTime = System.currentTimeMillis();
        boolean success = false;
        try {
            fileLength = annotatedFile.length();
            String inVcfName = annotatedFile.getName();
            posTrackInputStream = new PositionTrackingInputStream(new FileInputStream(annotatedFile));
            InputStream contentInputStream = posTrackInputStream;
            if (inVcfName.toLowerCase().endsWith(".gz")) {
                contentInputStream = new ConcatGZIPInputStream(posTrackInputStream);
            } else if (inVcfName.toLowerCase().endsWith(".bz2")) {
                contentInputStream = new BZip2InputStream(posTrackInputStream, false);
            } else if (inVcfName.toLowerCase().endsWith(".zip")) {
                ZipInputStream zip = new ZipInputStream(posTrackInputStream);
                if (zip.getNextEntry() == null) {
                    JOptionPane.showMessageDialog(this, "The zip file is empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                contentInputStream = zip;
            }
            reader = new BufferedReader(new InputStreamReader(contentInputStream), 32768);
            progBar.setString("Reading the VCF header...");

            if (!validateVcfHeader(reader)) {return;}

            if (samples.size() >= 50 && chkboxMakeTSV.isSelected()) {
                int result = JOptionPane.showConfirmDialog(this, "There are " + samples.size() + " samples in the input VCF file.\n"
                        + "Creating the TSV tables can be really time-consuming. Continue?", "Warning", JOptionPane.YES_NO_OPTION);
                if (result != JOptionPane.YES_OPTION) {return;}
            }
            if (!processFilterOrders()) {return;}

            for (int i = 0; i < filters.length; i++) {
                VcfFilter current = filters[i];
                if (current.getFilterNameUpperCase().equals("QUAL")) {
                    String lastLineOfHeader = headerVCF.get(headerVCF.size() - 1);
                    String[] elements = lastLineOfHeader.split("\t");
                    if (!elements[5].toUpperCase().trim().equals("QUAL")) {
                        JOptionPane.showMessageDialog(this, current.getFilterName() + ", this annotation doesn't exist in the VCF file fields.\nIt seems that the input file isn't in VCF format.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (current.getFilterNameUpperCase().equals("BED")) {
                    String lastLineOfHeader = headerVCF.get(headerVCF.size() - 1);
                    String[] elements = lastLineOfHeader.split("\t");
                    if (!elements[1].toUpperCase().trim().equals("POS")) {
                        JOptionPane.showMessageDialog(this, current.getFilterName() + ", this annotation doesn't exist in the VCF file fields.\nIt seems that the input file isn't in VCF format.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (!listOfAnnotations.contains(current.getFilterName()) && !listOfAnnotations.contains(current.getFilterNameUpperCase())) {
                    JOptionPane.showMessageDialog(this, "Step " + (i + 1) + " uses \"" + current.getFilterName() + "\", but this annotation isn't defined in the header of the VCF file.\n"
                            + "Check its spelling (it is case-sensitive), or open the Filter Builder and read the annotations from this VCF.", "Unknown annotation", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            String nameOut = outFile.getName().toLowerCase();
            OutputStream gStream = new FileOutputStream(outFile);
            if (nameOut.endsWith(".gz")) {gStream = new GZIPOutputStream(gStream);}
            else if (nameOut.endsWith(".bz2")) {gStream = new BZip2OutputStream(gStream);}
            try (BufferedWriter stream = new BufferedWriter(new OutputStreamWriter(gStream), 32768)) {
                StringBuilder sb = new StringBuilder(500);
                String dateLog = new SimpleDateFormat("EEE d MMM yyyy").format(Calendar.getInstance().getTime());
                String timeLog = new SimpleDateFormat("HH:mm").format(Calendar.getInstance().getTime());
                headerVCF.add(headerVCF.size() - 1, "##Filtered by 123VCF, " + dateLog + ", " + timeLog);
                textArea.append(dateLog + ", " + timeLog + "\n");
                textArea.append("Input VCF file: " + inVcfName + "\n");
                textArea.append("Output files prefix: " + nameOut.replaceAll("\\.vcf\\.gz$|\\.vcf\\.bz2$|\\.vcf$", "") + "\n");
                for (int i = 0; i < headerVCF.size(); i++) {
                    String head = headerVCF.get(i);
                    if (i == 0) {sb.append(head);} else {sb.append('\n'); sb.append(head);}
                }
                sb.append('\n');
                stream.write(sb.toString());
                sb = new StringBuilder(500);
                progBar.setString("Filtration process...");
                if (filters.length == 1) {textArea.append(filters.length + " filter is defined.");
                } else {textArea.append(filters.length + " filters are defined.");}
                boolean tsv = chkboxMakeTSV.isSelected();
                if (tsv) {
                    if (!writeTsvHeader(1)) {
                        JOptionPane.showMessageDialog(this, "A problem in writing TSV file occured.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                int count = 0;
                int[] statsVars = new int[filters.length];
                String line;
                while ((line = reader.readLine()) != null && !stopRequested) {
                    count++;
                    if (count % 5000 == 0) {int s = getProgress(); progBar.setValue(s); progBar.setString("Filtration process..." + s + "%");}
                    VcfVariant v = new VcfVariant(line);
                    if (!v.isTrueVCFVariant()) {
                        JOptionPane.showMessageDialog(this, "Variant number " + count + " isn't in the standard VCF format (it has fewer than 9 columns).", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    VcfFilter barrierFilter = new VcfFilter();
                    boolean removeFlag = false;
                    for (int i = 0; i < filters.length; i++) {
                        VcfFilter currentFilter = filters[i];
                        if (!currentFilter.doFilter(v)) {
                            removeFlag = true; barrierFilter = currentFilter; break;}
                        statsVars[i]++;
                    }

                    if (!chkboxRemoveVariants.isSelected()) {
                        if (!removeFlag) {
                            for (int i = 0; i < v.getValuesBeforeProcess().length; i++) {
                                String value = v.getValuesBeforeProcess()[i];
                                if (i == 6) {value = "PASS";}
                                if (i != 0) {sb.append('\t');}
                                sb.append(value);
                            }
                            sb.append('\n');
                            stream.write(sb.toString());
                            sb = new StringBuilder(500);
                            if (tsv) {
                                if (!writeVariantToTsv(v)) {
                                    JOptionPane.showMessageDialog(this, "A problem in writing TSV file occured.", "Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                            }
                        } else {
                            for (int i = 0; i < v.getValuesBeforeProcess().length; i++) {
                                String value = v.getValuesBeforeProcess()[i];
                                if (i == 6) {value = barrierFilter.getFilterName();}
                                if (i != 0) {sb.append('\t');}
                                sb.append(value);
                            }
                            sb.append('\n');
                            stream.write(sb.toString());
                            sb = new StringBuilder(500);
                        }
                    } else if (!removeFlag) {
                        if (tsv) {
                            if (!writeVariantToTsv(v)) {
                                JOptionPane.showMessageDialog(this, "A problem in writing TSV file occured.", "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                        }
                        sb.append(v.getWholeLine());
                        sb.append('\n');
                        stream.write(sb.toString());
                        sb = new StringBuilder(500);
                    }
                }
                if (stopRequested) {
                    if (tsv) {streamTSV.close();}
                    progBar.setString("Stopped by user - the output files are incomplete");
                    textArea.append("\n################\nStopped by user after " + count + " variants. The output files are incomplete.");
                    return;
                }
                if (tsv) {
                    streamTSV.close();
                    progBar.setString("Writing same feature variants file...");
                    writeSameFeatureVariants();
                }
                atEOF = true;
                progBar.setValue(getProgress());
                progBar.setString(DONE_TEXT);
                textArea.append("\n################\nAll Variants: " + count);
                for (int i = 0; i < filters.length; i++) {
                    VcfFilter filter = filters[i];
                    String remainedVarsText;
                    if (statsVars[i] > 1) {remainedVarsText = " variants are survived after this filter.";}
                    else {remainedVarsText = " variant is survived after this filter.";}
                    textArea.append("\n" + (i + 1) + "- " + filter.getFilterName() + ": " + statsVars[i] + remainedVarsText);
                }
            }
            long end = System.currentTimeMillis();
            float sec = (end - startTime) / 1000F;
            textArea.append("\n################\nAll the processes have done in " + sec + " seconds");
            success = true;
        } catch (Exception ex) {
            Logger.getLogger(MainWindow.class.getName()).log(Level.SEVERE, null, ex);
            textArea.append("\n\nThe filtration stopped because of an error:\n" + ex);
            progBar.setString("Stopped because of an error");
        } finally {
            if (reader != null) {
                try {reader.close();} catch (IOException ignored) {}
                reader = null;
            }
            finishRun(success);
        }
    }

    public void writeSameFeatureVariants() throws IOException {
        for (int i = 0; i < filters.length; i++) {
            String fName = filters[i].getFilterNameUpperCase();
            if (fName.equals("BED")) {
                if (filters[i].getFilterOperator().equals("exclude")) {
                    JOptionPane.showMessageDialog(this, "As the operator of BED-based filter is \"exclude\" same feature variants file will not be generated.", "Note", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String[] chrBED = filters[i].getChrNamesBED();
                Integer[] startBED = filters[i].getStartPosBED();
                Integer[] endBED = filters[i].getEndPosBED();
                LinkedList<LinkedList<VcfVariant>> mainList = filters[i].getxLinkedList();
                writeTsvHeader(2);
                for (int j = 0; j < mainList.size(); j++) {
                    LinkedList<VcfVariant> get = mainList.get(j);
                    if (get.size() > 1) {
                        String tmp = "###" + chrBED[j] + "_" + startBED[j].toString() + "_" + endBED[j].toString() + "###\n";
                        streamTSV.write(tmp);
                        for (int k = 0; k < get.size(); k++) {
                            writeVariantToTsv(get.get(k));
                        }
                    }
                }
                streamTSV.close();
            }
        }
    }

    public boolean processFilterOrders() throws IOException {
        try (InputStream contentInputStream = new FileInputStream(filterOrderFile);
             BufferedReader filterOrderReader = new BufferedReader(new InputStreamReader(contentInputStream), 32768)) {
            String line;
            List<VcfFilter> filterList = new ArrayList<>();
            while ((line = filterOrderReader.readLine()) != null) {
                if (line.startsWith("#") || line.trim().length() == 0) {continue;}
                String[] whole = line.split("==");
                if (whole.length != 2) {JOptionPane.showMessageDialog(this, "Each filter should be defined in 2 sections separated by \"==\" characters.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;}
                String[] basics = whole[0].split(",");
                if (basics.length != 3) {JOptionPane.showMessageDialog(this, "The first section of filter definition should be contain 3 parts separated by \",\" character.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;}
                String filterName = basics[0].trim();
                int scenario = checkFilterScenario(basics[1].trim());
                if (scenario == -1) {JOptionPane.showMessageDialog(this, "User defined filter type can be \"text_exact\" or \"text_contain\" or \"numeric\". Nothing else.\nCorrect the type of \"" + basics[0] + "\" filter then try again.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;}
                if (!basics[2].trim().toLowerCase().equals("exclude") && !basics[2].trim().toLowerCase().equals("include")) {
                    JOptionPane.showMessageDialog(this, "User defined filter operator can be \"include\" or \"exclude\". Nothing else.\nCorrect the operator of \"" + basics[0] + "\" filter then try again.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;}
                List<String> userDefinedFilterParameters = new ArrayList<>(Arrays.asList(whole[1].split(",")));
                userDefinedFilterParameters = removeDuplicates(userDefinedFilterParameters);
                VcfFilter filter = new VcfFilter(filterName, scenario, basics[2].trim().toLowerCase(), userDefinedFilterParameters, samples);

                if (scenario == 2 && (filter.getFilterName().toUpperCase().equals("FORMATDP") || filter.getFilterName().toUpperCase().equals("FORMATGQ"))) {
                    if (!filter.validateDpGqScenarios()) {JOptionPane.showMessageDialog(this, "There is a problem in " + filter.getFilterName() + " filter order definition.", "Error", JOptionPane.ERROR_MESSAGE);
                        return false;}}
                if (scenario == 2 && !filter.getFilterNameUpperCase().equals("BED") && !filter.getFilterName().toUpperCase().equals("FORMATDP") && !filter.getFilterName().toUpperCase().equals("FORMATGQ")) {
                    if (!filter.validateNumericCommands()) {JOptionPane.showMessageDialog(this, "There is a problem in " + basics[0] + " numeric filter user defined actions.\nSolve it and try again.", "Error", JOptionPane.ERROR_MESSAGE);
                        return false;}}
                if (scenario == 2 && filter.getFilterNameUpperCase().equals("BED")) {
                    progBar.setString("Reading the BED file...");
                    if (!filter.validateBedFile(progBar)) {return false;}}
                if (scenario == 0 && filter.getFilterNameUpperCase().equals("FORMATGT")) {
                    if (!filter.validateGenotypeScenarios()) {JOptionPane.showMessageDialog(this, "There is a problem in genotype filter order definition.", "Error", JOptionPane.ERROR_MESSAGE);
                        return false;}}
                filterList.add(filter);
            }
            filters = filterList.toArray(new VcfFilter[0]);
            if (filters.length == 0) {JOptionPane.showMessageDialog(this, "There isn't any defined filter in the filter orders file.", "Error", JOptionPane.ERROR_MESSAGE);
                return false;}
            return true;
        } catch (FileNotFoundException e) {textArea.append("\nFilters order file error."); return false;}
    }

    public List<String> removeDuplicates(List<String> array) {
        List<String> uniqueItems = new ArrayList<>();
        array.stream().filter(s -> !uniqueItems.contains(s.trim())).forEachOrdered(s -> uniqueItems.add(s.trim()));
        return uniqueItems;
    }

    public int checkFilterScenario(String filterType) {
        switch (filterType.toLowerCase()) {
            case "text_exact": return 0;
            case "text_contain": return 1;
            case "numeric": return 2;
            default: break;
        }
        return -1;
    }

    public static void main(String args[]) {
        Ui.installLookAndFeel();
        JFrame frame = new JFrame("splashScreen");
        frame.setUndecorated(true);
        frame.setBackground(new Color(0, 0, 0, 0));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new SplashPanel());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setIconImage(Toolkit.getDefaultToolkit().getImage(MainWindow.class.getResource("Logo.png")));
        frame.setVisible(true);
        new Thread(() -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            java.awt.EventQueue.invokeLater(() -> {
                frame.dispose();
                new MainWindow().setVisible(true);
            });
        }).start();
    }
}
