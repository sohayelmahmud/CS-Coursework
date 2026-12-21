# DoctorFileStorage.java — function-by-function explanation

Only one job: write doctor records to `doctors.txt` and read them back. No Hospital logic here, no file logic in Hospital — separation.

## Class and constructor (8–13)

- Line 8: `implements Recordable<Doctor>` — forced to provide both saveRecords and loadRecords from the interface; missing one is a compile error.
- Line 9: private `filePath` — the object remembers which file to write to.
- Lines 11–12: the constructor takes the path from outside. Hospital.java:18 passes `"doctors.txt"`. Hardcoding the path inside the class would make using another file for testing, or renaming, impossible.

## `saveRecords(List<Doctor>)` (15–22)

| Line | What happens | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 16 | `throws IOException` | If writing the file fails (disk/permission), the exception goes to the caller; Hospital.saveQuietly catches it and shows a message. Catching it here and staying silent would leave the user unaware that data was not saved. | A try-catch inside would work, but then Hospital would not know the save failed. |
| 17 | `new PrintWriter(filePath)` | Creates the file if it does not exist; if it exists, erases the old content and writes fresh (overwrite). Rewriting the whole list keeps the file exactly matching the list even after update/delete. | Append mode (`FileWriter(path, true)`) would add all records again on every save and pile up duplicates. Appending only the new record would not reflect update/delete in the file. Requirement: the file stays consistent — so full rewrite is simple and safe. |
| 18–19 | In a loop, each doctor's `toFileString()` is written as one line | The Doctor class decides the format (`id\|name\|specialization`); storage only writes. To change the format, only Doctor changes. | Writing field by field here would scatter the format across two places. |
| 21 | `out.close()` | Flushes the buffered writing into the file and releases it. Without close, the last writing might not reach the file, and data would be lost when the program ends. | Try-with-resources `try (PrintWriter out = ...)` would auto-close, even on exception. Here it is a simple close; if an exception happens in between, close might not run — say this limitation if asked in the viva. |

Call flow: any add/remove/update → Hospital.saveQuietly (23) → saveAllData (192) → line 193 `doctorStorage.saveRecords(doctorRepo.getAll())` → this method. Exit option 18 takes the same path.

## `loadRecords()` (24–46)

| Line | What happens | Why / what if omitted | Alternative / trap |
|---|---|---|---|
| 26 | Creates an empty `ArrayList` | Even if the file does not exist, an empty list can be returned; the caller needs no null check. | Returning null would put null into Hospital's setAll and cause NullPointerException in every later operation. |
| 27, 29–30 | Makes a `File` object and checks `exists()`; if absent, returns the empty list | The first time the program runs, doctors.txt does not exist — that is normal, not an error. Without the check, Scanner would throw FileNotFoundException and the very first run would crash. | Catching the exception would work, but the exists check is easier to read. |
| 33 | `new Scanner(file)` | Opens the file for reading. Scanner was taught in class and reading line by line is easy. | BufferedReader is faster but more code; not needed at this scale. |
| 34–35 | While `hasNextLine`, take one line with `nextLine` | Matches the one-record-per-line format. | — |
| 36 | Skip blank lines (`trim().isEmpty()`) | An empty line at the end or middle of the file would error if treated as a record. | — |
| 37–38 | In a try, `Doctor.fromFileString(line)` and add to the list | Turning a line into a Doctor is the Doctor class's job; storage only passes the line. | — |
| 39–40 | In the catch, a "Skipping invalid line" message | One damaged line does not stop the whole load; the other records still arrive, and the user knows which line was skipped. Without the catch, one bad line would crash the program. `Exception` is caught because the fault can be of several kinds: too few fields gives ArrayIndexOutOfBounds, an empty field gives the constructor's IllegalArgumentException. | Catching specific exceptions separately would make the message precise, but adds code. |
| 44–45 | Close the Scanner and return the list | Without close, the file could stay locked. The returned list is installed in the repository at Hospital.java:199 with `doctorRepo.setAll(doctors)`. | — |

```mermaid
flowchart TD
    A["Program start: Main loadAllData"] --> B["Hospital.loadAllData"]
    B --> C["DoctorFileStorage.loadRecords"]
    C --> D{"doctors.txt exists?"}
    D -->|no, first run| E["return empty list"]
    D -->|yes| F["Scanner: read line by line"]
    F --> G{"blank line?"}
    G -->|yes| F
    G -->|no| H["Doctor.fromFileString(line)"]
    H -->|valid| I["add to list"]
    H -->|bad line| J["Skipping invalid line message"]
    I --> F
    J --> F
    E --> K["Hospital: doctorRepo.setAll(list)"]
    F -->|lines finished| K
```

## Concrete cross-file trace

**Save — suppose menu 1 adds D1 / Rahman / Cardiology:**
1. `Main.java:63` `hospital.addDoctor(new Doctor(...))` → first the `Doctor.java:6` constructor validation/trim, then `Hospital.java:32` `addDoctor`.
2. `Hospital.java:33` → `HospitalRepository.java:11` `add`: at line 12, duplicate check with `searchById(item.getId())` (`Doctor.java:22` `getId`); if absent, line 15 adds it to the list.
3. Back at `Hospital.java:34` `saveQuietly()` → line 25 `saveAllData()` → line 193 takes `doctorRepo.getAll()` (`HospitalRepository.java:52`, returns the actual list) and calls `doctorStorage.saveRecords(...)`.
4. Entering this file at line 16, line 17 opens `doctors.txt` for overwrite; at line 19, for each doctor `Doctor.java:56` `toFileString()` is called and the line `D1|Rahman|Cardiology` is written; line 21 closes. Then control returns to `Main.java:64` and prints "Doctor added.". If saving throws IOException, it is caught at `Hospital.java:26` with a message, but the add is not cancelled.

**Load — running the program again:**
1. `Main.java:25` `hospital.loadAllData()` → `Hospital.java:198` `doctorStorage.loadRecords()` → this file's line 25.
2. If `doctors.txt` contains `D1|Rahman|Cardiology`, line 35 reads the line and line 38 calls `Doctor.fromFileString(line)` → `Doctor.java:60`: line 61 split, line 62 returns a Doctor object through the constructor; it is added to the list at line 38.
3. A damaged line, say `D2|Karim` (too few fields): at `Doctor.java:62` there is no `parts[2]`, so an exception → this file's line 39 catch → line 40 prints "Skipping invalid line...", and the loop continues.
4. Line 45 returns the list → `Hospital.java:199` `doctorRepo.setAll(doctors)` (`HospitalRepository.java:56`) → the repository's list is replaced → `Main.java:26` "Data loaded successfully.". If the file does not exist at all, lines 29–30 give an empty list, setAll happens the same way, and the menu starts with an empty hospital.

## Viva summary

- Why a text file, not binary: it can be seen with the eyes, debugging is easy, and PrintWriter/Scanner were taught in class. In binary/serialization the data stays hidden and recovery is hard if it gets damaged.
- Why separate from patient storage: the conversion differs (Doctor.fromFileString versus Patient's prefix-based format); bringing generic conversion into one class would need advanced concepts, and two small classes are easier to explain.
- If the program stops mid-save: the file may be half-written; on the next load the damaged line is skipped and the rest arrives — that is exactly why invalid-line handling exists.
