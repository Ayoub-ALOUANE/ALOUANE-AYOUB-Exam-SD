package ma.enset.exam.transfers.command;

import ma.enset.exam.transfers.exception.IllegalTransferStateException;
import ma.enset.exam.transfers.exception.InsufficientBalanceException;
import ma.enset.exam.transfers.exception.InvalidSourceRibException;
import ma.enset.exam.transfers.exception.InvalidTransferException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

class TransferAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-07T10:00:00Z");
    private static final String RICH = SimulatedCoreBanking.RICH_ACCOUNT;
    private static final String SMALL = SimulatedCoreBanking.SMALL_ACCOUNT;

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    @Test
    void createsPendingTransferWhenAmountAndBalanceAreValid() {
        fixture.givenNoPriorActivity()
                .when(create("t-1", RICH, "150.00", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created("t-1", RICH, "150.00", TransferType.NORMAL));
    }

    @Test
    void rejectsAmountEqualToOneHundred() {
        fixture.givenNoPriorActivity()
                .when(create("t-2", RICH, "100.00", TransferType.NORMAL))
                .expectException(InvalidTransferException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsAmountBelowOneHundred() {
        fixture.givenNoPriorActivity()
                .when(create("t-3", RICH, "99.99", TransferType.NORMAL))
                .expectException(InvalidTransferException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsWhenSimulatedBalanceDoesNotCoverTheAmount() {
        fixture.givenNoPriorActivity()
                .when(create("t-4", SMALL, "250.01", TransferType.NORMAL))
                .expectException(InsufficientBalanceException.class)
                .expectNoEvents();
    }

    @Test
    void acceptsAmountEqualToSimulatedBalanceWhenAboveMinimum() {
        fixture.givenNoPriorActivity()
                .when(create("t-5", SMALL, "250.00", TransferType.NORMAL))
                .expectEvents(created("t-5", SMALL, "250.00", TransferType.NORMAL));
    }

    @Test
    void rejectsUnknownAccountBecauseSimulatedBalanceIsZero() {
        fixture.givenNoPriorActivity()
                .when(create("t-6", "230780000555000000009973", "150.00", TransferType.NORMAL))
                .expectException(InsufficientBalanceException.class);
    }

    @Test
    void rejectsInvalidSourceRib() {
        fixture.givenNoPriorActivity()
                .when(create("t-7", "007780000123456789012399", "150.00", TransferType.NORMAL))
                .expectException(InvalidSourceRibException.class)
                .expectNoEvents();
    }

    @Test
    void executesPendingTransfer() {
        fixture.given(created("t-8", RICH, "150.00", TransferType.NORMAL))
                .when(new ExecuteTransferCommand("t-8"))
                .expectEvents(new TransferExecutedEvent("t-8", TransferStatus.EXECUTED));
    }

    @Test
    void rejectsPendingTransfer() {
        fixture.given(created("t-9", RICH, "150.00", TransferType.NORMAL))
                .when(new RejectTransferCommand("t-9", "contrôle conformité"))
                .expectEvents(new TransferRejectedEvent("t-9", "contrôle conformité", TransferStatus.REJECTED));
    }

    @Test
    void cancelsPendingTransfer() {
        fixture.given(created("t-10", RICH, "150.00", TransferType.NORMAL))
                .when(new CancelTransferCommand("t-10"))
                .expectEvents(new TransferCanceledEvent("t-10", TransferStatus.CANCELED));
    }

    @Test
    void refusesToCancelAnExecutedTransfer() {
        fixture.given(
                        created("t-11", RICH, "150.00", TransferType.NORMAL),
                        new TransferExecutedEvent("t-11", TransferStatus.EXECUTED)
                )
                .when(new CancelTransferCommand("t-11"))
                .expectException(IllegalTransferStateException.class)
                .expectNoEvents();
    }

    @Test
    void refusesToExecuteARejectedTransfer() {
        fixture.given(
                        created("t-12", RICH, "150.00", TransferType.NORMAL),
                        new TransferRejectedEvent("t-12", "fraude", TransferStatus.REJECTED)
                )
                .when(new ExecuteTransferCommand("t-12"))
                .expectException(IllegalTransferStateException.class);
    }

    @Test
    void refusesToRejectACanceledTransfer() {
        fixture.given(
                        created("t-13", RICH, "150.00", TransferType.NORMAL),
                        new TransferCanceledEvent("t-13", TransferStatus.CANCELED)
                )
                .when(new RejectTransferCommand("t-13", "trop tard"))
                .expectException(IllegalTransferStateException.class);
    }

    private static CreateTransferCommand create(String id, String rib, String amount, TransferType type) {
        return new CreateTransferCommand(id, "ben-1", rib, new BigDecimal(amount), "loyer", AT, type);
    }

    private static TransferCreatedEvent created(String id, String rib, String amount, TransferType type) {
        return new TransferCreatedEvent(
                id,
                "ben-1",
                rib,
                new BigDecimal(amount),
                "loyer",
                AT,
                type,
                TransferStatus.PENDING
        );
    }
}
