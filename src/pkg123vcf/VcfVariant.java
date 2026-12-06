package pkg123vcf;

import java.util.Arrays;
import java.util.LinkedList;

public class VcfVariant {
    String wholeLine;
    String[] valuesBeforeProcess;
    LinkedList<String> infoParams;
    LinkedList<LinkedList<String>> infoValues;

    public String getWholeLine() {return wholeLine;}

    public VcfVariant(String line) throws Exception {
        wholeLine = line;
        valuesBeforeProcess = line.split("\t");
        if (valuesBeforeProcess.length >= 8) {
            parseInfo();
        } else {
            infoParams = new LinkedList<>();
            infoValues = new LinkedList<>();
        }
    }

    public boolean isTrueVCFVariant() {
        return valuesBeforeProcess.length >= 9;
    }

    public String getChr() {
        return valuesBeforeProcess[0].trim();
    }

    public String getPos() {
        return valuesBeforeProcess[1].trim();
    }

    public String getID() {
        return valuesBeforeProcess[2].trim();
    }

    public String getRef() {
        return valuesBeforeProcess[3].trim();
    }

    public String getAlt() {
        return valuesBeforeProcess[4].trim();
    }

    public LinkedList<String> getQual() {
        return new LinkedList<>(Arrays.asList(valuesBeforeProcess[5].trim()));
    }

    public String getFilter() {
        return valuesBeforeProcess[6].trim();
    }

    public String getInfo() {
        return valuesBeforeProcess[7].trim();
    }

    public String getFormat() {
        return valuesBeforeProcess[8].trim();
    }

    public String searchForFormat(String input, LinkedList<Sample> samplesList) {
        String[] formats = this.getFormat().split(":");
        String[] inputDigests = input.split("%");
        String sampleName = inputDigests[0].toUpperCase();
        String formatAnnot = inputDigests[1].toUpperCase();
        int posFormat = -1;
        for (int i = 0; i < formats.length; i++) {
            String format = formats[i];
            if (format.trim().toUpperCase().equals(formatAnnot)) {
                posFormat = i;
            }
        }
        if (posFormat == -1) {
            return "NA";
        } else {
            int posSampleInVCF = -1;
            for (int i = 0; i < samplesList.size(); i++) {
                Sample get = samplesList.get(i);
                if (get.getSampleName().toUpperCase().equals(sampleName)) {
                    posSampleInVCF = i + 9;
                }
            }
            if (posSampleInVCF == -1) {return "NA";}
            String[] wholeLineVariantElements = this.getValuesBeforeProcess();
            String targetFormatField = wholeLineVariantElements[posSampleInVCF];
            String[] partsOfTargetFormat = targetFormatField.split(":");
            if (partsOfTargetFormat.length - 1 < posFormat) {return "NA";}
            return partsOfTargetFormat[posFormat].trim();
        }
    }

    public void parseInfo() throws Exception {
        String[] infos = getInfo().split(";");
        infoValues = new LinkedList<>();
        infoParams = new LinkedList<>();
        for (int i = 0; i < infos.length; i++) {
            String[] eachInfo = infos[i].split("=");
            if (eachInfo.length == 2) {
                infoParams.add(eachInfo[0].trim());
                String[] valuesStrings = eachInfo[1].split(",");
                if (valuesStrings.length > 1) {
                    LinkedList<String> innerLinkedList = new LinkedList<>();
                    for (int j = 0; j < valuesStrings.length; j++) {
                        innerLinkedList.add(valuesStrings[j]);
                    }
                    infoValues.add(innerLinkedList);
                } else {
                    LinkedList<String> innerLinkedList = new LinkedList<>();
                    innerLinkedList.add(eachInfo[1].trim());
                    infoValues.add(innerLinkedList);
                }
            } else if (eachInfo.length == 1) {
                infoParams.add(eachInfo[0].trim());
                LinkedList<String> innerLinkedList = new LinkedList<>();
                innerLinkedList.add("");
                infoValues.add(innerLinkedList);
            }
        }
    }

    public LinkedList<String> searchForInfo(String filterName) {
        if (filterName.equals("QUAL")) {
            return getQual();
        } else {
            for (int i = 0; i < infoParams.size(); i++) {
                String annot = infoParams.get(i);
                if (annot.toUpperCase().equals(filterName)) {
                    return infoValues.get(i);
                }
            }
        }
        return null;
    }

    public String[] getValuesBeforeProcess() {
        return valuesBeforeProcess;
    }
}
