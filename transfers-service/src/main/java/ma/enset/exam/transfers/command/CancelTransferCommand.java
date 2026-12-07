package ma.enset.exam.transfers.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CancelTransferCommand(
        @TargetAggregateIdentifier String transferId
) {
}
