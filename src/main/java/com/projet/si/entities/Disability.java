package com.projet.si.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class Disability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE) // only the database chooses the id
    private Long id;

    private BigDecimal disabilityRate;
    private String guardianName;
    private String guardianFirstName;
    private String guardianAddress;
    private String guardianPhone;
    private String guardianEmail;
    private String caregiverName;
    private String caregiverFirstName;
    private String caregiverAddress;
    private String caregiverPhone;
    private String caregiverEmail;
    private String healthIssues;
}
