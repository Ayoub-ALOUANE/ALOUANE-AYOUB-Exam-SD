package ma.enset.exam.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class ReadOnlyToolService {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper;
    private final String gatewayBaseUrl;

    public ReadOnlyToolService(ObjectMapper mapper,
                               @Value("${gateway.base-url:http://localhost:8080}") String gatewayBaseUrl) {
        this.mapper = mapper;
        this.gatewayBaseUrl = gatewayBaseUrl;
    }

    public Object listBeneficiaries() {
        return get("/BENEFICIARIES-SERVICE/queries/beneficiaries");
    }

    public Object listTransfers() {
        return get("/TRANSFERS-SERVICE/queries/transfers");
    }

    private Object get(String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(gatewayBaseUrl + path)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                return java.util.Map.of("error", "read service unavailable", "status", response.statusCode());
            }
            return mapper.readValue(response.body(), Object.class);
        } catch (Exception exception) {
            return java.util.Map.of("error", "read service unavailable");
        }
    }
}
