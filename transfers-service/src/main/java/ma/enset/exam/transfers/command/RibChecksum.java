package ma.enset.exam.transfers.command;

import java.math.BigInteger;

/**
 * Same Moroccan RIB check as beneficiaries-service.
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
        return (97 - remainder) == provided;
    }
}
