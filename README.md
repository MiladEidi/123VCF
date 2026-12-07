# 123VCF

123VCF is a desktop app for filtering annotated VCF files. It cuts a VCF down to the variants that matter, in three steps and without writing scripts.

A VCF file from a sequencing project often holds tens of thousands to millions of variants. Most are common, low quality or outside the regions you care about. In 123VCF you describe the variants you want as a list of filter steps. The app runs every variant through those steps and writes the ones that pass to a new VCF file. It can also write easy-to-read tables.

Variants go through your steps from top to bottom. Only variants that pass every step end up in the output.

## What it can filter on

- **INFO annotations**, as text or as numbers. Examples are the gene region from ANNOVAR, the consequence from VEP or SnpEff, a population allele frequency (gnomAD, 1000 Genomes) or a pathogenicity score (CADD, REVEL).
- **Variant quality**: the `QUAL` column.
- **Genomic regions** listed in one or more BED files, such as a gene panel or an exome capture kit.
- **Per-sample information**: genotype (`GT`), read depth (`DP`) and genotype quality (`GQ`).

Each step either **keeps** the variants that match it or **removes** them.

The input can be plain `.vcf` or compressed `.vcf.gz` (including bgzip), `.vcf.bz2` or `.zip`. The output can be `.vcf`, `.vcf.gz` or `.vcf.bz2`.

## How to use it

1. **Filter steps.** Click *Create / edit filters...* to open the Filter Builder, add your steps and save them. To reuse a filter file from an earlier analysis, choose that file instead.
2. **Input VCF file.** Choose your annotated VCF. It needs a normal VCF header with the annotations declared in `##INFO` lines.
3. **Output file.** Choose where to save the result.

Then press **Let's Filter**. The Results panel shows how many variants are left after each step.

Tip: choose the input VCF before opening the Filter Builder. The builder then reads the file's annotations and sample names, so you can pick them from lists instead of typing them.

The app has a full guide and tutorial built in, including worked examples for de novo variants in a trio and for a gene panel.

## Output

| File | Contents |
|---|---|
| `name.vcf` / `.vcf.gz` / `.vcf.bz2` | A valid VCF with the original header and the variants that passed every step. |
| `name.txt` | Optional tab-delimited table with one row per variant, every INFO annotation, and every FORMAT field for each sample. It opens directly in Excel, LibreOffice or R. |
| `name_SameFeatureVariants.txt` | Optional. It lists every BED region that contains two or more variants, which helps you find possible compound heterozygotes. |

If you turn off *Remove filtered variants*, every variant is kept. Variants that passed get `PASS` in the `FILTER` column, and the others are labelled with the step that removed them. This is useful for checking your filters or for loading the result into IGV.

## Filter files

The Filter Builder writes filter files for you. They are plain text with one step per line, so you can also write or check them by hand:

```
NAME, type, include|exclude == value1, value2, ...
```

Example:

```
QUAL, numeric, include == >=30
FORMATDP, numeric, include == ALL>=10
Func.refGene, text_exact, include == exonic, splicing
ExonicFunc.refGene, text_contain, exclude == synonymous
gnomAD_exome_ALL, numeric, include == <0.001
FORMATGT, text_exact, include == Proband=HET, Mother=REFHOM, Father=REFHOM
```

- **Types:** `text_exact`, `text_contain` and `numeric`.
- **Special names:** `QUAL`, `BED`, `FORMATGT`, `FORMATDP` and `FORMATGQ`.
- **Notes:** lines starting with `#` are ignored.

## Requirements and running

The app needs Java 8 or newer.

```
java -jar dist/123VCF.jar
```

## Building

This is a NetBeans/Ant project. The libraries it needs are in `lib/`.

```
ant jar
```

The build creates `dist/123VCF.jar`, a standalone jar that includes the libraries it needs, so it runs on its own.
