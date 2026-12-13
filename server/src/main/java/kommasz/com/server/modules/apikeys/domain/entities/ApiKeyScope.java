package kommasz.com.server.modules.apikeys.domain.entities;

public enum ApiKeyScope {
    PAYMENTS_READ,
    PAYMENTS_WRITE,
    REFUNDS_READ,
    REFUNDS_WRITE,
    TRANSACTIONS_READ,
    BALANCE_READ,
    WEBHOOKS_READ,
    WEBHOOKS_WRITE
}
