package ma.enset.exam.transfers.command;

public record TransferExecutedEvent(
        String transferId,
        TransferStatus status
) {
}
