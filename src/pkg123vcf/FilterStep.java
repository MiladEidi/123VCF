package pkg123vcf;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One step of a filtration order file, in a form that is easy to edit from the
 * Filter Builder. A step can be turned into a line of the filter file
 * ({@link #toLine()}) and read back from one ({@link #parse(String)}).
 *
 * File syntax: {@code NAME, type, include|exclude == value1, value2, ...}
 *
 * @author Milad Eidi
 */
public class FilterStep {

    /** What a step filters on. */
    public enum Kind {
        INFO_TEXT_EXACT("Annotation text - exact match",
                "Compares an INFO annotation (e.g. Func.refGene, ExonicFunc.refGene) with your words.\n"
                + "A variant matches when the annotation is exactly one of the values (case is ignored)."),
        INFO_TEXT_CONTAINS("Annotation text - contains",
                "Searches an INFO annotation for your words.\n"
                + "A variant matches when the annotation contains any of the values (case is ignored)."),
        INFO_NUMERIC("Annotation number",
                "Compares a numeric INFO annotation (e.g. allele frequency, CADD score) with numbers.\n"
                + "A variant matches when all of the conditions are true."),
        QUAL("Variant quality (QUAL column)",
                "Compares the QUAL column of the VCF file with numbers.\n"
                + "A variant matches when all of the conditions are true."),
        BED("Genomic regions (BED file)",
                "Uses one or more BED files (chromosome, start, end).\n"
                + "A variant matches when its position is inside one of the regions."),
        GENOTYPE("Sample genotype (GT)",
                "Checks the genotype of your samples.\n"
                + "A variant matches when every listed sample has the chosen genotype."),
        FORMAT_DP("Sample read depth (DP)",
                "Checks the read depth (DP) of your samples.\n"
                + "A variant matches when every listed sample meets its condition."),
        FORMAT_GQ("Sample genotype quality (GQ)",
                "Checks the genotype quality (GQ) of your samples.\n"
                + "A variant matches when every listed sample meets its condition.");

        private final String label;
        private final String help;

        Kind(String label, String help) {
            this.label = label;
            this.help = help;
        }

        public String getHelp() {return help;}

        public boolean needsInfoField() {
            return this == INFO_TEXT_EXACT || this == INFO_TEXT_CONTAINS || this == INFO_NUMERIC;
        }

        public boolean isTextKind() {return this == INFO_TEXT_EXACT || this == INFO_TEXT_CONTAINS;}

        public boolean isPlainNumericKind() {return this == INFO_NUMERIC || this == QUAL;}

        public boolean isSampleNumericKind() {return this == FORMAT_DP || this == FORMAT_GQ;}

        @Override
        public String toString() {return label;}
    }

    /** Word used in the filter file for "all samples". */
    public static final String ALL_SAMPLES = "ALL";
    /** Comparison operators the filter engine understands. */
    public static final String[] OPERATORS = {">=", ">", "<=", "<", "="};
    /** Genotype codes the filter engine understands. */
    public static final String[] GENOTYPES = {"HET", "HOM", "REFHOM"};

    private static final Pattern OPERATOR_PATTERN = Pattern.compile("[><=]+");

    /** A condition such as {@code >= 30}, {@code sample1 >= 10} or {@code sample1 = HET}. */
    public static class Condition {
        public final String sample;   // null when the condition isn't sample-based
        public final String operator; // "=" for genotypes
        public final String value;

        public Condition(String sample, String operator, String value) {
            this.sample = sample;
            this.operator = operator;
            this.value = value;
        }
    }

    private Kind kind = Kind.INFO_TEXT_EXACT;
    private String field = "";
    private boolean keep = true;
    private final List<String> values = new ArrayList<>();         // text values or BED file paths
    private final List<Condition> conditions = new ArrayList<>();  // numeric / genotype / DP / GQ

    public Kind getKind() {return kind;}
    public void setKind(Kind kind) {this.kind = kind;}
    public String getField() {return field;}
    public void setField(String field) {this.field = field == null ? "" : field.trim();}
    public boolean isKeep() {return keep;}
    public void setKeep(boolean keep) {this.keep = keep;}
    public List<String> getValues() {return values;}
    public List<Condition> getConditions() {return conditions;}

    /** The filter name written in the first section of the line. */
    public String getFilterName() {
        switch (kind) {
            case QUAL: return "QUAL";
            case BED: return "BED";
            case GENOTYPE: return "FORMATGT";
            case FORMAT_DP: return "FORMATDP";
            case FORMAT_GQ: return "FORMATGQ";
            default: return field;
        }
    }

    private String getFilterType() {
        switch (kind) {
            case INFO_TEXT_EXACT:
            case GENOTYPE:
                return "text_exact";
            case INFO_TEXT_CONTAINS:
                return "text_contain";
            default:
                return "numeric";
        }
    }

    /** Builds the line written to the filter file. Call {@link #validate()} first. */
    public String toLine() {
        StringBuilder sb = new StringBuilder();
        sb.append(getFilterName()).append(", ").append(getFilterType()).append(", ")
                .append(keep ? "include" : "exclude").append(" == ");
        List<String> params = new ArrayList<>();
        if (kind.isTextKind() || kind == Kind.BED) {
            params.addAll(values);
        } else {
            for (Condition c : conditions) {
                if (kind == Kind.GENOTYPE) {
                    params.add(c.sample + "=" + c.value);
                } else if (kind.isSampleNumericKind()) {
                    params.add(c.sample + c.operator + c.value);
                } else {
                    params.add(c.operator + c.value);
                }
            }
        }
        sb.append(String.join(", ", params));
        return sb.toString();
    }

    /**
     * Checks that the step can be written to a filter file and read back by the
     * filter engine. Returns a message for the user, or null when everything is fine.
     */
    public String validate() {
        if (kind.needsInfoField()) {
            if (field.isEmpty()) {return "Choose or type the annotation to filter on.";}
            String err = checkPlainText(field, "The annotation name");
            if (err != null) {return err;}
            String upper = field.toUpperCase();
            if (upper.equals("QUAL") || upper.equals("BED") || upper.startsWith("FORMAT") || upper.equals("GENOTYPE")) {
                return "\"" + field + "\" is a reserved name. Pick the matching filter type from the list instead.";
            }
        }
        if (kind.isTextKind() || kind == Kind.BED) {
            if (values.isEmpty()) {
                return kind == Kind.BED ? "Add at least one BED file." : "Enter at least one value.";
            }
            for (String v : values) {
                String err = checkPlainText(v, kind == Kind.BED ? "A BED file path" : "Each value");
                if (err != null) {return err;}
            }
            return null;
        }
        if (conditions.isEmpty()) {return "Add at least one condition.";}
        boolean sampleBased = kind == Kind.GENOTYPE || kind.isSampleNumericKind();
        List<String> seen = new ArrayList<>();
        for (Condition c : conditions) {
            if (sampleBased) {
                if (c.sample == null || c.sample.isEmpty()) {return "Choose a sample for every row.";}
                String err = checkPlainText(c.sample, "A sample name");
                if (err != null) {return err;}
                if (c.sample.contains("<") || c.sample.contains(">") || c.sample.contains("=")) {
                    return "Sample names containing <, > or = can't be used in a filter.";
                }
                if (seen.contains(c.sample.toUpperCase())) {return "Each sample can be used only once in a step.";}
                seen.add(c.sample.toUpperCase());
            }
            if (kind != Kind.GENOTYPE && (c.value == null || c.value.trim().isEmpty())) {
                return "Enter a number for every condition.";
            }
            if (kind != Kind.GENOTYPE && normalizeNumber(c.value) == null) {
                return "\"" + c.value + "\" isn't a valid number. Use a number of zero or more, e.g. 30 or 0.01.";
            }
        }
        if (sampleBased && conditions.size() > 1 && seen.contains(ALL_SAMPLES)) {
            return "\"All samples\" already covers every sample. Remove the other rows or pick specific samples.";
        }
        return null;
    }

    private static String checkPlainText(String text, String what) {
        if (text.contains(",")) {return what + " can't contain a comma (,).";}
        if (text.contains("==")) {return what + " can't contain \"==\".";}
        if (text.contains("\"")) {return what + " can't contain quotation marks.";}
        if (text.startsWith("#")) {return what + " can't start with #.";}
        return null;
    }

    /**
     * Returns the number in a form the filter engine reads correctly (plain
     * decimal, zero or positive), or null when the text isn't usable.
     */
    public static String normalizeNumber(String text) {
        if (text == null) {return null;}
        try {
            BigDecimal d = new BigDecimal(text.trim());
            if (d.signum() < 0) {return null;}
            if (d.signum() == 0) {return "0";}
            return d.stripTrailingZeros().toPlainString();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** A plain-English summary of the step for the list in the Filter Builder. */
    public String describe() {
        String verb = keep ? "Keep" : "Remove";
        StringBuilder sb = new StringBuilder(verb).append(" variants ");
        switch (kind) {
            case INFO_TEXT_EXACT:
                sb.append("where ").append(field).append(" is ").append(joinQuoted(values, " or "));
                break;
            case INFO_TEXT_CONTAINS:
                sb.append("where ").append(field).append(" contains ").append(joinQuoted(values, " or "));
                break;
            case INFO_NUMERIC:
            case QUAL:
                sb.append("where ");
                for (int i = 0; i < conditions.size(); i++) {
                    if (i > 0) {sb.append(" and ");}
                    Condition c = conditions.get(i);
                    sb.append(getFilterName()).append(' ').append(prettyOperator(c.operator)).append(' ').append(c.value);
                }
                break;
            case BED:
                sb.append("inside the regions of ");
                for (int i = 0; i < values.size(); i++) {
                    if (i > 0) {sb.append(", ");}
                    sb.append(new java.io.File(values.get(i)).getName());
                }
                break;
            case GENOTYPE:
                sb.append("where ");
                for (int i = 0; i < conditions.size(); i++) {
                    if (i > 0) {sb.append(" and ");}
                    Condition c = conditions.get(i);
                    sb.append(sampleLabel(c.sample)).append(c.sample.equals(ALL_SAMPLES) ? " are " : " is ")
                            .append(genotypeLabel(c.value));
                }
                break;
            default:
                String what = kind == Kind.FORMAT_DP ? "read depth" : "genotype quality";
                sb.append("where ").append(what).append(" of ");
                for (int i = 0; i < conditions.size(); i++) {
                    if (i > 0) {sb.append(" and ");}
                    Condition c = conditions.get(i);
                    sb.append(sampleLabel(c.sample)).append(' ').append(prettyOperator(c.operator)).append(' ').append(c.value);
                }
                break;
        }
        return sb.toString();
    }

    private static String joinQuoted(List<String> list, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {sb.append(sep);}
            sb.append('"').append(list.get(i)).append('"');
        }
        return sb.toString();
    }

    public static String sampleLabel(String sample) {
        return ALL_SAMPLES.equals(sample) ? "all samples" : sample;
    }

    public static String genotypeLabel(String gt) {
        switch (gt) {
            case "HET": return "heterozygous";
            case "HOM": return "homozygous alternative";
            case "REFHOM": return "homozygous reference";
            default: return gt;
        }
    }

    public static String prettyOperator(String op) {
        switch (op) {
            case ">=": return "≥";
            case "<=": return "≤";
            default: return op;
        }
    }

    /**
     * Reads one line of a filter file. Throws IllegalArgumentException with a
     * message for the user when the line can't be understood.
     */
    public static FilterStep parse(String line) {
        String[] whole = line.split("==");
        if (whole.length != 2) {throw new IllegalArgumentException("a filter needs two sections separated by \"==\".");}
        String[] basics = whole[0].split(",");
        if (basics.length != 3) {throw new IllegalArgumentException("the first section needs 3 parts: name, type, include/exclude.");}
        String name = basics[0].trim();
        String type = basics[1].trim().toLowerCase();
        String op = basics[2].trim().toLowerCase();
        if (!op.equals("include") && !op.equals("exclude")) {
            throw new IllegalArgumentException("the operator must be \"include\" or \"exclude\".");
        }
        if (!type.equals("text_exact") && !type.equals("text_contain") && !type.equals("numeric")) {
            throw new IllegalArgumentException("the type must be text_exact, text_contain or numeric.");
        }
        FilterStep step = new FilterStep();
        step.setKeep(op.equals("include"));
        String upper = name.toUpperCase();
        if (upper.equals("FORMATGT") || upper.equals("GENOTYPE")) {
            step.setKind(Kind.GENOTYPE);
        } else if (upper.equals("FORMATDP")) {
            step.setKind(Kind.FORMAT_DP);
        } else if (upper.equals("FORMATGQ")) {
            step.setKind(Kind.FORMAT_GQ);
        } else if (upper.equals("BED")) {
            step.setKind(Kind.BED);
        } else if (upper.equals("QUAL") && type.equals("numeric")) {
            step.setKind(Kind.QUAL);
        } else if (type.equals("numeric")) {
            step.setKind(Kind.INFO_NUMERIC);
        } else if (type.equals("text_contain")) {
            step.setKind(Kind.INFO_TEXT_CONTAINS);
        } else {
            step.setKind(Kind.INFO_TEXT_EXACT);
        }
        if (step.getKind().needsInfoField()) {step.setField(name);}

        for (String raw : whole[1].split(",")) {
            String p = raw.replace("\"", "").trim();
            if (p.isEmpty()) {continue;}
            Kind k = step.getKind();
            if (k.isTextKind() || k == Kind.BED) {
                if (!step.values.contains(p)) {step.values.add(p);}
            } else if (k == Kind.GENOTYPE) {
                String[] parts = p.split("=");
                if (parts.length != 2) {throw new IllegalArgumentException("\"" + p + "\" should look like sample=HET.");}
                String gt = normalizeGenotype(parts[1].trim());
                if (gt == null) {throw new IllegalArgumentException("\"" + parts[1].trim() + "\" isn't a known genotype.");}
                step.conditions.add(new Condition(normalizeSample(parts[0].trim()), "=", gt));
            } else {
                Matcher m = OPERATOR_PATTERN.matcher(p);
                if (!m.find()) {throw new IllegalArgumentException("\"" + p + "\" has no comparison (>, <, =).");}
                String operator = normalizeOperator(m.group());
                if (operator == null) {throw new IllegalArgumentException("\"" + m.group() + "\" isn't a known comparison.");}
                String before = p.substring(0, m.start()).trim();
                String number = normalizeNumber(p.substring(m.end()).trim());
                if (number == null) {throw new IllegalArgumentException("\"" + p + "\" doesn't end with a valid number.");}
                String sample = null;
                if (k.isSampleNumericKind()) {
                    if (before.isEmpty()) {throw new IllegalArgumentException("\"" + p + "\" should start with a sample name.");}
                    sample = normalizeSample(before);
                }
                step.conditions.add(new Condition(sample, operator, number));
            }
        }
        return step;
    }

    private static String normalizeSample(String sample) {
        return sample.equalsIgnoreCase(ALL_SAMPLES) ? ALL_SAMPLES : sample;
    }

    private static String normalizeOperator(String op) {
        switch (op) {
            case ">": case "<": case "=": case ">=": case "<=": return op;
            case "=>": return ">=";
            case "=<": return "<=";
            default: return null;
        }
    }

    private static String normalizeGenotype(String gt) {
        switch (gt.toUpperCase()) {
            case "HOM": case "1/1": case "1|1": case "2/2": case "2|2":
                return "HOM";
            case "HET": case "0/1": case "1/0": case "0|1": case "1|0": case "0/2": case "2/0":
            case "0|2": case "2|0": case "1/2": case "2/1": case "1|2": case "2|1":
                return "HET";
            case "REFHOM": case "0/0": case "0|0":
                return "REFHOM";
            default:
                return null;
        }
    }
}
