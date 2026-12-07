package ma.enset.exam.beneficiaries.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RibChecksumTest {

    @Test
    void acceptsKnownMoroccanRibs() {
        assertTrue(RibChecksum.isValid("007780000123456789012332"));
        assertTrue(RibChecksum.isValid("011780000000000000000149"));
        assertTrue(RibChecksum.isValid("230780000555000000009973"));
    }

    @Test
    void rejectsWrongKeyLengthAndNull() {
        assertFalse(RibChecksum.isValid("007780000123456789012399"));
        assertFalse(RibChecksum.isValid("123"));
        assertFalse(RibChecksum.isValid(null));
        assertFalse(RibChecksum.isValid("00778000012345678901233A"));
    }
}
