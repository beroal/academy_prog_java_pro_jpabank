package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class TransferTransaction extends Transaction {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            nullable = false,
            foreignKey = @ForeignKey(foreignKeyDefinition
                    = "foreign key (fromAccount_id, currency_id) references Account (id, currency_id)")
    )
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            nullable = false,
            foreignKey = @ForeignKey(foreignKeyDefinition
                    = "foreign key (toAccount_id, currency_id) references Account (id, currency_id)")
    )
    private Account toAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Currency currency;

    /**
     * In the units of the {@link Account#currency} of the {@link #fromAccount}.
     */
    @Column(nullable = false, check = @CheckConstraint(constraint = "amount >= 0"))
    private long amount;

    public TransferTransaction() {
    }

    public TransferTransaction(Account fromAccount, Account toAccount, Currency currency, long amount) {
        super(' ');
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.currency = currency;
        this.amount = amount;
    }
}
