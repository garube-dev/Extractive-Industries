package com.garube.extractiveindustries.chemistry;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/**
 * Parses and queries ground-state atomic electron configurations (supporting both full notation
 * such as {@code "1s2 2s2 2p6 3s1"} and noble-gas shorthand such as {@code "[Ar] 3d10 4s1"}).
 */
public final class ElectronConfiguration {
    public enum Block {
        S,
        P,
        D,
        F
    }

    private static final Map<String, String> NOBLE_GAS_CORES = Map.of(
            "He", "1s2",
            "Ne", "1s2 2s2 2p6",
            "Ar", "1s2 2s2 2p6 3s2 3p6",
            "Kr", "1s2 2s2 2p6 3s2 3p6 3d10 4s2 4p6",
            "Xe", "1s2 2s2 2p6 3s2 3p6 3d10 4s2 4p6 4d10 5s2 5p6",
            "Rn", "1s2 2s2 2p6 3s2 3p6 3d10 4s2 4p6 4d10 5s2 5p6 4f14 5d10 6s2 6p6"
    );

    private final String notation;
    private final Map<String, Integer> subshells;
    private final int totalElectrons;
    private final int period;
    private final Block block;
    private final int outerS;
    private final int outerP;
    private final int innerD;
    private final int innerF;

    private ElectronConfiguration(
            String notation,
            Map<String, Integer> subshells,
            int totalElectrons,
            int period,
            Block block,
            int outerS,
            int outerP,
            int innerD,
            int innerF
    ) {
        this.notation = notation;
        this.subshells = Collections.unmodifiableMap(subshells);
        this.totalElectrons = totalElectrons;
        this.period = period;
        this.block = block;
        this.outerS = outerS;
        this.outerP = outerP;
        this.innerD = innerD;
        this.innerF = innerF;
    }

    public static ElectronConfiguration parse(String notation) {
        if (notation == null || notation.isBlank()) {
            throw new IllegalArgumentException("Electron configuration must not be blank");
        }
        String normalized = normalizeSuperscripts(notation.trim());
        Map<String, Integer> subshells = new LinkedHashMap<>();
        parseTokens(normalized, subshells);

        int totalElectrons = 0;
        int maxShell = 0;
        for (Map.Entry<String, Integer> entry : subshells.entrySet()) {
            String key = entry.getKey();
            int count = entry.getValue();
            totalElectrons += count;
            int n = Character.digit(key.charAt(0), 10);
            if (n > maxShell) {
                maxShell = n;
            }
        }

        int outerS = subshells.getOrDefault(maxShell + "s", 0);
        int outerP = subshells.getOrDefault(maxShell + "p", 0);
        int innerD = maxShell >= 4 ? subshells.getOrDefault((maxShell - 1) + "d", 0) : 0;
        int innerF = maxShell >= 6 ? subshells.getOrDefault((maxShell - 2) + "f", 0) : 0;

        Block differentiatingBlock;
        if (outerP > 0) {
            differentiatingBlock = Block.P;
        } else if ((innerF > 0 && innerF < 14) || (innerF == 14 && innerD == 0)) {
            differentiatingBlock = Block.F;
        } else if (innerD > 0) {
            differentiatingBlock = Block.D;
        } else {
            differentiatingBlock = Block.S;
        }

        return new ElectronConfiguration(
                notation.trim(),
                subshells,
                totalElectrons,
                maxShell,
                differentiatingBlock,
                outerS,
                outerP,
                innerD,
                innerF
        );
    }

    private static void parseTokens(String input, Map<String, Integer> out) {
        String[] tokens = input.split("\\s+");
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.startsWith("[") && token.endsWith("]")) {
                String coreSymbol = token.substring(1, token.length() - 1);
                String coreConfig = NOBLE_GAS_CORES.get(coreSymbol);
                if (coreConfig == null) {
                    throw new IllegalArgumentException("Unknown noble gas core in electron configuration: " + token);
                }
                parseTokens(coreConfig, out);
                continue;
            }
            int orbitalIdx = -1;
            for (int i = 0; i < token.length(); i++) {
                char c = token.charAt(i);
                if (c == 's' || c == 'p' || c == 'd' || c == 'f') {
                    orbitalIdx = i;
                    break;
                }
            }
            if (orbitalIdx <= 0 || orbitalIdx == token.length() - 1) {
                throw new IllegalArgumentException("Invalid subshell token '" + token + "' in configuration '" + input + "'");
            }
            int n = Integer.parseInt(token.substring(0, orbitalIdx));
            char orbital = token.charAt(orbitalIdx);
            int count = Integer.parseInt(token.substring(orbitalIdx + 1));
            if (n <= 0 || count <= 0) {
                throw new IllegalArgumentException("Invalid subshell counts in token: " + token);
            }
            out.merge(n + "" + orbital, count, Integer::sum);
        }
    }

    private static String normalizeSuperscripts(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(switch (c) {
                case '⁰' -> '0';
                case '¹' -> '1';
                case '²' -> '2';
                case '³' -> '3';
                case '⁴' -> '4';
                case '⁵' -> '5';
                case '⁶' -> '6';
                case '⁷' -> '7';
                case '⁸' -> '8';
                case '⁹' -> '9';
                default -> c;
            });
        }
        return sb.toString();
    }

    public String notation() {
        return notation;
    }

    public Map<String, Integer> subshells() {
        return subshells;
    }

    public int totalElectrons() {
        return totalElectrons;
    }

    public int period() {
        return period;
    }

    public Block block() {
        return block;
    }

    public int outerS() {
        return outerS;
    }

    public int outerP() {
        return outerP;
    }

    public int innerD() {
        return innerD;
    }

    public int innerF() {
        return innerF;
    }

    public boolean isNobleGas() {
        return totalElectrons == 2 || (outerS == 2 && outerP == 6);
    }

    /**
     * Number of outermost s + p electrons (plus incomplete inner d electrons for d-block atoms).
     */
    public int valenceElectronCount() {
        if (block == Block.D && innerD < 10) {
            return outerS + innerD;
        }
        if (block == Block.F) {
            return outerS + innerD + Math.min(4, innerF);
        }
        return outerS + outerP;
    }

    /**
     * Returns the simple octet-derived monatomic anion charge (e.g., {@code -1} for {@code p5},
     * {@code -2} for {@code p4}, {@code -3} for {@code p3}, {@code -1} for {@code 1s1}), or
     * {@code null} when the configuration does not readily gain electrons to fill a valence shell.
     */
    public @Nullable Integer octetAnionCharge() {
        if (isNobleGas()) {
            return null;
        }
        if (totalElectrons == 1) {
            return -1;
        }
        if (outerP >= 3 && outerP < 6) {
            return -(6 - outerP);
        }
        return null;
    }

    /**
     * Returns the maximum group oxidation state derived from valence electrons, capped at +8.
     */
    public int maxValenceOxidationState() {
        if (isNobleGas()) {
            return 0;
        }
        if (block == Block.S) {
            return outerS;
        }
        if (block == Block.P) {
            return outerS + outerP;
        }
        if (block == Block.D) {
            return Math.min(8, outerS + innerD);
        }
        return Math.min(6, outerS + innerD + innerF);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ElectronConfiguration that)) {
            return false;
        }
        return totalElectrons == that.totalElectrons && subshells.equals(that.subshells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(totalElectrons, subshells);
    }

    @Override
    public String toString() {
        return notation;
    }
}
