package com.projet.si.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** The parts of a user record, as the API shows them. They have no database id. */
public final class Sections {

    private Sections() {
    }

    public record CivilStatusDto(String familySituation, @PositiveOrZero Integer dependentChildren) {
    }

    public record ContactDto(String contactAddress, String phone, @Email String email) {
    }

    public record OfficialIdentifierDto(String ine, String allocataire, String poleEmploi, String fiscalNumber,
                                        String socialSecurity) {
    }

    public record BankInformationDto(String rib, String iban, String bic) {
    }

    public record ProfessionalInformationDto(String professionalStatus, String socioProfessionalCategory,
                                             @Amount BigDecimal monthlyIncome, @Amount BigDecimal annualNetSalary,
                                             List<@NotNull @Valid ContractDto> contracts) {

        public ProfessionalInformationDto {
            contracts = contracts == null ? List.of() : contracts;
        }
    }

    public record ContractDto(String contractType, LocalDate startDate, LocalDate endDate, String companyName,
                              String employerName) {
    }

    public record HousingDto(String housingType, @Amount BigDecimal monthlyRent, @Amount BigDecimal livingArea) {
    }

    public record FinancialResourcesDto(@Amount BigDecimal taxableAnnualIncome, @Amount BigDecimal familyAllowance,
                                        @Amount BigDecimal rsa, @Amount BigDecimal apl, @Amount BigDecimal aah) {
    }

    public record DisabilityDto(@Amount @DecimalMax("100") BigDecimal disabilityRate,
                                String guardianName, String guardianFirstName, String guardianAddress,
                                String guardianPhone, @Email String guardianEmail,
                                String caregiverName, String caregiverFirstName, String caregiverAddress,
                                String caregiverPhone, @Email String caregiverEmail,
                                String healthIssues) {
    }

    public record EmergencyContactDto(String name, String address, String phone, @Email String email) {
    }

    public record GeneralPractitionerDto(String name, String address, String phone, @Email String email) {
    }
}
