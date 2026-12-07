package ma.enset.exam.transfers.exception;

public class TransferNotFoundException extends RuntimeException {

    public TransferNotFoundException(String transferId) {
        super("Virement introuvable : " + transferId);
    }
}
