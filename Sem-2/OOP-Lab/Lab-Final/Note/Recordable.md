# Recordable.java — three interfaces, explained function by function

There is no class in this file, only three interfaces: `Recordable<T>` (4–8), `Searchable<T>` (10–12), `Identifiable` (14–16). An interface is a promise of methods — it says what must be done; how is the implementing class's job. Only `Recordable` is public, because the public type's name must match the file name; the other two are package-private, which is fine because they are used inside the same package.

## 1. `Recordable<T>` (lines 4–8)

```java
public interface Recordable<T> {
    void saveRecords(List<T> records) throws IOException;
    List<T> loadRecords() throws IOException;
}
```

- **Who implements it:** `DoctorFileStorage implements Recordable<Doctor>`, `PatientFileStorage implements Recordable<Patient>`. Both do the same kind of work (save/load), but the conversion inside differs — the interface fixes that common shape.
- **Why `<T>` generic:** the same interface takes a list of Doctors and a list of Patients, but the types cannot be mixed — putting a Patient into `Recordable<Doctor>` is a compile error. Without generics we would write `List<Object>`, which means casts and the risk of runtime errors.
- **Why `throws IOException` in the declaration:** reading/writing a file can fail, and the interface says up front that the caller must handle it. Without it, the implementing class could not throw IOException at all; it would either have to swallow it quietly or invent an unchecked exception — both bad. The caller goes through `Hospital.saveAllData/loadAllData` and finally a message is shown in `Main`'s catch.
- **Why no method body:** an interface is only a contract. Giving a body (a default method) would force both storages to save the same way, even though their conversions differ — so the body lives in the implementing class.
- **Alternative:** one storage class handling both types. Then type checks/branches would grow inside it; separate classes with a common interface is simpler and explainable. Another alternative is an abstract class — but the storage classes share no common field/state, only behaviour, so an interface is the right choice.

## 2. `Searchable<T>` (lines 10–12)

```java
interface Searchable<T> {
    T searchById(String id);
}
```

- **Who implements it:** `HospitalRepository<T>`. Requirement Part C asked for a search interface; this is it.
- **Why return type `T`:** searching the Doctor repository returns a Doctor, searching the Patient repository returns a Patient — no cast needed. Returning `Object` would need a cast every time, and a wrong type would crash at runtime.
- **What if not found:** the interface does not say; the implementation decided to return `null`. The alternative was throwing an exception — but "not found" is a normal event, and the caller null-checks and prints "not found", which is simpler.
- **Why search only by ID:** the ID is unique, so exactly one result comes back. Searching by name could match several, and the return type would have to be a list — that was not instructed.

## 3. `Identifiable` (lines 14–16)

```java
interface Identifiable {
    String getId();
}
```

- **Who implements it:** `Doctor` and `Patient` (so Regular/Emergency get it by inheritance too).
- **Its real job is making generics work:** `HospitalRepository<T extends Identifiable>` — because of this bound, `item.getId()` can be written inside the repository; the compiler knows that whatever T is, it has `getId()`. Without Identifiable, either the repository would have to be written separately for Doctor and Patient (duplication), or it would hold `Object` and cast.
- **Why not generic:** the ID is always a String; there is no type to vary — adding `<T>` would be needless complexity.
- **Adding a new entity (e.g. Nurse):** just `implements Identifiable` and write `getId()`, and the repository, search and duplicate-check all work with no changes — that is the payoff of this small interface.

## 4. How the three interfaces fit together

```mermaid
flowchart TD
    ID["Identifiable: getId()"] --> DOC["Doctor implements"]
    ID --> PAT["Patient implements"]
    DOC --> REPO["HospitalRepository of T extends Identifiable"]
    PAT --> REPO
    SEA["Searchable of T: searchById()"] --> REPO
    REPO --> H["Hospital: doctorRepo + patientRepo"]
    REC["Recordable of T: save/load"] --> DS["DoctorFileStorage"]
    REC --> PS["PatientFileStorage"]
    DS --> H
    PS --> H
    H --> M["Main: calls Hospital from the menu"]
```

How to read it: the interface at the top makes the promise, the class below fulfils it, and `Hospital` works trusting only the promise — Hospital does not need to know how the file is written inside or how the list is searched.

## Concrete trace — an interface does not run itself, the call goes to the implementation

An interface has no body, so a trace means: who called through which promise, and which class's which line actually ran.

### Trace 1: `Recordable<T>` — save (after adding D1 in menu 1)
`Hospital.java:34` `saveQuietly()` → line 25 `saveAllData()` → line 193 `doctorStorage.saveRecords(doctorRepo.getAll())`. The shape of this call is the promise on line 5 of this file (`saveRecords(List<T>) throws IOException`, here T=Doctor), but what actually runs is `DoctorFileStorage.java:16` — line 17 PrintWriter, lines 18–19 each doctor's `toFileString()`, line 21 close. For patients, the same promise, and from `Hospital.java:194` what runs is `PatientFileStorage.java:16`. If writing the file throws IOException, because the promise declares `throws`, it is caught at `Hospital.java:26`, `Could not save data: ...` is printed, and the program does not crash.

### Trace 2: `Recordable<T>` — load (at program start)
`Main.java:25` `hospital.loadAllData()` → `Hospital.java:198` `doctorStorage.loadRecords()` (the promise is line 7 of this file) → what actually runs is `DoctorFileStorage.java:25`, building objects with `Doctor.fromFileString(line)` at line 38 and returning the list → `Hospital.java:199` `doctorRepo.setAll(doctors)`. Then at lines 201–202 the same path for patients: `PatientFileStorage.java:25` → `Patient.fromFileString`. Because the return type is `List<T>`, Hospital knows a `List<Doctor>` comes from one and a `List<Patient>` from the other — no cast needed.

### Trace 3: `Searchable<T>` + `Identifiable` — search (menu 3, ID D1)
`Main.java:73` → `Hospital.java:63` `doctorRepo.searchById("D1")` — the method's shape is the promise on line 11 of this file; what actually runs is `HospitalRepository.java:29`. Line 31 of the loop, `item.getId()` — this call is legal because the repository is `T extends Identifiable` (HospitalRepository line 4) and Identifiable's promise is line 15 of this file; what actually runs is `Doctor.java:22` `getId()`. In a patient search (menu 8) the same repository code runs, only `getId()` comes from `Patient.java:51`. If matched, the object returns to Main and prints; if not, `null`.

## Viva questions and answers (short)

- **Interface vs abstract class?** An abstract class can give fields, a constructor and ready-made methods, and only one can be extended; an interface is only a behaviour contract, and one class can implement many. Patient needs common fields, so abstract class; storage/search share only behaviour, so interface.
- **Adding a new method to an interface?** Every implementing class must write it, otherwise compile error — that is the strength of the contract, and also the cost of changing it.
- **Dropping `throws IOException` from `Recordable`?** The implementing class could not throw file errors; it would have to catch inside and stay silent (nobody would know data was lost), or use an unchecked exception — both bad design.
- **Merging Searchable and Recordable into one interface?** Then the storage classes would also have to write search, and the repository save/load — forcing work on whoever it does not belong to. Keeping interfaces small and separate is better.
- **What does `T` mean?** A type parameter — the type is not fixed when the class/interface is written; it is fixed at use time by saying `Recordable<Doctor>`. Same code, type-safe.
