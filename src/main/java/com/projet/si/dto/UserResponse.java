package com.projet.si.dto;

import com.projet.si.dto.Sections.*;

import java.time.LocalDate;

/** One full record, as the API returns it. */
public record UserResponse(
        Long id,
        String name,
        String usageName,
        String firstNames,
        LocalDate birthDate,
        String placeOfBirth,
        String nationality,
        CivilStatusDto civilStatus,
        ContactDto contact,
        OfficialIdentifierDto officialIdentifiers,
        BankInformationDto bankInformation,
        ProfessionalInformationDto professionalInformation,
        HousingDto housing,
        FinancialResourcesDto financialResources,
        DisabilityDto disability,
        EmergencyContactDto emergencyContact,
        GeneralPractitionerDto generalPractitioner) {
}
