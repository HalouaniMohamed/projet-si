package com.projet.si.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class ProfessionalInformation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE) // only the database chooses the id
    private Long id;

    private String professionalStatus;
    private String socioProfessionalCategory;
    private BigDecimal monthlyIncome;
    private BigDecimal annualNetSalary;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "professional_information_id", nullable = false)
    private List<Contract> contracts = new ArrayList<>();
}
