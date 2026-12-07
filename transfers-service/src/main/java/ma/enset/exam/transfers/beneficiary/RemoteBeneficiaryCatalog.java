package ma.enset.exam.transfers.beneficiary;

import ma.enset.exam.transfers.exception.BeneficiaryServiceUnavailableException;
import ma.enset.exam.transfers.exception.UnknownBeneficiaryException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RemoteBeneficiaryCatalog implements BeneficiaryCatalog {

    private final RestClient restClient;

    public RemoteBeneficiaryCatalog(@Value("${beneficiaries.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public void assertKnown(String beneficiaryId) {
        try {
            restClient.get()
                    .uri("/queries/beneficiaries/{id}", beneficiaryId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new UnknownBeneficiaryException(beneficiaryId);
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new BeneficiaryServiceUnavailableException(
                                "Le service bénéficiaires a répondu " + response.getStatusCode().value()
                        );
                    })
                    .toBodilessEntity();
        } catch (UnknownBeneficiaryException | BeneficiaryServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new BeneficiaryServiceUnavailableException("Le service bénéficiaires est indisponible");
        }
    }
}
