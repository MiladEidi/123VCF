package pkg123vcf;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;

/**
 * @author Milad Eidi
 */

public class VcfFilter {

    String filterName;
    int filterScenario;
    String filterOperator;
    List<String> commands;
    NumericAction[] numericActions;
    LinkedList<Sample> samples;
    LinkedList<String> sampleNamesToFilterGT;
    LinkedList<String> GTFilters;
    int positionOfFilterInFormatField;
    String filterNameUpperCase;
    String[] chrNamesBED;
    Integer[] startPosBED;
    Integer[] endPosBED;
    LinkedList<LinkedList<VcfVariant>> xLinkedList;
    PositionTrackingInputStream posTrackInputStream;
    boolean atEOF = false;
    long fileLength;
    private static final Pattern PATTERN_NUMBER = Pattern.compile("([1-9]\\d*(\\.\\d*[1-9])?|0\\.\\d*[1-9]+)|\\d+(\\.\\d*[1-9])?");
    private static final Pattern PATTERN_OPERATOR = Pattern.compile("[><=]+");

    public VcfFilter(String filterName, int scenario, String filterOperator, List<String> commands, LinkedList<Sample> samples) {
        this.filterName = filterName;
        this.filterScenario = scenario;
        this.filterOperator = filterOperator;
        this.commands = commands;
        for (int i = 0; i < this.commands.size(); i++) {
            this.commands.set(i, this.commands.get(i).replace("\"", ""));
        }
        this.samples = samples;
        if (filterName.toUpperCase().equals("GENOTYPE")) {
            this.filterName = "FORMATGT";
        }
        this.filterNameUpperCase = this.filterName.toUpperCase();
    }

    public VcfFilter() {
    }

    public int getProgress() {
        if (atEOF) {return 100;}
        long bytesRead = posTrackInputStream.getPosition();
        return (int) (((float) bytesRead / fileLength) * 100);
    }

    public String getFilterOperator() {return filterOperator;}

    public boolean validateBedFile(JProgressBar progBar) throws FileNotFoundException, IOException {
        LinkedList<String> chr = new LinkedList<>();
        LinkedList<Integer> start = new LinkedList<>();
        LinkedList<Integer> end = new LinkedList<>();
        xLinkedList = new LinkedList<>();
        for (int i = 0; i < commands.size(); i++) {
            String get = commands.get(i).trim();
            File file = new File(get);
            if (!file.isFile()) {JOptionPane.showMessageDialog(null, "It seems the defined BED file isn't a real file!", "Error", JOptionPane.OK_OPTION);return false;}
            posTrackInputStream = new PositionTrackingInputStream(new FileInputStream(file));
            fileLength = file.length();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(posTrackInputStream), 32768)) {
                String line;
                int count = 0;
                while ((line = br.readLine()) != null) {
                    if (line.trim().length() == 0) {continue;}
                    count++;
                    if (count % 5000 == 0) {
                        int s = getProgress();
                        progBar.setValue(s);
                        progBar.setString("Reading the BED file... " + s + "%");}
                    String[] tmp = line.split("\t");
                    if (tmp.length < 3) {
                        JOptionPane.showMessageDialog(null, "It seems the BED file isn't in the right format", "Error", JOptionPane.OK_OPTION);
                        return false;
                    }
                    try {
                        String chrt = tmp[0].trim();
                        int startt = Integer.parseInt(tmp[1].trim());
                        int endt = Integer.parseInt(tmp[2].trim());
                        if (chr.contains(chrt) && start.contains(startt) && end.contains(endt)) {continue;}
                        chr.add(chrt);
                        start.add(startt);
                        end.add(endt);
                        xLinkedList.add(new LinkedList<>());
                    } catch (NumberFormatException e) {
                        System.out.println("problem in reading BED file.");
                        return false;
                    }
                }
            }
        }
        atEOF = true;
        progBar.setValue(getProgress());
        chrNamesBED = chr.toArray(new String[0]);
        startPosBED = start.toArray(new Integer[0]);
        endPosBED = end.toArray(new Integer[0]);
        return true;
    }

    public String getFilterNameUpperCase() {return filterNameUpperCase;}

    public int parseFormat(VcfVariant variant) {
        String[] formats = variant.getFormat().split(":");
        String tmp;
        switch (filterNameUpperCase) {
            case "FORMATGT":
                tmp = "GT";
                break;
            case "FORMATDP":
                tmp = "DP";
                break;
            case "FORMATGQ":
                tmp = "GQ";
                break;
            default:
                tmp = null;
                break;
        }
        if (tmp == null) {return -1;}

        for (int i = 0; i < formats.length; i++) {
            String format = formats[i];
            if (format.trim().toUpperCase().equals(tmp)) {
                return i;
            }
        }
        JOptionPane.showMessageDialog(null, filterName + " doesn't exist in the Format field of the VCF file.", "Error", JOptionPane.OK_OPTION);
        throw new IllegalStateException("VCF format error");
    }

    public String getFilterName() {return filterName;}

    public boolean validateGenotypeScenarios() {
        boolean detectionFlag = false;
        sampleNamesToFilterGT = new LinkedList<>();
        GTFilters = new LinkedList<>();
        for (int i = 0; i < commands.size(); i++) {
            String eachsampleGT = commands.get(i).trim();
            String[] elements = eachsampleGT.replace("\"", "").split("=");
            if (elements.length != 2) {return false;}
            String currentSampleName = elements[0].trim().toUpperCase();
            String sampleNameTmp;
            if (samples.isEmpty()) {
                JOptionPane.showMessageDialog(null, "The VCF file doesn't have sample-based information.", "Error", JOptionPane.OK_OPTION);return false;}
            for (int j = 0; j < samples.size(); j++) {
                String get = samples.get(j).getSampleName().trim();
                if (currentSampleName.equals("ALL")) {
                    sampleNameTmp = get.toUpperCase();
                } else {sampleNameTmp = currentSampleName;}
                if (sampleNameTmp.equals(get.toUpperCase())) {
                    if (sampleNamesToFilterGT.contains(get)) {
                        JOptionPane.showMessageDialog(null, "A sample name can't be defined more than one time in the genotype filter.", "Error", JOptionPane.OK_OPTION);return false;}
                    sampleNamesToFilterGT.add(get);
                    if (elements[1].trim().toUpperCase().equals("HOM")
                            || elements[1].trim().toUpperCase().equals("1/1")
                            || elements[1].trim().toUpperCase().equals("1|1")
                            || elements[1].trim().toUpperCase().equals("2/2")
                            || elements[1].trim().toUpperCase().equals("2|2")) {
                        GTFilters.add("HOM");
                    } else if (elements[1].trim().toUpperCase().equals("HET")
                            || elements[1].trim().toUpperCase().equals("0/1")
                            || elements[1].trim().toUpperCase().equals("1/0")
                            || elements[1].trim().toUpperCase().equals("1|0")
                            || elements[1].trim().toUpperCase().equals("0|1")
                            || elements[1].trim().toUpperCase().equals("0|2")
                            || elements[1].trim().toUpperCase().equals("0/2")
                            || elements[1].trim().toUpperCase().equals("2|0")
                            || elements[1].trim().toUpperCase().equals("2/0")
                            || elements[1].trim().toUpperCase().equals("1|2")
                            || elements[1].trim().toUpperCase().equals("1/2")
                            || elements[1].trim().toUpperCase().equals("2|1")
                            || elements[1].trim().toUpperCase().equals("2/1")) {
                        GTFilters.add("HET");
                    } else if (elements[1].trim().toUpperCase().equals("0/0")
                            || elements[1].trim().toUpperCase().equals("0|0")
                            || elements[1].trim().toUpperCase().equals("REFHOM")) {GTFilters.add("REFHOM");}
                    detectionFlag = true;}}
            if (!detectionFlag) {
                JOptionPane.showMessageDialog(null, elements[0].trim() + " not found in the input file samples.", "Error", JOptionPane.OK_OPTION);
                return false;}
            detectionFlag = false;}
        return true;}

    public String[] splitOnFirst(String str, String c) {
        int idx1 = str.indexOf(c);
        int idx2 = idx1;
        if (c.length() == 2) {idx2++;}
        String head = str.substring(0, idx1);
        String tail = str.substring(idx2 + 1);
        return new String[]{head.trim(), tail.trim()};
    }

    public boolean validateDpGqScenarios() {
        boolean detectionFlag = false;
        String splitter;
        LinkedList<NumericAction> actions = new LinkedList<>();
        for (int i = 0; i < commands.size(); i++) {
            NumericAction numericActs = new NumericAction();
            String eachsampleDPGQ = commands.get(i);
            Matcher matcher2 = PATTERN_OPERATOR.matcher(eachsampleDPGQ);
            if (matcher2.find()) {
                splitter = matcher2.group(0);
                String[] elements = splitOnFirst(eachsampleDPGQ.replace("\"", ""), splitter);
                Matcher matcher1 = PATTERN_NUMBER.matcher(elements[1].trim());
                if (!matcher1.find()) {
                    System.out.println("couldn't find numbers in the filter");
                    return false;
                }
                if (elements[0].trim().toUpperCase().equals("ALL")) {
                    numericActs.setNumericActionName("ALL");
                    numericActs.setAction(splitter);
                    numericActs.setNumber(Double.valueOf(matcher1.group(0)));
                    actions = new LinkedList<>();
                    actions.add(numericActs);
                    numericActions = actions.toArray(new NumericAction[0]);
                    return true;
                }
                if (samples.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "The VCF file doesn't have sample-based information.", "Error", JOptionPane.OK_OPTION);return false;}
                for (int j = 0; j < samples.size(); j++) {
                    String get = samples.get(j).getSampleName().trim();
                    if (elements[0].trim().toUpperCase().equals(get.toUpperCase())) {
                        detectionFlag = true;}}
                numericActs.setNumericActionName(elements[0].trim());
                numericActs.setAction(splitter);
                numericActs.setNumber(Double.valueOf(matcher1.group(0)));
                actions.add(numericActs);
                if (!detectionFlag) {return false;}
            } else {return false;}
            detectionFlag = false;}
        numericActions = actions.toArray(new NumericAction[0]);
        return true;
    }

    public boolean validateNumericCommands() {
        LinkedList<NumericAction> actions = new LinkedList<>();
        for (int i = 0; i < commands.size(); i++) {
            NumericAction action = new NumericAction();
            String command = commands.get(i);
            Matcher matcher = PATTERN_NUMBER.matcher(command);
            Matcher matcher2 = PATTERN_OPERATOR.matcher(command);
            if (matcher.find()) {
                action.setNumber(Double.valueOf(matcher.group(0)));
            } else {
                return false;
            }
            if (matcher2.find()) {
                String operator = matcher2.group(0);
                if (operator.length() == 1 || operator.length() == 2) {
                    action.setAction(operator);
                } else {
                    return false;
                }
            } else {
                return false;
            }
            actions.add(action);
        }
        numericActions = actions.toArray(new NumericAction[0]);
        return true;
    }

    public boolean filterGT(VcfVariant variant, int positionInFormats, int filterOrder) {
        String[] wholeLineVariantElements = variant.getValuesBeforeProcess();
        String targetFormatField = wholeLineVariantElements[positionInFormats];
        String[] partsOfTargetFormat = targetFormatField.split(":");
        String targetAnnotation = partsOfTargetFormat[positionOfFilterInFormatField].trim().toUpperCase();
        if (targetAnnotation.equals("1/1")
                || targetAnnotation.equals("1|1")
                || targetAnnotation.equals("2/2")
                || targetAnnotation.equals("2|2")) {
            targetAnnotation = "HOM";
        } else if (targetAnnotation.equals("0/1")
                || targetAnnotation.equals("0|1")
                || targetAnnotation.equals("1/0")
                || targetAnnotation.equals("1|0")
                || targetAnnotation.equals("1/2")
                || targetAnnotation.equals("2/1")
                || targetAnnotation.equals("1|2")
                || targetAnnotation.equals("2|1")
                || targetAnnotation.equals("2|0")
                || targetAnnotation.equals("0|2")
                || targetAnnotation.equals("0/2")
                || targetAnnotation.equals("2/0")) {
            targetAnnotation = "HET";
        } else if (targetAnnotation.equals("0|0") || targetAnnotation.equals("0/0")) {
            targetAnnotation = "REFHOM";
        }
        return targetAnnotation.equals(GTFilters.get(filterOrder));
    }

    public boolean filterDPGQ(VcfVariant variant, int positionInFormats, int filterOrder) {
        String[] wholeLineVariantElements = variant.getValuesBeforeProcess();
        String targetFormatField = wholeLineVariantElements[positionInFormats];
        String[] partsOfTargetFormat = targetFormatField.split(":");
        String targetAnnotation = partsOfTargetFormat[positionOfFilterInFormatField].trim();
        NumericAction na = numericActions[filterOrder];
        Double value;
        try {
            if (targetAnnotation.trim().length() == 0) {
                value = null;
            } else {
                value = Double.valueOf(targetAnnotation);
            }
        } catch (NumberFormatException e) {
            System.out.println(e);
            return false;
        }
        return na.doCompare(value);
    }

    public boolean doFilter(VcfVariant input) throws Exception {
        boolean out = false;
        boolean nullpass = false;
        if (filterNameUpperCase.equals("FORMATGT")
                || filterNameUpperCase.equals("FORMATDP")
                || filterNameUpperCase.equals("FORMATGQ")) {
            positionOfFilterInFormatField = parseFormat(input);
        }
        switch (filterScenario) {
            // text_exact format field annotation (genotype)
            case 0:
                if (filterNameUpperCase.equals("FORMATGT")) {
                    int posSampleInVCF = 0;
                    for (int i = 0; i < sampleNamesToFilterGT.size(); i++) {
                        String sampleNameFromFilterOrder = sampleNamesToFilterGT.get(i);
                        for (int j = 0; j < samples.size(); j++) {
                            String sampleFromVCF = samples.get(j).getSampleName();
                            if (sampleNameFromFilterOrder.equals("ALL")) {
                                sampleNameFromFilterOrder = sampleFromVCF;
                            }
                            if (sampleNameFromFilterOrder.toUpperCase().equals(sampleFromVCF.toUpperCase())) {
                                posSampleInVCF = j + 9;
                                if (filterGT(input, posSampleInVCF, i)) {
                                    out = true;
                                    break;
                                }
                            }
                        }
                        if (!out) {
                            break;
                        }
                    }
                    break;
                    // text_exact info field annotations
                } else {
                    LinkedList<String> targetValue = input.searchForInfo(filterName.toUpperCase());
                    if (targetValue == null) {
                        nullpass = true;
                        return true;
                    }
                    OUT:
                    for (int i = 0; i < commands.size(); i++) {
                        String command = commands.get(i).toUpperCase();
                        for (int j = 0; j < targetValue.size(); j++) {
                            String str = targetValue.get(j).toUpperCase();
                            if (str.equals(command)) {
                                out = true;
                                break OUT;
                            }
                        }
                    }
                }
                break;
            // text_contain
            case 1:
                LinkedList<String> targetValue = input.searchForInfo(filterName.toUpperCase());
                if (targetValue == null) {
                    nullpass = true;
                    return true;
                }
                OUT:
                for (int i = 0; i < commands.size(); i++) {
                    String command = commands.get(i).toUpperCase();
                    for (int j = 0; j < targetValue.size(); j++) {
                        String str = targetValue.get(j).toUpperCase();
                        if (str.contains(command)) {
                            out = true;
                            break OUT;
                        }
                    }
                }
                break;
            // numeric — DP/GQ format filters
            default:
                if (filterNameUpperCase.equals("FORMATGQ") || filterNameUpperCase.equals("FORMATDP")) {
                    int posSampleInVCFrecord = 0;
                    for (int i = 0; i < numericActions.length; i++) {
                        String sampleNameFromFilterOrder = numericActions[i].getNumericActionName();
                        for (int j = 0; j < samples.size(); j++) {
                            String sampleFromVCF = samples.get(j).getSampleName();
                            if (sampleNameFromFilterOrder.equals("ALL")) {
                                sampleNameFromFilterOrder = sampleFromVCF;
                            }
                            if (sampleNameFromFilterOrder.toUpperCase().equals(sampleFromVCF.toUpperCase())) {
                                posSampleInVCFrecord = j + 9;
                                if (filterDPGQ(input, posSampleInVCFrecord, i)) {
                                    out = true;
                                    break;
                                }
                            }
                        }
                        if (!out) {break;}}
                    break;
                    // BED-based filter
                } else if (filterNameUpperCase.equals("BED")) {
                    for (int i = 0; i < chrNamesBED.length; i++) {
                        String chrBed = chrNamesBED[i].toLowerCase().replace("chr", "");
                        String chrVar = input.getChr().trim().toLowerCase().replace("chr", "");
                        if (!chrBed.equals(chrVar)) {continue;}
                        int posVar = Integer.parseInt(input.getPos());
                        if (posVar >= startPosBED[i] && posVar <= endPosBED[i]) {
                            xLinkedList.get(i).add(input);
                            out = true; break;}
                    }
                    // regular numeric filter (INFO field)
                } else {
                    LinkedList<Double> variantValue = new LinkedList<>();
                    try {
                        targetValue = input.searchForInfo(filterName.toUpperCase());
                        if (targetValue == null) {
                            variantValue.add(0.123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789);
                        } else {
                            for (int i = 0; i < targetValue.size(); i++) {
                                String get = targetValue.get(i);
                                variantValue.add(Double.valueOf(get));
                            }
                        }
                    } catch (NumberFormatException e) {
                        variantValue.add(0.123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789);
                    }
                    for (int j = 0; j < variantValue.size(); j++) {
                        Double get = variantValue.get(j);
                        boolean flagOutNumericVar = true;
                        for (int i = 0; i < numericActions.length; i++) {
                            NumericAction act = numericActions[i];
                            if (!act.doCompare(get)) {
                                flagOutNumericVar = false;
                                break;
                            }
                        }
                        out = flagOutNumericVar;
                    }
                }
                break;
        }
        if (nullpass) {return true;}
        if (filterOperator.trim().toLowerCase().equals("exclude")) {
            out = !out;
        }
        return out;
    }

    public LinkedList<LinkedList<VcfVariant>> getxLinkedList() {return xLinkedList;}

    public String[] getChrNamesBED() {return chrNamesBED;}

    public Integer[] getStartPosBED() {return startPosBED;}

    public Integer[] getEndPosBED() {return endPosBED;}
}
