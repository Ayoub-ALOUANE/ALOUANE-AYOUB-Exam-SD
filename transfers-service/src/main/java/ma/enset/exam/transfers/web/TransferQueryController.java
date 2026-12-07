package ma.enset.exam.transfers.web;

import ma.enset.exam.transfers.query.GetAllTransfersQuery;
import ma.enset.exam.transfers.query.GetTransferByIdQuery;
import ma.enset.exam.transfers.query.TransferResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/queries/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<TransferResponse> all() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(TransferResponse.class))
                .join();
    }

    @GetMapping("/{id}")
    public TransferResponse byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferResponse.class))
                .join();
    }
}
