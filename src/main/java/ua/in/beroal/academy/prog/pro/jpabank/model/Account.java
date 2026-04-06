package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import ua.in.beroal.academy.prog.pro.jpabank.Util;

@Entity

@Table(
        /* Needed for foreign keys. */
        indexes = {
            @Index(columnList = "id, currency_id"),
            @Index(columnList = "id, client_id")
        }
)

@NamedQuery(name = "findAccountByClient", query = "select a from Account a where a.client = ?1 order by a.id asc")

/* The value of the savings of {@code client} in {@code to_currency}. */
@NamedQuery(
        name = "clientTotal",
        query = "select sum(a.balance * r.rate)"
        + " from Account a, CeRate r"
        + " where a.client = :client and a.currency = r.fromCurrency and r.toCurrency = :to_currency"
)

public class Account implements UiModel {

    @Id
    @GeneratedValue
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Currency currency;

    /**
     * In smallest {@link #currency} units.
     */
    @Column(nullable = false, check = @CheckConstraint(constraint = "balance >= 0"))
    private long balance;

    public Account() {
    }

    public Account(Client client, Currency currency, long balance) {
        this.client = client;
        this.currency = currency;
        this.balance = balance;
    }

    public Account(Client client, Currency currency) {
        this(client, currency, 0);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public long getBalance() {
        return balance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
    }

    @Override
    public String toUiString() {
        return String.format(
                "%s %s (%d)",
                Util.formatAmount(balance, currency.getBaseDigitN()),
                currency.getCode(),
                id
        );
    }
}
