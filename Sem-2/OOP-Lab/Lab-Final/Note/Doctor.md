# Doctor.java — function-by-function explanation

There is only one class, with no subclass — a doctor has no category; specialization is just an attribute. The getters/setters are for encapsulation, and there is no setter for the ID so that identity cannot be changed.

## 1. Class declaration and fields (line 1–4)

```java
public class Doctor implements Identifiable {
    private String doctorId;
    private String name;
    private String specialization;
```

- **Why `implements Identifiable`:** the bound of `HospitalRepository<Doctor>` is `T extends Identifiable` — without this promise, the repository could not accept Doctor at all, and the `item.getId()` call inside would not compile.
- **Why the fields are private:** they cannot be changed directly from outside; the value has to pass the constructor/setter validation. Public fields were the alternative, but then a doctor with a blank name could also be created.
- **Why there is no subclass:** unlike Patient, the behaviour here does not change with specialization — a Cardiologist and a Surgeon have the same methods. Creating subclasses would only increase the number of classes, not the work they do. If the teacher says "make subclasses by specialization" — the answer is: if the behaviour is the same, inheritance is unnecessary; an attribute is enough.

## 2. Constructor `Doctor(...)` (line 6–19)

Who calls it: `Main` at menu 1 with `new Doctor(dId, dName, spec)`, and on file load, `Doctor.fromFileString` (line 62).

- **Line 7, 10, 13 — null/blank check:** `null` first, then `trim().isEmpty()` — reversing the order causes a NullPointerException. A name given as only spaces is also caught because of `trim()`. Without this check, a doctor with a blank ID would enter the repository and break the duplicate-check/search.
- **Throwing `IllegalArgumentException`:** an invalid doctor object is simply not created. Printing and moving on was the alternative, but then the broken data would remain in the system. The exception goes to `Main`'s catch block, shows the error message, and the menu comes back.
- **Line 16–18 — `this.x = x.trim()`:** the parameter and the field have the same name, so `this.` indicates the field; without it, the parameter would be assigned to itself and the field would stay null. Without trim, `" D1 "` and `"D1"` would look like different IDs, and the duplicate check could be bypassed.
- **Why the validation is here:** whether it is the menu or a file load, the same rules apply on every path. If it were kept in Main, a broken line from the file would enter without any check.

## 3. `displayDoctorDetails()` (line 52–54) and `toString()` (65–68)

```java
return String.format("ID: %s | Dr. %s | Specialization: %s", doctorId, name, specialization);
```

- It returns the full identity as a String in one line and does not print it itself — the caller decides whether to print it. Directly using `System.out.println` was the alternative, but then this text could not be reused anywhere else (search result, ward display).
- Because `toString()` returns this, writing `println(doctor)` brings up the details. The repository's `displayAll()` and the search print work this way — they do not need to know Doctor's fields.
- If `toString` were not overridden, what would print is an object address like `Doctor@1a2b3c` — this will definitely be asked in the viva.

## 4. `toFileString()` (line 56–58) — from object to file line

```java
return doctorId + "|" + name + "|" + specialization;
```

- Who calls it: `DoctorFileStorage.saveRecords()` for each doctor, writing it as a line into `doctors.txt`. For example, `D1|Ali|Cardiology`.
- Why the `|` separator: it usually does not appear in a name/specialization, it stands out to the eye, and it is easy to split on. With a comma, it would break as soon as a name contained a comma — the same problem as CSV. Still, if a name contains a `|`, the format will break; that is a known limitation.
- Why this method is in the Doctor class and not in the storage class: it knows its own fields best; storage only writes/reads lines. If the format changes, only this class has to change.

## 5. `fromFileString(String line)` (line 60–63) — from file line to object

```java
String[] parts = line.split("\\|");
return new Doctor(parts[0], parts[1], parts[2]);
```

- Who calls it: `DoctorFileStorage.loadRecords()` for each line. It is `static` because it is needed before the object is created, and it is called by the class name.
- The escape in `split("\\|")` is essential: `|` means OR in regex, so with only `"|"` it would split on every character — a trap.
- It directly does `new Doctor(...)` — meaning data from the file also passes through the constructor validation. If a field is blank, there is an exception and storage catches it and skips the line. No separate check is written here; it is reused.
- If a line has too few fields, `parts[2]` causes an `ArrayIndexOutOfBoundsException` — that is also caught by storage's catch block, so the program does not crash. A length check could be added here, but the result would be the same (the line is skipped), so it would be extra code.
- The difference from Patient's `fromFileString`: there is no prefix/branch here, because Doctor is a single type — there is no decision to make about which subclass to create.

## 6. The whole call flow

```mermaid
flowchart TD
    subgraph Main["Main"]
        A["1. Inside itself: new Doctor(id, name, spec) — constructor validation"]
        B["2. Main → Hospital: addDoctor(doctor)"]
        J["10. Main → Hospital: search/view doctor"]
        L["12. Back to the menu"]
    end
    subgraph Hospital["Hospital"]
        C["3. Hospital → Repository: add()"]
        D["4. Hospital → DoctorFileStorage: saveRecords()"]
        K["11. Hospital → Main: println(doctor), toString() → displayDoctorDetails()"]
    end
    subgraph Repo["Repository of Doctor"]
        C2["Inside itself: duplicate ID check using getId()"]
    end
    subgraph Storage["DoctorFileStorage"]
        E["5. DoctorFileStorage → Doctor object: toFileString()"]
        F["6. Inside itself: write the line into doctors.txt"]
    end
    subgraph Restart["After restart"]
        H["7. DoctorFileStorage → Doctor: Doctor.fromFileString(line)"]
        I["8. Doctor → DoctorFileStorage: return the new Doctor object"]
        I2["9. DoctorFileStorage → Hospital: return the list, setAll()"]
    end
    A --> B --> C --> C2
    C2 --> D --> E --> F
    F --> H --> I --> I2 --> J --> K --> L
```


## Concrete trace — which call goes from which file to where

### Trace 1: Adding a Doctor (menu 1, D1, Rahman, Cardiology)
1. `Main.java:63` `hospital.addDoctor(new Doctor("D1","Rahman","Cardiology"))` — first, `new Doctor` means the constructor at line 6 of this file: validation at line 7–15, fields set at 16–18. If any field is blank, the exception happens right here, the error is printed in the catch at `Main.java:203`, and it does not reach Hospital.
2. The object goes to `addDoctor` at `Hospital.java:32` → line 33 `doctorRepo.add(doctor)` → `add` at `HospitalRepository.java:11`: line 12 `searchById(item.getId())`, where `getId()` is line 22–24 of this file. If the ID is a duplicate, there is an exception at line 13 → Main's catch; otherwise it is added to the list at line 15.
3. Back at `Hospital.java:34` `saveQuietly()` → line 25 `saveAllData()` → line 193 `doctorStorage.saveRecords(doctorRepo.getAll())` → `DoctorFileStorage.java:18–19` calls each doctor's `toFileString()` = line 56–57 of this file, and `D1|Rahman|Cardiology` is written to `doctors.txt`. Finally, `Doctor added.` is printed at `Main.java:64`.

### Trace 2: Search and print (menu 3, ID D1)
`Main.java:73` `hospital.searchDoctor("D1")` → `Hospital.java:62–63` → `searchById` at `HospitalRepository.java:29` matches each one's `getId()` (line 22 of this file) in a loop and returns the D1 object → into `d` at `Main.java:73`. Line 74 `println(d)` means `d.toString()` → line 66–67 of this file → `displayDoctorDetails()` at line 52–53. Print: `ID: D1 | Dr. Rahman | Specialization: Cardiology` — if you write "Dr" yourself in the name, it will show "Dr. Dr Rahman", because the code itself adds "Dr.". If not found, `null` comes back and Main prints `Doctor not found.`.

### Trace 3: Update, remove, and restart-load
- Update (menu 5, D1, Rahman, Neurology): `Main.java:90` → `updateDoctor` at `Hospital.java:51` → line 52 `searchDoctor` (the path of Trace 2) → if found, line 56–57 changes the same object through the setters (the object in the list itself, not a copy) → line 58 `saveQuietly()` rewrites the whole `doctors.txt` afresh, so the old line does not remain → `true` comes back and `Main.java:91` prints `Doctor updated.`.
- Remove (menu 4, D1): `Main.java:79` → `Hospital.java:37` first checks all the wards (line 38–43; if D1 is the supervising doctor of any ward, there is an exception and the remove does not happen) → line 44 `doctorRepo.remove(id)` → `HospitalRepository.java:18` removes it at line 21 if `getId()` matches in the loop, returning `true` → Hospital saves at line 45–46 → Main prints `Doctor removed.` at line 80.
- Load: `Main.java:25` → `Hospital.java:198` `doctorStorage.loadRecords()` → `DoctorFileStorage.java:38` calls `Doctor.fromFileString(line)` for each line → line 60–62 of this file splits it and does `new Doctor(parts[0],parts[1],parts[2])`, so the constructor validation runs again → the list comes back and `Hospital.java:199` does `doctorRepo.setAll(doctors)`. If a line is broken, the exception is caught at storage line 39–40 and the line is skipped.

## Viva questions and answers (short)

- **Why does Doctor have no subclass while Patient does?** Patient's behaviour changes by category (priority, display, file format); Doctor's does not.
- **Why both `getId()` and `getDoctorId()`?** `getId()` is the interface obligation, and the repository recognizes that one; `getDoctorId()` is clearer to read. Keeping just one would also work, but having both is convenient in both places.
- **When the name is updated, how does it reach the file?** `Hospital.updateDoctor` changes it through the setter and saves again — the whole file is rewritten afresh, so the old line does not remain.
- **Two doctors with the same ID?** The constructor does not stop it; the repository's `add()` duplicate check stops it — uniqueness is a rule of the collection, not of a single object, which is why it is kept there.
- **What if a `|` is given in the specialization?** It will save, but at load time there will be extra fields and the parsing will shift — a known limitation.
