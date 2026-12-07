package ma.enset.exam.transfers.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.enset.exam.transfers.command.TransferType;

import java.math.BigDecimal;

public record CreateTransferRequest(
        @NotBlank String beneficiaryId,
        @NotBlank String sourceRib,
        @NotNull BigDecimal amount,
        String description,
        @NotNull TransferType type
) {
}
