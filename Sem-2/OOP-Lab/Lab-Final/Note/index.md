# OOP Lab Final — Viva নোট

Hospital Management System, CSC241 Lab। GUI এই বছর skipped; [[Main]]-এর console menu সেই logic-ই call করে যা GUI call করত। Team: Sohayel Mahmud SP26-BCS-114, Tauhidur Rahman Shishir SP26-BCS-119।

প্রতিটা ফাইলের নোট লাইন বাই লাইন: লাইনটা কেন, না দিলে কী হইতো, alternative কী, viva trap/change scenario।

- [[Patient]] — abstract superclass, RegularPatient, EmergencyPatient
- [[Doctor]]
- [[Recordable]] — Recordable, Searchable, Identifiable interface
- [[Ward]]
- [[HospitalRepository]] — generics
- [[DoctorFileStorage]] / [[PatientFileStorage]] — file I/O
- [[Hospital]] — controller, সব operation
- [[Main]] — menu, input, switch
- [[program-flow]] — ১৮টা option-এর পুরো flow

এক লাইনে design: Main (menu) → Hospital (logic) → HospitalRepository<T> (memory-তে storage) + file storage class (disk-এ storage)।

## Class diagram — সব class/interface-এর সম্পর্ক এক ছবিতে

কেন classDiagram: inheritance, interface implementation, composition/association — এই সম্পর্কগুলোই viva-তে জিজ্ঞেস করে, classDiagram-এ সেটা এক নজরে দেখা যায়।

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
    Main --> Hospital : menu call kore
```

খেয়াল কর: `*--` composition মানে Hospital তৈরি হলেই repository/storage তৈরি হয়, Hospital ছাড়া ওগুলোর আলাদা জীবন নেই। `o--` aggregation মানে Ward/Patient আলাদাভাবেও বাঁচে — patient discharge হলেও patient object মুছে যায় না, শুধু ward-এর list থেকে সরে। Doctor-এর সঙ্গে Ward-এর সম্পর্ক association (`-->`), কারণ একই doctor একাধিক ward supervise করতে পারে, ward মুছলেও doctor থাকে।

## Viva topic map

কেন mindmap: কোন concept কোন file-এ, viva-র আগে এক নজরে revision-এর জন্য।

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
      private field
      validation constructor setter
      ID setter nei
    Composition Association
      Hospital repository storage
      Ward supervising Doctor
      Ward admitted Patient
    File IO
      doctors.txt patients.txt
      toFileString fromFileString
      saveQuietly prottek change e
      invalid line skip
    Controller UI alada
      Main menu switch
      Hospital logic
      GUI ashle shudhu Main bodlay
    Trap
      equalsIgnoreCase ID
      readInt nextInt newline trap
      supervising doctor remove block
      ward persist hoy na
```

## Data সম্পর্ক — erDiagram

কোন data কার সাথে যুক্ত, সেটা table-এর মতো দেখতে erDiagram ভালো।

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

খেয়াল: ward file-এ save হয় না, তাই এই সম্পর্ক শুধু memory-তে থাকে; doctor/patient file-এ থাকে।
