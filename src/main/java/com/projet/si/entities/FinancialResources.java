package com.projet.si.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class FinancialResources {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE) // only the database chooses the id
    private Long id;

    private BigDecimal taxableAnnualIncome;
    private BigDecimal familyAllowance;
    private BigDecimal rsa;
    private BigDecimal apl;
    private BigDecimal aah;
}
