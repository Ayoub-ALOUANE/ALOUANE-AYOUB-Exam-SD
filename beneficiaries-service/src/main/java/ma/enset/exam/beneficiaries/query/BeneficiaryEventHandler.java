package ma.enset.exam.beneficiaries.query;

import ma.enset.exam.beneficiaries.command.BeneficiaryCreatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new BeneficiaryEntity(
                event.beneficiaryId(),
                event.nom(),
                event.prenom(),
                event.rib(),
                event.type()
        ));
    }
}
