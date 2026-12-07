package ma.enset.exam.beneficiaries.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.enset.exam.beneficiaries.command.PersonType;

public record CreateBeneficiaryRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank String rib,
        @NotNull PersonType type
) {
}
