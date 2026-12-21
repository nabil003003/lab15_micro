package com.example.demo.repository;

import com.example.demo.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompteRepository extends JpaRepository<Compte, Long> {
    @Query("""
            select count(c) as count, coalesce(sum(c.solde), 0.0) as sum
            from Compte c
            """)
    SoldeTotals getSoldeTotals();

    interface SoldeTotals {
        long getCount();

        double getSum();
    }
}
