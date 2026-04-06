package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import java.time.Instant;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type")
public class Transaction {

    @Id
    @GeneratedValue
    private long id;

    @Column(nullable = false)
    private Instant executed;

    public Transaction() {
    }

    private Transaction(Instant executed) {
        this.executed = executed;
    }

    /**
     * {@link #getExecuted()} will be now.
     *
     * @param dummy
     */
    public Transaction(char dummy) {
        this(Instant.now());
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Instant getExecuted() {
        return executed;
    }

    public void setExecuted(Instant executed) {
        this.executed = executed;
    }
}
