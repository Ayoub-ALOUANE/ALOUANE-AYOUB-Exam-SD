package ma.enset.exam.transfers.command;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(
        String transferId,
        String beneficiaryId,
        String sourceRib,
        BigDecimal amount,
        String description,
        Instant createdAt,
        TransferType type,
        TransferStatus status
) {
}
