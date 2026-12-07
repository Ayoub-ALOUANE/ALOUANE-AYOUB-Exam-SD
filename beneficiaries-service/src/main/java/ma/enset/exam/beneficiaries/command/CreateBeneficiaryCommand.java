package ma.enset.exam.beneficiaries.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier String beneficiaryId,
        String nom,
        String prenom,
        String rib,
        PersonType type
) {
}
