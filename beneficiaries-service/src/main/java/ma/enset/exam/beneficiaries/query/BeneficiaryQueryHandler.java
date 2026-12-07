package ma.enset.exam.beneficiaries.query;

import ma.enset.exam.beneficiaries.exception.BeneficiaryNotFoundException;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<BeneficiaryResponse> handle(GetAllBeneficiariesQuery query) {
        return repository.findAll().stream().map(BeneficiaryResponse::from).toList();
    }

    @QueryHandler
    public BeneficiaryResponse handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.beneficiaryId())
                .map(BeneficiaryResponse::from)
                .orElseThrow(() -> new BeneficiaryNotFoundException(query.beneficiaryId()));
    }
}
