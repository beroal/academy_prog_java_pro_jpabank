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
public class CeTransaction extends Transaction {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            nullable = false,
            foreignKey = @ForeignKey(foreignKeyDefinition
                    = "foreign key (fromAccount_id, client_id) references Account (id, client_id)")
    )
    private Account fromAccount;

    /**
     * In the units of the {@link Account#currency} of the {@link #fromAccount}.
     */
    @Column(nullable = false, check = @CheckConstraint(constraint = "fromAmount >= 0"))
    @JoinColumn(nullable = false)
    private long fromAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            nullable = false,
            foreignKey = @ForeignKey(foreignKeyDefinition
                    = "foreign key (toAccount_id, client_id) references Account (id, client_id)")
    )
    private Account toAccount;

    /**
     * In the units of the {@link Account#currency} of the {@link #toAccount}.
     */
    @Column(nullable = false, check = @CheckConstraint(constraint = "toAmount >= 0"))
    private long toAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Client client;

    public CeTransaction() {
    }

    public CeTransaction(Account fromAccount, long fromAmount, Account toAccount, long toAmount, Client client) {
        super(' ');
        this.fromAccount = fromAccount;
        this.fromAmount = fromAmount;
        this.toAccount = toAccount;
        this.toAmount = toAmount;
        this.client = client;
    }

    public Account getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(Account fromAccount) {
        this.fromAccount = fromAccount;
    }

    public long getFromAmount() {
        return fromAmount;
    }

    public void setFromAmount(long fromAmount) {
        this.fromAmount = fromAmount;
    }

    public Account getToAccount() {
        return toAccount;
    }

    public void setToAccount(Account toAccount) {
        this.toAccount = toAccount;
    }

    public long getToAmount() {
        return toAmount;
    }

    public void setToAmount(long toAmount) {
        this.toAmount = toAmount;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }
}
