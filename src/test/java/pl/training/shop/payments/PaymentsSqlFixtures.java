package pl.training.shop.payments;

// Stałe odpowiadające danym ze skryptu src/test/resources/sql/payments.sql
public final class PaymentsSqlFixtures {

    public static final String PAYMENTS_SCRIPT = "/sql/payments.sql";
    public static final String CLEANUP_SCRIPT = "/sql/cleanup.sql";
    public static final String PAYMENT_TABLE = "payment";

    public static final String STARTED_PLN_PAYMENT_ID = "00000000-0000-0000-0000-000000000001";
    public static final String COMPLETED_PLN_PAYMENT_ID = "00000000-0000-0000-0000-000000000002";
    public static final String COMPLETED_EUR_PAYMENT_ID = "00000000-0000-0000-0000-000000000003";
    public static final int PAYMENTS_COUNT = 3;

    private PaymentsSqlFixtures() {
    }

}
