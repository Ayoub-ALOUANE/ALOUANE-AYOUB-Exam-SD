package ma.enset.exam.beneficiaries.command;

import java.math.BigInteger;

/**
 * Moroccan RIB check digit: 3 bank + 3 city + 16 account + 2 key.
 * key = 97 - (first 22 digits mod 97).
 */
public final class RibChecksum {

    private RibChecksum() {
    }

    public static boolean isValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        int provided = Integer.parseInt(rib.substring(22));
        int remainder = new BigInteger(rib.substring(0, 22)).mod(BigInteger.valueOf(97)).intValue();
        int computed = 97 - remainder;
        return computed == provided;
    }
}
