package ma.enset.exam.transfers.query;

import ma.enset.exam.transfers.exception.TransferNotFoundException;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferQueryHandler {

    private final TransferRepository repository;

    public TransferQueryHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<TransferResponse> handle(GetAllTransfersQuery query) {
        return repository.findAll().stream().map(TransferResponse::from).toList();
    }

    @QueryHandler
    public TransferResponse handle(GetTransferByIdQuery query) {
        return repository.findById(query.transferId())
                .map(TransferResponse::from)
                .orElseThrow(() -> new TransferNotFoundException(query.transferId()));
    }
}
