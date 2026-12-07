package ma.enset.exam.transfers.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record RejectTransferCommand(
        @TargetAggregateIdentifier String transferId,
        String reason
) {
}
