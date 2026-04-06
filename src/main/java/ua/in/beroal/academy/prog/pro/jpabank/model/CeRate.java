package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;

@Entity

@NamedQuery(name = "findCeRate", query = "select a from CeRate a where a.fromCurrency = ?1 and a.toCurrency = ?2")

/* The number of currencies that can't be converted to {@code currency}. */
@NamedQuery(
        name = "countMissedCeRates",
        query = "select count(*)"
        + " from Currency c left join CeRate r on c = r.fromCurrency and r.toCurrency = :currency"
        + " where r.toCurrency is null"
)

public class CeRate {

    public static final int RATE_FACTOR = 10000;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Currency fromCurrency;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Currency toCurrency;

    /**
     * The number of smallest units of {@link #toCurrency} for {@link #RATE_FACTOR} smallest units of
     * {@link #fromCurrency}.
     */
    @Column(nullable = false, check = @CheckConstraint(constraint = "rate > 0"))
    private int rate;

    public CeRate() {
    }

    public CeRate(Currency fromCurrency, Currency toCurrency, int rate) {
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rate = rate;
    }

    public Currency getFromCurrency() {
        return fromCurrency;
    }

    public void setFromCurrency(Currency fromCurrency) {
        this.fromCurrency = fromCurrency;
    }

    public Currency getToCurrency() {
        return toCurrency;
    }

    public void setToCurrency(Currency toCurrency) {
        this.toCurrency = toCurrency;
    }

    public int getRate() {
        return rate;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }
}
