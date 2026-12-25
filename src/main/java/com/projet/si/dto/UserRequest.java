package com.projet.si.dto;

import com.projet.si.dto.Sections.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/** What a client sends. It has no id, so a client cannot choose which row is written. */
public record UserRequest(
        @NotBlank String name,
        String usageName,
        String firstNames,
        @PastOrPresent LocalDate birthDate,
        String placeOfBirth,
        String nationality,
        @Valid CivilStatusDto civilStatus,
        @Valid ContactDto contact,
        OfficialIdentifierDto officialIdentifiers,
        BankInformationDto bankInformation,
        @Valid ProfessionalInformationDto professionalInformation,
        @Valid HousingDto housing,
        @Valid FinancialResourcesDto financialResources,
        @Valid DisabilityDto disability,
        @Valid EmergencyContactDto emergencyContact,
        @Valid GeneralPractitionerDto generalPractitioner) {
}
