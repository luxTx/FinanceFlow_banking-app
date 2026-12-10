package de.portfolio.banking.transfer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/** Unveränderlicher Buchungssatz einer ausgeführten Überweisung. */
@Entity
@Table(name = "transfers", indexes = {
        @Index(name = "idx_transfer_source", columnList = "sourceIban"),
        @Index(name = "idx_transfer_target", columnList = "targetIban")
})
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 34, updatable = false)
    private String sourceIban;

    @Column(nullable = false, length = 34, updatable = false)
    private String targetIban;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(length = 140, updatable = false)
    private String reference;

    @Column(nullable = false, updatable = false)
    private Instant bookedAt;

    protected Transfer() {
        // für JPA
    }

    public Transfer(String sourceIban, String targetIban, BigDecimal amount, String reference) {
        this.sourceIban = sourceIban;
        this.targetIban = targetIban;
        this.amount = amount;
        this.reference = reference;
        this.bookedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getSourceIban() { return sourceIban; }
    public String getTargetIban() { return targetIban; }
    public BigDecimal getAmount() { return amount; }
    public String getReference() { return reference; }
    public Instant getBookedAt() { return bookedAt; }
}
