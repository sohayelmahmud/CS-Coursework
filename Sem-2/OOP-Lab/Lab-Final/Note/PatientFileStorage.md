# PatientFileStorage.java — function-by-function explanation

The same pattern as DoctorFileStorage, but with one extra thing for patients: two subclasses, Regular and Emergency, and when reading from the file the line's prefix says which one to create.

## Class and constructor (8–13)

- `implements Recordable<Patient>`: the save/load promise; with the type Patient, accidentally passing a Doctor list is a compile error.
- Private `filePath`, arriving from outside through the constructor; Hospital.java:19 passes `"patients.txt"`. Not hardcoding makes renaming/testing easy.

## `saveRecords(List<Patient>)` (15–22)

- Line 17 `new PrintWriter(filePath)`: overwrites and rewrites the whole list. Append would pile up duplicates and update/delete would not reach the file; with full rewrite the file is always an exact picture of the list.
- Lines 18–19, in the loop, `patient.toFileString()`: this is where polymorphism shows — even though the list holds Patient references, a Regular object writes `REGULAR|id|name|age|illness` and an Emergency writes `EMERGENCY|id|name|age|illness|level`. The storage class does not know which type is which, yet the right format is written. Without the prefix, the type could not be known at load time and the emergency level would be lost.
- Line 21 `close()`: flushes the buffer; without it the last record might not reach the file. Try-with-resources is the alternative; it would auto-close even on exception.
- `throws IOException` (16): Hospital.saveQuietly catches the failure and shows a message, so data is not lost silently.
- Call flow: patient add/remove/update → Hospital.saveQuietly → saveAllData:194 `patientStorage.saveRecords(patientRepo.getAll())` → this method.

## `loadRecords()` (24–45; the method's closing brace is at 46)

| Line | What happens | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 26 | Empty ArrayList | If the file does not exist, an empty list; the caller needs no null check. | — |
| 27, 29–30 | exists check; if absent, return the empty list | On the first run patients.txt does not exist — normal, not a crash. Without the check, Scanner would throw. | — |
| 33–35 | Read line by line with Scanner | The one-record-per-line format. | BufferedReader is faster, more code. |
| 36 | Skip blank lines | An empty line treated as a record would error. | — |
| 38 | `Patient.fromFileString(line)` added to the list | Looking at the prefix, a Regular/Emergency object is created; the return type is Patient. Storage does not have to think about types. A wrong prefix makes Patient.java:41 throw. | Choosing the type with if-else here would put that logic in two places. |
| 39–40 | In the catch, "Skipping invalid line" | One damaged line does not stop the whole load. The faults can be: unknown prefix, too few fields, age/level not a number (NumberFormatException), level outside 1–5 — all land in this catch. | Catching specific exceptions makes the message precise, more code. |
| 44–45 | close, return the list | Installed in the repository at Hospital.java:202 with `patientRepo.setAll(patients)`. | — |

```mermaid
flowchart TD
    subgraph Hospital["Hospital"]
        A["1. Hospital → PatientFileStorage: saveRecords(patientRepo.getAll())"]
        C["3. At program start Hospital → PatientFileStorage: loadRecords()"]
        I["8. Hospital → patientRepo: setAll(list)"]
        J["9. Hospital: load finished, menu starts"]
    end
    subgraph Storage["PatientFileStorage"]
        B["2. Loop inside itself: each patient's toFileString() — REGULAR/EMERGENCY line to file"]
        D["4. Loop inside itself: Patient.fromFileString(line) for each line"]
        E{"5. Prefix valid?"}
        G["6. No, inside itself: catch exception, Skipping invalid line"]
        H["7. PatientFileStorage → Hospital: return List of Patient"]
    end
    subgraph Patient["Patient"]
        F["6. Yes: return RegularPatient / EmergencyPatient object"]
    end
    A --> B
    B -->|"self-call loop"| B
    B --> C --> D
    D -->|"self-call loop"| D
    D --> E
    E -- "yes" --> F --> H
    E -- "no" --> G --> H
    H --> I --> J
```

## Concrete cross-file trace

**Save — suppose menu 6 adds Emergency patient P2 / Sadia / 30 / Chest Pain / level 4:**
1. `Main.java:108` `new EmergencyPatient(...)` → `Patient.java:127` constructor: line 128 `super(...)` for validation at `Patient.java:7`, line 129 `setEmergencyLevel(4)` (`Patient.java:136`, the 1–5 check). Then `Hospital.java:71` `addPatient`.
2. `Hospital.java:72` → `HospitalRepository.java:11` `add`: duplicate check with `Patient.java:51` `getId()`, then add to the list. The list type is `Patient`, the object is actually `EmergencyPatient`.
3. `Hospital.java:73` `saveQuietly()` → line 25 `saveAllData()` → line 194 `patientStorage.saveRecords(patientRepo.getAll())` → this file's line 16.
4. Line 17 overwrites `patients.txt`; line 19 `patient.toFileString()` — the reference is Patient but the object is Emergency, so Emergency's version at `Patient.java:159` runs and `EMERGENCY|P2|Sadia|30|Chest Pain|4` is written. For a Regular patient it would be `REGULAR|...` from `Patient.java:119`. Line 21 closes, back at `Main.java:113` "Patient added.".

**Load — reading that line after a restart:**
1. `Main.java:25` → `Hospital.java:201` `patientStorage.loadRecords()` → this file's line 25; line 35 reads the line and line 38 calls `Patient.fromFileString(line)`.
2. `Patient.java:33`: line 34 split; if the prefix matches `EMERGENCY`, lines 38–39 `new EmergencyPatient(parts[1], parts[2], parseInt(parts[3]), parts[4], parseInt(parts[5]))` — age/level from String to int, validation again in the constructor. Return type Patient, object Emergency.
3. An unknown prefix or level 9 throws (Patient.java:41 or the setter at line 137) → this file's line 39 catch, line 40 prints "Skipping invalid line...", and loading the remaining lines continues.
4. Line 45 returns the list (the method's work ends here, 46 is the closing brace) → `Hospital.java:202` `patientRepo.setAll(patients)` → `Main.java:26` "Data loaded successfully.". After that, menu 7 goes `Hospital.java:104` → `HospitalRepository.java:38` displayAll → the print at line 44 calls `Patient.java:93` `toString()` → Emergency's `displayPatientDetails` (154) — shown with the level, proof the type came back correctly.

## Viva summary

- Why wards/admissions are not in a file: the requirement is to persist doctor/patient records; wards have to be created again after a restart. If asked to do it, the ward number + doctor ID + admitted patient IDs would be written and the references matched after load.
- Why not one class combined with doctor storage: the conversion differs, and generic conversion would need advanced concepts; two small classes are easy to explain, and both follow the same Recordable interface.
- There is no emergency-level update in the menu: updatePatient only changes name/age/illness; changing the level would need casting the Patient reference to EmergencyPatient and calling the setter — not in the requirement.
