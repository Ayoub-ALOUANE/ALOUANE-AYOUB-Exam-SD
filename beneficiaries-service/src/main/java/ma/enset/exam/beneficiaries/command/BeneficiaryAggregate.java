package ma.enset.exam.beneficiaries.command;

import ma.enset.exam.beneficiaries.exception.InvalidBeneficiaryException;
import ma.enset.exam.beneficiaries.exception.InvalidRibException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String beneficiaryId;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command);
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.beneficiaryId(),
                command.nom().trim(),
                command.prenom().trim(),
                command.rib(),
                command.type()
        ));
    }

    private void validate(CreateBeneficiaryCommand command) {
        if (command.beneficiaryId() == null || command.beneficiaryId().isBlank()) {
            throw new InvalidBeneficiaryException("L'identifiant du bénéficiaire est obligatoire");
        }
        if (command.nom() == null || command.nom().isBlank()) {
            throw new InvalidBeneficiaryException("Le nom est obligatoire");
        }
        if (command.prenom() == null || command.prenom().isBlank()) {
            throw new InvalidBeneficiaryException("Le prénom est obligatoire");
        }
        if (command.type() == null) {
            throw new InvalidBeneficiaryException("Le type de personne est obligatoire");
        }
        validateRibWithSimulatedService(command.rib());
    }

    /**
     * POC stand-in for the remote REST service that validates a RIB.
     * The decision uses the real Moroccan check digit so the simulation can be tested.
     */
    private void validateRibWithSimulatedService(String rib) {
        if (!RibChecksum.isValid(rib)) {
            throw new InvalidRibException("Le service de validation RIB a rejeté ce RIB");
        }
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.beneficiaryId = event.beneficiaryId();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }
}
