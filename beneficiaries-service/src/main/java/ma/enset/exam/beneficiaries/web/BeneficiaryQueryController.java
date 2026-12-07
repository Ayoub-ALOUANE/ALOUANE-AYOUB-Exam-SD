package ma.enset.exam.beneficiaries.web;

import ma.enset.exam.beneficiaries.query.BeneficiaryResponse;
import ma.enset.exam.beneficiaries.query.GetAllBeneficiariesQuery;
import ma.enset.exam.beneficiaries.query.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/queries/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<BeneficiaryResponse> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(BeneficiaryResponse.class))
                .join();
    }

    @GetMapping("/{id}")
    public BeneficiaryResponse byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(BeneficiaryResponse.class))
                .join();
    }
}
