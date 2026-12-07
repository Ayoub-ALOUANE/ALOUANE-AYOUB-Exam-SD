package ma.enset.exam.transfers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {
        "ma.enset.exam.transfers.query",
        "org.axonframework.eventsourcing.eventstore.jpa",
        "org.axonframework.eventhandling.tokenstore.jpa"
})
@EnableJpaRepositories(basePackageClasses = ma.enset.exam.transfers.query.TransferRepository.class)
public class TransfersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransfersServiceApplication.class, args);
    }
}
