package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class DepositTransaction extends Transaction {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Account account;

    /**
     * In the units of the {@link Account#currency} of the {@link #account}.
     */
    @Column(nullable = false, check = @CheckConstraint(constraint = "amount >= 0"))
    private long amount;

    public DepositTransaction() {
    }

    public DepositTransaction(Account account, long amount) {
        super(' ');
        this.account = account;
        this.amount = amount;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }
}
