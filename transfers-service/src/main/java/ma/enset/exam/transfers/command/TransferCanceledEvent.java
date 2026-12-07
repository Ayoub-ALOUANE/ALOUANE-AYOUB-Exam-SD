package ma.enset.exam.transfers.command;

public record TransferCanceledEvent(
        String transferId,
        TransferStatus status
) {
}
