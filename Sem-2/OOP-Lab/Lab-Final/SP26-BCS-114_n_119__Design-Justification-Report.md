# COMSATS University Islamabad
## Department of Computer Science

## CSC241 : Object Oriented Programming Lab
## Hospital Management System
## Design Justification Report

### Submitted by
| Name | Registration ID |
|---|---|
| Sohayel Mahmud | SP26-BCS-114 |
| Tauhidur Rahman Shishir | SP26-BCS-119 |

### Submitted to
**Ms. Sajida Kalsoom**  
Class: BCS-2B | 21 December 2026

---

## 1. Class Structure and Relationships

Each class handles one clear job. `Doctor` stores ID, name, and specialization. `Patient` is an abstract parent class with ID, name, age, and illness. `RegularPatient` and `EmergencyPatient` inherit from it (`EmergencyPatient` adds an emergency level from 1–5). `Ward` tracks its ward number, supervising doctor, and up to 10 admitted patients. `Hospital` connects both repositories and the ward list, enforcing cross-class rules like blocking duplicate ward admissions and discharging patients on deletion. All fields are private with validation throwing `IllegalArgumentException` for invalid inputs, and duplicate IDs are blocked in the repository.

- **Inheritance:** `RegularPatient` and `EmergencyPatient` extend `Patient`.
- **Association:** Each `Ward` has one supervising `Doctor` (a doctor can supervise multiple wards and exists independently).
- **Aggregation:** `Ward` holds admitted patients, and `Hospital` holds doctors, patients, and wards.
- **Composition:** Internal lists and file-storage objects created and owned inside `Hospital` and `HospitalRepository`.

## 2. Polymorphism, Interfaces and Generics

`Patient` declares abstract methods `getCategory()`, `calculateTreatmentPriority()`, and `toFileString()`, plus `displayPatientDetails()`. `RegularPatient` returns priority `1`, while `EmergencyPatient` returns `1 + emergencyLevel` and prints its level. Storing `Patient` references in `HospitalRepository<Patient>` and `Ward` lets Java choose the right method at runtime through dynamic dispatch, avoiding `if/else` or `instanceof` checks.

Three interfaces keep behavior flexible across unrelated classes: `Identifiable` (`getId()`, implemented by `Doctor` and `Patient`), `Searchable<T>` (`searchById()`, implemented by `HospitalRepository`), and `Recordable<T>` (`saveRecords()`, `loadRecords()`, implemented by both storage classes). `HospitalRepository<T extends Identifiable>` uses an `ArrayList` to manage both doctors and patients with one type-safe class, preventing duplicate code and guaranteeing `getId()` exists at compile time.

## 3. Persistence Strategy and Layer Separation

Records are saved in `doctors.txt` and `patients.txt` as `|`-separated plain text lines using `PrintWriter` and `Scanner`, making them easy to inspect and debug. `DoctorFileStorage` and `PatientFileStorage` handle each format separately. Data loads at startup, saves on every change and exit, skips broken lines safely, returns an empty list if a file is missing, and rewrites files on updates or deletes. Wards and admissions remain in memory only.

The codebase is split into three layers: **Interface** (`Main` for console menus and safe input), **Logic** (`Hospital`, `Ward`, `Doctor`, `Patient`, `HospitalRepository` for rules), and **Storage** (`DoctorFileStorage`, `PatientFileStorage` for `.txt` I/O). This keeps the code easy to read, test, and maintain.

## 4. Extensibility and Alternative Designs

Adding a new patient type like `IntensiveCarePatient` only requires creating a `Patient` subclass that overrides its abstract and display methods, adding one case in `Patient.fromFileString()`, and updating the menu in `Main`. `HospitalRepository`, `Ward`, and search/display logic need no changes.

We rejected separate lists for regular and emergency patients (duplicates code and loses polymorphism), a single file for both doctors and patients (harder to read and debug), one generic storage class (unnecessary complexity for different text formats), and putting all logic in `Main` (messy to maintain or test).

<br><br>

## UML Class Diagram


```mermaid
classDiagram
    class Identifiable {
        <<interface>>
        +getId() String
    }
    class Searchable~T~ {
        <<interface>>
        +searchById(String id) T
    }
    class Recordable~T~ {
        <<interface>>
        +saveRecords(List~T~ records)
        +loadRecords() List~T~
    }
    class Doctor {
        -String doctorId
        -String name
        -String specialization
        +getId() String
        +getDoctorId() String
        +getName() String
        +setName(String name)
        +getSpecialization() String
        +setSpecialization(String specialization)
        +displayDoctorDetails() String
        +toFileString() String
        +fromFileString(String line) Doctor
        +toString() String
    }
    class Patient {
        <<abstract>>
        -String patientId
        -String name
        -int age
        -String illness
        +getCategory()* String
        +calculateTreatmentPriority()* int
        +toFileString()* String
        +fromFileString(String line) Patient
        +displayPatientDetails() String
        +getId() String
        +getPatientId() String
        +getName() String
        +setName(String name)
        +getAge() int
        +setAge(int age)
        +getIllness() String
        +setIllness(String illness)
        +toString() String
    }
    class RegularPatient {
        +getCategory() String
        +calculateTreatmentPriority() int
        +displayPatientDetails() String
        +toFileString() String
    }
    class EmergencyPatient {
        -int emergencyLevel
        +getEmergencyLevel() int
        +setEmergencyLevel(int level)
        +getCategory() String
        +calculateTreatmentPriority() int
        +displayPatientDetails() String
        +toFileString() String
    }
    class Ward {
        +int MAX_CAPACITY
        -int wardNumber
        -Doctor supervisingDoctor
        -List~Patient~ admittedPatients
        +admitPatient(Patient p)
        +dischargePatient(String id) boolean
        +findPatientById(String id) Patient
        +getWardNumber() int
        +getSupervisingDoctor() Doctor
        +setSupervisingDoctor(Doctor d)
        +getAdmittedPatients() List~Patient~
        +getCurrentOccupancy() int
        +toString() String
    }
    class HospitalRepository~T~ {
        -List~T~ items
        +add(T item)
        +remove(String id) boolean
        +searchById(String id) T
        +displayAll()
        +count() int
        +getAll() List~T~
        +setAll(List~T~ items)
    }
    class DoctorFileStorage {
        -String filePath
        +saveRecords(List~Doctor~ records)
        +loadRecords() List~Doctor~
    }
    class PatientFileStorage {
        -String filePath
        +saveRecords(List~Patient~ records)
        +loadRecords() List~Patient~
    }
    class Hospital {
        -HospitalRepository~Doctor~ doctorRepo
        -HospitalRepository~Patient~ patientRepo
        -List~Ward~ wards
        -DoctorFileStorage doctorStorage
        -PatientFileStorage patientStorage
        -saveQuietly()
        +addDoctor(Doctor d)
        +removeDoctor(String id) boolean
        +updateDoctor(String id, String name, String spec) boolean
        +searchDoctor(String id) Doctor
        +displayAllDoctors()
        +addPatient(Patient p)
        +removePatient(String id) boolean
        +updatePatient(String id, String name, int age, String illness) boolean
        +searchPatient(String id) Patient
        +displayAllPatients()
        +createWard(int no, String doctorId)
        +findWard(int no) Ward
        +admitPatientToWard(int no, String patientId)
        +dischargePatientFromWard(int no, String patientId) boolean
        +displayAllWards()
        +searchPatientsByIllness(String illness)
        +displayEmergencyPatients()
        +saveAllData()
        +loadAllData()
    }
    class Main {
        +readInt(Scanner sc, String prompt) int
        +main(String[] args)
    }

    Identifiable <|.. Doctor
    Identifiable <|.. Patient
    Patient <|-- RegularPatient
    Patient <|-- EmergencyPatient
    Searchable <|.. HospitalRepository
    Recordable <|.. DoctorFileStorage
    Recordable <|.. PatientFileStorage
    HospitalRepository "1" o-- "*" Doctor : stores
    HospitalRepository "1" o-- "*" Patient : stores
    Ward "1" o-- "*" Patient : admits, max 10
    Ward "*" --> "1" Doctor : supervised by
    Hospital "1" o-- "*" Ward : contains
    Hospital --> DoctorFileStorage : uses
    Hospital --> PatientFileStorage : uses
    Main --> Hospital : controls
```

*Figure 1: UML class diagram showing classes, attributes, methods, inheritance, association, aggregation, interface implementation and multiplicities.*