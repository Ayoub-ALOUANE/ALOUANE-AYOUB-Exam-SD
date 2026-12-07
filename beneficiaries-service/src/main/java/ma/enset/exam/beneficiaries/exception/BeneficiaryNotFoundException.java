package ma.enset.exam.beneficiaries.exception;

public class BeneficiaryNotFoundException extends BusinessException {

    public BeneficiaryNotFoundException(String beneficiaryId) {
        super("Bénéficiaire introuvable: " + beneficiaryId);
    }
}
