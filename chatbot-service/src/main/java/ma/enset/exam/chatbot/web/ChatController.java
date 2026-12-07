package ma.enset.exam.chatbot.web;

import ma.enset.exam.chatbot.service.ReadOnlyToolService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ChatController {
    private final ReadOnlyToolService tools;
    private final String gatewayBaseUrl;

    public ChatController(ReadOnlyToolService tools,
                          @Value("${gateway.base-url:http://localhost:8080}") String gatewayBaseUrl) {
        this.tools = tools;
        this.gatewayBaseUrl = gatewayBaseUrl;
    }

    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody ChatRequest request) {
        String message = request.message().toLowerCase();
        if (message.contains("beneficiaire")) {
            return Map.of("answer", "Voici les beneficiaires enregistrés.",
                    "data", tools.listBeneficiaries());
        }
        if (message.contains("virement")) {
            return Map.of("answer", "Voici les virements enregistrés.",
                    "data", tools.listTransfers());
        }
        return Map.of("answer", "Je peux consulter les bénéficiaires et les virements.",
                "gateway", gatewayBaseUrl);
    }

    @GetMapping("/chat/tools")
    public Map<String, Object> tools() {
        return Map.of("tools", List.of(
                Map.of("name", "list_beneficiaries", "method", "read"),
                Map.of("name", "list_transfers", "method", "read")
        ));
    }

    public record ChatRequest(String message) {}
}
