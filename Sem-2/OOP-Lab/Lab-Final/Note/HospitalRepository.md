# HospitalRepository.java — function-by-function explanation

One generic class handles add/remove/search/display for both Doctor and Patient records. Hospital has two objects: `HospitalRepository<Doctor>` and `HospitalRepository<Patient>` (Hospital.java:14–15).

## Class declaration (4–9)

| Line | Code | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 4 | `HospitalRepository<T extends Identifiable> implements Searchable<T>` | `T` = a type to be decided later. With the `extends Identifiable` bound, the compiler knows every T has `getId()`. Without the bound, the `getId()` calls on lines 12/20/31 would be compile errors, because the compiler knows nothing about a plain T. `implements Searchable<T>` is the promise to provide searchById. | Without the bound, an `Object` list with casts would work, but a wrong type getting in would cause a runtime ClassCastException, and the casting code would grow. Generics catch the mistake at compile time. |
| 5 | `private List<T> items` | Declared with the interface type `List`, ArrayList inside. To switch to LinkedList later, only the constructor changes. Private: the list cannot be changed directly from outside, so the duplicate check cannot be bypassed. | Writing `ArrayList<T>` directly would also work, but `List` is good practice — the implementation stays hidden. |
| 7–8 | `items = new ArrayList<>()` in the constructor | Without it items is null and the first add throws NullPointerException. The diamond `<>`: the type is understood from the left side, so it does not need to be written again. | Initializing at the field would also work. |

## `add(T item)` (11–16)

- Line 12: before adding, `searchById(item.getId())` — reuses its own search method. A non-null result means the same ID already exists.
- Line 13: on a duplicate, `IllegalArgumentException` with the ID in the message. Without it, two records could share one ID, search returning one of them would be uncertain, and update/remove could hit the wrong one. The unique-ID requirement is enforced here — in one place for both Doctor and Patient.
- Line 15: added only after the check passes. Reversing the order would let the duplicate in.
- Call flow: Main option 1/6 → Hospital.addDoctor/addPatient → add here → on success Hospital saves the file. If the exception is thrown, no save happens and Main's catch shows the message.

## `remove(String id)` (18–26)

- Index loop (19): removal needs the position. Removing inside a for-each loop throws ConcurrentModificationException — a trap.
- Line 20: `items.get(i).getId().equalsIgnoreCase(id)` — whatever T is, the Identifiable bound guarantees getId(). Case-insensitive, so "d1" also removes D1.
- Lines 21–22: remove and immediately `return true` — the list has changed, and continuing the loop would shift the index.
- Line 25: if not found, `false`; Hospital uses this boolean to decide whether to save and what message Main shows.

## `searchById(String id)` (28–36)

- `@Override` (28): a method from the Searchable interface — a spelling mistake is caught by the compiler instead of silently becoming a new method.
- For-each (30): read-only, no index needed.
- Lines 31–32: on a match, return the object; at the end, line 35 returns `null`.
- Linear search: checking one by one, O(n). With few records it is enough; a HashMap would be faster but would not keep order and would complicate the code — the simple approach from class is this one.
- This one method is used everywhere: the duplicate check in add, Hospital's search/update.

## `displayAll()` (38–46)

- Lines 39–41: if empty, print "No records found." and return. Without it, a blank screen would leave the user wondering whether the program hung.
- Lines 43–44: print each item; `System.out.println(item)` calls the object's `toString()` — doctor details for a Doctor, regular/emergency display by subclass for a Patient. The repository does not know what is inside, yet prints correctly — the benefit of polymorphism.

## `count / getAll / setAll` (48–58)

- `count`: the list size; there is no separate counter field, so the value can never disagree.
- `getAll` (52–54): returns the actual list. Hospital uses it for file saving (Hospital.java:193–194) and the illness/emergency report loops (167, 180). Warning: changing this list from outside would bypass the duplicate check; here it is only read, so it is kept simple.
- `setAll` (56–58): installs the loaded list (Hospital.java:199, 202). Installed directly instead of one `add` at a time, because records from the file are taken as already valid. Trap: if the file contains duplicate IDs, setAll will not stop them — loading through add would, but then one duplicate would halt the whole load.

```mermaid
flowchart TD
    subgraph Main["Main"]
        A["1. Main → Hospital: addDoctor / addPatient"]
        E["5. Yes: exception to Main's catch, error message"]
        H["7. Back to menu"]
    end
    subgraph Hospital["Hospital"]
        B["2. Hospital → HospitalRepository: add(item)"]
        G["6. Hospital → FileStorage: saveRecords(getAll())"]
    end
    subgraph Repo["HospitalRepository"]
        C["3. Inside itself: searchById(item.getId())"]
        D{"4. Duplicate ID?"}
        F["5. No, inside itself: items.add(item)"]
    end
    A --> B --> C
    C -->|"self-call"| C
    C --> D
    D -- "yes" --> E --> H
    D -- "no" --> F --> G --> H
```

## Concrete trace — which call goes from which file to where

Suppose doctorRepo already has D1 (Rahman); now D2 is added, then search/remove — the same code runs in patientRepo too, only the actual `getId()` line changes (Doctor: `Doctor.java:22`, Patient: `Patient.java:51`).

### Trace 1: Add (menu 1, D2, Karim, Surgery)
`Main.java:63` `new Doctor("D2","Karim","Surgery")` is created and passed to `hospital.addDoctor(...)` → `Hospital.java:32–33` `doctorRepo.add(doctor)` → this file's line 11 `add`: line 12 `searchById(item.getId())` — first `item.getId()` means `"D2"` from `Doctor.java:22`, then its own line 29 `searchById` loop compares against D1's `getId()`, no match, so `null` → line 15 `items.add(item)`. Back at `Hospital.java:34` `saveQuietly()` saves the file, `Main.java:64` `Doctor added.`. Trying to add D1 again matches at line 12, line 13 throws, the list does not change, no save happens, and `Main.java:203` catch shows `Error: Duplicate ID found: D1`.

### Trace 2: Search (menu 3, ID d1 — lowercase)
`Main.java:73` → `Hospital.java:62–63` `doctorRepo.searchById("d1")` → this file's line 29: in the loop, line 31 `item.getId().equalsIgnoreCase("d1")` matches D1's ID `"D1"` ignoring case, line 32 returns that very object (not a copy — so when update changes it through a setter, the object in the list changes) → through `Hospital.java:63` into `d` at `Main.java:73`, and the print at line 74 calls `Doctor.toString()`. If the whole loop finds nothing, line 35 returns `null` and Main prints `Doctor not found.`.

### Trace 3: Remove, display, setAll on load
- Remove (menu 4, D1): `Main.java:79` → `Hospital.java:37`, past the ward-supervision check, line 44 `doctorRepo.remove("D1")` → this file's line 18: in the index loop, when `getId()` matches at line 20, line 21 `items.remove(i)` and `true` returns → Hospital lines 45–46 save → Main line 80 `Doctor removed.`. If not found, line 25 `false`, no save, `Doctor not found.`.
- Display (menu 2): `Main.java:68` → `Hospital.java:66–67` `doctorRepo.displayAll()` → this file's line 38: if empty, line 40 `No records found.`; otherwise lines 43–44 print each item with `println(item)`, meaning Doctor's/Patient's own `toString()` — the repository does not know what is being printed, and that is the benefit of polymorphism.
- Load: `Hospital.java:198–199` passes the `List<Doctor>` from storage straight to `doctorRepo.setAll(doctors)` → this file's lines 56–57 replace the old empty list with that list; the duplicate check does not run here, so a duplicate in the file would get in — a known limitation. In the other direction, when saving, `Hospital.java:193` `doctorRepo.getAll()` (lines 52–53) hands the actual list to storage for reading.

## Viva summary

- If asked to add a Nurse record: make the Nurse class implement Identifiable and create `HospitalRepository<Nurse>`, and add/remove/search are ready — the repository code does not change. That is the main point of generics.
- If `T extends Identifiable` is removed: the getId() calls will not compile.
- Writing separate DoctorRepository/PatientRepository classes would duplicate the same logic twice, with the risk of fixing a bug in one place and missing the other.
