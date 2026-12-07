package ma.enset.exam.beneficiaries.web;

import jakarta.validation.Valid;
import ma.enset.exam.beneficiaries.command.CreateBeneficiaryCommand;
import ma.enset.exam.beneficiaries.exception.DuplicateRibException;
import ma.enset.exam.beneficiaries.query.BeneficiaryRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/commands/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final BeneficiaryRepository repository;

    public BeneficiaryCommandController(CommandGateway commandGateway, BeneficiaryRepository repository) {
        this.commandGateway = commandGateway;
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@Valid @RequestBody CreateBeneficiaryRequest request) {
        if (repository.existsByRib(request.rib())) {
            throw new DuplicateRibException("Un bénéficiaire avec ce RIB existe déjà");
        }
        String beneficiaryId = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                beneficiaryId,
                request.nom(),
                request.prenom(),
                request.rib(),
                request.type()
        ));
        return Map.of("beneficiaryId", beneficiaryId);
    }
}
