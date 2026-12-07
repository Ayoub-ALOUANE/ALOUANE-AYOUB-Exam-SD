package ma.enset.exam.transfers.command;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Stand-in ledger used by the aggregate's private balance check.
 * Documented demo accounts. Every other RIB has a zero balance.
 */
public final class SimulatedCoreBanking {

    public static final String RICH_ACCOUNT = "007780000123456789012332";
    public static final String SMALL_ACCOUNT = "011780000000000000000149";

    private static final Map<String, BigDecimal> BALANCES = Map.of(
            RICH_ACCOUNT, new BigDecimal("5000.00"),
            SMALL_ACCOUNT, new BigDecimal("250.00")
    );

    private SimulatedCoreBanking() {
    }

    public static BigDecimal balanceOf(String sourceRib) {
        return BALANCES.getOrDefault(sourceRib, BigDecimal.ZERO);
    }
}
