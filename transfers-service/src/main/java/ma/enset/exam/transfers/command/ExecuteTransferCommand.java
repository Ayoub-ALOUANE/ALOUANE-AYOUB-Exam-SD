package ma.enset.exam.transfers.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ExecuteTransferCommand(
        @TargetAggregateIdentifier String transferId
) {
}
