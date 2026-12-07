package ma.enset.exam.beneficiaries.command;

import ma.enset.exam.beneficiaries.exception.InvalidBeneficiaryException;
import ma.enset.exam.beneficiaries.exception.InvalidRibException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {

    private static final String RIB = "011780000000000000000149";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void createsBeneficiaryWhenRibIsValid() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b-1", "Alami", "Sara", RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent("b-1", "Alami", "Sara", RIB, PersonType.PHYSIQUE));
    }

    @Test
    void rejectsInvalidRibBeforeAnyEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b-2", "Alami", "Sara", "007780000123456789012399", PersonType.PHYSIQUE))
                .expectException(InvalidRibException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsBlankName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b-3", "  ", "Sara", RIB, PersonType.MORALE))
                .expectException(InvalidBeneficiaryException.class)
                .expectNoEvents();
    }
}
