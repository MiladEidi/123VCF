package pkg123vcf;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipInputStream;
import org.itadaki.bzip2.BZip2InputStream;

/**
 * Reads only the header of a VCF file to find the INFO annotations, FORMAT
 * fields and sample names. Used by the Filter Builder to offer choices.
 *
 * @author Milad Eidi
 */
public class VcfHeaderInfo {

    private static final Pattern ID_PATTERN = Pattern.compile("ID=([^,>]+)");
    private static final Pattern TYPE_PATTERN = Pattern.compile("Type=([^,>]+)");
    private static final Pattern DESC_PATTERN = Pattern.compile("Description=\"([^\"]*)\"");

    /** INFO annotation name to "Type: description" hint. */
    private final Map<String, String> infoFields = new LinkedHashMap<>();
    /** INFO annotation name to VCF Type (Integer, Float, String, Flag, Character). */
    private final Map<String, String> infoTypes = new LinkedHashMap<>();
    private final List<String> formatFields = new ArrayList<>();
    private final List<String> samples = new ArrayList<>();
    private final String fileName;

    private VcfHeaderInfo(String fileName) {
        this.fileName = fileName;
    }

    public static VcfHeaderInfo read(File file) throws IOException {
        VcfHeaderInfo info = new VcfHeaderInfo(file.getName());
        String name = file.getName().toLowerCase();
        try (InputStream raw = new FileInputStream(file)) {
            InputStream in = raw;
            if (name.endsWith(".gz")) {
                in = new ConcatGZIPInputStream(raw);
            } else if (name.endsWith(".bz2")) {
                in = new BZip2InputStream(raw, false);
            } else if (name.endsWith(".zip")) {
                ZipInputStream zip = new ZipInputStream(raw);
                zip.getNextEntry();
                in = zip;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in), 32768);
            String line;
            boolean sawColumnHeader = false;
            while ((line = reader.readLine()) != null && line.startsWith("#")) {
                String upper = line.toUpperCase();
                if (upper.startsWith("##INFO=<")) {
                    String id = find(ID_PATTERN, line);
                    if (id != null) {
                        String type = find(TYPE_PATTERN, line);
                        String desc = find(DESC_PATTERN, line);
                        info.infoTypes.put(id, type == null ? "" : type);
                        info.infoFields.put(id, (type == null ? "" : type + ": ") + (desc == null ? "" : desc));
                    }
                } else if (upper.startsWith("##FORMAT=<")) {
                    String id = find(ID_PATTERN, line);
                    if (id != null) {info.formatFields.add(id.toUpperCase());}
                } else if (!line.startsWith("##")) {
                    sawColumnHeader = true;
                    String[] cols = line.split("\t");
                    for (int i = 9; i < cols.length; i++) {
                        info.samples.add(cols[i].trim());
                    }
                    break;
                }
            }
            if (!sawColumnHeader && info.infoFields.isEmpty()) {
                throw new IOException("No VCF header was found in " + file.getName() + ".");
            }
        }
        return info;
    }

    private static String find(Pattern p, String text) {
        Matcher m = p.matcher(text);
        return m.find() ? m.group(1).trim() : null;
    }

    public String getFileName() {return fileName;}
    public List<String> getInfoFieldNames() {return new ArrayList<>(infoFields.keySet());}
    public String getInfoHint(String field) {return infoFields.get(field);}
    public String getInfoType(String field) {return infoTypes.get(field);}
    public List<String> getFormatFields() {return formatFields;}
    public List<String> getSamples() {return samples;}
}
