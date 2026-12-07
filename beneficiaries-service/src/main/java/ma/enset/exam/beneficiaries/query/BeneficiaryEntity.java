package ma.enset.exam.beneficiaries.query;

import ma.enset.exam.beneficiaries.command.PersonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "beneficiary_view")
public class BeneficiaryEntity {

    @Id
    private String beneficiaryId;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true, length = 24)
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PersonType type;

    public BeneficiaryEntity() {
    }

    public BeneficiaryEntity(String beneficiaryId, String nom, String prenom, String rib, PersonType type) {
        this.beneficiaryId = beneficiaryId;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public String getBeneficiaryId() {
        return beneficiaryId;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getRib() {
        return rib;
    }

    public PersonType getType() {
        return type;
    }
}
