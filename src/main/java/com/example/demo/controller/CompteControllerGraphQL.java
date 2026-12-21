package com.example.demo.controller;

import com.example.demo.entity.Compte;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.TypeCompte;
import com.example.demo.entity.TypeTransaction;
import com.example.demo.repository.CompteRepository;
import com.example.demo.repository.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument("id") Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        return compteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Compte %s not found".formatted(id)));
    }

    @MutationMapping
    public Compte saveCompte(@Argument("compte") CompteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("compte is required");
        }

        Compte compte = new Compte();
        if (request.solde() != null) {
            compte.setSolde(request.solde());
        }
        if (request.dateCreation() != null) {
            compte.setDateCreation(Date.valueOf(LocalDate.parse(request.dateCreation())));
        }
        compte.setType(request.type());
        return compteRepository.save(compte);
    }

    @MutationMapping
    public Transaction addTransaction(@Argument("transaction") TransactionRequest request) {
        if (request == null || request.compteId() == null) {
            throw new IllegalArgumentException("transaction and compteId are required");
        }
        Compte compte = compteRepository.findById(request.compteId())
                .orElseThrow(() -> new NoSuchElementException("Compte %s not found".formatted(request.compteId())));

        Transaction transaction = new Transaction();
        transaction.setMontant(request.montant() != null ? request.montant() : 0.0);
        if (request.date() != null) {
            transaction.setDate(Date.valueOf(LocalDate.parse(request.date())));
        } else {
            transaction.setDate(Date.valueOf(LocalDate.now()));
        }
        transaction.setType(request.type());
        transaction.setCompte(compte);
        return transactionRepository.save(transaction);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument("id") Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Compte %s not found".formatted(id)));
        return transactionRepository.findByCompte(compte);
    }

    @QueryMapping
    public TransactionStats transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return new TransactionStats(count, sumDepots, sumRetraits);
    }

    @SchemaMapping(typeName = "Compte", field = "dateCreation")
    public String dateCreation(Compte compte) {
        if (compte.getDateCreation() == null) {
            return null;
        }
        return Instant.ofEpochMilli(compte.getDateCreation().getTime())
                .atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }

    @SchemaMapping(typeName = "Transaction", field = "date")
    public String transactionDate(Transaction transaction) {
        if (transaction.getDate() == null) {
            return null;
        }
        return Instant.ofEpochMilli(transaction.getDate().getTime())
                .atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }

    @QueryMapping
    public SoldeStats totalSolde() {
        CompteRepository.SoldeTotals totals = compteRepository.getSoldeTotals();
        long count = totals.getCount();
        double sum = totals.getSum();
        double average = count > 0 ? sum / count : 0;
        return new SoldeStats(count, sum, average);
    }

    public record CompteRequest(Double solde, String dateCreation, TypeCompte type) {
    }

    public record TransactionRequest(Long compteId, Double montant, String date, TypeTransaction type) {
    }

    public record SoldeStats(long count, double sum, double average) {
    }

    public record TransactionStats(long count, double sumDepots, double sumRetraits) {
    }
}
