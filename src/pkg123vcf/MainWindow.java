package pkg123vcf;

import java.awt.Color;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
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
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.itadaki.bzip2.BZip2InputStream;
import org.itadaki.bzip2.BZip2OutputStream;

/**
 * @author Milad Eidi
 */

public class MainWindow extends javax.swing.JFrame {

    public MainWindow() {initComponents();}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        menuCopy = new javax.swing.JMenuItem();
        pnlMain = new javax.swing.JPanel();
        btnLetsFilter = new javax.swing.JButton();
        btnOutPutSelection = new javax.swing.JButton();
        btnAnnFileSelection = new javax.swing.JButton();
        btnFilterFileSelection = new javax.swing.JButton();
        btnFilterBuilder = new javax.swing.JButton();
        scrollTextArea = new javax.swing.JScrollPane();
        textArea = new javax.swing.JTextArea();
        lbl123VCF1 = new javax.swing.JLabel();
        lbl123VCF3 = new javax.swing.JLabel();
        chkboxRemoveVariants = new javax.swing.JCheckBox();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        chkboxMakeTSV = new javax.swing.JCheckBox();
        btnStop = new javax.swing.JButton();
        lbl123VCF4 = new javax.swing.JLabel();

        menuCopy.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkg123vcf/copy.png"))); // NOI18N
        menuCopy.setText("Copy selected text");
        menuCopy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuCopyActionPerformed(evt);
            }
        });
        jPopupMenu1.add(menuCopy);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("123VCF");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("Logo.png")));
        setResizable(false);

        pnlMain.setBackground(new java.awt.Color(204, 204, 204));
        pnlMain.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnLetsFilter.setBackground(new java.awt.Color(51, 204, 255));
        btnLetsFilter.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnLetsFilter.setText("Let's Filter");
        btnLetsFilter.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnLetsFilter.setContentAreaFilled(false);
        btnLetsFilter.setFocusPainted(false);
        btnLetsFilter.setOpaque(true);
        btnLetsFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLetsFilterActionPerformed(evt);
            }
        });
        pnlMain.add(btnLetsFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 220, 290, 50));

        btnOutPutSelection.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnOutPutSelection.setText("Output VCF file");
        btnOutPutSelection.setFocusPainted(false);
        btnOutPutSelection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOutPutSelectionActionPerformed(evt);
            }
        });
        pnlMain.add(btnOutPutSelection, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 140, 201, 40));

        btnAnnFileSelection.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAnnFileSelection.setText("Input VCF file");
        btnAnnFileSelection.setFocusPainted(false);
        btnAnnFileSelection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnnFileSelectionActionPerformed(evt);
            }
        });
        pnlMain.add(btnAnnFileSelection, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 80, 200, 40));

        btnFilterFileSelection.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnFilterFileSelection.setText("Filteration order file");
        btnFilterFileSelection.setFocusPainted(false);
        btnFilterFileSelection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFilterFileSelectionActionPerformed(evt);
            }
        });
        pnlMain.add(btnFilterFileSelection, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 20, 201, 40));

        btnFilterBuilder.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnFilterBuilder.setText("Create / edit filters...");
        btnFilterBuilder.setToolTipText("Build the filter steps in a simple window and save them as a filtration order file.");
        btnFilterBuilder.setFocusPainted(false);
        btnFilterBuilder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFilterBuilderActionPerformed(evt);
            }
        });
        pnlMain.add(btnFilterBuilder, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, 180, 40));

        textArea.setEditable(false);
        textArea.setBackground(new java.awt.Color(255, 255, 255));
        textArea.setColumns(20);
        textArea.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        textArea.setForeground(new java.awt.Color(51, 51, 51));
        textArea.setLineWrap(true);
        textArea.setRows(5);
        textArea.setWrapStyleWord(true);
        textArea.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        textArea.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                textAreaMouseReleased(evt);
            }
        });
        scrollTextArea.setViewportView(textArea);

        pnlMain.add(scrollTextArea, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 323, 703, 220));

        lbl123VCF1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbl123VCF1.setForeground(new java.awt.Color(51, 51, 51));
        lbl123VCF1.setText("Step 3:");
        pnlMain.add(lbl123VCF1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 140, -1, 40));

        lbl123VCF3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbl123VCF3.setForeground(new java.awt.Color(51, 51, 51));
        lbl123VCF3.setText("Step 2:");
        pnlMain.add(lbl123VCF3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 80, -1, 40));

        chkboxRemoveVariants.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkboxRemoveVariants.setForeground(new java.awt.Color(51, 51, 51));
        chkboxRemoveVariants.setSelected(true);
        chkboxRemoveVariants.setText("Remove filtered variants");
        chkboxRemoveVariants.setToolTipText("If it's unchecked, filtered variants will get tagged at the filter field in the output file.");
        chkboxRemoveVariants.setContentAreaFilled(false);
        pnlMain.add(chkboxRemoveVariants, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 180, -1, 30));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pkg123vcf/logoBuiltIn.png"))); // NOI18N
        jLabel2.setToolTipText("Check for updates here...");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });
        pnlMain.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 0, 220, 200));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("v1.0");
        pnlMain.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 170, -1, -1));

        chkboxMakeTSV.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkboxMakeTSV.setForeground(new java.awt.Color(51, 51, 51));
        chkboxMakeTSV.setSelected(true);
        chkboxMakeTSV.setText("Generate tab-delimited files of survived variants");
        chkboxMakeTSV.setToolTipText("TSV files include general TSV file and same feature variants which will be generated if a BED filter is defined in the filter orders file.");
        chkboxMakeTSV.setContentAreaFilled(false);
        pnlMain.add(chkboxMakeTSV, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 200, -1, 30));

        btnStop.setBackground(new java.awt.Color(204, 204, 204));
        btnStop.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnStop.setText("Stop");
        btnStop.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnStop.setContentAreaFilled(false);
        btnStop.setEnabled(false);
        btnStop.setFocusPainted(false);
        btnStop.setOpaque(true);
        btnStop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStopActionPerformed(evt);
            }
        });
        pnlMain.add(btnStop, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 240, 60, 30));

        lbl123VCF4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbl123VCF4.setForeground(new java.awt.Color(51, 51, 51));
        lbl123VCF4.setText("Step 1:");
        pnlMain.add(lbl123VCF4, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, 40));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMain, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        setSize(new java.awt.Dimension(739, 593));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    File annotatedFile;
    File outFile;
    String lastDirectory;
    BufferedReader reader;
    PositionTrackingInputStream posTrackInputStream;
    boolean atEOF = false;
    long fileLength;
    File filterOrderFile;
    VcfFilter[] filters;
    LinkedList<String> listOfAnnotations;
    LinkedList<Sample> samples;
    LinkedList<String> headerVCF;
    javax.swing.JProgressBar progBar = new javax.swing.JProgressBar();
    LinkedList<String> listOfAnnotsForTSV;
    BufferedWriter streamTSV;
    Thread mainThread;
    volatile boolean stopRequested = false;

    public int getProgress() {
        if (atEOF) {return 100;}
        long bytesRead = posTrackInputStream.getPosition();
        return (int) (((float) bytesRead / fileLength) * 100);
    }

    public void resetVariables(int type) {
        reader = null;
        btnLetsFilter.setEnabled(true);
        btnStop.setEnabled(false);
        btnStop.setBackground(new Color(204, 204, 204));
        if (type == 1) {
            annotatedFile = null;
            outFile = null;
            filterOrderFile = null;
        }
    }

    public void resetVisualContent(int type) {
        pnlMain.remove(progBar);
        textArea.setText("");
        atEOF = false;
        if (type == 1) {
            progBar.setStringPainted(true);
            progBar.setFont(new java.awt.Font("Segoe UI", 1, 16));
            pnlMain.add(progBar, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 285, 690, 35));
            javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
            getContentPane().setLayout(layout);
            layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(pnlMain, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
            layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
            setSize(new java.awt.Dimension(739, 593));
            setLocationRelativeTo(null);
        }
        pnlMain.revalidate();
        pnlMain.repaint();
    }

    private void btnAnnFileSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnnFileSelectionActionPerformed
        JFileChooser fileChooser;
        if (lastDirectory == null) {fileChooser = new JFileChooser();} else {fileChooser = new JFileChooser(lastDirectory);}
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setDialogTitle("Open a VCF file");
        if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            annotatedFile = fileChooser.getSelectedFile();
            lastDirectory = annotatedFile.getParent();
        }
    }//GEN-LAST:event_btnAnnFileSelectionActionPerformed

    public boolean validateVcfHeader(BufferedReader inputReader) throws IOException {
        headerVCF = new LinkedList<>();
        listOfAnnotations = new LinkedList<>();
        String line;
        while ((line = inputReader.readLine()) != null && line.startsWith("#")) {
            headerVCF.add(line);
            if (!line.startsWith("##")) {
                String[] aLineBeforeFirstOneComponents = line.split("\t");
                if (aLineBeforeFirstOneComponents.length < 8) {
                    JOptionPane.showMessageDialog(null, "The input variants file isn't in the standard VCF format.", "Error", JOptionPane.OK_OPTION);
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
            JOptionPane.showMessageDialog(null, "The input file appears to be empty or not a VCF file.", "Error", JOptionPane.OK_OPTION);
            return false;
        }
        if (samples == null) {
            JOptionPane.showMessageDialog(null, "The input VCF file is missing the column header line (#CHROM POS ...).", "Error", JOptionPane.OK_OPTION);
            return false;
        }
        if (!headerVCF.get(0).toLowerCase().startsWith("##fileformat=vcf")) {
            JOptionPane.showMessageDialog(null, "It seems that the input variants are not in the standard VCF format.", "Error", JOptionPane.OK_OPTION);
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
        OutputStream gStream = new FileOutputStream(outFile.getParent() + "/" + outTSVname);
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
        btnLetsFilter.setEnabled(false);
        try {
            fileLength = annotatedFile.length();
            String inVcfName = annotatedFile.getName();
            posTrackInputStream = new PositionTrackingInputStream(new FileInputStream(annotatedFile));
            InputStream contentInputStream = posTrackInputStream;
            if (inVcfName.toLowerCase().endsWith(".gz")) {contentInputStream = new ConcatGZIPInputStream(posTrackInputStream);
            } else if (inVcfName.toLowerCase().endsWith(".bz2")) {contentInputStream = new BZip2InputStream(posTrackInputStream, false);
            } else if (inVcfName.toLowerCase().endsWith(".zip")) {contentInputStream = new ZipInputStream(posTrackInputStream);}
            reader = new BufferedReader(new InputStreamReader(contentInputStream), 32768);
            btnStop.setEnabled(true);
            btnStop.setBackground(new Color(255, 153, 153));

            progBar.setStringPainted(true);
            progBar.setFont(new java.awt.Font("Segoe UI", 1, 16));
            pnlMain.add(progBar, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 285, 690, 35));
            javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
            getContentPane().setLayout(layout);
            layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(pnlMain, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
            layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
            setSize(new java.awt.Dimension(739, 593));
            setLocationRelativeTo(null);

            if (!validateVcfHeader(reader)) {resetVariables(1); return;}

            if (samples.size() >= 50 && chkboxMakeTSV.isSelected()) {
                int result = JOptionPane.showConfirmDialog(null, "There are " + samples.size() + " samples information in the input VCF file.\n"
                        + "You also enabled 123VCF to make output TSV file. It can really time-consuming. Are you sure?", "Warning", JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.NO_OPTION) {
                    resetVariables(0);
                    resetVisualContent(0);
                    return;
                }
            }
            if (!processFilterOrders()) {resetVariables(1); return;}

            for (int i = 0; i < filters.length; i++) {
                VcfFilter current = filters[i];
                if (current.getFilterNameUpperCase().equals("QUAL")) {
                    String lastLineOfHeader = headerVCF.get(headerVCF.size() - 1);
                    String[] elements = lastLineOfHeader.split("\t");
                    if (!elements[5].toUpperCase().trim().equals("QUAL")) {
                        JOptionPane.showMessageDialog(null, current.getFilterName() + ", this annotation doesn't exist in the VCF file fields.\nIt seems that the input file isn't in VCF format.", "Error", JOptionPane.OK_OPTION);
                        resetVariables(1); return;}
                } else if (current.getFilterNameUpperCase().equals("BED")) {
                    String lastLineOfHeader = headerVCF.get(headerVCF.size() - 1);
                    String[] elements = lastLineOfHeader.split("\t");
                    if (!elements[1].toUpperCase().trim().equals("POS")) {
                        JOptionPane.showMessageDialog(null, current.getFilterName() + ", this annotation doesn't exist in the VCF file fields.\nIt seems that the input file isn't in VCF format.", "Error", JOptionPane.OK_OPTION);
                        resetVariables(1); return;}
                } else if (!listOfAnnotations.contains(current.getFilterName()) && !listOfAnnotations.contains(current.getFilterNameUpperCase())) {
                    JOptionPane.showMessageDialog(null, current.getFilterName() + ", this annotation doesn't exist in the VCF file based on the VCF header.", "Error", JOptionPane.OK_OPTION);
                    resetVariables(1); return;}
            }

            if (progBar.getString().equals("All the processes finished successfully!") || progBar.getString().startsWith("Filtration process")) {
                resetVisualContent(1);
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
                        JOptionPane.showMessageDialog(null, "A problem in writing TSV file occured.", "Error", JOptionPane.OK_OPTION);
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
                        JOptionPane.showMessageDialog(null, "A variant found that isn't in the standard VCF format.", "Error", JOptionPane.OK_OPTION);
                        resetVisualContent(0); resetVariables(1); return;}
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
                                    JOptionPane.showMessageDialog(null, "A problem in writing TSV file occured.", "Error", JOptionPane.OK_OPTION);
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
                                JOptionPane.showMessageDialog(null, "A problem in writing TSV file occured.", "Error", JOptionPane.OK_OPTION);
                                return;
                            }
                        }
                        sb.append(v.getWholeLine());
                        sb.append('\n');
                        stream.write(sb.toString());
                        sb = new StringBuilder(500);
                    }
                }
                if (tsv) {
                    streamTSV.close();
                    progBar.setString("Writing same feature variants file...");
                    writeSameFeatureVariants();
                }
                atEOF = true;
                progBar.setValue(getProgress());
                progBar.setString("All the processes finished successfully!");
                textArea.append("\n################\nAll Variants: " + count);
                for (int i = 0; i < filters.length; i++) {
                    VcfFilter filter = filters[i];
                    String remainedVarsText = "";
                    if (statsVars[i] > 1) {remainedVarsText = " variants are survived after this filter.";}
                    else if (statsVars[i] <= 1) {remainedVarsText = " variant is survived after this filter.";}
                    textArea.append("\n" + (i + 1) + "- " + filter.getFilterName() + ": " + statsVars[i] + remainedVarsText);
                }
                reader.close();
            }
            long end = System.currentTimeMillis();
            float sec = (end - startTime) / 1000F;
            textArea.append("\n################\nAll the processes have done in " + sec + " seconds");
            resetVariables(1);
        } catch (IOException ex) {Logger.getLogger(MainWindow.class.getName()).log(Level.SEVERE, null, ex);}
        catch (Exception ex) {Logger.getLogger(MainWindow.class.getName()).log(Level.SEVERE, null, ex);}
    }

    private void btnLetsFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLetsFilterActionPerformed
        if (filterOrderFile == null) {JOptionPane.showMessageDialog(null, "Select user defined filteration order file and then filter again.", "Error", JOptionPane.OK_OPTION);
            return;}
        if (annotatedFile == null) {JOptionPane.showMessageDialog(null, "Select an annotated VCF file and then filter again.", "Error", JOptionPane.OK_OPTION);
            return;}
        if (outFile == null) {JOptionPane.showMessageDialog(null, "Specify the output VCF file.", "Error", JOptionPane.OK_OPTION);
            return;}
        textArea.setText("");
        pnlMain.remove(progBar);
        pnlMain.revalidate();
        pnlMain.repaint();
        stopRequested = false;
        mainThread = new Thread(this::runFilterProcess);
        mainThread.start();
    }//GEN-LAST:event_btnLetsFilterActionPerformed

    public void writeSameFeatureVariants() throws IOException {
        for (int i = 0; i < filters.length; i++) {
            String fName = filters[i].getFilterNameUpperCase();
            if (fName.equals("BED")) {
                if (filters[i].getFilterOperator().equals("exclude")) {
                    JOptionPane.showMessageDialog(null, "As the operator of BED-based filter is \"exclude\" same feature variants file will not be generated.", "Error", JOptionPane.OK_OPTION);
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
            }
        }
        streamTSV.close();
    }

    public boolean processFilterOrders() throws IOException {
        try (InputStream contentInputStream = new FileInputStream(filterOrderFile);
             BufferedReader filterOrderReader = new BufferedReader(new InputStreamReader(contentInputStream), 32768)) {
            String line;
            List<VcfFilter> filterList = new ArrayList<>();
            while ((line = filterOrderReader.readLine()) != null) {
                if (line.startsWith("#") || line.trim().length() == 0) {continue;}
                String[] whole = line.split("==");
                if (whole.length != 2) {JOptionPane.showMessageDialog(null, "Each filter should be defined in 2 sections separated by \"==\" characters.", "Error", JOptionPane.OK_OPTION);
                    return false;}
                String[] basics = whole[0].split(",");
                if (basics.length != 3) {JOptionPane.showMessageDialog(null, "The first section of filter definition should be contain 3 parts separated by \",\" character.", "Error", JOptionPane.OK_OPTION);
                    return false;}
                String filterName = basics[0].trim();
                int scenario = checkFilterScenario(basics[1].trim());
                if (scenario == -1) {JOptionPane.showMessageDialog(null, "User defined filter type can be \"text_exact\" or \"text_contain\" or \"numeric\". Nothing else.\nCorrect the type of \"" + basics[0] + "\" filter then try again.", "Error", JOptionPane.OK_OPTION);
                    return false;}
                if (!basics[2].trim().toLowerCase().equals("exclude") && !basics[2].trim().toLowerCase().equals("include")) {
                    JOptionPane.showMessageDialog(null, "User defined filter operator can be \"include\" or \"exclude\". Nothing else.\nCorrect the operator of \"" + basics[0] + "\" filter then try again.", "Error", JOptionPane.OK_OPTION);
                    return false;}
                List<String> userDefinedFilterParameters = new ArrayList<>(Arrays.asList(whole[1].split(",")));
                userDefinedFilterParameters = removeDuplicates(userDefinedFilterParameters);
                VcfFilter filter = new VcfFilter(filterName, scenario, basics[2].trim().toLowerCase(), userDefinedFilterParameters, samples);

                if (scenario == 2 && (filter.getFilterName().toUpperCase().equals("FORMATDP") || filter.getFilterName().toUpperCase().equals("FORMATGQ"))) {
                    if (!filter.validateDpGqScenarios()) {JOptionPane.showMessageDialog(null, "There is a problem in " + filter.getFilterName() + " filter order definition.", "Error", JOptionPane.OK_OPTION);
                        return false;}}
                if (scenario == 2 && !filter.getFilterNameUpperCase().equals("BED") && !filter.getFilterName().toUpperCase().equals("FORMATDP") && !filter.getFilterName().toUpperCase().equals("FORMATGQ")) {
                    if (!filter.validateNumericCommands()) {JOptionPane.showMessageDialog(null, "There is a problem in " + basics[0] + " numeric filter user defined actions.\nSolve it and try again.", "Error", JOptionPane.OK_OPTION);
                        return false;}}
                if (scenario == 2 && filter.getFilterNameUpperCase().equals("BED")) {
                    progBar.setString("Reading the BED file...");
                    if (!filter.validateBedFile(progBar)) {return false;}}
                if (scenario == 0 && filter.getFilterNameUpperCase().equals("FORMATGT")) {
                    if (!filter.validateGenotypeScenarios()) {JOptionPane.showMessageDialog(null, "There is a problem in genotype filter order definition.", "Error", JOptionPane.OK_OPTION);
                        return false;}}
                filterList.add(filter);
            }
            filters = filterList.toArray(new VcfFilter[0]);
            if (filters.length == 0) {JOptionPane.showMessageDialog(null, "There isn't any defined filter in the filter orders file.", "Error", JOptionPane.OK_OPTION);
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

    private void btnOutPutSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOutPutSelectionActionPerformed
        JFileChooser fileChooser;
        if (lastDirectory == null) {fileChooser = new JFileChooser();
        } else {fileChooser = new JFileChooser(lastDirectory);}
        fileChooser.setDialogTitle("Specify a file to save output");
        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            outFile = fileChooser.getSelectedFile();
            if (!outFile.getName().toLowerCase().endsWith(".txt")
                    && !outFile.getName().toLowerCase().endsWith(".vcf")
                    && !outFile.getName().toLowerCase().endsWith(".vcf.bz2")
                    && !outFile.getName().toLowerCase().endsWith(".vcf.gz")) {
                outFile = new File(outFile.getAbsolutePath() + ".vcf");
            }
        }
    }//GEN-LAST:event_btnOutPutSelectionActionPerformed

    private void btnFilterFileSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterFileSelectionActionPerformed
        JFileChooser fileChooser;
        if (lastDirectory == null) {fileChooser = new JFileChooser();} else {fileChooser = new JFileChooser(lastDirectory);}
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setDialogTitle("Open the filtration order text file");
        if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            filterOrderFile = fileChooser.getSelectedFile();
            lastDirectory = filterOrderFile.getParent();
            btnFilterFileSelection.setToolTipText(filterOrderFile.getAbsolutePath());
        }
    }//GEN-LAST:event_btnFilterFileSelectionActionPerformed

    private void btnFilterBuilderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterBuilderActionPerformed
        FilterBuilderDialog dialog = new FilterBuilderDialog(this, annotatedFile, filterOrderFile, lastDirectory, file -> {
            filterOrderFile = file;
            lastDirectory = file.getParent();
            btnFilterFileSelection.setToolTipText(file.getAbsolutePath());
            textArea.setText("Filtration order file is ready and selected:\n" + file.getAbsolutePath()
                    + "\n\nNext: choose the input VCF file (Step 2) and the output file (Step 3), then press \"Let's Filter\".");
        });
        dialog.setVisible(true);
    }//GEN-LAST:event_btnFilterBuilderActionPerformed

    private void btnStopActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStopActionPerformed
        int dialogResult = JOptionPane.showConfirmDialog(null, "Do you want to stop the process?", "Stop?!", JOptionPane.YES_NO_OPTION);
        if (dialogResult == JOptionPane.NO_OPTION || dialogResult == JOptionPane.CLOSED_OPTION) {return;}
        stopRequested = true;
        mainThread.interrupt();
        resetVariables(1);
    }//GEN-LAST:event_btnStopActionPerformed

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        String url_open = "https://sourceforge.net/projects/project123vcf/";
        try {java.awt.Desktop.getDesktop().browse(java.net.URI.create(url_open));} catch (IOException ex) {
            Logger.getLogger(MainWindow.class.getName()).log(Level.SEVERE, null, ex);}
    }//GEN-LAST:event_jLabel2MouseClicked

    private void textAreaMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_textAreaMouseReleased
        if (evt.isPopupTrigger() || SwingUtilities.isRightMouseButton(evt)) {
            if (textArea.getSelectedText() != null) {menuCopy.setEnabled(true);} else {menuCopy.setEnabled(false);}
            jPopupMenu1.show(this.textArea, evt.getX(), evt.getY());
        }
    }//GEN-LAST:event_textAreaMouseReleased

    private void menuCopyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuCopyActionPerformed
        StringSelection stringSelection = new StringSelection(textArea.getSelectedText());
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(stringSelection, null);
    }//GEN-LAST:event_menuCopyActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainWindow.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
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
                frame.setVisible(false);
                new MainWindow().setVisible(true);
            });
        }).start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnnFileSelection;
    private javax.swing.JButton btnFilterBuilder;
    private javax.swing.JButton btnFilterFileSelection;
    private javax.swing.JButton btnLetsFilter;
    private javax.swing.JButton btnOutPutSelection;
    private javax.swing.JButton btnStop;
    private javax.swing.JCheckBox chkboxMakeTSV;
    private javax.swing.JCheckBox chkboxRemoveVariants;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JLabel lbl123VCF1;
    private javax.swing.JLabel lbl123VCF3;
    private javax.swing.JLabel lbl123VCF4;
    private javax.swing.JMenuItem menuCopy;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JScrollPane scrollTextArea;
    private javax.swing.JTextArea textArea;
    // End of variables declaration//GEN-END:variables
}
