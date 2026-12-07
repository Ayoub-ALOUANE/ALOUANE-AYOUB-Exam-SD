package ma.enset.exam.beneficiaries.query;

import ma.enset.exam.beneficiaries.command.PersonType;

public record BeneficiaryResponse(
        String beneficiaryId,
        String nom,
        String prenom,
        String rib,
        PersonType type
) {
    public static BeneficiaryResponse from(BeneficiaryEntity entity) {
        return new BeneficiaryResponse(
                entity.getBeneficiaryId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getRib(),
                entity.getType()
        );
    }
}
