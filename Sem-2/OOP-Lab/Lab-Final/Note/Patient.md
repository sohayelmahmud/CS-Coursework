# Patient.java — function-by-function explanation

This file has three classes: abstract `Patient` (line 1), `RegularPatient` (98), and `EmergencyPatient` (124). The getters/setters exist only for encapsulation, and there is no setter for the ID so that identity cannot be changed — that is all you need to remember about them.

## 1. Class declaration and fields (line 1–5)

```java
public abstract class Patient implements Identifiable {
    private String patientId;
    private String name;
    private int age;
    private String illness;
```

- **Why `abstract`:** a patient is always either Regular or Emergency — there is no real patient who is just a "Patient". So `new Patient(...)` will not even compile; you have to create a subclass. Without `abstract`, someone could create a patient with no category, and then the priority/file format could not be decided.
- **Why `implements Identifiable`:** because of this promise, `item.getId()` can be called inside `HospitalRepository<Patient>` — the compiler knows that Patient has a `getId()`. Without it, the generic repository could not accept Patient at all (the `T extends Identifiable` bound would fail).
- **Why the fields are `private`:** from outside, you cannot directly do `patient.age = -5`; the value has to pass through the constructor/setter validation. The alternative was `public` fields — simpler, but it breaks encapsulation and opens the door to invalid data, which is exactly the trap in the viva.
- **Alternative design:** separate classes for Regular/Emergency with no common superclass. Then the ID/name/age/illness and the validation would be duplicated in two places, and the two kinds of patient could not be kept in one list.

## 2. Constructor `Patient(...)` (line 7–24)

Who calls it: nobody directly — the `RegularPatient`/`EmergencyPatient` constructors run it through `super(...)` (line 100, 128).

- **Line 8, 11, 17 — null/blank check:** `patientId == null || patientId.trim().isEmpty()`. The order matters: the `null` check first, then `trim()` — reversed, `trim()` would be called on null and you would get a `NullPointerException`. With only `isEmpty()`, `"   "` (only spaces) would pass, which is why `trim()` is checked. Without this check, a patient with a blank ID would be created and both the duplicate-check and search in the repository would become meaningless.
- **Line 9, 12, 18 — `throw new IllegalArgumentException(...)`:** the object is simply not allowed to be created with invalid data. The alternative was printing a message — but printing and moving on would let a broken object into the system. The exception rises up and is caught in `Main`'s catch block, and the menu comes back.
- **Line 14–16 — age check:** if `age <= 0`, throw. No upper bound (such as 150) was given — it was not instructed, so it would be extra.
- **Line 20–23 — `trim()` in the assignment:** even if the user types `" P1 "`, what is stored is `"P1"`. Without this, searching later with `"P1"` would not match, and the duplicate check could be bypassed. `this.patientId` is written because the parameter and the field have the same name; without `this.`, the parameter would be assigned to itself and the field would stay null — a classic trap.
- **Why the validation is in the constructor, not in Main:** then wherever a patient is created from (menu, file load, a GUI in the future), the rules stay the same. If it were kept in Main, broken data coming from the file would enter without any check.

## 3. The three abstract methods (line 27–31)

```java
public abstract String getCategory();
public abstract int calculateTreatmentPriority();
public abstract String toFileString();
```

- They have no body, only a declaration — every subclass must write its own version, otherwise it is a compile error. This is the guarantee that even when a new category is added, nobody will forget to provide the priority/file format.
- If these were ordinary methods in Patient instead of abstract, it would still compile even if a subclass forgot to override them, and the wrong behaviour would silently run.
- Alternative: making these three mandatory through an interface. That would work, but Patient already exists as the superclass, so abstract methods are the simpler path.

## 4. `fromFileString(String line)` (line 33–42) — bringing an object back from the file

Who calls it: `PatientFileStorage.loadRecords()` calls `Patient.fromFileString(line)` for each line.

- **Why `static`:** this method is needed before the object is created, so it can be called by the class name without any existing patient. If it were not static, you would first have to create one patient and then create another one from it — impossible/meaningless.
- **Return type `Patient`, but a subclass inside:** line 36 returns `new RegularPatient(...)` and line 38 returns `new EmergencyPatient(...)`. The caller receives it only as a `Patient` — this is polymorphism in practical form.
- **Line 34 — `line.split("\\|")`:** `|` is a special character in regex (OR), so it has to be escaped as `\\|`. With only `"|"`, it would split on every character — a viva trap. Result: `REGULAR|P1|Sara|25|Fever` → parts = [REGULAR, P1, Sara, 25, Fever].
- **Line 35/37 — prefix check `parts[0].equals("REGULAR")`:** the first field in the file tells you which subclass to create. Without this prefix, after a restart there would be no way to tell whether the patient was Regular or Emergency, and the emergency level would be lost too.
- **`Integer.parseInt(parts[3])`:** everything from the file comes as a String, and age/level are needed as int, so they are converted. If text appears where the age should be in a line, a `NumberFormatException` occurs — the storage class catches that and skips the line, so the whole program does not crash.
- **Line 41 — throw at the end:** if the prefix does not match, the line is corrupted/unknown; instead of returning `null`, it throws so that the loader can print "Skipping invalid line". Returning null would put a null into the list and cause a NullPointerException somewhere else later.
- **Alternative:** Java serialization (binary). Then this parsing would not be needed, but the file could not be read/debugged, and changing the class would break old files. Text + prefix is simple and explainable.

```mermaid
flowchart TD
    subgraph Storage["PatientFileStorage"]
        A["1. Inside itself: read one line from the file"]
        I["6. Inside itself: catch the exception and skip the line"]
        H["5. Add to the list as a Patient"]
    end
    subgraph Patient["Patient"]
        B["2. PatientFileStorage → Patient: fromFileString(line)"]
        C["3. Inside itself: split into the parts array"]
        D{"4. What is parts[0]?"}
        E["new RegularPatient(id, name, age, illness)"]
        F["new EmergencyPatient(..., level)"]
        G["throw IllegalArgumentException"]
    end
    A --> B --> C
    C -->|"self-call"| C
    C --> D
    D -->|"REGULAR"| E --> H
    D -->|"EMERGENCY"| F --> H
    D -->|"anything else"| G --> I
```

## 5. `displayPatientDetails()` (line 44–47) — the centre of dynamic dispatch

```java
return String.format("ID: %s | Name: %s | Age: %d | Illness: %s | Category: %s | Priority: %d",
        patientId, name, age, illness, getCategory(), calculateTreatmentPriority());
```

- In `String.format`, `%s` is the placeholder for a String and `%d` for an int; the following arguments are placed in order. Concatenation (`+`) would also work, but with format the whole structure is visible in one line.
- **The real point:** here `getCategory()` and `calculateTreatmentPriority()` are being called from inside the superclass, but the subclass version will run — because the object is actually Regular/Emergency. This is dynamic dispatch: which method runs is decided not at compile time, but at runtime by looking at the object's actual type.
- Without this method, at every place (view, search, ward list) you would have to check Regular/Emergency separately and print accordingly — type-specific conditionals would spread everywhere.
- `toString()` (93–95) simply returns this, so writing `System.out.println(patient)` prints the details. The repository's `displayAll()` works this way; it does not need to know the patient type.

## 6. RegularPatient (line 98–122)

- **Constructor (99–101):** only `super(...)` — the parent does the common validation/assignment, so there is no duplication. `super` must be on the first line; that is Java's rule.
- **`getCategory()` → "Regular" (104–106), `calculateTreatmentPriority()` → 1 (109–111):** the standard priority. The `@Override` annotation catches a wrong signature as a compile error; it would work without it, but it protects against that trap.
- **`displayPatientDetails()` (114–116):** takes the parent's text with `super.displayPatientDetails()` and appends `" | Status: Standard Queue"` at the end. Reuse instead of rewriting the whole thing — if the parent's format changes, it changes here too.
- **`toFileString()` (119–121):** `REGULAR|id|name|age|illness` — this is the prefix that `fromFileString` reads to recognize it. Getters are used because the fields are the parent's private fields, and the subclass cannot touch them directly — proof of encapsulation.

## 7. EmergencyPatient (line 124–163)

- **Its own field `emergencyLevel` (125):** extra information for only this category, so it is here, not in the parent. If it were kept in the parent, a Regular patient would also have an unnecessary level.
- **Constructor (127–130):** first `super(...)`, then `setEmergencyLevel(emergencyLevel)` — the 1–5 validation inside the setter is reused, so the same check is not written in two places.
- **`calculateTreatmentPriority()` → `1 + emergencyLevel` (149–151):** the result is 2–6, always above Regular's 1. Returning just the level would also work, but at level 1 it would become equal to Regular — this `1 +` closes that gap.
- **Display (154–156) and file string (159–162):** the same as Regular, with the extra level. File line: `EMERGENCY|id|name|age|illness|level` — six fields, one more than Regular's five, which is why parsing needs `parts[5]`.

## 8. The whole call flow at a glance

```mermaid
flowchart TD
    subgraph Main["Main"]
        A["1. Inside itself (menu 6): new Regular/EmergencyPatient depending on the type"]
        B["2. Main → Hospital: addPatient(patient) — Patient reference"]
        H["8. Main → Hospital: view patients"]
        K["11. Back to the menu"]
    end
    subgraph Hospital["Hospital"]
        C["3. Hospital → Repository: add()"]
        D["4. Hospital → PatientFileStorage: saveRecords()"]
        I["9. Hospital → Repository: displayAll()"]
    end
    subgraph Repo["Repository of Patient"]
        C2["Inside itself: duplicate ID check using getId()"]
        J["10. Repository → Main: println(patient) → toString() → the subclass's displayPatientDetails()"]
    end
    subgraph Storage["PatientFileStorage"]
        D2["Inside itself: each one's toFileString() — polymorphic, the line depends on the subclass"]
    end
    subgraph Restart["After restart"]
        F["5. PatientFileStorage inside itself: read the line and call Patient.fromFileString()"]
        G["6. PatientFileStorage → Hospital: return List of Patient (subclass objects inside)"]
        G2["7. Hospital → Repository: setAll(list)"]
    end
    A -->|"self-call"| A
    A --> B --> C --> C2 --> D --> D2
    D2 --> F
    F -->|"self-call"| F
    F --> G --> G2 --> H --> I --> J --> K
```


## Patient lifecycle — state diagram

Why stateDiagram-v2: which state a patient object moves from and to (created → repository → ward → discharge/remove, save/load in the file) is clearest to understand as states.

```mermaid
stateDiagram-v2
    [*] --> Created : menu 6, new RegularPatient / EmergencyPatient
    Created --> InRepository : Hospital.addPatient, duplicate ID check pass
    Created --> Rejected : duplicate ID / invalid age-level, exception
    Rejected --> [*]
    InRepository --> InWard : menu 13 admitPatientToWard
    InWard --> InRepository : menu 14 discharge (the object stays, it only leaves the ward list)
    InRepository --> Updated : menu 10 updatePatient, setter + save
    Updated --> InRepository
    InRepository --> Removed : menu 9 removePatient (discharged from all wards too)
    InWard --> Removed : menu 9 removePatient
    Removed --> [*]
    InRepository --> SavedInFile : saveQuietly, patients.txt rewrite
    SavedInFile --> InRepository : restart, loadAllData + fromFileString
    note right of InWard
        The ward stays in memory only; it is not saved to a file.
        On restart the patient comes back, the ward admission does not.
    end note
```

## Concrete trace — which call goes from which file to where

### Trace 1: Adding an Emergency patient (menu 6, type 2, P2, Sadia, 30, Chest Pain, level 4)
1. `Main.java:108` `new EmergencyPatient("P2","Sadia",30,"Chest Pain",4)` — this call happens as an argument before the object is created, then `hospital.addPatient(...)`.
2. It enters the EmergencyPatient constructor at `Patient.java:127` → line 128 `super(...)` first runs the superclass constructor at `Patient.java:7`: validation at line 8–19, fields set at 20–23. Then it returns to line 129 `setEmergencyLevel(4)` → line 136–141, the 1–5 check passes and the level is set. If level 6 is given, the exception happens right here, the object is not created, `Error: ...` is printed in the catch at `Main.java:203`, and it never even reaches addPatient.
3. The created object goes from `Main.java:108` to `addPatient` at `Hospital.java:71` → line 72 `patientRepo.add(patient)` → `add` at `HospitalRepository.java:11`: line 12 `searchById(item.getId())`, where `getId()` means line 51–53 of this file (the Identifiable promise). If it is not a duplicate, it is added to the list at line 15.
4. Back at `Hospital.java:73` `saveQuietly()` → line 23–25 `saveAllData()` → line 194 `patientStorage.saveRecords(patientRepo.getAll())` → `PatientFileStorage.java:18–19` calls each patient's `toFileString()`; for P2 it polymorphically runs the Emergency version at line 159–161 of this file, and `EMERGENCY|P2|Sadia|30|Chest Pain|4` is written to `patients.txt`. Finally, `Patient added.` is printed at `Main.java:113`.

### Trace 2: Search and print (menu 8, ID P2)
`Main.java:122` `hospital.searchPatient("P2")` → `Hospital.java:99–100` → `searchById` at `HospitalRepository.java:29` matches each one's `getId()` (line 51 of this file) in a loop and returns the P2 object → through `Hospital.java:100` into `p` at `Main.java:122`. Line 123 `println(p)` means `p.toString()` → line 93–94 of this file → `displayPatientDetails()`, but since the object is Emergency, the override at line 154 runs → line 155 `super.displayPatientDetails()` goes to line 44–46, where `getCategory()` from line 144 gives `Emergency` and `calculateTreatmentPriority()` from line 149–150 gives `1+4=5`. Print: `ID: P2 | Name: Sadia | Age: 30 | Illness: Chest Pain | Category: Emergency | Priority: 5 | Emergency Level: 4/5`. If not found, the repository returns `null` and Main prints `Patient not found.` at line 123.

### Trace 3: Loading on restart
`Main.java:25` `hospital.loadAllData()` → `Hospital.java:201` `patientStorage.loadRecords()` → `PatientFileStorage.java:38` calls `Patient.fromFileString(line)` for each line → line 33–34 of this file splits it, sees the `EMERGENCY` prefix, and at line 38–39 does `new EmergencyPatient(...)` (the constructor path of Trace 1 again) → the object returns into the storage's list → `Hospital.java:202` `patientRepo.setAll(patients)`. If the prefix is unknown, there is an exception at line 41, storage catches it at line 39–40, prints `Skipping invalid line...`, and continues loading the rest.

## Viva questions and answers (short)

- **Why is Patient abstract and not an interface?** Common fields + a constructor + a ready-made method (display) have to be shared — an interface cannot provide fields/a constructor, an abstract class can.
- **`Patient p = new EmergencyPatient(...); p.calculateTreatmentPriority();` — how much?** 2–6 depending on the level; even though the reference is Patient, the object is Emergency, so its method will run.
- **What if a new ICU category is added?** A new subclass, the three abstract methods + a display override, one branch in `fromFileString`, and one choice in the menu. The repository/ward/search/display will not need to change.
- **What if double-equals is used instead of `equals`?** For Strings, double-equals compares references, so a new String coming from the file will not match — the prefix check would always fail.
- **What if emergency level 0 or 6 is given?** An exception in the constructor itself, the object will not be created, and Main will catch it and show the error.
- **What if the illness contains a `|`?** The file format will break and the fields will shift during parsing — this limitation is known and is fine within the instructed scope; the solution would be a different separator/escaping, which is extra complexity.
