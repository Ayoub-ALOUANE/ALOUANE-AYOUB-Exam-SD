package ma.enset.exam.transfers.command;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.messaging.unitofwork.CurrentUnitOfWork;
import org.springframework.stereotype.Component;

/**
 * An instant transfer is stored as PENDING, then executed after the creation
 * unit of work commits so the aggregate lock is free.
 */
@Component
public class InstantTransferPolicy {

    private final CommandGateway commandGateway;

    public InstantTransferPolicy(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        if (event.type() != TransferType.INSTANTANE) {
            return;
        }
        if (!CurrentUnitOfWork.isStarted()) {
            commandGateway.sendAndWait(new ExecuteTransferCommand(event.transferId()));
            return;
        }
        CurrentUnitOfWork.get().afterCommit(uow ->
                commandGateway.sendAndWait(new ExecuteTransferCommand(event.transferId()))
        );
    }
}
