package ma.enset.exam.transfers.command;

import ma.enset.exam.transfers.exception.IllegalTransferStateException;
import ma.enset.exam.transfers.exception.InsufficientBalanceException;
import ma.enset.exam.transfers.exception.InvalidSourceRibException;
import ma.enset.exam.transfers.exception.InvalidTransferException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Aggregate
public class TransferAggregate {

    private static final BigDecimal MINIMUM_EXCLUSIVE = new BigDecimal("100.00");

    @AggregateIdentifier
    private String transferId;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private TransferType type;
    private TransferStatus status;

    public TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        validateCreation(command);
        BigDecimal amount = normalize(command.amount());
        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.transferId(),
                command.beneficiaryId().trim(),
                command.sourceRib(),
                amount,
                command.description() == null ? "" : command.description().trim(),
                command.createdAt(),
                command.type(),
                TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        assertPending("exécution");
        AggregateLifecycle.apply(new TransferExecutedEvent(command.transferId(), TransferStatus.EXECUTED));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        assertPending("rejet");
        String reason = command.reason() == null ? "" : command.reason().trim();
        AggregateLifecycle.apply(new TransferRejectedEvent(command.transferId(), reason, TransferStatus.REJECTED));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        assertPending("annulation");
        AggregateLifecycle.apply(new TransferCanceledEvent(command.transferId(), TransferStatus.CANCELED));
    }

    private void validateCreation(CreateTransferCommand command) {
        if (command.transferId() == null || command.transferId().isBlank()) {
            throw new InvalidTransferException("L'identifiant du virement est obligatoire");
        }
        if (command.beneficiaryId() == null || command.beneficiaryId().isBlank()) {
            throw new InvalidTransferException("L'identifiant du bénéficiaire est obligatoire");
        }
        if (command.createdAt() == null) {
            throw new InvalidTransferException("La date du virement est obligatoire");
        }
        if (command.type() == null) {
            throw new InvalidTransferException("Le type de virement est obligatoire");
        }
        if (command.description() != null && command.description().length() > 200) {
            throw new InvalidTransferException("La description dépasse 200 caractères");
        }
        validateSourceRibWithSimulatedService(command.sourceRib());
        BigDecimal amount = command.amount();
        if (amount == null) {
            throw new InvalidTransferException("Le montant est obligatoire");
        }
        if (amount.scale() > 2) {
            throw new InvalidTransferException("Le montant accepte au plus 2 décimales");
        }
        BigDecimal normalized = normalize(amount);
        if (normalized.compareTo(MINIMUM_EXCLUSIVE) <= 0) {
            throw new InvalidTransferException("Le montant doit être strictement supérieur à 100 DH");
        }
        if (simulatedCoreBankingBalance(command.sourceRib()).compareTo(normalized) < 0) {
            throw new InsufficientBalanceException("Le solde du compte source ne couvre pas le montant");
        }
    }

    /**
     * POC stand-in for the remote REST service that validates a source RIB.
     */
    private void validateSourceRibWithSimulatedService(String sourceRib) {
        if (!RibChecksum.isValid(sourceRib)) {
            throw new InvalidSourceRibException("Le service de validation RIB a rejeté le compte source");
        }
    }

    /**
     * POC stand-in for the core-banking balance API.
     * Demo balances live in {@link SimulatedCoreBanking}.
     */
    private BigDecimal simulatedCoreBankingBalance(String sourceRib) {
        return SimulatedCoreBanking.balanceOf(sourceRib);
    }

    private void assertPending(String action) {
        if (this.status != TransferStatus.PENDING) {
            throw new IllegalTransferStateException(
                    "Transition interdite : " + action + " depuis l'état " + this.status
            );
        }
    }

    private static BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.transferId = event.transferId();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.amount = event.amount();
        this.description = event.description();
        this.type = event.type();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        this.status = event.status();
    }
}
