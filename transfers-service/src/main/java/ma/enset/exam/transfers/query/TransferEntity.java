package ma.enset.exam.transfers.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.exam.transfers.command.TransferStatus;
import ma.enset.exam.transfers.command.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfer_view")
public class TransferEntity {

    @Id
    private String transferId;

    @Column(nullable = false)
    private String beneficiaryId;

    @Column(nullable = false, length = 24)
    private String sourceRib;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 200)
    private String description;

    @Column(nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus status;

    @Column(length = 200)
    private String rejectionReason;

    public TransferEntity() {
    }

    public TransferEntity(
            String transferId,
            String beneficiaryId,
            String sourceRib,
            BigDecimal amount,
            String description,
            Instant createdAt,
            TransferType type,
            TransferStatus status
    ) {
        this.transferId = transferId;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.createdAt = createdAt;
        this.type = type;
        this.status = status;
    }

    public void markExecuted() {
        this.status = TransferStatus.EXECUTED;
    }

    public void markRejected(String reason) {
        this.status = TransferStatus.REJECTED;
        this.rejectionReason = reason;
    }

    public void markCanceled() {
        this.status = TransferStatus.CANCELED;
    }

    public String getTransferId() {
        return transferId;
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getSourceRib() {
        return sourceRib;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public TransferType getType() {
        return type;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }
}
