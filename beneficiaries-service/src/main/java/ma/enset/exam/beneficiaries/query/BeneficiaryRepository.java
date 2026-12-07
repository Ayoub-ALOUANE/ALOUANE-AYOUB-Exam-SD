package ma.enset.exam.beneficiaries.query;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {

    boolean existsByRib(String rib);
}
