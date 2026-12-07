package ma.enset.exam.transfers.query;

import ma.enset.exam.transfers.command.TransferStatus;
import ma.enset.exam.transfers.command.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        String transferId,
        String beneficiaryId,
        String sourceRib,
        BigDecimal amount,
        String description,
        Instant createdAt,
        TransferType type,
        TransferStatus status,
        String rejectionReason
) {
    public static TransferResponse from(TransferEntity entity) {
        return new TransferResponse(
                entity.getTransferId(),
                entity.getBeneficiaryId(),
                entity.getSourceRib(),
                entity.getAmount(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getType(),
                entity.getStatus(),
                entity.getRejectionReason()
        );
    }
}
