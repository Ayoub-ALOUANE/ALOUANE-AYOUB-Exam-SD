package ma.enset.exam.transfers.command;

public record TransferRejectedEvent(
        String transferId,
        String reason,
        TransferStatus status
) {
}
