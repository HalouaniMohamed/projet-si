package com.projet.si.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE) // only the database chooses the id
    private Long id;

    private String name;
    private String usageName;
    private String firstNames;
    private LocalDate birthDate;
    private String placeOfBirth;
    private String nationality;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CivilStatus civilStatus;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Contact contact;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private OfficialIdentifier officialIdentifiers;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private BankInformation bankInformation;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private ProfessionalInformation professionalInformation;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Housing housing;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private FinancialResources financialResources;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Disability disability;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private EmergencyContact emergencyContact;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private GeneralPractitioner generalPractitioner;
}
