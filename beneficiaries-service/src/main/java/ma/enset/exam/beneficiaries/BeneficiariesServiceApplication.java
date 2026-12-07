package ma.enset.exam.beneficiaries;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {
        "ma.enset.exam.beneficiaries.query",
        "org.axonframework.eventsourcing.eventstore.jpa",
        "org.axonframework.eventhandling.tokenstore.jpa"
})
@EnableJpaRepositories(basePackageClasses = ma.enset.exam.beneficiaries.query.BeneficiaryRepository.class)
public class BeneficiariesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeneficiariesServiceApplication.class, args);
    }
}
