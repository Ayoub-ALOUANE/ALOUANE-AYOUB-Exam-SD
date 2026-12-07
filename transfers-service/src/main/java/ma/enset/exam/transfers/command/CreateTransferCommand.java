package ma.enset.exam.transfers.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String transferId,
        String beneficiaryId,
        String sourceRib,
        BigDecimal amount,
        String description,
        Instant createdAt,
        TransferType type
) {
}
