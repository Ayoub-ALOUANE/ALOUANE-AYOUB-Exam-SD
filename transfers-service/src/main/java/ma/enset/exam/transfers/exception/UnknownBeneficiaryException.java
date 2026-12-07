package ma.enset.exam.transfers.exception;

public class UnknownBeneficiaryException extends RuntimeException {

    public UnknownBeneficiaryException(String beneficiaryId) {
        super("Bénéficiaire introuvable : " + beneficiaryId);
    }
}
