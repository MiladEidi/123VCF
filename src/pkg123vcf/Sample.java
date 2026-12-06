package pkg123vcf;

/**
 * @author Milad Eidi
 */

public class Sample {
    private final String sampleName;

    public Sample(String sampleName) {
        this.sampleName = sampleName.trim();
    }

    public String getSampleName() {
        return sampleName;
    }
}
