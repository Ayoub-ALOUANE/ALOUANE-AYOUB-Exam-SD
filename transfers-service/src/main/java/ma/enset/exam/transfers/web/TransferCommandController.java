package ma.enset.exam.transfers.web;

import jakarta.validation.Valid;
import ma.enset.exam.transfers.beneficiary.BeneficiaryCatalog;
import ma.enset.exam.transfers.command.CancelTransferCommand;
import ma.enset.exam.transfers.command.CreateTransferCommand;
import ma.enset.exam.transfers.command.ExecuteTransferCommand;
import ma.enset.exam.transfers.command.RejectTransferCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final BeneficiaryCatalog beneficiaryCatalog;

    public TransferCommandController(CommandGateway commandGateway, BeneficiaryCatalog beneficiaryCatalog) {
        this.commandGateway = commandGateway;
        this.beneficiaryCatalog = beneficiaryCatalog;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@Valid @RequestBody CreateTransferRequest request) {
        beneficiaryCatalog.assertKnown(request.beneficiaryId());
        String transferId = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(
                transferId,
                request.beneficiaryId(),
                request.sourceRib(),
                request.amount(),
                request.description(),
                Instant.now(),
                request.type()
        ));
        return Map.of("transferId", transferId);
    }

    @PostMapping("/{id}/execute")
    public void execute(@PathVariable String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
    }

    @PostMapping("/{id}/reject")
    public void reject(@PathVariable String id, @RequestBody(required = false) RejectTransferRequest request) {
        String reason = request == null ? "" : request.reason();
        commandGateway.sendAndWait(new RejectTransferCommand(id, reason));
    }

    @PostMapping("/{id}/cancel")
    public void cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
    }
}
