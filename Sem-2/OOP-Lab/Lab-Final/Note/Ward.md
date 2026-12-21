# Ward.java — function-by-function explanation

Ward's job: hold one ward's number, one supervising doctor, and at most 10 admitted patients; enforce the capacity and duplicate-admission rules inside itself.

## Class-level items (line 4–9)

| Line | Code | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 5 | `public static final int MAX_CAPACITY = 10;` | Capacity is a constant in one place. `static` = one value for all Ward objects, usable as `Ward.MAX_CAPACITY` without creating an object; `final` = cannot be changed at runtime. Without it, the number 10 would be scattered across admit/toString, and changing one place while forgetting another would be a risk. | Taking capacity as a constructor parameter would allow a different capacity per ward — the requirement is 10 for everyone, so that would be extra. Trap: `static` does not mean 10 in total across all wards; the limit is 10 per ward. |
| 7–9 | private `wardNumber`, `supervisingDoctor`, `admittedPatients` | Encapsulation: cannot be changed directly from outside, must go through methods. Holding a Doctor object = association (the doctor exists without the ward, one doctor can supervise many wards). The patient list = aggregation (a patient stays registered in the hospital even after discharge). | Storing only the doctor's ID would need a repository search every time the name is shown. Holding the object reference gives the name directly in `toString`. |

## Constructor `Ward(int, Doctor)` (11–21)

| Line | What happens | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 12–13 | wardNumber ≤ 0 throws `IllegalArgumentException` | Stops a ward with an invalid number from being created at all. Without it, ward 0 or -5 would be created, causing confusion later when searching. | Checking in the menu would work, but then `new Ward(-1,...)` from somewhere else would not be stopped. Keeping the rule inside the object is stronger. |
| 15–16 | supervisingDoctor null throws an exception | Requirement: every ward must have exactly one supervising doctor. Without it, `supervisingDoctor.getName()` in `toString` would throw NullPointerException later. | Setting the doctor later through a setter would work, but in between there would be a ward without a doctor — breaking the requirement. |
| 18–19 | The two parameters are stored in the fields; `this.` marks the field | Parameter and field have the same name; without `this.` the parameter would assign to itself and the field would stay null/0. | A different parameter name (`int no`) would remove the need for `this.`, but using the same name is Java convention and easier to read. |
| 20 | `admittedPatients = new ArrayList<>()` | Creates the empty list. Without it the field stays null and the first `admitPatient` throws NullPointerException. | It could be initialized at the field declaration; keeping it in the constructor shows all object setup in one place. |

Call flow: Main option 11 → `Hospital.createWard` (Hospital.java:108) checks for a duplicate ward number and whether the doctor exists → line 116 `new Ward(wardNumber, doc)` → this constructor. So Ward only checks its own rules; Hospital checks the hospital-level rules.

## `admitPatient(Patient)` (23–31)

| Line | What happens | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 24–25 | size ≥ 10 throws `IllegalStateException` "Ward is full" | The capacity requirement. Greater-or-equal is used: even if size somehow went past 10 it would still be blocked; with only double-equals, reaching 11 would no longer be caught. The exception type is IllegalState because the argument is fine — the ward's state (full) is the problem. | `return false` would let the caller forget to check; the exception is caught in Main and shown as a message. |
| 27–28 | `findPatientById(patient.getPatientId()) != null` throws a duplicate exception | The same patient cannot enter one ward twice. It reuses its own `findPatientById` — the search logic is not written in two places. | Writing the loop again would be duplication. Trap: Ward does not know whether the patient is already admitted to another ward — Hospital.java:137–141 checks that, because all wards are with Hospital. |
| 30 | `admittedPatients.add(patient)` | Added to the list only after both checks pass. Adding before the checks would let a patient into a full ward. | — |

```mermaid
flowchart TD
    A["Main option 13: ward no + patient ID"] --> B["Hospital.admitPatientToWard: ward exists? patient exists? admitted to another ward?"]
    B -->|all OK| C["Ward.admitPatient"]
    C --> D{"size >= 10?"}
    D -->|yes| E["IllegalStateException: Ward is full"]
    D -->|no| F{"findPatientById != null?"}
    F -->|yes| G["IllegalStateException: already admitted"]
    F -->|no| H["add to list"]
    E --> I["Main catch: Error message"]
    G --> I
```

## `dischargePatient(String)` (33–42)

- Line 34: `for` loop with an index. The index is needed because removing needs the position.
- Line 35: `get(i)` takes out the patient so the ID can be compared.
- Line 36: `equalsIgnoreCase` — IDs "p1" and "P1" count as the same. Double-equals would compare String references, and could return false even when the values match — a classic trap.
- Line 37–38: when found, `remove(i)` and immediately `return true`. Without the return the loop would continue, and since the list changed, the shifted index could skip the next patient or cause an error.
- Line 41: after the whole loop, if not found, `false`. The caller (Hospital/Main) uses this boolean to decide the "discharged / not found" message. False instead of an exception, because the patient not being there is a normal event, not an error.
- Alternative: removing inside a for-each loop would throw ConcurrentModificationException — the list cannot change while it is being traversed. That is why the index loop is used.
- Another call: when a patient is removed, Hospital.java:80 runs `dischargePatient(id)` on every ward, so a deleted patient does not stay in a ward.

## `findPatientById(String)` (44–51)

- For-each loop (45): no removal here, only searching, so no index is needed and for-each is simpler.
- Line 46–47: as soon as the ID matches, that Patient object is returned. If nothing matches, line 50 returns `null` after the loop.
- Used in two places: the duplicate check in admit (27) and Hospital's other-ward check (Hospital.java:138). Search logic in one place.
- Trap: returning null means the caller must null-check; a call like `.getName()` without checking throws NullPointerException. Both callers check.
- Alternative: returning `Optional<Patient>` — not taught in class, extra complexity.

## `setSupervisingDoctor` (61–66) and the other accessors

- The setter also has a null check (62–63): if the constructor made the doctor mandatory but the setter allowed null, the rule would be meaningless. The menu does not call it right now, but this is the valid path for changing a ward's doctor.
- `getAdmittedPatients` (68–70) returns the actual list directly — Main option 15 prints admitted patients with it. Warning: if outside code added/removed through this list, the capacity check would be bypassed. Returning a copy would be safer, but then the list Main sees and the real list would differ; in this project it is only read, so it is kept simple. Say this if asked in the viva.
- `getCurrentOccupancy` (72–74): occupancy is computed from the list size instead of a separate field — with a separate counter, forgetting to update it on admit/discharge would make the value wrong. One source of truth.

## `toString()` (76–80)

- `@Override`: replaces Object's toString with its own. Printing a Ward object (Hospital.displayAllWards) shows this text.
- Line 78: `supervisingDoctor.getName()` — the benefit of holding the doctor object; since the constructor blocks null, there is no NullPointerException risk here.
- Line 79: occupancy as `admittedPatients.size()` with `/MAX_CAPACITY` — shown as "3/10".

## Ward occupancy — state diagram

Why stateDiagram-v2: a ward's state changes only through occupancy — empty, partial, full; which transition throws an exception is clear in a state diagram.

```mermaid
stateDiagram-v2
    [*] --> Empty : menu 11 createWard, occupancy 0/10
    Empty --> Partial : admitPatient, occupancy 1-9
    Partial --> Partial : admit / discharge, occupancy stays within 1-9
    Partial --> Full : admitPatient, occupancy 10/10
    Full --> Partial : dischargePatient, occupancy 9
    Partial --> Empty : discharge, occupancy 0
    Full --> Full : admit attempt throws IllegalStateException ward is full
    Empty --> Empty : discharge attempt returns false, nobody there
    note right of Full
        MAX_CAPACITY = 10, static final.
        Capacity check is inside Ward, not in the menu.
    end note
```

## Concrete trace — which call goes from which file to where

### Trace 1: Creating a ward (menu 11, Ward 101, doctor D1)
`Main.java:148` `hospital.createWard(101,"D1")` → `Hospital.java:108` `createWard`: line 109 `findWard(101)` (loop at line 119) checks whether it already exists, line 112 `searchDoctor("D1")` → the D1 object from `HospitalRepository.java:29`; if not found, line 114 throws → Main catch. If found, line 116 `wards.add(new Ward(101, doc))` — this enters this file's line 11 constructor: line 12 ward number check, 15 doctor null check, 18–20 fields and the empty admitted list. Not a copy of the doctor — the reference to the same object in the repository is stored, so if the doctor is updated later, the ward shows the new name too. Finally `Main.java:149` `Ward created.`. Wards are not saved to a file, so after a restart the ward is gone.

### Trace 2: Admit (menu 13, Ward 101, patient P2)
`Main.java:160` `hospital.admitPatientToWard(101,"P2")` → `Hospital.java:128`: line 129 `findWard(101)`, line 133 `searchPatient("P2")` → the P2 object from the repository, lines 137–142 run `ward.findPatientById("P2")` on every ward (this file's line 44 loop, matching each admitted patient's `getPatientId()`) — if the patient is in another ward, it throws here. Then line 143 `w.admitPatient(p)` → this file's line 23: line 24 capacity-10 check, line 27 duplicate check in its own ward (again `findPatientById`), line 30 add to the list — the patient object's reference, not a copy. Back at `Main.java:161` `Patient admitted.`.

### Trace 3: Viewing, discharge, patient removal
- Menu 15 (Ward 101): `Main.java:174` `hospital.findWard(101)` → line 177 `ward.getAdmittedPatients()` (this file's line 68) → lines 180–181 print each patient, meaning `Patient.toString()` → display according to the subclass. Here Main holds the Ward directly instead of going through Hospital.
- Menu 12: `Main.java:153` → `Hospital.java:154` loop prints `println(w)` → this file's line 77 `toString()`: line 78 `supervisingDoctor.getName()` (`Doctor.java:30`), line 79 occupancy/10. Printed like `Ward 101 | Doctor: Rahman | Occupancy: 1/10`.
- Menu 14 (101, P2): `Main.java:168` → `Hospital.java:146–151` finds the ward and calls `w.dischargePatient("P2")` → this file's line 33 loop; if the ID matches at line 36, line 37 removes it and `true` returns to Main line 169 `Patient discharged.`; if not matched, `false` and `Patient not found in this ward.`. The patient record is not deleted, only removed from the ward.
- Menu 9 (remove P2): `Hospital.java:76` — if removal from the repository succeeds, lines 79–81 run `w.dischargePatient(id)` on every ward to remove the patient from wards too, then save — otherwise the deleted patient would stay in a ward list.

## Viva summary

- If asked to make capacity 15: change only the 10 on line 5 to 15; both admit and toString use the constant.
- If asked to persist wards: the ward number + doctor ID + admitted patient IDs would have to be written to a file, and on load the doctors/patients would load first and the references be matched — not done because it is not in the requirement.
- Why one patient cannot enter two wards: Ward only knows its own list, so Hospital checks across all wards.
