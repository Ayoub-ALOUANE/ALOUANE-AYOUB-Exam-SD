package ma.enset.exam.beneficiaries.command;

public record BeneficiaryCreatedEvent(
        String beneficiaryId,
        String nom,
        String prenom,
        String rib,
        PersonType type
) {
}
