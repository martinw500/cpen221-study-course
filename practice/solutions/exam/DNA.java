package practice.exam;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DNA {
    private String sequence;

    public DNA(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if (isNucleotide(sequence.charAt(i))) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    private static boolean isNucleotide(char c) {
        return "ACGT".indexOf(c) >= 0;
    }

    private static boolean isCodon(String s) {
        if (s == null || s.length() != 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!isNucleotide(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private String clean() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sequence.length(); i++) {
            if (isNucleotide(sequence.charAt(i))) {
                sb.append(sequence.charAt(i));
            }
        }
        return sb.toString();
    }

    private List<String> codons() {
        String clean = clean();
        List<String> out = new ArrayList<>();
        for (int i = 0; i < clean.length(); i += 3) {
            out.add(clean.substring(i, i + 3));
        }
        return out;
    }

    private static double mass(char c) {
        switch (c) {
            case 'A': return 135.128;
            case 'C': return 111.103;
            case 'G': return 151.128;
            case 'T': return 125.107;
            default: return 100.000;
        }
    }

    public String sequence() {
        return sequence;
    }

    public int nucleotideCount(char c) {
        if (!isNucleotide(c)) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if (sequence.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }

    public Set<String> codonSet() {
        return new HashSet<>(codons());
    }

    private double rawMass() {
        double total = 0;
        for (int i = 0; i < sequence.length(); i++) {
            total += mass(sequence.charAt(i));
        }
        return total;
    }

    public double totalMass() {
        return Math.round(rawMass() * 10.0) / 10.0;
    }

    public boolean isProtein() {
        List<String> codons = codons();
        if (codons.size() < 5 || !codons.get(0).equals("ATG")) {
            return false;
        }
        String last = codons.get(codons.size() - 1);
        if (!(last.equals("TAA") || last.equals("TAG") || last.equals("TGA"))) {
            return false;
        }
        double cg = 0;
        for (int i = 0; i < sequence.length(); i++) {
            char c = sequence.charAt(i);
            if (c == 'C' || c == 'G') {
                cg += mass(c);
            }
        }
        return cg >= 0.3 * rawMass();
    }

    public void mutateCodon(String originalCodon, String newCodon) {
        if (!isCodon(originalCodon) || !isCodon(newCodon)) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String codon : codons()) {
            sb.append(codon.equals(originalCodon) ? newCodon : codon);
        }
        sequence = sb.toString();
    }
}
