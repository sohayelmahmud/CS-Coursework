# Main.java — menu and input layer

`Main` has three jobs: showing the menu, taking the user's input, and deciding with a switch which operation will run. **There are no hospital rules here** — duplicate, capacity, and validation are all in [[Hospital]] and the entity classes. The reason for this split: if a GUI is built, only this file will change; the buttons will call the same Hospital methods.

```mermaid
flowchart TD
    subgraph User["User"]
        A["1. User → Main: option number + input"]
        H["8. Main → User: show message / error"]
    end
    subgraph Main["Main"]
        B["2. Inside itself: read a number safely with readInt()"]
        C["3. Main → Hospital: call operation method"]
        I["9. Menu again"]
    end
    subgraph Hospital["Hospital"]
        D["4. Hospital → Repository / Ward: rule check + data change"]
        F["6. Hospital → FileStorage: saveQuietly() — if changed"]
        G["7. Hospital → Main: return true/false/object/exception"]
    end
    subgraph RepoWard["Repository / Ward"]
        E["5. Repository / Ward → Hospital: return result / exception"]
    end
    A --> B
    B -->|"self-call"| B
    B --> C --> D --> E --> F --> G --> H --> I
```

## readInt() (7–17)

The only route for reading a number. It reads the whole line and converts it to a number with `Integer.parseInt`; if a letter is given, it catches `NumberFormatException` and asks again. The only way out of the `while(true)` loop is the `return` after a successful parse.

- **Why not `sc.nextInt()`:** `nextInt()` crashes if it gets a letter, and the newline after the number stays in the buffer — the next `nextLine()` reads that empty newline itself, so the name/illness becomes empty. This is Java Scanner's most well-known trap. Reading line by line, neither problem exists.
- **Alternative:** a separate try-catch in each place — the same code in seven places. Keeping it in one helper method means the menu choice, patient type, age, emergency level, and ward number are all equally safe.
- **Trap:** without `trim()`, giving " 5 " would make the parse fail. And giving a huge number (outside the int range) will also produce a NumberFormatException and ask again — not a crash.

## main() — startup (20–29)

The Scanner and Hospital are created, then `loadAllData()` is called inside a try-catch. Even if the load fails, the program does not stop; it shows a message and goes to the menu with empty data.

- **If load were not called:** every time, the program would start with an empty hospital, and the records saved in the file would never come back — the whole purpose of persistence would fail.
- **Trap:** if the file does not exist, load does not throw an exception; it returns an empty list (the storage class handles it). That is why "Data loaded successfully" shows even on the first run.

## Menu loop (31–53)

It starts with `choice = 0` so that it enters the loop; the condition is `choice != 18` — 18 means exit. Each time it prints the menu, takes the choice with `readInt`, and then the whole switch sits inside a try-catch (55–205).

- **Why the try-catch is outside the switch:** if an exception occurs in any case (duplicate ID, ward full, invalid age), the catch handles it and prints `Error: message`, and the loop turns back to the menu again. The program does not die on one wrong input — in a demo/viva, this is what saves you.
- **Alternative:** a separate catch in each case — needlessly long, and if even one is missed, it crashes.
- **Trap:** without the `default` case, giving 99 would do nothing and the menu would silently come back — the user would not understand that something was wrong.

## Flow by case

### Doctor: case 1–5
- **1 Add:** reads ID/name/specialization, builds `new Doctor(...)`, and sends it directly to `hospital.addDoctor(...)`. Validation is in the Doctor constructor — if an empty name is given, the object is not even created, the exception goes to the catch, and "Doctor added" is not printed. Because the message comes **after** the call, it is printed only if it succeeds.
- **2 View / 3 Search:** in search, the ternary `d != null ? d : "Doctor not found."` — printing an object means `toString()`. Without the null check, "null" would be printed and the user would not understand.
- **4 Remove / 5 Update:** Hospital returns `true/false`, and Main only chooses the message accordingly. In update, it reads the new name/specialization beforehand — even if the doctor does not exist, it will ask for input; this is a small UX flaw. It could have searched first and then taken input, but then Main would have had to call Hospital twice. If asked in the viva, say it exactly this way.

### Patient: case 6–10
- **6 Add** is the most important case. First the type (1 Regular / 2 Emergency), then the general information, and it asks for the level only if it is Emergency. Depending on the type, `new RegularPatient(...)` or `new EmergencyPatient(...)` — **which class's object will be created is decided at runtime by the user's input**, and both go to `addPatient(Patient)`. This is a living example of polymorphism.
- **Trap:** if type 3 is given, it prints "Invalid patient type" and `break`s — but notice, by then the ID/name/age/illness have already been read. Another trap: if level 6 is given, the EmergencyPatient constructor throws an exception and the patient is not added.
- **7 View:** in the same loop, Regular and Emergency show different displays — Main does not know who is which; the overridden method decides itself. The best place to show dynamic dispatch in a demo.
- **8/9/10** follow the same pattern as doctor: a null check in search, a boolean message in remove/update.

### Ward: case 11–15
- **11 Create:** the ward number with `readInt`, the doctor ID read as a line, then `createWard`. If the doctor does not exist / it is a duplicate ward, an exception message.
- **12 View:** the ward list with occupancy.
- **13 Admit / 14 Discharge:** it only sends the number and ID; all checks are in Hospital/Ward. In discharge, the boolean gives "discharged" versus "not found in this ward" — but if the ward itself does not exist, it is an exception; two different paths. This difference can be caught in the viva: the ward not existing = wrong input (exception), the patient not being in the ward = a normal result (false).
- **15 View patients in ward:** the only case where Main directly holds a Ward object (`hospital.findWard(...)`) and runs the loop itself. Three states: no ward / ward empty / patient list. The alternative was a `displayWardPatients()` method in Hospital — that would have been cleaner; the current one works, but the "no logic in Main" claim is a little weak here. Knowing the honest truth means you will not get stuck in the viva.

### Report and exit: case 16–18
- **16 Illness search / 17 Emergency list:** Main has no job besides sending the input; the printing is inside Hospital.
- **18 Save & Exit:** it calls `saveAllData()` again — even though it was saved on every change. This is a final safety net: if some save failed, it tries again at exit. Then the loop condition `choice != 18` becomes false, it exits, and `sc.close()` runs.
- **Trap:** if a save exception occurs at exit, the catch will handle it and print the error, but choice is still 18 — it will exit the loop and the program will close anyway. That means even if the save fails, it will not get stuck.


## Call chain for each case, separately

| Case | Chain (Main line → where → result) |
|---|---|
| 1 Add Doctor | 57–62 input → 63 `new Doctor` (Doctor:6 validation) → `Hospital:32` addDoctor → Repository:11 duplicate check → saveQuietly→file → 64 "Doctor added.". If duplicate/empty, exception → 203 catch, 64 is not printed |
| 2 View Doctors | 68 `Hospital:66` → Repository:38 displayAll → Doctor:66 toString on each print; if empty, "No records found." |
| 3 Search Doctor | 72–73 read ID, `Hospital:62` → Repository:29 searchById → object/null → 74 ternary print or "Doctor not found." |
| 4 Remove Doctor | 78–79 ID → `Hospital:37`: if supervising, exception→203 error; otherwise Repository:18 remove → if true, save → 80 "Doctor removed." / if false, "Doctor not found." |
| 5 Update Doctor | 84–89 read ID+new information first → 90 `Hospital:51` → search, if not found false→91 "not found"; if found, Doctor setter→save→91 "Doctor updated." |
| 6 Add Patient | 95 type readInt → 96–102 ID/name/age/illness → if type 1, 105 `new RegularPatient` (Patient:99), if type 2, 107 read level, 108 `new EmergencyPatient` (Patient:127, level validation) → `Hospital:71` → Repository add → save (REGULAR/EMERGENCY line) → 113 "Patient added.". If the type is something else, 110 "Invalid patient type.", not added |
| 7 View Patients | 117 `Hospital:103` → Repository:38 → subclass display on each print (Regular:114/Emergency:154) |
| 8 Search Patient | 121–122 ID → `Hospital:99` → Repository:29 → 123 print (subclass display) or "Patient not found." |
| 9 Remove Patient | 127–128 ID → `Hospital:76`: if Repository remove is true, discharge from all wards+save → 129 "Patient removed."; if false, "Patient not found.", no save |
| 10 Update Patient | 133–139 ID+new name/age/illness → 140 `Hospital:87` → search→setter (Patient:63/74/85)→save → 141 "Patient updated." / "Patient not found." |
| 11 Create Ward | 145 ward number readInt, 146–147 doctor ID → 148 `Hospital:108`: if duplicate ward/doctor not found, exception→203 error; if fine, `new Ward` (Ward:11) → 149 "Ward created.". No file save |
| 12 View Wards | 153 `Hospital:154` → if empty, message, otherwise each Ward:77 toString (occupancy/10) |
| 13 Admit | 157 ward number, 158–159 patient ID → 160 `Hospital:128`: if ward/patient does not exist or admitted in another ward, exception; then Ward:23 capacity check+add → 161 "Patient admitted." |
| 14 Discharge | 165 ward number, 166–167 patient ID → 168 `Hospital:146`: if ward does not exist, exception→203 error; if ward exists, Ward:33 → 169 "Patient discharged." / "Patient not found in this ward." |
| 15 View Ward Patients | 173 ward number → 174 `Hospital:119` findWard returns the Ward object directly → if null, 176 "Ward not found.", if the `Ward:68` list is empty, 178 message, otherwise 180–182 loop prints each patient (subclass display). The only case where Main itself holds a Ward |
| 16 Illness Search | 187 read illness, 188 `Hospital:165` → getAll loop, print matches, if no match, the message is there itself. No return/print in Main |
| 17 Emergency List | 192 `Hospital:178` → filter with instanceof and print, or "No emergency patients found." |
| 18 Save & Exit | 196 `Hospital:192` saveAllData → both storages rewrite the whole file → 197 "Data saved. Exiting..." → loop condition false → 207 scanner close. If IOException on save, 203 catch prints the error, yet because choice is 18 the program closes |

**Concrete trace — menu 4, ID D01, but D01 is the supervising doctor of Ward 101:** 52 readInt choice 4 → 55 switch case 4 (77) → 79 `hospital.removeDoctor("D01")` → Hospital:38 ward loop → 39 ID matches, IllegalStateException → jumps out of the switch to the 203 catch → "Error: Doctor supervises Ward 101. Assign another doctor first." → the loop turns and the menu comes again. "Doctor removed." is not printed, and the file stays as it was. If not supervising, the path is: Hospital:44 Repository:18 remove → true → saveQuietly rewrites the file → return true → 80 "Doctor removed.".

## Viva questions (brief)

- **Why switch, not if-else?** With 18 fixed options, a switch is clearer to read; an if-else chain does the same job, only longer. Adding a new option means a new case + a method in Hospital.
- **If you forget `break`?** The next case would also run (fall-through) — for example, after Add, View would also run. That is why there is a break at the end of each case.
- **If a GUI is added, what will change?** Only this file: the same Hospital methods on button click. Hospital/entity/storage unchanged — proof of the separation.
- **Two users at the same time?** A console program is for one person; for multi-user, a server/database would be needed, which is outside this design.
