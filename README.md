# CardDemo Java — Mainframe Credit Card Management Application

![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)
![License](https://img.shields.io/badge/license-Apache%202.0-green.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)
![Translated By](https://img.shields.io/badge/Translated%20By-SENTINEL%20IDE-purple.svg)

## Executive Summary

CardDemo Java is a complete Java translation of the [AWS Mainframe Modernization CardDemo](https://github.com/aws-samples/aws-mainframe-modernization-carddemo) COBOL application. The entire codebase was translated from COBOL to Java using **SENTINEL IDE by NOAH Labs**, preserving the original program structure, file naming conventions, and functional behaviour while targeting a modern Java 17 / Spring Boot 3.2 runtime.

CardDemo simulates a credit card management system originally designed to showcase AWS and partner technologies for mainframe migration and modernization scenarios. This Java translation demonstrates a fully modernized version of that system running on standard Java infrastructure.

## Table of Contents

- [Description](#description)
- [Translation Approach](#translation-approach)
- [Technologies](#technologies)
- [Optional Features](#optional-features)
- [Installation](#installation)
- [Running Batch Jobs](#running-batch-jobs)
- [Application Details](#application-details)
  - [User Functions](#user-functions)
  - [Admin Functions](#admin-functions)
  - [Application Inventory](#application-inventory)
- [Technical Highlights](#technical-highlights)
- [Project Structure](#project-structure)
- [Support](#support)
- [Contributing](#contributing)
- [License](#license)

## Description

CardDemo is a mainframe application designed to test and showcase AWS and partner technology for mainframe migration and modernization use-cases. This Java translation provides a fully functional equivalent that runs on standard JVM infrastructure, suitable for:

- Demonstrating mainframe-to-Java modernization outcomes
- Validating functional equivalence after translation
- Performance benchmarking of modernized applications
- Training and onboarding developers transitioning from COBOL to Java
- Serving as a reference implementation for automated COBOL-to-Java translation

The translation preserves the original coding patterns and program organization to maintain traceability back to the COBOL source.

## Translation Approach

This codebase was translated entirely using **SENTINEL IDE by NOAH Labs** — an automated mainframe modernization tool that converts COBOL/CICS/JCL applications to Java/Spring Boot.

| Aspect | Approach |
|--------|----------|
| **Tool** | SENTINEL IDE by NOAH Labs |
| **Source Language** | COBOL / CICS / JCL / BMS / VSAM |
| **Target Language** | Java 17 / Spring Boot 3.2 |
| **Structure Preservation** | 1:1 mapping of COBOL programs to Java classes |
| **Naming Convention** | Original COBOL file names preserved (e.g. `COSGN00C.cbl` → `COSGN00C.java`) |
| **Package Mapping** | Original directory structure mirrored (`app/cbl/` → `com.cardemo.cbl`) |

## Technologies

### Original (COBOL) → Java Translation

| Original Technology | Java Equivalent | Package/Component |
|--------------------|-----------------|--------------------|
| **COBOL** | Java 17 | `com.cardemo.cbl` |
| **CICS** | Spring MVC / Thymeleaf | `com.cardemo.screen`, `com.cardemo.online` |
| **VSAM (KSDS with AIX)** | H2 / JPA / Spring Data | `com.cardemo.model`, `com.cardemo.repository` |
| **BMS Maps** | Thymeleaf templates + 3270 CSS | `src/main/resources/templates/` |
| **JCL (Batch)** | Spring Batch | `com.cardemo.batch`, `com.cardemo.config` |
| **RACF Security** | Spring Security | `com.cardemo.security` |
| **Copybooks** | Java classes | `com.cardemo.cpy` |
| **ASSEMBLER** | Java utility classes | `com.cardemo.asm` |
| **CSD Definitions** | Spring bean configuration | `com.cardemo.csd` |
| **DB2** | H2 (dev) / PostgreSQL (prod) | JPA repositories |
| **IMS DB** | JPA entities | `com.cardemo.app_authorization_ims_db2_mq` |
| **MQ** | Stubbed for future implementation | `com.cardemo.app_vsam_mq` |

### Runtime Stack

- **Java 17** (Eclipse Temurin recommended)
- **Spring Boot 3.2.0** (Web, Data JPA, Security, Batch, Thymeleaf, Validation)
- **H2 Database** (in-memory, development)
- **PostgreSQL** (production-ready, runtime dependency included)
- **Maven 3.8+** (build tool)

## Optional Features

CardDemo includes several optional modules that extend the base functionality, all translated to Java:

1. **Credit Card Authorizations with IMS, DB2, and MQ**
   - Authorization request processing
   - Pending authorization summary and details
   - Batch purging of expired authorizations
   - Java package: `com.cardemo.app_authorization_ims_db2_mq`

2. **Transaction Type Management with DB2**
   - Maintain transaction type reference data
   - Add, update, or delete transaction types
   - Manage transaction types through batch jobs
   - Java package: `com.cardemo.app_transaction_type_db2`

3. **Account Extractions using MQ and VSAM**
   - System date inquiry (CDRD transaction equivalent)
   - Account details inquiry (CDRA transaction equivalent)
   - Java package: `com.cardemo.app_vsam_mq`

## Installation

### Prerequisites

- **Java 17** or later ([Eclipse Temurin](https://adoptium.net/) recommended)
- **Maven 3.8+** ([download](https://maven.apache.org/download.cgi))

### Quick Start

```bash
# Clone the repository
git clone <repository-url>
cd carddemo-java

# Build the project
mvn clean package -Dmaven.test.skip=true

# Run the application
java -jar target/carddemo-java-1.0.0.jar
```

The application starts on **http://localhost:8080**.

### Accessing the Application

- **Signon screen**: http://localhost:8080/screen/signon
- **H2 Database Console**: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:carddemo`)

**Credentials:**

| Role | User ID | Password |
|------|---------|----------|
| Admin | ADMIN001 | ADMIN001 |
| User | USER0001 | PASS0001 |

### Configuration

Application settings are in `src/main/resources/application.properties`:

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | 8080 | HTTP port |
| `spring.datasource.url` | `jdbc:h2:mem:carddemo` | Database URL |
| `spring.jpa.hibernate.ddl-auto` | update | Schema management |
| `spring.batch.job.enabled` | false | Batch jobs disabled at startup |

## Running Batch Jobs

Batch jobs are managed through Spring Batch and can be triggered via the scheduler or REST endpoints. The following COBOL batch programs have been translated:

| Original JCL | Original Program | Java Class | Function |
|:-------------|:-----------------|:-----------|:---------|
| POSTTRAN | CBTRN02C | `com.cardemo.cbl.CBTRN02C` | Transaction processing |
| INTCALC | CBACT04C | `com.cardemo.cbl.CBACT04C` | Interest calculations |
| CREASTMT | CBSTM03A | `com.cardemo.cbl.CBSTM03A` | Statement generation |
| TRANREPT | CBTRN03C | `com.cardemo.cbl.CBTRN03C` | Transaction reporting |
| — | CBEXPORT | `com.cardemo.batch.ExportBatchProcessor` | Data export |
| — | CBIMPORT | `com.cardemo.batch.ImportBatchProcessor` | Data import |
| WAITSTEP | COBSWAIT | `com.cardemo.cbl.COBSWAIT` | Wait utility |
| CBPAUP0J | CBPAUP0C | `com.cardemo.cbl.CBPAUP0C` | Purge expired authorizations |

Spring Batch configuration: `com.cardemo.config.BatchConfig`

## Application Details

CardDemo is a comprehensive credit card management application. The Java translation preserves all original functionality including account management, credit cards, transactions, and bill payments.

### User Types

The application supports two user roles:

- **Regular Users**: Can perform standard card management functions
- **Admin Users**: Can perform administrative functions like user management

### User Functions

- View and update account information
- Manage credit cards
- View, add, and process transactions
- Generate transaction reports
- Make bill payments
- View pending authorizations (with optional module)

### Admin Functions

- User management (list, add, update, delete)
- Transaction type management (with DB2 optional module)

### Application Inventory

#### Online Components

| Original Transaction | Original Program | Java Class | Function | REST/Screen Path |
|:---------------------|:-----------------|:-----------|:---------|:-----------------|
| CC00 | COSGN00C | `cbl.COSGN00C` | Signon Screen | `/screen/signon` |
| CM00 | COMEN01C | `cbl.COMEN01C` | Main Menu | `/screen/main-menu` |
| CAVW | COACTVWC | `cbl.COACTVWC` | Account View | `/screen/account-view` |
| CAUP | COACTUPC | `cbl.COACTUPC` | Account Update | `/screen/account-update` |
| CCLI | COCRDLIC | `cbl.COCRDLIC` | Credit Card List | `/screen/card-list` |
| CCDL | COCRDSLC | `cbl.COCRDSLC` | Credit Card View | `/screen/card-view` |
| CCUP | COCRDUPC | `cbl.COCRDUPC` | Credit Card Update | `/screen/card-update` |
| CT00 | COTRN00C | `cbl.COTRN00C` | Transaction List | `/screen/transaction-list` |
| CT01 | COTRN01C | `cbl.COTRN01C` | Transaction View | `/screen/transaction-view` |
| CT02 | COTRN02C | `cbl.COTRN02C` | Transaction Add | `/screen/transaction-add` |
| CR00 | CORPT00C | `cbl.CORPT00C` | Transaction Reports | `/screen/report` |
| CB00 | COBIL00C | `cbl.COBIL00C` | Bill Payment | `/screen/bill-payment` |
| CA00 | COADM01C | `cbl.COADM01C` | Admin Menu | — |
| CU00 | COUSR00C | `cbl.COUSR00C` | List Users | — |
| CU01 | COUSR01C | `cbl.COUSR01C` | Add User | — |
| CU02 | COUSR02C | `cbl.COUSR02C` | Update User | — |
| CU03 | COUSR03C | `cbl.COUSR03C` | Delete User | — |
| CPVS | COPAUS0C | `app_authorization_ims_db2_mq.cbl.COPAUS0C` | Pending Auth Summary | — |
| CPVD | COPAUS1C | `app_authorization_ims_db2_mq.cbl.COPAUS1C` | Pending Auth Details | — |
| CTTU | COTRTUPC | `app_transaction_type_db2.cbl.COTRTUPC` | Tran Type add/edit | — |
| CTLI | COTRTLIC | `app_transaction_type_db2.cbl.COTRTLIC` | Tran Type list/delete | — |
| CDRD | CODATE01 | `app_vsam_mq.cbl.CODATE01` | System Date via MQ | — |
| CDRA | COACCT01 | `app_vsam_mq.cbl.COACCT01` | Account details via MQ | — |

#### Batch Components

| Original Job | Original Program | Java Class | Function |
|:-------------|:-----------------|:-----------|:---------|
| POSTTRAN | CBTRN02C | `cbl.CBTRN02C` | Transaction processing |
| INTCALC | CBACT04C | `cbl.CBACT04C` | Interest calculations |
| CREASTMT | CBSTM03A | `cbl.CBSTM03A` | Statement generation |
| TRANREPT | CBTRN03C | `cbl.CBTRN03C` | Transaction reporting |
| CBPAUP0J | CBPAUP0C | `app_authorization_ims_db2_mq.cbl.CBPAUP0C` | Purge authorizations |
| MNTTRDB2 | COBTUPDT | `app_transaction_type_db2.cbl.COBTUPDT` | Maintain tran types |
| WAITSTEP | COBSWAIT | `cbl.COBSWAIT` | Wait utility |

## Technical Highlights

| Component | Domain Features | Original Technology | Java Translation |
|:----------|:----------------|:--------------------|:-----------------|
| **Base Application** | Customer, Account, Card, Transaction, Bill Payment, Statement/Report | COBOL, CICS, JCL, VSAM (KSDS with AIX) | Java 17, Spring MVC, Spring Batch, H2/JPA |
| **Optional Features** | Authorization, Fraud, Transaction Type | DB2, MQ, IMS DB, JCL Utilities | JPA, Spring Data, Stubbed MQ |

## Project Structure

```
carddemo-java/
├── pom.xml                                # Maven build configuration
├── src/main/java/com/cardemo/
│   ├── CardDemoApplication.java           # Spring Boot entry point
│   ├── asm/                               # ← app/asm/ (ASSEMBLER)
│   ├── bms/                               # ← app/bms/ (BMS screen maps)
│   ├── cbl/                               # ← app/cbl/ (COBOL programs)
│   ├── cpy/                               # ← app/cpy/ (Copybooks)
│   ├── cpy_bms/                           # ← app/cpy-bms/ (BMS copybooks)
│   ├── csd/                               # ← app/csd/ (CSD definitions)
│   ├── catlg/                             # ← app/listcat/ (VSAM catalog)
│   ├── jcl/                               # ← app/jcl/ (JCL jobs)
│   ├── maclib/                            # ← app/maclib/ (Macro library)
│   ├── proc/                              # ← app/proc/ (JCL procedures)
│   ├── data/                              # ← app/data/ (Data file registry)
│   ├── app_authorization_ims_db2_mq/      # ← app/app-authorization-ims-db2-mq/
│   ├── app_transaction_type_db2/          # ← app/app-transaction-type-db2/
│   ├── app_vsam_mq/                       # ← app/app-vsam-mq/
│   ├── model/                             # JPA entities (replaces VSAM files)
│   ├── repository/                        # Spring Data repos (replaces file I/O)
│   ├── service/                           # Business service layer
│   ├── online/                            # REST controllers (replaces CICS)
│   ├── screen/                            # Thymeleaf 3270 UI controllers
│   ├── security/                          # Spring Security (replaces RACF)
│   ├── batch/                             # Spring Batch (replaces JCL batch)
│   ├── config/                            # Spring configuration
│   ├── scheduler/                         # Batch job scheduling
│   └── common/                            # Shared utilities
├── src/main/resources/
│   ├── application.properties             # Application configuration
│   ├── data.sql                           # Initial data load
│   ├── data/                              # Sample data files (ASCII)
│   ├── static/css/3270.css                # 3270 terminal styling
│   └── templates/                         # Thymeleaf screen templates
└── src/test/java/com/cardemo/            # 110 test classes
```

**File counts:** 233 main Java source files, 110 test files, 9 data files.
## Image
<img width="479" height="368" alt="image" src="https://github.com/user-attachments/assets/0fef7f8d-d3e7-4c98-922e-c79f3b842b20" />

<img width="508" height="623" alt="image" src="https://github.com/user-attachments/assets/226adc19-0ea8-40c7-b971-03a30a67e0ab" />

## Support

For questions, issues, or improvement requests, please raise an issue in the repository with detailed information about your concern.

## Contributing

We welcome contributions and enhancements to this codebase. To contribute:

1. Fork the repository
2. Create your feature branch
3. Implement your changes, ensuring `mvn clean compile` passes
4. Submit a pull request with a clear description of the changes

Please preserve the original COBOL file-name mapping when adding or modifying translated classes.

## License

This project is released under the Apache 2.0 license, consistent with the original COBOL source.

## Project Status

All COBOL programs from the original CardDemo application have been translated to Java:

- 31 online COBOL programs → Java classes in `cbl/`
- 34 copybooks → Java classes in `cpy/`
- 17 BMS maps → Java classes in `bms/`
- 17 BMS copybooks → Java classes in `cpy_bms/`
- 3 optional modules fully translated
- Spring Batch jobs replacing all JCL batch processing
- Thymeleaf 3270-style UI replacing BMS terminal screens

**Translation tool:** SENTINEL IDE by NOAH Labs
**Original source:** [aws-samples/aws-mainframe-modernization-carddemo](https://github.com/aws-samples/aws-mainframe-modernization-carddemo)
**Last updated:** April 2025

---

## Also by SENTINEL IDE

Check out other projects translated by SENTINEL IDE by NOAH Labs:

- **[NASA CF → Rust](https://github.com/noahlabsai/NASA-CF-RUST)** — The NASA Core Flight System (cFS) CFDP application translated from C to Rust. Includes the full protocol engine, PDU encoder/decoder, file transfer state machines, and ground command handlers.

<img width="1280" height="720" alt="image" src="https://github.com/user-attachments/assets/6a4dfa99-15f4-42f0-9443-f5b65e047d82" />

