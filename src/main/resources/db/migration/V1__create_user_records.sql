CREATE TABLE civil_status (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    family_situation   VARCHAR(255),
    dependent_children INT
);

CREATE TABLE contact (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    contact_address VARCHAR(255),
    phone           VARCHAR(255),
    email           VARCHAR(255)
);

CREATE TABLE official_identifier (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    ine             VARCHAR(255),
    allocataire     VARCHAR(255),
    pole_emploi     VARCHAR(255),
    fiscal_number   VARCHAR(255),
    social_security VARCHAR(255)
);

CREATE TABLE bank_information (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    rib  VARCHAR(255),
    iban VARCHAR(255),
    bic  VARCHAR(255)
);

CREATE TABLE professional_information (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    professional_status         VARCHAR(255),
    socio_professional_category VARCHAR(255),
    monthly_income              DECIMAL(12, 2),
    annual_net_salary           DECIMAL(12, 2)
);

CREATE TABLE contract (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_type               VARCHAR(255),
    start_date                  DATE,
    end_date                    DATE,
    company_name                VARCHAR(255),
    employer_name               VARCHAR(255),
    professional_information_id BIGINT NOT NULL,
    FOREIGN KEY (professional_information_id) REFERENCES professional_information (id)
);

CREATE TABLE housing (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    housing_type VARCHAR(255),
    monthly_rent DECIMAL(12, 2),
    living_area  DECIMAL(12, 2)
);

CREATE TABLE financial_resources (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    taxable_annual_income DECIMAL(12, 2),
    family_allowance      DECIMAL(12, 2),
    rsa                   DECIMAL(12, 2),
    apl                   DECIMAL(12, 2),
    aah                   DECIMAL(12, 2)
);

CREATE TABLE disability (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    disability_rate      DECIMAL(5, 2),
    guardian_name        VARCHAR(255),
    guardian_first_name  VARCHAR(255),
    guardian_address     VARCHAR(255),
    guardian_phone       VARCHAR(255),
    guardian_email       VARCHAR(255),
    caregiver_name       VARCHAR(255),
    caregiver_first_name VARCHAR(255),
    caregiver_address    VARCHAR(255),
    caregiver_phone      VARCHAR(255),
    caregiver_email      VARCHAR(255),
    health_issues        VARCHAR(255)
);

CREATE TABLE emergency_contact (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(255),
    address VARCHAR(255),
    phone   VARCHAR(255),
    email   VARCHAR(255)
);

CREATE TABLE general_practitioner (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(255),
    address VARCHAR(255),
    phone   VARCHAR(255),
    email   VARCHAR(255)
);

-- UNIQUE: two users can never share the same contact, bank account row, and so on.
CREATE TABLE users (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name                        VARCHAR(255) NOT NULL,
    usage_name                  VARCHAR(255),
    first_names                 VARCHAR(255),
    birth_date                  DATE,
    place_of_birth              VARCHAR(255),
    nationality                 VARCHAR(255),
    civil_status_id             BIGINT UNIQUE,
    contact_id                  BIGINT UNIQUE,
    official_identifiers_id     BIGINT UNIQUE,
    bank_information_id         BIGINT UNIQUE,
    professional_information_id BIGINT UNIQUE,
    housing_id                  BIGINT UNIQUE,
    financial_resources_id      BIGINT UNIQUE,
    disability_id               BIGINT UNIQUE,
    emergency_contact_id        BIGINT UNIQUE,
    general_practitioner_id     BIGINT UNIQUE,
    FOREIGN KEY (civil_status_id) REFERENCES civil_status (id),
    FOREIGN KEY (contact_id) REFERENCES contact (id),
    FOREIGN KEY (official_identifiers_id) REFERENCES official_identifier (id),
    FOREIGN KEY (bank_information_id) REFERENCES bank_information (id),
    FOREIGN KEY (professional_information_id) REFERENCES professional_information (id),
    FOREIGN KEY (housing_id) REFERENCES housing (id),
    FOREIGN KEY (financial_resources_id) REFERENCES financial_resources (id),
    FOREIGN KEY (disability_id) REFERENCES disability (id),
    FOREIGN KEY (emergency_contact_id) REFERENCES emergency_contact (id),
    FOREIGN KEY (general_practitioner_id) REFERENCES general_practitioner (id)
);
