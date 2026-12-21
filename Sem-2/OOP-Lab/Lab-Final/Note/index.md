# OOP Lab Final — Viva Notes

Hospital Management System, CSC241 Lab. The GUI was skipped this year; the console menu in [[Main]] calls the same logic a GUI would call. Team: Sohayel Mahmud SP26-BCS-114, Tauhidur Rahman Shishir SP26-BCS-119.

Each file's note goes function by function: why a line is there, what would happen without it, what the alternative could be, and viva traps/change scenarios.

- [[Patient]] — abstract superclass, RegularPatient, EmergencyPatient
- [[Doctor]]
- [[Recordable]] — Recordable, Searchable, Identifiable interfaces
- [[Ward]]
- [[HospitalRepository]] — generics
- [[DoctorFileStorage]] / [[PatientFileStorage]] — file I/O
- [[Hospital]] — controller, all operations
- [[Main]] — menu, input, switch
- [[program-flow]] — the full flow of all 18 options

The design in one line: Main (menu) → Hospital (logic) → HospitalRepository<T> (storage in memory) + file storage classes (storage on disk).

## Class diagram — all class/interface relationships in one picture

Why classDiagram: inheritance, interface implementation, composition/association — these are exactly the relationships asked in the viva, and a classDiagram shows them at a glance.

```mermaid
classDiagram
    class Identifiable {
        <<interface>>
        +getId() String
    }
    class Searchable~T~ {
        <<interface>>
        +searchById(String) T
    }
    class Recordable~T~ {
        <<interface>>
        +saveRecords(List~T~)
        +loadRecords() List~T~
    }
    class Patient {
        <<abstract>>
        -patientId String
        -name String
        -age int
        -illness String
        +getCategory() String*
        +calculateTreatmentPriority() int*
        +toFileString() String*
        +fromFileString(String)$ Patient
    }
    class RegularPatient
    class EmergencyPatient {
        -emergencyLevel int
    }
    class Doctor {
        -doctorId String
        -name String
        -specialization String
        +toFileString() String
        +fromFileString(String)$ Doctor
    }
    class Ward {
        +MAX_CAPACITY int = 10$
        -wardNumber int
        +admitPatient(Patient)
        +dischargePatient(String) boolean
    }
    class HospitalRepository~T~ {
        -items List~T~
        +add(T)
        +remove(String) boolean
        +searchById(String) T
    }
    class DoctorFileStorage
    class PatientFileStorage
    class Hospital {
        -wards List~Ward~
        +addDoctor(Doctor)
        +addPatient(Patient)
        +admitPatientToWard(int, String)
        +saveAllData()
        +loadAllData()
    }
    class Main {
        +main(String[])$
        +readInt(Scanner, String)$ int
    }
    Patient <|-- RegularPatient : extends
    Patient <|-- EmergencyPatient : extends
    Identifiable <|.. Patient : implements
    Identifiable <|.. Doctor : implements
    Searchable <|.. HospitalRepository : implements
    Recordable <|.. DoctorFileStorage : implements Doctor
    Recordable <|.. PatientFileStorage : implements Patient
    Hospital *-- HospitalRepository : doctorRepo + patientRepo
    Hospital *-- DoctorFileStorage : doctorStorage
    Hospital *-- PatientFileStorage : patientStorage
    Hospital o-- Ward : wards list
    Ward --> Doctor : supervisingDoctor (association)
    Ward o-- Patient : admittedPatients (aggregation)
    HospitalRepository o-- Identifiable : T extends Identifiable
    Main --> Hospital : calls from menu
```

Note: `*--` composition means the repositories/storage are created when Hospital is created; they have no life separate from Hospital. `o--` aggregation means Ward/Patient also live on their own — when a patient is discharged the patient object is not deleted, it only leaves the ward's list. Ward's relationship with Doctor is association (`-->`), because the same doctor can supervise several wards, and deleting a ward does not delete the doctor.

## Viva topic map

Why mindmap: which concept lives in which file, for one-glance revision before the viva.

```mermaid
mindmap
  root((Hospital Management System))
    Inheritance + Polymorphism
      Patient abstract
      RegularPatient
      EmergencyPatient
      dynamic dispatch display
    Interface
      Identifiable getId
      Searchable searchById
      Recordable save load
    Generics
      HospitalRepository T
      T extends Identifiable
      duplicate check
    Encapsulation
      private fields
      validation in constructor and setters
      no ID setter
    Composition Association
      Hospital repository storage
      Ward supervising Doctor
      Ward admitted Patient
    File IO
      doctors.txt patients.txt
      toFileString fromFileString
      saveQuietly on every change
      invalid line skipped
    Controller and UI separate
      Main menu switch
      Hospital logic
      GUI would change only Main
    Traps
      equalsIgnoreCase ID
      readInt nextInt newline trap
      supervising doctor remove blocked
      ward is not persisted
```

## Data relationships — erDiagram

An erDiagram is good for seeing which data connects to which, like tables.

```mermaid
erDiagram
    DOCTOR ||--o{ WARD : supervises
    WARD ||--o{ PATIENT : admits
    DOCTOR {
        string doctorId PK
        string name
        string specialization
    }
    WARD {
        int wardNumber PK
        int capacity
        string doctorId FK
    }
    PATIENT {
        string patientId PK
        string name
        int age
        string illness
        string category
    }
```

Note: wards are not saved to a file, so this relationship exists only in memory; doctors/patients live in files.
