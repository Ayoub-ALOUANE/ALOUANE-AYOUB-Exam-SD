package ma.enset.exam.transfers.query;

import ma.enset.exam.transfers.command.TransferCanceledEvent;
import ma.enset.exam.transfers.command.TransferCreatedEvent;
import ma.enset.exam.transfers.command.TransferExecutedEvent;
import ma.enset.exam.transfers.command.TransferRejectedEvent;
import ma.enset.exam.transfers.exception.TransferNotFoundException;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class TransferEventHandler {

    private final TransferRepository repository;

    public TransferEventHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        repository.save(new TransferEntity(
                event.transferId(),
                event.beneficiaryId(),
                event.sourceRib(),
                event.amount(),
                event.description(),
                event.createdAt(),
                event.type(),
                event.status()
        ));
    }

    @EventHandler
    public void on(TransferExecutedEvent event) {
        TransferEntity entity = load(event.transferId());
        entity.markExecuted();
        repository.save(entity);
    }

    @EventHandler
    public void on(TransferRejectedEvent event) {
        TransferEntity entity = load(event.transferId());
        entity.markRejected(event.reason());
        repository.save(entity);
    }

    @EventHandler
    public void on(TransferCanceledEvent event) {
        TransferEntity entity = load(event.transferId());
        entity.markCanceled();
        repository.save(entity);
    }

    private TransferEntity load(String transferId) {
        return repository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException(transferId));
    }
}
