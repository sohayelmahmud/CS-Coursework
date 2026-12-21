# Program Flow — Step-by-Step Trace of Every Option

In this note, every menu option is traced with one concrete example input: from which line of which file the program goes to which line of which file, what work happens there, what is returned, what is finally printed, and what happens if there is an error. The line numbers have been verified against the current code.

Assume the program already has this data (to understand the continuity of the demo):

- Doctor: `D01 | Rahman | Cardiology`
- Regular patient: `P01 | Karim | 40 | Fever`
- Emergency patient: `P02 | Sadia | 30 | Chest Pain | level 4`
- Ward 101, supervising doctor D01, P02 admitted

## The Whole Flow at a Glance (Mermaid)

```mermaid
flowchart TD
    A["Program start<br/>Main.java:19"] --> B["Hospital object created<br/>Hospital.java:13"]
    B --> C["loadAllData<br/>Hospital.java:197"]
    C --> D["doctors.txt / patients.txt read<br/>FileStorage loadRecords"]
    D --> E["Menu printed + choice taken<br/>Main.java:32-52"]
    E --> F{"switch choice<br/>Main.java:55"}
    F -->|"1-5 Doctor"| G["Hospital doctor method"]
    F -->|"6-10 Patient"| H["Hospital patient method"]
    F -->|"11-15 Ward"| I["Hospital ward method / Ward"]
    F -->|"16-17 Report"| J["Hospital report method"]
    F -->|"18 Exit"| K["saveAllData<br/>Hospital.java:192"]
    G --> L["HospitalRepository / entity"]
    H --> L
    I --> L
    J --> L
    L --> M{"Data changed?"}
    M -->|"Yes: add/remove/update"| N["saveQuietly<br/>Hospital.java:23"]
    N --> O["Both .txt files rewritten"]
    M -->|"No: view/search/report/ward"| P["Printed in Main"]
    O --> P
    P --> E
    K --> Q["Scanner close<br/>Main.java:207<br/>Program ends"]
    F -->|"exception"| R["catch Main.java:203<br/>Error printed"]
    R --> E
```

If you remember the core pattern, you understand the whole project: **Main only takes input and prints → Hospital checks the rules and divides up the work → Repository/Ward/entity does the actual work → if the data changed, saveQuietly writes it to file → the return value comes back to Main → Main prints a message → menu again.**

## Menu Branch Flow — Shown with gitGraph

Why gitGraph: the menu is the main line, and each option group branches out like a branch and merges back into the menu when its work is done — this branch-merge picture is clearest in a gitGraph, even though this is not actually git.

```mermaid
gitGraph
    commit id: "Program start, loadAllData"
    commit id: "Menu loop"
    branch doctor-1-5
    commit id: "1 Add / 5 Update"
    commit id: "saveQuietly file save"
    checkout main
    merge doctor-1-5 id: "menu again: doctor done"
    branch patient-6-10
    commit id: "6 Add Regular Emergency"
    commit id: "9 Remove, discharge from ward too"
    checkout main
    merge patient-6-10 id: "menu again: patient done"
    branch ward-11-15
    commit id: "11 Create 13 Admit 14 Discharge"
    commit id: "ward memory only, no save"
    checkout main
    merge ward-11-15 id: "menu again: ward done"
    branch report-16-17
    commit id: "16 Illness 17 Emergency list"
    checkout main
    merge report-16-17 id: "menu again: report done"
    commit id: "18 Save and Exit"
```

If there is an error, the branch's work stops halfway, the exception is caught in Main's catch, and it still merges back into the menu — the program does not crash.

## Startup / Load — What Happens When the Program Starts

**Step 1: Main.java:19-21 — the start**

```java
public static void main(String[] args) {      // 19
    Scanner sc = new Scanner(System.in);       // 20
    Hospital hospital = new Hospital();        // 21
```

- Line 20: a `Scanner` is created to take input from the keyboard.
- Line 21: because `new Hospital()` is called, the program goes to the constructor at **Hospital.java:13**.

**Step 2: Hospital.java:13-20 — the Hospital constructor**

```java
doctorRepo = new HospitalRepository<Doctor>();    // 14
patientRepo = new HospitalRepository<Patient>();  // 15
wards = new ArrayList<>();                        // 16
doctorStorage = new DoctorFileStorage("doctors.txt");   // 18
patientStorage = new PatientFileStorage("patients.txt"); // 19
```

- Two empty repositories are created (each with an empty `ArrayList` inside, HospitalRepository.java:7-9), and an empty list for wards is created.
- The two storage objects only remember the file names; at this moment no file is read or written.
- When the constructor finishes, the program returns to **Main.java:25**.

**Step 3: Main.java:24-29 → Hospital.java:197-203 — loading old data**

```java
try {                                  // Main:24
    hospital.loadAllData();            // Main:25
    System.out.println("Data loaded successfully."); // Main:26
} catch (IOException e) {              // Main:27
    System.out.println("Could not load data: " + e.getMessage()); // Main:28
}
```

`loadAllData()` (Hospital.java:197) does two things one after another:

1. Line 198: `doctorStorage.loadRecords()` → **DoctorFileStorage.java:25**. If the file does not exist (first run), lines 29-31 return an empty list — it does not crash. If the file exists, lines 33-43 read it line by line with a `Scanner` and send each line to `Doctor.fromFileString(line)` (Doctor.java:60), which uses `split("\\|")` to split `D01|Rahman|Cardiology` into three pieces, creates a new `Doctor` object, and returns it. If a line is corrupted, an exception comes from the Doctor constructor or an array index; DoctorFileStorage.java:39-41 catches it and prints `Skipping invalid line in doctors.txt: ...`, and the remaining lines load correctly.
2. Line 199: `doctorRepo.setAll(doctors)` — the loaded list becomes the repository's `items` (HospitalRepository.java:56-58).
3. Lines 201-202: the same work for patients. The only difference is `Patient.fromFileString(line)` (Patient.java:33): if the line is `REGULAR|P01|Karim|40|Fever` it creates and returns a `RegularPatient`, and if it is `EMERGENCY|P02|Sadia|30|Chest Pain|4` it creates an `EmergencyPatient` with its level. If the prefix is unknown, Patient.java:41 throws an exception and PatientFileStorage.java:39-41 catches it and skips that line.

If everything is fine, Main.java:26 prints `Data loaded successfully.` If an `IOException` occurs while reading a file, Main.java:28 prints a message, but the program does not stop — it goes to the menu with empty data.

Note: **wards are not loaded.** Wards stay only in RAM, so after a restart a ward has to be created again. Doctors/patients come back from file.

**Step 4: Main.java:31-52 — the menu loop**

```java
int choice = 0;                 // 31
while (choice != 18) {          // 32
    // 33-51: 18 options printed
    choice = readInt(sc, "Enter choice: ");  // 52
```

- `readInt` (Main.java:7-17) reads the whole line and turns it into a number with `Integer.parseInt`. If the user enters letters, it catches `NumberFormatException` (lines 13-15), prints `Please enter a valid number.`, and asks again — it does not crash, and there is no leftover-newline trouble from `nextInt()` either.
- Then Main.java:54-55 `try { switch (choice) {` — it enters a case according to the choice. The whole switch is inside the try, so if an exception occurs in any case, it goes to the catch at Main.java:203-205, prints `Error: <message>`, and then the loop turns and the menu appears again. The program never dies halfway.
- If a number other than 1-17 is entered (for example 99), the default case (Main.java:200-201) prints `Invalid choice.`

## Three Common Flows That Keep Coming Back

These three things happen again and again in every option, so understand them first:

**1. The saveQuietly flow (whenever data changes):** when a Hospital add/remove/update method succeeds, `saveQuietly()` (Hospital.java:23-29) is called → it calls `saveAllData()` (Hospital.java:192-195) → `doctorStorage.saveRecords(doctorRepo.getAll())` (DoctorFileStorage.java:16-22: rewrites the whole of doctors.txt with a `PrintWriter`, one line per doctor in `toFileString()` form) and patients.txt the same way. That is, **there is no need to wait until exit** — the file is updated with every change, so even if the program suddenly closes, data is not lost. If writing the file fails, saveQuietly catches it itself and prints `Could not save data: ...` (Hospital.java:26-28), but the main work has still been done.

**2. The searchById flow:** `HospitalRepository.searchById(id)` (HospitalRepository.java:29-36) matches each item's `getId()` in the list using `equalsIgnoreCase` (upper/lower case does not matter; entering `d01` still matches D01). If it matches, it returns that object itself — not a copy, **a reference to the actual object**. So in an update, calling a setter on the object found by search changes the object inside the list itself. If there is no match, it returns `null`.

**3. The print flow:** writing `System.out.println(object)` makes Java call that class's `toString()` by itself. For a Doctor, Doctor.java:66-68 → `displayDoctorDetails()` (Doctor.java:52-54). For a Patient, Patient.java:92-94 → `displayPatientDetails()`, but which version runs is decided by the object's actual type: if Regular, Patient.java:114-116; if Emergency, Patient.java:154-156. This is dynamic dispatch.

---

## Option 1 — Add Doctor

Suppose the user pressed `1` in the menu, then entered ID `D02`, name `Hasan`, specialization `Neurology`.

**Step 1: Main.java:56-63 — taking input**

```java
case 1:                                            // 56
    System.out.print("Doctor ID: ");               // 57
    String dId = sc.nextLine();                    // 58  -> "D02"
    System.out.print("Name: ");                    // 59
    String dName = sc.nextLine();                  // 60  -> "Hasan"
    System.out.print("Specialization: ");          // 61
    String spec = sc.nextLine();                   // 62  -> "Neurology"
    hospital.addDoctor(new Doctor(dId, dName, spec)); // 63
```

Two things happen together on line 63: first `new Doctor("D02","Hasan","Neurology")` is created, then that object goes to `hospital.addDoctor(...)`.

**Step 2: Doctor.java:6-19 — constructor validation**

The constructor checks all three fields: if one is null or empty (even only spaces, empty after `trim()`), it throws `IllegalArgumentException`, for example `Doctor ID cannot be empty.` If everything is fine, it trims the values and sets the fields (lines 16-18). Because of this validation, it is not possible to create a Doctor object with invalid data.

**Step 3: Hospital.java:32-35 → HospitalRepository.java:11-16 — adding to the list**

```java
public void addDoctor(Doctor doctor) {   // Hospital:32
    doctorRepo.add(doctor);              // Hospital:33
    saveQuietly();                       // Hospital:34
}
```

Going to `doctorRepo.add(...)` reaches HospitalRepository.java:11-16: first it uses `searchById(item.getId())` to see whether D02 already exists. If it does, line 13 throws the exception `Duplicate ID found: D02` — then it never even reaches saveQuietly, and the list does not change either. If it does not exist, line 15 `items.add(item)` adds it to the list.

**Step 4: saveQuietly → file**

Hospital.java:34 `saveQuietly()` → Hospital.java:192-195 `saveAllData()` → doctors.txt now has two lines:

```
D01|Rahman|Cardiology
D02|Hasan|Neurology
```

patients.txt is also written again (it did not change, but it is still rewritten — to keep it simple).

**Step 5: Main.java:64-65 — print and menu**

If everything succeeds, it comes back and prints `Doctor added.`, exits the switch with `break`, and the loop shows the menu again.

**If there is an error:** if an empty ID is entered, Doctor.java:8 throws an exception; if a duplicate ID is entered, HospitalRepository.java:13 throws one → it goes straight to the catch at Main.java:203, prints `Error: ...` → menu. None of the steps in between is left in a half-done state.

## Option 2 — View All Doctors

The user pressed `2`.

**Step 1: Main.java:67-69**

```java
case 2:
    hospital.displayAllDoctors();   // 68
    break;
```

**Step 2: Hospital.java:66-68 → HospitalRepository.java:38-46**

Hospital does not print itself; it hands the work to `doctorRepo.displayAll()`. In the repository, if the list is empty, lines 39-41 print `No records found.` and return. Otherwise lines 43-45 run a loop and print each Doctor object — each time `toString()` (Doctor.java:66) → `displayDoctorDetails()` (Doctor.java:52) is called and lines like these appear:

```
ID: D01 | Dr. Rahman | Specialization: Cardiology
ID: D02 | Dr. Hasan | Specialization: Neurology
```

Note: the code itself puts `Dr.` before the name, so if you write "Dr" with the name in the input, it will show "Dr. Dr Rahman" — in the viva demo, enter only the name.

**Step 3:** After printing, Main.java:69 break → menu. In this option the data does not change, so there is no save either.

## Option 3 — Search Doctor

Suppose the user pressed `3` and entered ID `D01`.

**Step 1: Main.java:71-75 — input and call**

```java
case 3:                                                  // 71
    System.out.print("Enter Doctor ID: ");               // 72
    Doctor d = hospital.searchDoctor(sc.nextLine());     // 73
    System.out.println(d != null ? d : "Doctor not found."); // 74
    break;                                               // 75
```

`"D01"` is taken with `sc.nextLine()`, it goes to `hospital.searchDoctor("D01")`, and the return value is stored in the variable `d`.

**Step 2: Hospital.java:62-64 — passing it through**

```java
public Doctor searchDoctor(String id) {
    return doctorRepo.searchById(id);
}
```

Hospital does not search itself; it sends the ID to the repository and returns whatever comes back.

**Step 3: HospitalRepository.java:29-36 — the actual search**

```java
public T searchById(String id) {              // 29
    for (T item : items) {                    // 30
        if (item.getId().equalsIgnoreCase(id)) { // 31
            return item;                      // 32
        }
    }
    return null;                              // 35
}
```

The loop takes each Doctor's `getId()` (Doctor.java:22-24) and matches it with `equalsIgnoreCase("D01")`. The first one is D01, so that Doctor object is returned immediately and the rest of the list is not looked at. If the whole list is searched without a match, line 35 returns `null`.

**Step 4: Main.java:74 — print**

The ternary operator: if `d != null`, `d` is printed — meaning `toString()` is called and `ID: D01 | Dr. Rahman | Specialization: Cardiology` appears. If `d == null`, `Doctor not found.` is printed. Then break → menu.


## Option 4 — Remove Doctor

Suppose the user pressed `4` and entered ID `D02`. (What happens if D01 is entered is in the error part — that is the real trap of this option.)

**Step 1: Main.java:77-81**

```java
case 4:                                                        // 77
    System.out.print("Enter Doctor ID to remove: ");           // 78
    boolean dRemoved = hospital.removeDoctor(sc.nextLine());   // 79
    System.out.println(dRemoved ? "Doctor removed." : "Doctor not found."); // 80
    break;                                                     // 81
```

**Step 2: Hospital.java:37-43 — the ward check first (this is the important part)**

```java
public boolean removeDoctor(String id) {                              // 37
    for (Ward w : wards) {                                            // 38
        if (w.getSupervisingDoctor().getDoctorId().equalsIgnoreCase(id)) { // 39
            throw new IllegalStateException(                          // 40
                "Doctor supervises Ward " + w.getWardNumber() + ". Assign another doctor first."); // 41
        }
    }
```

Before removing, all wards are checked to see whether this doctor is the supervising doctor of any ward. D02 does not run any ward, so the loop passes. But **if D01 is entered**, since Ward 101's supervising doctor is D01, line 40 throws an exception → Main.java:203 catch → it prints `Error: Doctor supervises Ward 101. Assign another doctor first.` The doctor is not deleted, and the file does not change either. The reason: a ward must always have a supervising doctor — if the doctor were deleted, the ward would be left without a doctor.

**Step 3: Hospital.java:44-48 → HospitalRepository.java:18-26 — the actual deletion**

```java
boolean removed = doctorRepo.remove(id);   // Hospital:44
if (removed) { saveQuietly(); }            // Hospital:45-47
return removed;                            // Hospital:48
```

The repository's `remove` (HospitalRepository.java:18-26) runs an index-based loop: if `items.get(i).getId().equalsIgnoreCase(id)` matches, it does `items.remove(i)` and returns `true`. The reason for using an index loop: if you remove from a list in the middle of a for-each loop, a `ConcurrentModificationException` can occur; with an index loop there is no such risk, and it returns as soon as it removes. If there is no match, it returns `false` after the whole loop.

**Step 4: save and print**

If D02 is found, removed = true → saveQuietly rewrites doctors.txt (now only D01's line remains) → Main.java:80 prints `Doctor removed.` If the ID does not exist, removed = false → no save happens → `Doctor not found.` is printed. In both cases, break → menu.

That is, the doctor is not deleted only from RAM — it is deleted from the file at the same time, with no need to wait for exit.

## Option 5 — Update Doctor

Suppose the user pressed `5`, ID `D01`, new name `Rahman`, new specialization `Cardiology & Medicine`.

**Step 1: Main.java:83-92 — three inputs**

The ID, new name, and new specialization are taken one after another with `nextLine()`, and on line 90 `hospital.updateDoctor(updateDId, newDName, newSpec)` is called; the returned boolean is stored in `dUpdated`.

**Step 2: Hospital.java:51-60 — search, then setters**

```java
public boolean updateDoctor(String id, String name, String specialization) { // 51
    Doctor doctor = searchDoctor(id);        // 52
    if (doctor == null) { return false; }    // 53-55
    doctor.setName(name);                    // 56
    doctor.setSpecialization(specialization); // 57
    saveQuietly();                           // 58
    return true;                             // 59
}
```

- Line 52: its own `searchDoctor` is called → repository searchById → a reference to D01's actual object comes back.
- If it is not found, line 54 returns `false` — Main.java:91 prints `Doctor not found.`, and none of the inputs is used (the inputs have already been taken; that is a small waste in this design, but it is simple).
- If it is found, the two setters on lines 56-57 are called (Doctor.java:34-39 and 45-50). The setters validate just like the constructor: if an empty name is entered, an exception is thrown → Main catch → `Error: Doctor name cannot be empty.` One thing to note: if setName succeeds and then setSpecialization fails, the name has still changed, yet nothing was saved — RAM and file are then different, and at the next save of any kind, what is in RAM will go to the file. If you can catch this partial-update trap in the viva, that is good.
- The ID cannot be changed — there is no setter for the ID at all; in an update, the ID is used only for searching.
- Line 58 saveQuietly rewrites the file, line 59 returns `true` → Main.java:91 prints `Doctor updated.` → menu.

## Option 6 — Add Patient

Suppose the user pressed `6`, entered type `2` (Emergency), ID `P03`, name `Rina`, age `55`, illness `Stroke`, level `5`. The Regular flow is the same; the differences are stated where they occur.

**Step 1: Main.java:94-102 — input**

```java
int type = readInt(sc, "Patient Type (1 = Regular, 2 = Emergency): "); // 95
String pId = sc.nextLine();        // 97  -> "P03"
String pName = sc.nextLine();      // 99  -> "Rina"
int age = readInt(sc, "Age: ");    // 100 -> 55
String illness = sc.nextLine();    // 102 -> "Stroke"
```

Type and age are numbers, so they use `readInt`; the rest use `nextLine`. If letters are entered for age, readInt asks again.

**Step 2: Main.java:104-112 — the object according to type**

- If type is 1, line 105: `hospital.addPatient(new RegularPatient(pId, pName, age, illness))` — level is not even asked for.
- If type is 2, line 107 first takes the level with `readInt`, then line 108 `new EmergencyPatient(pId, pName, age, illness, level)`.
- If type is something else (for example 3), line 110 prints `Invalid patient type.` and line 111 breaks — note that this break only exits the switch, so the `Patient added.` on line 113 is not printed. But the ID/name/age/illness inputs have already been taken — if the type is entered wrongly, they are wasted.

**Step 3: the Patient.java constructor chain**

`new EmergencyPatient(...)` (Patient.java:127) first runs the Patient constructor (Patient.java:7-24) through `super(patientId, name, age, illness)` (line 128): it checks whether ID/name/illness are empty and whether age is positive. Then line 129 `setEmergencyLevel(level)` (Patient.java:136-141) checks whether the level is between 1 and 5. If level 6 is entered, the exception happens right here → Main catch → `Error: Emergency level must be between 1 and 5.` — the object is not created, and neither the list nor the file changes. In the Regular case, only the super constructor runs (Patient.java:99-101).

**Step 4: Hospital.java:71-74 → repository → save**

`addPatient` is just like the doctor one: `patientRepo.add(patient)` checks for a duplicate ID (if P03 already exists, the error is `Duplicate ID found: P03`), then saveQuietly. During the save, `patient.toFileString()` runs polymorphically: since this is Emergency, from Patient.java:159-162 the line becomes `EMERGENCY|P03|Rina|55|Stroke|5`; if Regular, from Patient.java:119-121 it becomes `REGULAR|...`. This prefix is what tells the program at restart time which subclass to create.

**Step 5: Main.java:113-114** — `Patient added.` printed, break, menu.

## Option 7 — View All Patients

The user pressed `7`. Main.java:116-118 → `hospital.displayAllPatients()` (Hospital.java:103-105) → `patientRepo.displayAll()` (HospitalRepository.java:38-46).

Exactly the same flow as Option 2; the only difference is at print time: Regular and Emergency patients are mixed in the list, but each object runs its own `displayPatientDetails()`. So from the same loop, output like this appears:

```
ID: P01 | Name: Karim | Age: 40 | Illness: Fever | Category: Regular | Priority: 1 | Status: Standard Queue
ID: P02 | Name: Sadia | Age: 30 | Illness: Chest Pain | Category: Emergency | Priority: 5 | Emergency Level: 4/5
```

Broken down: print → Patient.java:92 `toString()` → `displayPatientDetails()`. If the object is Regular, the Patient.java:114 version runs: first `super.displayPatientDetails()` (Patient.java:44-47) builds the main part, and inside it `getCategory()` and `calculateTreatmentPriority()` also run the subclass versions (Regular / 1), then `| Status: Standard Queue` is added at the end. If Emergency, the Patient.java:154 version runs: category Emergency, priority `1 + level` = 5, and the level is added at the end. **The same method call, different behaviour depending on the object — this is the best place to show dynamic dispatch in the viva.**

If the list is empty, `No records found.` The data does not change, so there is no save.

## Option 8 — Search Patient

Suppose the user pressed `8` and entered ID `P02`.

The flow is exactly that of Option 3: Main.java:120-124 takes the input and calls `hospital.searchPatient(...)` → Hospital.java:99-101 `patientRepo.searchById(id)` → HospitalRepository.java:29-36 loops, matches, and returns the object or null → Main.java:123 ternary print.

The difference is in the print: since P02 is Emergency, the output includes the level and priority 5 (the same polymorphic display as Option 7). If the ID does not exist, `Patient not found.`

## Option 9 — Remove Patient

Suppose the user pressed `9` and entered ID `P02` — who is admitted in Ward 101. This is where it differs from removing a doctor.

**Step 1: Main.java:126-130** — takes the ID, calls `hospital.removePatient(...)`, and prepares to print a message based on the boolean return.

**Step 2: Hospital.java:76-85 — first the repository, then all wards**

```java
public boolean removePatient(String id) {     // 76
    boolean removed = patientRepo.remove(id); // 77
    if (removed) {                            // 78
        for (Ward w : wards) {                // 79
            w.dischargePatient(id);           // 80
        }
        saveQuietly();                        // 82
    }
    return removed;                           // 84
}
```

- Line 77: P02 is deleted from the repository (HospitalRepository.java:18-26 index loop), removed = true.
- Lines 79-81: **all wards are looped over** and `dischargePatient("P02")` is called (Ward.java:33-42). P02 was in Ward 101, so the patient is removed from there and occupancy decreases by 1. If the patient is not in another ward, discharge returns false and that is ignored — no error.
- Without this step, a patient who is not in the hospital at all would remain in a ward's list — a ghost admission. Doctor removal does the opposite: there, the removal is **blocked**, because a ward must have a doctor; for a patient, a ward can be empty, so instead of blocking, it is cleaned up.
- Line 82 saveQuietly rewrites patients.txt. Since wards are not saved to file, the ward change stays only in RAM.

**Step 3: Main.java:129** — `Patient removed.` printed → menu. If the ID does not exist, removed = false, the ward loop does not run, there is no save, and `Patient not found.` is printed.

## Option 10 — Update Patient

Suppose the user pressed `10`, ID `P01`, new name `Karim Uddin`, new age `41`, new illness `Flu`.

**Step 1: Main.java:132-142** — four inputs (age with `readInt`), line 140 calls `hospital.updatePatient(...)`, and the message is based on the boolean.

**Step 2: Hospital.java:87-97**

```java
Patient patient = searchPatient(id);   // 88
if (patient == null) { return false; } // 89-91
patient.setName(name);                 // 92
patient.setAge(age);                   // 93
patient.setIllness(illness);           // 94
saveQuietly();                         // 95
return true;                           // 96
```

- Search finds a reference to the actual object, and the three setters (Patient.java:63, 74, 85) change the fields with validation. If age 0 or a negative age is entered, Patient.java:75-76 throws an exception → `Error: Age must be positive.` However, there is the same partial-update trap as in Option 5: if setName has happened and then setAge fails, the name has changed but nothing was saved.
- **The category cannot be changed:** making a Regular patient Emergency, or changing the level, is not in this option, because an object's class does not change after it is created — to change the category, the patient has to be removed and added again. If this is asked in the viva, that is the answer.
- It saves and returns `true` → Main.java:141 `Patient updated.` If the ID does not exist, `Patient not found.`


## Option 11 — Create Ward

Suppose the user pressed `11`, ward number `102`, supervising doctor ID `D01`.

**Step 1: Main.java:144-150** — the ward number is taken with `readInt` and the doctor ID with `nextLine`, and line 148 calls `hospital.createWard(102, "D01")`.

**Step 2: Hospital.java:108-117 — two checks, then creation**

```java
public void createWard(int wardNumber, String doctorId) {       // 108
    if (findWard(wardNumber) != null) {                          // 109
        throw new IllegalArgumentException("Ward " + wardNumber + " already exists."); // 110
    }
    Doctor doc = searchDoctor(doctorId);                         // 112
    if (doc == null) {                                           // 113
        throw new IllegalArgumentException("Doctor not found with ID: " + doctorId); // 114
    }
    wards.add(new Ward(wardNumber, doc));                        // 116
}
```

- Line 109: `findWard(102)` (Hospital.java:119-126) loops over the ward list to see whether 102 already exists. If it does, there is an error and the ward is not created. (If 101 is entered, this is the error that appears.)
- Line 112: the actual Doctor object is searched for by doctor ID. If a wrong ID such as D99 is entered, doc = null → line 114 error. Note: the ward stores not the doctor's ID but **the Doctor object itself** — so if the doctor's name is updated later, the ward print also shows the new name, because it is the same object.
- Line 116: `new Ward(102, doc)` → the Ward constructor (Ward.java:11-20) checks again whether the ward number is positive (if 0 or a negative number is entered, the error happens here: `Ward number must be positive.`) and whether the doctor is null, then the ward is created with an empty admitted list and added to Hospital's ward list.

**Step 3: Main.java:149** — `Ward created.` printed → menu. **There is no save** — the ward is only in RAM, so after a restart this ward will not exist.

## Option 12 — View All Wards

The user pressed `12`. Main.java:152-154 → `hospital.displayAllWards()` (Hospital.java:154-162).

If the ward list is empty, lines 155-157 print `No wards created.` and return. Otherwise, lines 159-161 loop and print each ward — from `toString()` (Ward.java:77-80), lines like these appear:

```
Ward 101 | Doctor: Rahman | Occupancy: 1/10
Ward 102 | Doctor: Rahman | Occupancy: 0/10
```

Occupancy is the size of the admitted list, and the `/10` beside it is `MAX_CAPACITY`. The same doctor can run two wards — that is visible right here. There is no save.

## Option 13 — Admit Patient to Ward

Suppose the user pressed `13`, ward number `102`, patient ID `P01`. This option has the most checks — three kinds of rules in three places.

**Step 1: Main.java:156-162** — takes the ward number and patient ID, and line 160 calls `hospital.admitPatientToWard(102, "P01")`.

**Step 2: Hospital.java:128-143 — the hospital-level checks**

```java
Ward w = findWard(wardNumber);              // 129
if (w == null) { throw ... "Ward not found: " + wardNumber; }        // 130-132
Patient p = searchPatient(patientId);       // 133
if (p == null) { throw ... "Patient not found with ID: " + patientId; } // 134-136
for (Ward ward : wards) {                   // 137
    if (ward.findPatientById(patientId) != null) {                    // 138
        throw new IllegalStateException(
            "Patient already admitted in Ward " + ward.getWardNumber() + "."); // 139-140
    }
}
w.admitPatient(p);                          // 143
```

1. Whether the ward exists (102 exists, fine). If not, an error.
2. Whether the patient exists (P01 exists). If not, an error.
3. **All wards are looped over** to see whether the patient is already admitted anywhere. P01 is nowhere, so it passes. But if P02 were entered, since that patient is in Ward 101, this error would appear: `Patient already admitted in Ward 101.` — one patient cannot be in two wards at the same time. This rule is in Hospital, because one ward does not itself know about other wards.

**Step 3: Ward.java:23-31 — the ward-level checks**

```java
public void admitPatient(Patient patient) {              // 23
    if (admittedPatients.size() >= MAX_CAPACITY) {       // 24
        throw new IllegalStateException("Ward " + wardNumber + " is full."); // 25
    }
    if (findPatientById(patient.getPatientId()) != null) { // 27
        throw new IllegalStateException("Patient already admitted in this ward."); // 28
    }
    admittedPatients.add(patient);                       // 30
}
```

- The capacity check: if the ward already has 10 people, the error is `Ward 102 is full.` This rule is inside the Ward class, so even if admit is called from somewhere other than the menu, the capacity cannot be broken.
- The duplicate check for the same ward is actually no longer needed after the cross-ward check in Step 2, yet Ward keeps it for its own protection — even if the Ward class is used on its own, it protects its own rules itself.
- If everything passes, line 30 adds the patient to the ward's list. Here too, a reference to the actual Patient object goes in, not a copy.

**Step 4: Main.java:161** — `Patient admitted.` printed → menu. There is no save (the ward is in RAM).

## Option 14 — Discharge Patient from Ward

Suppose the user pressed `14`, ward `101`, patient `P02`.

**Step 1: Main.java:164-170** — takes the ward number and patient ID, line 168 calls `hospital.dischargePatientFromWard(101, "P02")`, and the boolean return is stored in `discharged`.

**Step 2: Hospital.java:146-152** — searches for the ward with `findWard(101)`; if the ward does not exist, line 149 throws an exception → `Error: Ward not found: ...` If it exists, line 151 `return w.dischargePatient(patientId);` — it hands the work to the ward itself.

**Step 3: Ward.java:33-42** — loops over the admitted list with an index; if P02 is found, it removes the patient and returns `true`, otherwise it returns `false`.

**Step 4: Main.java:169** — if true, `Patient discharged.`; if false, `Patient not found in this ward.`

Note: discharge means only leaving the ward — the patient record stays in the hospital, the patient can be found in options 7/8, and can be admitted to another ward again. To delete the record, use Option 9. There is no save.

## Option 15 — View Patients in Ward

Suppose the user pressed `15`, ward number `101`.

**Step 1: Main.java:172-184** — in this one option, Main itself does a little more work:

```java
int viewWard = readInt(sc, "Ward Number: ");        // 173
Ward ward = hospital.findWard(viewWard);            // 174
if (ward == null) {                                 // 175
    System.out.println("Ward not found.");          // 176
} else if (ward.getAdmittedPatients().isEmpty()) {   // 177
    System.out.println("No patients admitted in this ward."); // 178
} else {                                            // 179
    for (Patient admitted : ward.getAdmittedPatients()) { // 180
        System.out.println(admitted);               // 181
    }
}
```

**Step 2:** `hospital.findWard(101)` (Hospital.java:119-126) returns the ward object. Main then goes through the ward's admitted list and prints each patient — in the print, the polymorphic display runs again, so the Emergency patient's line appears with the level included.

Three possible outputs: if the ward does not exist, `Ward not found.`; if the ward exists but is empty, `No patients admitted in this ward.`; otherwise, the list of patients.

Honestly speaking, this is a weak point in the design: in the other options Main only calls Hospital, but here Main directly holds a Ward object and goes through its list. If Hospital had a method like `displayWardPatients(wardNumber)`, the pattern would be completely uniform. If the teacher catches this in the viva, it can be admitted and explained how it could be fixed.

## Option 16 — Search Patients by Illness

Suppose the user pressed `16` and entered illness `fever` (lowercase).

**Step 1: Main.java:186-189** — takes the illness and calls `hospital.searchPatientsByIllness("fever")`. There is no return value; the printing happens inside Hospital.

**Step 2: Hospital.java:165-176**

```java
boolean found = false;                                   // 166
for (Patient p : patientRepo.getAll()) {                 // 167
    if (p.getIllness().equalsIgnoreCase(illness.trim())) { // 168
        System.out.println(p);                           // 169
        found = true;                                    // 170
    }
}
if (!found) {                                            // 173
    System.out.println("No patients found with illness: " + illness); // 174
}
```

- All patients are looped over and the illness is matched with `equalsIgnoreCase`, so even if `fever` is entered, Karim's `Fever` matches. If there are spaces on both sides of the input, `trim()` cuts them off.
- This is an **exact match**: entering `Fev` or `Fever and cold` will not match; there is no partial search here.
- If multiple patients have the same illness, all of them are printed — unlike searchById, it does not stop at the first one, it goes through the whole list. The `found` flag shows whether even one matched; if none matched, the message on line 174 appears.
- The print is polymorphic, and there is no save.

## Option 17 — View Emergency Patients

The user pressed `17`. There is no input.

**Step 1: Main.java:191-193** — calls `hospital.displayEmergencyPatients()`.

**Step 2: Hospital.java:178-189**

```java
boolean found = false;                              // 179
for (Patient p : patientRepo.getAll()) {            // 180
    if (p instanceof EmergencyPatient) {            // 181
        System.out.println(p);                      // 182
        found = true;                               // 183
    }
}
if (!found) {                                       // 186
    System.out.println("No emergency patients found."); // 187
}
```

- In the list, everyone is held as a `Patient` reference, so to know who is Emergency, the actual type is checked with `instanceof`. P02 and P03 (added in Option 6) will be printed, P01 will not.
- Here `instanceof` is only for **filtering**; the printing work is done by the polymorphic display. Viva trap: "If you use instanceof, have you not lost the benefit of polymorphism?" — the answer: there is no if-else for display/priority; the type only needs to be known for choosing which ones to show, and that is where instanceof is used.
- If there is no emergency patient, the message on line 187 appears. There is no save.

## Option 18 — Save & Exit

The user pressed `18`.

**Step 1: Main.java:195-198**

```java
case 18:                          // 195
    hospital.saveAllData();       // 196
    System.out.println("Data saved. Exiting..."); // 197
    break;                        // 198
```

**Step 2: Hospital.java:192-195** — `saveAllData()` rewrites both files: one line per doctor in doctors.txt, one line per patient (with prefix) in patients.txt. In fact, every add/remove/update has already saved through saveQuietly, so this final save is mainly a confirmation — yet it is kept so that the state at the moment of exit is what is in the file.

**Step 3: the loop ends** — after the break, the while condition `choice != 18` becomes false, it exits the loop, Main.java:207 `sc.close()` closes the Scanner, main ends, and the program closes.

**If there is an error:** saveAllData can throw an `IOException`, which goes to the catch at Main.java:203 and prints `Error: ...` — but the loop still ends and the program still closes, because the choice is then 18. That is, even if writing the file fails, the program does not get stuck; however, if the earlier saveQuietly calls succeeded, the data is in the file anyway.

On restart, following the startup flow, doctors/patients come back and wards do not — in the demo, to show persistence, after exit just run it again and show options 2 and 7.

---

## Error Flow — Everything in One Place

Whichever option an exception occurs in, the path is the same: from where it was thrown, straight to the catch at Main.java:203-205 → `Error: <message>` printed → the menu again. The methods in between stop halfway, but the data usually does not change halfway, because the checks happen before the change: the duplicate ID check before add, the capacity check before admit, the supervising-doctor check before remove. Remember two exceptions:

1. **Partial update:** in an update, if the first setter succeeds and the second fails, RAM changes but nothing is saved (options 5 and 10).
2. **Input taken beforehand:** in an update/search, even if the ID does not exist, the remaining inputs have already been taken, and then "not found" appears (options 5, the wrong type in 6, and 10).

## Viva Demo Order

Showing it in this order covers every concept at once:

1. Option 1: add a doctor (D01, Rahman, Cardiology) — constructor validation, repository, save.
2. Option 6: Regular patient (P01, Karim, 40, Fever), then 6 again: Emergency (P02, Sadia, 30, Chest Pain, level 4).
3. Option 7: the two different displays/priorities — dynamic dispatch.
4. Option 11: ward 101, doctor D01. Option 13: admit P02. Option 15: the ward's patient. Option 12: occupancy 1/10.
5. In Option 4, try to remove D01 and show the error — the supervising doctor trap.
6. Option 16: search illness `fever`. Option 17: the emergency list.
7. Option 18: exit → run again → show persistence with options 2/7, and honestly state with Option 12 that wards do not persist.
