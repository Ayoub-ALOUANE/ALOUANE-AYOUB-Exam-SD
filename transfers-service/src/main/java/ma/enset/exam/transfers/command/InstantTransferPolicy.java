package ma.enset.exam.transfers.command;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.messaging.unitofwork.CurrentUnitOfWork;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * An instant transfer is stored as PENDING, then executed on a fresh unit of work
 * after creation commits. Sending the command on the creation thread reuses the
 * already committed unit of work, which Axon rejects.
 */
@Component
public class InstantTransferPolicy {

    private static final Logger log = LoggerFactory.getLogger(InstantTransferPolicy.class);

    private final CommandGateway commandGateway;
    private final ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "instant-transfer");
        thread.setDaemon(true);
        return thread;
    });

    public InstantTransferPolicy(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        if (event.type() != TransferType.INSTANTANE) {
            return;
        }
        Runnable execute = () -> {
            try {
                commandGateway.sendAndWait(new ExecuteTransferCommand(event.transferId()));
            } catch (RuntimeException exception) {
                log.error("Instant transfer {} could not be executed", event.transferId(), exception);
            }
        };
        if (!CurrentUnitOfWork.isStarted()) {
            executor.execute(execute);
            return;
        }
        CurrentUnitOfWork.get().afterCommit(uow -> executor.execute(execute));
    }
}
