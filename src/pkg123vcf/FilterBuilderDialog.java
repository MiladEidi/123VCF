package pkg123vcf;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.WindowConstants;

/**
 * A window where users build the filtration order file step by step, without
 * writing the file syntax by hand. Steps can be added, edited, reordered,
 * saved to a file and handed straight to the main window for filtering.
 *
 * @author Milad Eidi
 */
public class FilterBuilderDialog extends JDialog {

    private static final Font TITLE_FONT = Ui.font(Font.BOLD, 18f);
    private static final Font BOLD_FONT = Ui.font(Font.BOLD, 13f);
    private static final Font PLAIN_FONT = Ui.font(Font.PLAIN, 13f);
    private static final Font MONO_FONT = Ui.mono(12.5f);
    private static final Color HINT_COLOR = Ui.MUTED;
    private static final Color ERROR_COLOR = Ui.ERROR;
    private static final Color OK_COLOR = Ui.SUCCESS;

    private final DefaultListModel<FilterStep> stepsModel = new DefaultListModel<>();
    private final JList<FilterStep> stepsList = new JList<>(stepsModel);
    private final JTextArea filePreview = new JTextArea(7, 60);
    private final JLabel headerLabel = new JLabel();
    private final JLabel fileLabel = new JLabel();
    private final Consumer<File> onUse;
    private final JButton btnEdit = new JButton("Edit...");
    private final JButton btnDuplicate = new JButton("Duplicate");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnUp = new JButton("Move up");
    private final JButton btnDown = new JButton("Move down");

    private VcfHeaderInfo header;
    private File currentFile;
    private String lastDirectory;
    private boolean dirty = false;

    /**
     * @param owner       the main window
     * @param vcfFile     the input VCF selected in the main window, or null; its
     *                    annotations and samples are offered as choices
     * @param filterFile  the filter file selected in the main window, or null; it
     *                    is opened for editing
     * @param lastDir     folder to start file choosers in, or null
     * @param onUse       called with the saved file when the user chooses
     *                    "Save and use for filtering"
     */
    public FilterBuilderDialog(Frame owner, File vcfFile, File filterFile, String lastDir, Consumer<File> onUse) {
        super(owner, "123VCF - Filter Builder", true);
        this.onUse = onUse;
        this.lastDirectory = lastDir;
        buildUi();
        if (vcfFile != null && vcfFile.isFile()) {
            try {
                header = VcfHeaderInfo.read(vcfFile);
            } catch (IOException ex) {
                header = null;
            }
        }
        if (filterFile != null && filterFile.isFile()) {
            openFile(filterFile, false);
        }
        refresh();
        setSize(900, 640);
        setMinimumSize(new Dimension(720, 540));
        setLocationRelativeTo(owner);
    }

    // ------------------------------------------------------------------ UI

    private void buildUi() {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {closeWindow();}
        });

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        setContentPane(root);

        // Top: title, explanation and the VCF the choices come from
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Build your filter steps");
        title.setFont(TITLE_FONT);
        top.add(leftAligned(title));
        JLabel intro = new JLabel("<html>Variants go through the steps from top to bottom. "
                + "Only variants that pass <b>every</b> step end up in the output file.</html>");
        intro.setFont(PLAIN_FONT);
        top.add(leftAligned(intro));
        top.add(Box.createVerticalStrut(8));
        JPanel headerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerLabel.setFont(PLAIN_FONT);
        headerRow.add(headerLabel);
        headerRow.add(Box.createHorizontalStrut(10));
        JButton btnReadVcf = new JButton("Read annotations from a VCF...");
        btnReadVcf.setToolTipText("Read the header of a VCF file so its annotations and sample names can be picked from lists.");
        btnReadVcf.addActionListener(e -> chooseVcf());
        headerRow.add(btnReadVcf);
        top.add(leftAligned(headerRow));
        root.add(top, BorderLayout.NORTH);

        // Center: the list of steps with buttons, and the file preview
        JPanel center = new JPanel(new BorderLayout(0, 8));
        JPanel stepsPanel = new JPanel(new BorderLayout(8, 0));
        stepsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stepsList.setFont(Ui.font(Font.PLAIN, 13.5f));
        stepsList.setCellRenderer(new StepRenderer());
        stepsList.addListSelectionListener(e -> updateButtons());
        stepsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && stepsList.getSelectedIndex() >= 0) {editStep();}
            }
        });
        stepsList.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteStep");
        stepsList.getActionMap().put("deleteStep", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {deleteStep();}
        });
        stepsList.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editStep");
        stepsList.getActionMap().put("editStep", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {editStep();}
        });
        JScrollPane listScroll = new JScrollPane(stepsList);
        listScroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
        stepsPanel.add(section("Filter steps", "double-click a step to change it", listScroll), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 6));
        JButton btnAdd = Ui.primaryButton("+ Add step...");
        btnAdd.setFont(BOLD_FONT);
        btnAdd.addActionListener(e -> addStep());
        btnEdit.addActionListener(e -> editStep());
        btnDuplicate.addActionListener(e -> duplicateStep());
        btnDelete.addActionListener(e -> deleteStep());
        btnUp.addActionListener(e -> moveStep(-1));
        btnDown.addActionListener(e -> moveStep(1));
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDuplicate);
        buttons.add(btnDelete);
        buttons.add(btnUp);
        buttons.add(btnDown);
        JPanel buttonsHolder = new JPanel(new BorderLayout());
        buttonsHolder.setBorder(BorderFactory.createEmptyBorder(26, 0, 0, 0));
        buttonsHolder.add(buttons, BorderLayout.NORTH);
        stepsPanel.add(buttonsHolder, BorderLayout.EAST);
        center.add(stepsPanel, BorderLayout.CENTER);

        filePreview.setEditable(false);
        filePreview.setFont(MONO_FONT);
        filePreview.setBackground(Ui.SUBTLE_FILL);
        filePreview.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane previewScroll = new JScrollPane(filePreview);
        previewScroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
        center.add(section("What will be saved in the filter file", null, previewScroll), BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        // Bottom: open/new on the left, save/use/close on the right
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnOpen = new JButton("Open filter file...");
        btnOpen.addActionListener(e -> chooseAndOpenFile());
        JButton btnNew = new JButton("Start over");
        btnNew.addActionListener(e -> startOver());
        left.add(btnOpen);
        left.add(btnNew);
        fileLabel.setFont(PLAIN_FONT);
        fileLabel.setForeground(HINT_COLOR);
        left.add(fileLabel);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnSave = new JButton("Save filter file...");
        btnSave.addActionListener(e -> saveAs());
        JButton btnUse = Ui.primaryButton("Save and use for filtering");
        btnUse.setFont(BOLD_FONT);
        btnUse.setToolTipText("Save the file and select it as the filtration order file (Step 1) in the main window.");
        btnUse.addActionListener(e -> saveAndUse());
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> closeWindow());
        right.add(btnSave);
        right.add(btnUse);
        right.add(btnClose);
        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> closeWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** A bold heading (with an optional grey note) above a component. */
    private static JPanel section(String title, String note, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel t = new JLabel(title);
        t.setFont(BOLD_FONT);
        head.add(t);
        if (note != null) {
            JLabel n = new JLabel("   " + note);
            n.setFont(Ui.font(Font.PLAIN, 12f));
            n.setForeground(HINT_COLOR);
            head.add(n);
        }
        p.add(head, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private static JComponent leftAligned(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private class StepRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
            FilterStep step = (FilterStep) value;
            label.setText((index + 1) + ".  " + step.describe());
            label.setToolTipText(step.toLine());
            label.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));
            return label;
        }
    }

    private void refresh() {
        if (header == null) {
            headerLabel.setText("No VCF read yet - you can still type annotation and sample names.");
        } else {
            headerLabel.setText("Choices come from: " + header.getFileName() + "  ("
                    + header.getInfoFieldNames().size() + " annotations, " + header.getSamples().size() + " samples)");
        }
        fileLabel.setText(currentFile == null ? "  Not saved yet" : "  " + currentFile.getName() + (dirty ? " (unsaved changes)" : ""));
        filePreview.setText(buildFileText());
        filePreview.setCaretPosition(0);
        stepsList.repaint();
        updateButtons();
    }

    private void updateButtons() {
        int i = stepsList.getSelectedIndex();
        btnEdit.setEnabled(i >= 0);
        btnDuplicate.setEnabled(i >= 0);
        btnDelete.setEnabled(i >= 0);
        btnUp.setEnabled(i > 0);
        btnDown.setEnabled(i >= 0 && i < stepsModel.size() - 1);
    }

    private void changed() {
        dirty = true;
        refresh();
    }

    // ------------------------------------------------------------- steps

    private void addStep() {
        FilterStep step = new StepEditorDialog(this, null, header).showDialog();
        if (step != null) {
            stepsModel.addElement(step);
            stepsList.setSelectedIndex(stepsModel.size() - 1);
            changed();
        }
    }

    private void editStep() {
        int i = stepsList.getSelectedIndex();
        if (i < 0) {return;}
        FilterStep step = new StepEditorDialog(this, stepsModel.get(i), header).showDialog();
        if (step != null) {
            stepsModel.set(i, step);
            changed();
        }
    }

    private void duplicateStep() {
        int i = stepsList.getSelectedIndex();
        if (i < 0) {return;}
        stepsModel.add(i + 1, FilterStep.parse(stepsModel.get(i).toLine()));
        stepsList.setSelectedIndex(i + 1);
        changed();
    }

    private void deleteStep() {
        int i = stepsList.getSelectedIndex();
        if (i < 0) {return;}
        int answer = JOptionPane.showConfirmDialog(this, "Delete step " + (i + 1) + "?\n" + stepsModel.get(i).describe(),
                "Delete step", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {return;}
        stepsModel.remove(i);
        if (!stepsModel.isEmpty()) {stepsList.setSelectedIndex(Math.min(i, stepsModel.size() - 1));}
        changed();
    }

    private void moveStep(int delta) {
        int i = stepsList.getSelectedIndex();
        int j = i + delta;
        if (i < 0 || j < 0 || j >= stepsModel.size()) {return;}
        FilterStep step = stepsModel.remove(i);
        stepsModel.add(j, step);
        stepsList.setSelectedIndex(j);
        changed();
    }

    private void startOver() {
        if (!stepsModel.isEmpty() && JOptionPane.showConfirmDialog(this, "Remove all steps and start a new filter file?",
                "Start over", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        stepsModel.clear();
        currentFile = null;
        dirty = false;
        refresh();
    }

    // -------------------------------------------------------------- files

    private JFileChooser chooser(String title) {
        JFileChooser fc = lastDirectory == null ? new JFileChooser() : new JFileChooser(lastDirectory);
        fc.setDialogTitle(title);
        fc.setMultiSelectionEnabled(false);
        return fc;
    }

    private void chooseVcf() {
        JFileChooser fc = chooser("Choose a VCF file to read annotations and samples from");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {return;}
        File f = fc.getSelectedFile();
        lastDirectory = f.getParent();
        try {
            header = VcfHeaderInfo.read(f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The header of this file couldn't be read.\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    private void chooseAndOpenFile() {
        if (!confirmDiscard()) {return;}
        JFileChooser fc = chooser("Open a filtration order file");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {return;}
        openFile(fc.getSelectedFile(), true);
        refresh();
    }

    private void openFile(File f, boolean showErrors) {
        List<FilterStep> loaded = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            int n = 0;
            while ((line = br.readLine()) != null) {
                n++;
                if (line.trim().isEmpty() || line.startsWith("#")) {continue;}
                try {
                    loaded.add(FilterStep.parse(line));
                } catch (IllegalArgumentException ex) {
                    problems.add("Line " + n + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            if (showErrors) {
                JOptionPane.showMessageDialog(this, "The file couldn't be opened.\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        stepsModel.clear();
        for (FilterStep s : loaded) {stepsModel.addElement(s);}
        currentFile = f;
        lastDirectory = f.getParent();
        dirty = false;
        if (!problems.isEmpty()) {
            dirty = true;
            JOptionPane.showMessageDialog(this, "Some lines couldn't be understood and were left out:\n\n"
                    + String.join("\n", problems) + "\n\nThey will be dropped when you save.", "Filter file", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String buildFileText() {
        StringBuilder sb = new StringBuilder();
        sb.append("# 123VCF filtration order file (made with the Filter Builder)\n");
        sb.append("# Format: NAME, type, include|exclude == value1, value2, ...\n");
        sb.append("# Steps are applied from top to bottom; lines starting with # are ignored.\n");
        for (int i = 0; i < stepsModel.size(); i++) {
            FilterStep s = stepsModel.get(i);
            sb.append("\n# Step ").append(i + 1).append(": ").append(s.describe()).append('\n');
            sb.append(s.toLine()).append('\n');
        }
        return sb.toString();
    }

    /** Writes the steps to a file. Returns false if nothing was written. */
    private boolean writeTo(File f) {
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            w.write(buildFileText());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The filter file couldn't be saved.\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        currentFile = f;
        lastDirectory = f.getParent();
        dirty = false;
        refresh();
        return true;
    }

    private boolean checkHasSteps() {
        if (stepsModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one filter step first.", "Nothing to save", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean saveAs() {
        if (!checkHasSteps()) {return false;}
        JFileChooser fc = chooser("Save the filter file");
        fc.setSelectedFile(currentFile != null ? currentFile
                : new File(lastDirectory == null ? "" : lastDirectory, "filters.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {return false;}
        File f = fc.getSelectedFile();
        if (!f.getName().contains(".")) {f = new File(f.getAbsolutePath() + ".txt");}
        if (f.exists() && !f.equals(currentFile) && JOptionPane.showConfirmDialog(this, f.getName() + " already exists. Replace it?",
                "Replace file", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return false;
        }
        boolean ok = writeTo(f);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Saved " + stepsModel.size() + (stepsModel.size() == 1 ? " step" : " steps")
                    + " to:\n" + f.getAbsolutePath(), "Saved", JOptionPane.INFORMATION_MESSAGE);
        }
        return ok;
    }

    private void saveAndUse() {
        if (!checkHasSteps()) {return;}
        boolean saved;
        if (currentFile != null) {
            saved = !dirty || writeTo(currentFile);
        } else {
            saved = saveAs();
        }
        if (!saved) {return;}
        if (onUse != null) {onUse.accept(currentFile);}
        dispose();
    }

    private boolean confirmDiscard() {
        if (!dirty || stepsModel.isEmpty()) {return true;}
        int answer = JOptionPane.showConfirmDialog(this, "You have unsaved changes. Save them first?",
                "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION);
        if (answer == JOptionPane.YES_OPTION) {return currentFile != null ? writeTo(currentFile) : saveAs();}
        return answer == JOptionPane.NO_OPTION;
    }

    private void closeWindow() {
        if (confirmDiscard()) {dispose();}
    }

    // ========================================================= step editor

    /** The window used to create or change one filter step. */
    private static class StepEditorDialog extends JDialog {

        private static final String CARD_TEXT = "text";
        private static final String CARD_NUMBER = "number";
        private static final String CARD_BED = "bed";
        private static final String CARD_GT = "gt";
        private static final String CARD_SAMPLE_NUMBER = "sampleNumber";
        private static final String ALL_LABEL = "All samples";
        private static final String[] OPERATOR_LABELS = {
            ">=   at least", ">    more than", "<=   at most", "<    less than", "=    equal to"};
        private static final String[] GENOTYPE_LABELS = {
            "Heterozygous (0/1, 1/2)", "Homozygous alternative (1/1)", "Homozygous reference (0/0)"};

        private final VcfHeaderInfo header;
        private final JComboBox<FilterStep.Kind> kindCombo = new JComboBox<>(FilterStep.Kind.values());
        private final JTextArea kindHelp = new JTextArea(2, 40);
        private final JLabel fieldLabel = new JLabel("Annotation:");
        private final JComboBox<String> fieldCombo = new JComboBox<>();
        private final JLabel fieldHint = new JLabel(" ");
        private final JRadioButton rbKeep = new JRadioButton("Keep them", true);
        private final JRadioButton rbRemove = new JRadioButton("Remove them");
        private final CardLayout cards = new CardLayout();
        private final JPanel cardPanel = new JPanel(cards);
        private final JTextArea textValues = new JTextArea(6, 30);
        private final RowsPanel numberRows;
        private final RowsPanel gtRows;
        private final RowsPanel sampleNumberRows;
        private final DefaultListModel<String> bedModel = new DefaultListModel<>();
        private final JList<String> bedList = new JList<>(bedModel);
        private final JLabel lineLabel = new JLabel(" ");
        private final JLabel statusLabel = new JLabel(" ");
        private final Timer previewTimer;
        private FilterStep result;

        StepEditorDialog(JDialog owner, FilterStep existing, VcfHeaderInfo header) {
            super(owner, existing == null ? "Add a filter step" : "Change filter step", true);
            this.header = header;
            numberRows = new RowsPanel("+ Add condition", false, true);
            gtRows = new RowsPanel("+ Add sample", true, false);
            sampleNumberRows = new RowsPanel("+ Add sample", true, true);
            buildUi();
            if (existing != null) {
                load(existing);
            } else {
                numberRows.addRow(null);
                gtRows.addRow(null);
                sampleNumberRows.addRow(null);
            }
            kindChanged();
            previewTimer = new Timer(250, e -> updatePreview());
            previewTimer.start();
            pack();
            setSize(Math.max(getWidth(), 640), Math.max(getHeight(), 560));
            setLocationRelativeTo(owner);
        }

        FilterStep showDialog() {
            setVisible(true);
            return result;
        }

        @Override
        public void dispose() {
            previewTimer.stop();
            super.dispose();
        }

        private void buildUi() {
            JPanel root = new JPanel(new GridBagLayout());
            root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(4, 4, 4, 4);
            c.anchor = GridBagConstraints.WEST;
            c.fill = GridBagConstraints.HORIZONTAL;

            int row = 0;
            c.gridx = 0; c.gridy = row; c.weightx = 0;
            root.add(bold("Filter on:"), c);
            c.gridx = 1; c.weightx = 1;
            kindCombo.setFont(PLAIN_FONT);
            kindCombo.setMaximumRowCount(FilterStep.Kind.values().length);
            kindCombo.addActionListener(e -> kindChanged());
            root.add(kindCombo, c);

            row++;
            c.gridx = 1; c.gridy = row;
            kindHelp.setEditable(false);
            kindHelp.setOpaque(false);
            kindHelp.setLineWrap(true);
            kindHelp.setWrapStyleWord(true);
            kindHelp.setFont(PLAIN_FONT);
            kindHelp.setForeground(HINT_COLOR);
            kindHelp.setFocusable(false);
            root.add(kindHelp, c);

            row++;
            c.gridx = 0; c.gridy = row; c.weightx = 0;
            fieldLabel.setFont(BOLD_FONT);
            root.add(fieldLabel, c);
            c.gridx = 1; c.weightx = 1;
            fieldCombo.setEditable(true);
            fieldCombo.setFont(PLAIN_FONT);
            if (header != null) {
                for (String f : header.getInfoFieldNames()) {fieldCombo.addItem(f);}
            }
            fieldCombo.setSelectedItem("");
            root.add(fieldCombo, c);

            row++;
            c.gridx = 1; c.gridy = row;
            fieldHint.setFont(PLAIN_FONT);
            fieldHint.setForeground(HINT_COLOR);
            root.add(fieldHint, c);

            row++;
            c.gridx = 0; c.gridy = row; c.weightx = 0;
            root.add(bold("Matching variants:"), c);
            c.gridx = 1; c.weightx = 1;
            JPanel keepPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            ButtonGroup group = new ButtonGroup();
            group.add(rbKeep);
            group.add(rbRemove);
            rbKeep.setFont(PLAIN_FONT);
            rbRemove.setFont(PLAIN_FONT);
            rbKeep.setToolTipText("Only variants that match this step continue (include).");
            rbRemove.setToolTipText("Variants that match this step are dropped (exclude).");
            keepPanel.add(rbKeep);
            keepPanel.add(Box.createHorizontalStrut(16));
            keepPanel.add(rbRemove);
            root.add(keepPanel, c);

            row++;
            c.gridx = 0; c.gridy = row; c.gridwidth = 2; c.weightx = 1; c.weighty = 1;
            c.fill = GridBagConstraints.BOTH;
            cardPanel.add(buildTextCard(), CARD_TEXT);
            cardPanel.add(wrapRows("Conditions (a variant matches when all of them are true):", numberRows), CARD_NUMBER);
            cardPanel.add(buildBedCard(), CARD_BED);
            cardPanel.add(wrapRows("Samples (a variant matches when every row is true):", gtRows), CARD_GT);
            cardPanel.add(wrapRows("Samples (a variant matches when every row is true):", sampleNumberRows), CARD_SAMPLE_NUMBER);
            root.add(cardPanel, c);

            row++;
            c.gridy = row; c.weighty = 0;
            c.fill = GridBagConstraints.HORIZONTAL;
            JPanel previewPanel = new JPanel(new BorderLayout(0, 4));
            previewPanel.setBackground(Ui.SUBTLE_FILL);
            previewPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Ui.BORDER), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            JLabel previewTitle = new JLabel("Line written to the filter file");
            previewTitle.setFont(Ui.font(Font.BOLD, 12f));
            previewTitle.setForeground(HINT_COLOR);
            lineLabel.setFont(MONO_FONT);
            statusLabel.setFont(PLAIN_FONT);
            JPanel previewBody = new JPanel(new BorderLayout(0, 2));
            previewBody.setOpaque(false);
            previewBody.add(lineLabel, BorderLayout.NORTH);
            previewBody.add(statusLabel, BorderLayout.SOUTH);
            previewPanel.add(previewTitle, BorderLayout.NORTH);
            previewPanel.add(previewBody, BorderLayout.CENTER);
            root.add(previewPanel, c);

            row++;
            c.gridy = row;
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            JButton ok = Ui.primaryButton("OK");
            ok.setFont(BOLD_FONT);
            ok.setPreferredSize(new Dimension(90, ok.getPreferredSize().height));
            ok.addActionListener(e -> accept());
            JButton cancel = new JButton("Cancel");
            cancel.addActionListener(e -> dispose());
            buttons.add(ok);
            buttons.add(cancel);
            root.add(buttons, c);

            setContentPane(root);
            getRootPane().setDefaultButton(ok);
            getRootPane().registerKeyboardAction(e -> dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
            setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        }

        private static JLabel bold(String text) {
            JLabel l = new JLabel(text);
            l.setFont(BOLD_FONT);
            return l;
        }

        private JPanel buildTextCard() {
            JPanel p = new JPanel(new BorderLayout(0, 4));
            p.add(bold("Values - one per line:"), BorderLayout.NORTH);
            textValues.setFont(PLAIN_FONT);
            p.add(new JScrollPane(textValues), BorderLayout.CENTER);
            JLabel tip = new JLabel("Example: exonic on one line and splicing on the next. Case is ignored.");
            tip.setFont(PLAIN_FONT);
            tip.setForeground(HINT_COLOR);
            p.add(tip, BorderLayout.SOUTH);
            return p;
        }

        private JPanel buildBedCard() {
            JPanel p = new JPanel(new BorderLayout(0, 4));
            p.add(bold("BED files:"), BorderLayout.NORTH);
            bedList.setFont(PLAIN_FONT);
            p.add(new JScrollPane(bedList), BorderLayout.CENTER);
            JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            JButton add = new JButton("Add BED file...");
            add.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                fc.setDialogTitle("Choose BED files");
                fc.setMultiSelectionEnabled(true);
                if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    for (File f : fc.getSelectedFiles()) {
                        if (!bedModel.contains(f.getAbsolutePath())) {bedModel.addElement(f.getAbsolutePath());}
                    }
                }
            });
            JButton remove = new JButton("Remove selected");
            remove.addActionListener(e -> {
                for (String s : bedList.getSelectedValuesList()) {bedModel.removeElement(s);}
            });
            b.add(add);
            b.add(remove);
            p.add(b, BorderLayout.SOUTH);
            return p;
        }

        private JPanel wrapRows(String title, RowsPanel rows) {
            JPanel p = new JPanel(new BorderLayout(0, 4));
            p.add(bold(title), BorderLayout.NORTH);
            p.add(rows, BorderLayout.CENTER);
            return p;
        }

        private FilterStep.Kind kind() {return (FilterStep.Kind) kindCombo.getSelectedItem();}

        private void kindChanged() {
            FilterStep.Kind k = kind();
            String help = k.getHelp();
            if ((k == FilterStep.Kind.GENOTYPE || k.isSampleNumericKind()) && (header == null || header.getSamples().isEmpty())) {
                help += "\nTip: use \"Read annotations from a VCF\" in the builder to pick samples from a list.";
            }
            kindHelp.setText(help);
            boolean needsField = k.needsInfoField();
            fieldLabel.setVisible(needsField);
            fieldCombo.setVisible(needsField);
            fieldHint.setVisible(needsField);
            if (k.isTextKind()) {cards.show(cardPanel, CARD_TEXT);}
            else if (k.isPlainNumericKind()) {cards.show(cardPanel, CARD_NUMBER);}
            else if (k == FilterStep.Kind.BED) {cards.show(cardPanel, CARD_BED);}
            else if (k == FilterStep.Kind.GENOTYPE) {cards.show(cardPanel, CARD_GT);}
            else {cards.show(cardPanel, CARD_SAMPLE_NUMBER);}
            updatePreview();
        }

        private String fieldText() {
            Object o = fieldCombo.getEditor().getItem();
            return o == null ? "" : o.toString().trim();
        }

        private void updateFieldHint() {
            if (!kind().needsInfoField()) {return;}
            String f = fieldText();
            String text = " ";
            if (header != null && !f.isEmpty()) {
                String hint = header.getInfoHint(f);
                if (hint == null) {
                    text = "Not found in " + header.getFileName() + " - check the spelling.";
                } else {
                    text = hint;
                    String type = header.getInfoType(f);
                    boolean numericType = "Float".equalsIgnoreCase(type) || "Integer".equalsIgnoreCase(type);
                    if (numericType && kind().isTextKind()) {
                        text = "Tip: this annotation holds numbers - \"Annotation number\" may suit it better.  (" + hint + ")";
                    } else if (!numericType && type != null && !type.isEmpty() && kind() == FilterStep.Kind.INFO_NUMERIC) {
                        text = "Tip: this annotation holds text - a text filter may suit it better.  (" + hint + ")";
                    }
                }
            } else if (header == null && f.isEmpty()) {
                text = "Type the INFO annotation name exactly as it appears in your VCF file.";
            }
            if (text.length() > 110) {text = text.substring(0, 107) + "...";}
            fieldHint.setText(text);
        }

        private void load(FilterStep s) {
            kindCombo.setSelectedItem(s.getKind());
            fieldCombo.setSelectedItem(s.getField());
            rbKeep.setSelected(s.isKeep());
            rbRemove.setSelected(!s.isKeep());
            if (s.getKind().isTextKind()) {
                textValues.setText(String.join("\n", s.getValues()));
            } else if (s.getKind() == FilterStep.Kind.BED) {
                for (String v : s.getValues()) {bedModel.addElement(v);}
            }
            RowsPanel target = s.getKind().isPlainNumericKind() ? numberRows
                    : s.getKind() == FilterStep.Kind.GENOTYPE ? gtRows
                    : s.getKind().isSampleNumericKind() ? sampleNumberRows : null;
            for (FilterStep.Condition cond : s.getConditions()) {
                if (target != null) {target.addRow(cond);}
            }
            if (numberRows.isEmpty()) {numberRows.addRow(null);}
            if (gtRows.isEmpty()) {gtRows.addRow(null);}
            if (sampleNumberRows.isEmpty()) {sampleNumberRows.addRow(null);}
        }

        private FilterStep buildStep() {
            FilterStep s = new FilterStep();
            FilterStep.Kind k = kind();
            s.setKind(k);
            s.setKeep(rbKeep.isSelected());
            if (k.needsInfoField()) {s.setField(fieldText());}
            if (k.isTextKind()) {
                for (String line : textValues.getText().split("\\r?\\n")) {
                    String v = line.trim();
                    if (!v.isEmpty() && !s.getValues().contains(v)) {s.getValues().add(v);}
                }
            } else if (k == FilterStep.Kind.BED) {
                for (int i = 0; i < bedModel.size(); i++) {s.getValues().add(bedModel.get(i));}
            } else {
                RowsPanel rows = k.isPlainNumericKind() ? numberRows : k == FilterStep.Kind.GENOTYPE ? gtRows : sampleNumberRows;
                s.getConditions().addAll(rows.getConditions());
            }
            return s;
        }

        private void updatePreview() {
            updateFieldHint();
            FilterStep s = buildStep();
            String error = s.validate();
            if (error == null) {
                lineLabel.setText(s.toLine());
                statusLabel.setForeground(OK_COLOR);
                statusLabel.setText("Ready: " + s.describe());
            } else {
                lineLabel.setText(" ");
                statusLabel.setForeground(ERROR_COLOR);
                statusLabel.setText("Not ready yet: " + error);
            }
        }

        private void accept() {
            FilterStep s = buildStep();
            String error = s.validate();
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Please check this step", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (header != null && s.getKind().needsInfoField() && header.getInfoHint(s.getField()) == null) {
                int answer = JOptionPane.showConfirmDialog(this, "\"" + s.getField() + "\" isn't an annotation of " + header.getFileName()
                        + ".\nFiltering a VCF without it will stop with an error. Use it anyway?",
                        "Unknown annotation", JOptionPane.YES_NO_OPTION);
                if (answer != JOptionPane.YES_OPTION) {return;}
            }
            result = FilterStep.parse(s.toLine());
            dispose();
        }

        // ------------------------------------------------ condition rows

        private String[] sampleChoices() {
            List<String> list = new ArrayList<>();
            list.add(ALL_LABEL);
            if (header != null) {list.addAll(header.getSamples());}
            return list.toArray(new String[0]);
        }

        /** A list of condition rows with an "add" button; each row has its own delete button. */
        private class RowsPanel extends JPanel {
            private final boolean withSample;
            private final boolean numeric;
            private final JPanel rowsBox = new JPanel();
            private final List<Row> rows = new ArrayList<>();

            RowsPanel(String addLabel, boolean withSample, boolean numeric) {
                super(new BorderLayout(0, 4));
                this.withSample = withSample;
                this.numeric = numeric;
                rowsBox.setLayout(new BoxLayout(rowsBox, BoxLayout.Y_AXIS));
                JPanel holder = new JPanel(new BorderLayout());
                holder.add(rowsBox, BorderLayout.NORTH);
                JScrollPane scroll = new JScrollPane(holder);
                scroll.setBorder(BorderFactory.createEmptyBorder());
                scroll.getVerticalScrollBar().setUnitIncrement(16);
                add(scroll, BorderLayout.CENTER);
                JButton addButton = new JButton(addLabel);
                addButton.addActionListener(e -> addRow(null));
                JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                south.add(addButton);
                add(south, BorderLayout.SOUTH);
            }

            boolean isEmpty() {return rows.isEmpty();}

            void addRow(FilterStep.Condition cond) {
                Row r = new Row(cond);
                rows.add(r);
                rowsBox.add(r);
                rowsBox.revalidate();
                rowsBox.repaint();
            }

            void removeRow(Row r) {
                rows.remove(r);
                rowsBox.remove(r);
                rowsBox.revalidate();
                rowsBox.repaint();
            }

            List<FilterStep.Condition> getConditions() {
                List<FilterStep.Condition> list = new ArrayList<>();
                for (Row r : rows) {list.add(r.toCondition());}
                return list;
            }

            private class Row extends JPanel {
                private JComboBox<String> sample;
                private JComboBox<String> operator;
                private JComboBox<String> genotype;
                private JTextField number;

                Row(FilterStep.Condition cond) {
                    super(new FlowLayout(FlowLayout.LEFT, 6, 2));
                    setAlignmentX(Component.LEFT_ALIGNMENT);
                    if (withSample) {
                        sample = new JComboBox<>(sampleChoices());
                        sample.setEditable(true);
                        sample.setFont(PLAIN_FONT);
                        sample.setPreferredSize(new Dimension(190, sample.getPreferredSize().height));
                        sample.setToolTipText("Pick a sample or type its name exactly as in the VCF file.");
                        add(new JLabel("Sample"));
                        add(sample);
                        if (cond != null) {
                            sample.setSelectedItem(FilterStep.ALL_SAMPLES.equals(cond.sample) ? ALL_LABEL : cond.sample);
                        }
                    }
                    if (numeric) {
                        operator = new JComboBox<>(OPERATOR_LABELS);
                        operator.setFont(MONO_FONT);
                        number = new JTextField(8);
                        number.setFont(PLAIN_FONT);
                        add(new JLabel(withSample ? "must be" : "Value must be"));
                        add(operator);
                        add(number);
                        if (cond != null) {
                            for (int i = 0; i < FilterStep.OPERATORS.length; i++) {
                                if (FilterStep.OPERATORS[i].equals(cond.operator)) {operator.setSelectedIndex(i);}
                            }
                            number.setText(cond.value);
                        }
                    } else {
                        genotype = new JComboBox<>(GENOTYPE_LABELS);
                        genotype.setFont(PLAIN_FONT);
                        add(new JLabel("is"));
                        add(genotype);
                        if (cond != null) {
                            for (int i = 0; i < FilterStep.GENOTYPES.length; i++) {
                                if (FilterStep.GENOTYPES[i].equals(cond.value)) {genotype.setSelectedIndex(i);}
                            }
                        }
                    }
                    JButton del = new JButton("✕");
                    del.setToolTipText("Remove this row");
                    del.setMargin(new Insets(1, 6, 1, 6));
                    del.addActionListener(e -> removeRow(this));
                    add(del);
                    setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
                }

                FilterStep.Condition toCondition() {
                    String s = null;
                    if (sample != null) {
                        Object o = sample.getEditor().getItem();
                        s = o == null ? "" : o.toString().trim();
                        if (s.equalsIgnoreCase(ALL_LABEL) || s.equalsIgnoreCase(FilterStep.ALL_SAMPLES)) {s = FilterStep.ALL_SAMPLES;}
                    }
                    if (numeric) {
                        String raw = number.getText().trim();
                        String normalized = FilterStep.normalizeNumber(raw);
                        return new FilterStep.Condition(s, FilterStep.OPERATORS[operator.getSelectedIndex()],
                                normalized == null ? raw : normalized);
                    }
                    return new FilterStep.Condition(s, "=", FilterStep.GENOTYPES[genotype.getSelectedIndex()]);
                }
            }
        }
    }
}
