# Hospital.java — controller class

`Hospital` is the central class of the whole system. [[Main]] only shows the menu and calls methods of this class; the real rules (duplicate ID, ward capacity, supervising doctor, file save) spread out from here to the other classes. In short: **Main = face, Hospital = brain, Repository/Ward/Storage = hands.**

```mermaid
flowchart TD
    Main["Main menu"] --> H["Hospital"]
    H --> DR["doctorRepo<br/>HospitalRepository&lt;Doctor&gt;"]
    H --> PR["patientRepo<br/>HospitalRepository&lt;Patient&gt;"]
    H --> W["wards : List&lt;Ward&gt;"]
    H --> DS["doctorStorage<br/>doctors.txt"]
    H --> PS["patientStorage<br/>patients.txt"]
    W --> DOC["supervising Doctor"]
    W --> PAT["admitted Patient list"]
```

## Fields and constructor (line 6–20)

Five private fields: two repositories, the list of wards, and two file storages. They are private so that nobody from outside can directly grab a list and change it — every change goes through a Hospital method, where the rules are checked. In the constructor, all of them are created empty with `new`; the storages are told their file names (`doctors.txt`, `patients.txt`) right here, so that the storage class does not hardcode the file name itself.

- **Without it:** if a field is only declared and not created with `new`, the very first use throws a `NullPointerException`.
- **Alternative:** `new ...` could have been written with an equals sign at the place where the field is declared; keeping it in the constructor is cleaner, because all the work of creating the object is in one place.
- **Trap:** the constructor does not load data. Loading is a separate `loadAllData()` — because if loading fails, Main catches it and shows a message; if loading were inside the constructor, the Hospital object itself would never be created.

## saveQuietly() (23–29)

After every change it calls `saveAllData()`, but it catches `IOException` itself and prints a message. The "Quietly" in the name means: even if saving fails, the program will not crash, it will only inform the user. It is private, because nobody outside needs to call it — add/remove/update save by themselves.

- **Without it:** either try-catch would have to be written in every method (the same code again and again), or saving would happen only on exit — if the program closed suddenly, all new data would be lost.
- **Alternative:** every method could declare `throws IOException` and let Main handle it. But then the error would come even before the "doctor added" message, and the user would not understand whether the add had happened or not. Here the add happens first, the save afterwards, and if the save fails there is a separate message.
- **Trap:** even if saving fails, the data stays in memory, it just does not go to the file. On the next successful save the whole list is written again, so the lost data comes back.

## Doctor operations

### addDoctor (32–35)
`doctorRepo.add(doctor)` → the repository checks for a duplicate ID and puts it in the list → `saveQuietly()` writes it to the file. Hospital does not check for duplicates itself; it leaves the repository's work to the repository.
- **Trap:** if the ID is a duplicate, the repository throws an exception and it never even reaches the save — the file stays in its previous state, exactly as wanted.

### removeDoctor (37–49)
First it goes through all the wards to see whether this doctor is the supervising doctor of any ward; if so, `IllegalStateException` — because the rule is that every ward must have exactly one supervising doctor, and removing the doctor would leave the ward without a doctor. Then it removes from the repository; only if it is actually removed does it save. The `true/false` return tells Main whether to print "removed" or "not found".
- **Alternative:** removing the doctor and also deleting the wards, or auto-assigning another doctor — both change data without telling the user, so rejecting is safer.
- **Trap:** `IllegalStateException` versus `IllegalArgumentException` — the argument is correct, but in the current state of the system the work cannot be done, so it is State. This difference may be asked in the viva.

### updateDoctor (51–60)
First `searchDoctor(id)`; if not found, return `false`. If found, it changes name/specialization through the setters — validation is inside the setters themselves, so giving an empty name throws an exception. At the end, save and return `true`.
- **The ID is not updated** — the ID is the identity; changing it would break the match between the ward's supervising reference and the file record. If the teacher asks to change the ID: remove and add again with the new ID, or find and change every reference — this was deliberately not kept in this design.
- **Trap:** the object found by searching is the actual object (a reference), not a copy. So changing it through a setter changes the doctor inside the list; it does not need to be put back into the list separately.

### searchDoctor / displayAllDoctors (62–68)
They only delegate to the repository. Small as they seem, they are needed: so that Main does not know the repository directly. If the storage changes later, Main will not need to be touched.

## Patient operations

The same pattern as Doctor, with two differences:

### removePatient (76–85)
After removal from the repository, the patient is **discharged from all wards**. Otherwise a patient who is not even in the hospital would remain in a ward's list — a "ghost admission". For Doctor it is the opposite (removal is blocked), because a ward's doctor is mandatory, but a patient is not mandatory. The reason for this asymmetry must be explainable in the viva.

### updatePatient (87–97)
It changes name/age/illness. **Category and emergency level do not change** — to turn Regular into Emergency, the object's class itself would have to change, and in Java an object's class cannot be changed; it must be removed and added again as new. If the teacher asks, this is the answer.

In `addPatient` the parameter type is `Patient`, but a `RegularPatient`/`EmergencyPatient` object arrives — polymorphism starts right here.

## Ward operations

### createWard (108–117)
Three steps: check whether a ward with the same number exists → find the doctor by doctor ID, and if not found throw an exception → add `new Ward(wardNumber, doc)` to the list. Note: Ward is given **not the doctor's ID, but the actual Doctor object**. So if the doctor's name is updated later, the ward's display also shows the new name — one object, referenced from two places.
- **Alternative:** keeping only the doctorId in the ward and searching every time — then every display would need a search, and if the doctor were removed the ward would hold a broken reference.
- **Trap:** wards are not saved to a file. On restart, wards have to be created again. The requirement was to persist doctors/patients; if asked to persist wards, the ward number + doctorId + admitted patient IDs would have to be kept in a file and reconstructed at load time **after** doctors/patients have been loaded.

### findWard (119–126)
It goes through the list and returns the ward if the number matches, otherwise `null`. It is used in four places — `createWard`, `admitPatientToWard`, `dischargePatientFromWard`, and Main's option 15 — so it is a separate method.

### admitPatientToWard (128–144)
The order of the checks is the main thing: does the ward exist? → does the patient exist? → is the patient already admitted to another ward? → then `w.admitPatient(p)`, where the capacity of 10 and the same-ward duplicate check happen. That is, **the cross-ward rule is in Hospital, a ward's own rule is in Ward** — the check lives with whoever owns the rule.
- **Without the double-admission check:** the same patient could be in two wards, and the occupancy calculation would be wrong.
- **Trap:** why is the capacity check in Ward and not in Hospital? Because capacity is the ward's own property; even if admission happens from somewhere else, Ward itself will protect the rule.

### dischargePatientFromWard / displayAllWards (146–162)
Discharge: it finds the ward, gives the work to Ward itself, and returns `true/false`. Display: if empty, a message; otherwise it prints every ward — printing means calling `Ward.toString()`, where occupancy/10 is shown.

## Reports: searchPatientsByIllness (165–176), displayEmergencyPatients (178–189)

Both use the `found` flag pattern: `false` before the loop, on a match it prints and sets `true`, and at the end if it is still `false`, a "not found" message. Without the flag, there would be no way to know whether anything was found after searching.
- Illness matching uses `equalsIgnoreCase` + `trim()` — "fever", "Fever", and " Fever " all match. But a partial match will not work: writing "fev" will not find it. If the teacher wants partial search, `contains` would have to be used — that can be mentioned as a change scenario.
- The emergency filter uses `instanceof EmergencyPatient` — here `instanceof` is only for **selecting**, not for display. Display stays polymorphic. Viva trap: "Does using instanceof mean you broke polymorphism?" — answer: no, to filter by category the type has to be known; the difference in behaviour (priority/display) still happens through overridden methods.

## File operations: saveAllData (192–195), loadAllData (197–203)

Save: it gives the repository lists to the two storages; each storage rewrites its own file completely. Load: it brings the lists from the two storages and puts them into the repositories with `setAll`. Both declare `throws IOException` — handling the error is the caller's responsibility (Main at startup, saveQuietly in between).
- **Order matters:** at load time doctors come first, patients later — although right now wards are not loaded, so the order makes no difference; if ward persistence is added, wards must be loaded last of all, because a ward holds references to doctor/patient objects.
- **Trap:** at load time there is no duplicate ID check (`setAll` puts the list in directly). If the file is edited by hand to insert a duplicate ID, both will go in, and search will find the first one. This is a known limitation — it is assumed that the file was written by the program itself.


## Call chain of each function, separately

The chain of all of them, including the functions described in groups — from which line it calls where, and what the return/print/save is:

| Function | Call chain |
|---|---|
| `addDoctor` 32 | Main:63 → Hospital:33 `doctorRepo.add` (Repository:11, exception if duplicate, no save) → 34 `saveQuietly` → 25 `saveAllData` → 193/194 both storages save → Main:64 "Doctor added." |
| `removeDoctor` 37 | Main:79 → 38–42 ward loop: if the `Doctor:26` ID of the `Ward:57` supervising doctor matches, IllegalState exception → Main:204 "Error: ...". If it does not match, 44 `doctorRepo.remove` (Repository:18) → if true, 46 save → 48 return → Main:80 message |
| `updateDoctor` 51 | Main:90 → 52 `searchDoctor` → 63 `doctorRepo.searchById` (Repository:29) → if null, 54 false → Main:91 "not found". If found, 56–57 `Doctor:34/45` setters (exception if empty) → 58 save → 59 true |
| `searchDoctor` 62 | Main:73 → 63 `doctorRepo.searchById` (Repository:29, matching `Doctor:22` getId) → object/null return → Main:74 print (if object, `Doctor:66` toString) or "not found" |
| `displayAllDoctors` 66 | Main:68 → 67 `doctorRepo.displayAll` (Repository:38) → if empty, "No records found.", otherwise `Doctor:66` toString on every print. No return |
| `addPatient` 71 | Main:105/108 (Regular/Emergency object created) → 72 `patientRepo.add` (Repository:11, `Patient:51` getId duplicate check) → 73 saveQuietly → REGULAR/EMERGENCY line in storage according to subclass → Main:113 "Patient added." |
| `removePatient` 76 | Main:128 → 77 `patientRepo.remove` (Repository:18) → if false, 84 return, no save → Main:129 "not found". If true, 79–81 `Ward:33` dischargePatient in all wards → 82 save → Main:129 "Patient removed." |
| `updatePatient` 87 | Main:140 → 88 `searchPatient` → 100 `patientRepo.searchById` → if null, 90 false. If found, 92–94 `Patient:63/74/85` setters (exception if age ≤0 or empty; if an exception happens midway, the earlier setter's change remains, no save) → 95 save → 96 true |
| `searchPatient` 99 | Main:122 → 100 `patientRepo.searchById` (Repository:29) → object/null → Main:123 print (`Patient:93` toString → subclass display) or "not found" |
| `displayAllPatients` 103 | Main:117 → 104 `patientRepo.displayAll` (Repository:38) → subclass display on every print (Regular:114 / Emergency:154) |
| `createWard` 108 | Main:148 → 109 `findWard` (119), exception if duplicate → 112 `searchDoctor` → 63 repository search, if null 114 exception → 116 `new Ward` (`Ward:11` validation) added to list → Main:149 "Ward created.". **No save** — wards are not in a file |
| `findWard` 119 | 120–124 wards loop, if the `Ward:53` number matches, that Ward object, otherwise 125 null. Callers: createWard:109, admit:129, discharge:147, Main case 15:174 |
| `admitPatientToWard` 128 | Main:160 → 129 findWard, exception if null → 133 searchPatient, exception if null → 137–142 `Ward:44` findPatientById in all wards, IllegalState if present anywhere → 143 `Ward:23` admitPatient (capacity/duplicate check, then add) → Main:161 "Patient admitted.". No save |
| `dischargePatientFromWard` 146 | Main:168 → 147 findWard, exception if null (Main:204 error) → 151 `Ward:33` dischargePatient → true/false return → Main:169 message. No save |
| `displayAllWards` 154 | Main:153 → 155 if empty, "No wards created." → otherwise 160 `Ward:77` toString on every print (doctor's name `Doctor:30` getName, occupancy/10) |
| `searchPatientsByIllness` 165 | Main:188 → 167 `patientRepo.getAll()` (Repository:52) loop → 168 `Patient:81` getIllness equalsIgnoreCase+trim, if it matches 169 print (subclass display) → if none matches, 174 "No patients found..." |
| `displayEmergencyPatients` 178 | Main:192 → 180 getAll loop → 181 if `instanceof EmergencyPatient`, 182 print (Emergency display:154, with level) → if there is nobody, 187 message |
| `saveAllData` 192 | Two callers: saveQuietly:25 and Main case 18:196. 193 `doctorStorage.saveRecords(doctorRepo.getAll())` → DoctorFileStorage:16; 194 likewise PatientFileStorage:16. IOException goes upward — if saveQuietly catches it, a message; in case 18, Main:203 catch |
| `loadAllData` 197 | Main:25 → 198 DoctorFileStorage:25 loadRecords → 199 `doctorRepo.setAll` (Repository:56) → 201 PatientFileStorage:25 → 202 `patientRepo.setAll` → Main:26 "Data loaded successfully." |

**Concrete trace — suppose D1 is the supervising doctor of Ward 101, and in menu 4 you want to remove D1:** Main:79 call → Hospital:38 loop reaches Ward 101 → 39 `getSupervisingDoctor().getDoctorId()` = "D1" matches → 40 IllegalStateException, it never even reaches the repository, and the file does not change either → Main:203 catch → "Error: Doctor supervises Ward 101..." → back to the menu. That is, the doctor stays, and the ward stays too.

## Viva questions (short)

- **Why a Hospital class — would keeping everything in Main not work?** It would, but then menu and logic would get mixed together; adding a GUI would mean rewriting the whole thing. Now a GUI will only call these methods.
- **Why a separate Repository — why not keep the lists in Hospital itself?** The same add/remove/search code would be needed in two places for doctor/patient; a generic repository is written once and used twice.
- **Why save every time, not once on exit?** To prevent data loss if the program closes suddenly. The cost: the whole file is rewritten every time — at this scale it is not a problem; with thousands of records, append/update would need separate thought.
- **What if a new entity (Nurse) has to be added?** A Nurse class + `HospitalRepository<Nurse>` + storage + operation methods here + an option in Main. The repository/storage pattern will stay the same.
