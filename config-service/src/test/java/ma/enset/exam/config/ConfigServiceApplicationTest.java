package ma.enset.exam.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.config.server.environment.EnvironmentRepository;
import org.springframework.cloud.config.environment.Environment;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConfigServiceApplicationTest {

    @Autowired
    private EnvironmentRepository environmentRepository;

    @Test
    void servesTransferDatasourceFromNativeRepo() {
        Environment environment = environmentRepository.findOne("transfers-service", "docker", null);
        String url = environment.getPropertySources().stream()
                .map(source -> source.getSource().get("spring.datasource.url"))
                .filter(value -> value != null)
                .map(Object::toString)
                .findFirst()
                .orElse("");
        assertThat(url).contains("transfers");
    }
}
