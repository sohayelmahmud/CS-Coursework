# Patient.java — function ধরে ব্যাখ্যা

এই ফাইলে তিনটা class: abstract `Patient` (line 1), `RegularPatient` (98), `EmergencyPatient` (124)। Getter/setter আছে শুধু encapsulation-এর জন্য, ID-এর setter নেই যাতে identity বদলানো না যায় — এটুকুই মনে রাখলেই হবে।

## ১. Class declaration ও field (line 1–5)

```java
public abstract class Patient implements Identifiable {
    private String patientId;
    private String name;
    private int age;
    private String illness;
```

- **`abstract` কেন:** patient সবসময় Regular অথবা Emergency — শুধু "Patient" বলে কোনো বাস্তব patient হয় না। তাই `new Patient(...)` compile-ই হবে না, subclass বানাতেই হবে। Abstract না দিলে কেউ category ছাড়া patient বানিয়ে ফেলতে পারত, আর তখন priority/file format ঠিক করা যেত না।
- **`implements Identifiable` কেন:** এই promise-এর কারণেই `HospitalRepository<Patient>`-এর ভিতরে `item.getId()` call করা যায় — compiler জানে Patient-এর `getId()` আছে। এটা না থাকলে generic repository Patient নিতেই পারত না (`T extends Identifiable` bound fail করত)।
- **Field `private` কেন:** বাইরে থেকে সরাসরি `patient.age = -5` করা যাবে না; constructor/setter-এর validation পেরিয়ে আসতে হবে। Alternative ছিল `public` field — সহজ, কিন্তু encapsulation ভাঙে এবং invalid data ঢোকার রাস্তা খুলে যায়, viva-তে এটাই trap।
- **Alternative design:** Regular/Emergency-র জন্য আলাদা আলাদা class, common superclass ছাড়া। তাহলে ID/name/age/illness আর validation দুই জায়গায় duplicate হতো, আর এক list-এ দুই ধরনের patient রাখা যেত না।

## ২. Constructor `Patient(...)` (line 7–24)

কে call করে: সরাসরি কেউ না — `RegularPatient`/`EmergencyPatient`-এর constructor `super(...)` দিয়ে এটা চালায় (line 100, 128)।

- **Line 8, 11, 17 — null/blank check:** `patientId == null || patientId.trim().isEmpty()`। ক্রমটা গুরুত্বপূর্ণ: আগে `null` check, তারপর `trim()` — উল্টো করলে null-এর উপর `trim()` call হয়ে `NullPointerException` আসত। শুধু `isEmpty()` দিলে `"   "` (শুধু space) পাস করে যেত, তাই `trim()` করে দেখা। এই check না থাকলে ফাঁকা ID-র patient তৈরি হয়ে repository-তে duplicate-check আর search দুটোই অর্থহীন হয়ে যেত।
- **Line 9, 12, 18 — `throw new IllegalArgumentException(...)`:** invalid data দিয়ে object-ই তৈরি হতে দেওয়া হয় না। Alternative ছিল print করা — কিন্তু print করে এগিয়ে গেলে ভাঙা object system-এ ঢুকে যেত। Exception উপরে উঠে `Main`-এর catch-এ ধরা পড়ে, menu আবার আসে।
- **Line 14–16 — age check:** `age <= 0` হলে throw। উপরের bound (যেমন 150) দেওয়া হয়নি — instructed না, extra হতো।
- **Line 20–23 — assignment-এ `trim()`:** user `" P1 "` লিখলেও সংরক্ষণ হয় `"P1"`। না করলে পরে search-এ `"P1"` দিয়ে খুঁজলে মিলত না, duplicate check-ও ফাঁকি দেওয়া যেত। `this.patientId` লেখা কারণ parameter আর field-এর নাম একই; `this.` না দিলে parameter নিজেকেই assign হতো, field null থেকে যেত — classic trap।
- **Validation constructor-এ কেন, Main-এ নয়:** তাহলে যেখান থেকেই patient তৈরি হোক (menu, file load, ভবিষ্যতে GUI), নিয়ম একই থাকে। Main-এ রাখলে file থেকে আসা ভাঙা data চেক ছাড়াই ঢুকত।

## ৩. Abstract method তিনটা (line 27–31)

```java
public abstract String getCategory();
public abstract int calculateTreatmentPriority();
public abstract String toFileString();
```

- Body নেই, শুধু ঘোষণা — প্রতিটা subclass-কে নিজের version লিখতেই হবে, না লিখলে compile error। এটাই guarantee যে নতুন category যোগ করলেও কেউ priority/file format দিতে ভুলবে না।
- এগুলো abstract না করে Patient-এ সাধারণ method দিলে subclass override করতে ভুলে গেলেও compile হতো, চুপচাপ ভুল behaviour চলত।
- Alternative: interface দিয়ে এই তিনটা বাধ্যতামূলক করা। কাজ হতো, কিন্তু Patient ইতিমধ্যে superclass হিসেবে আছে, তাই abstract method-ই সহজ পথ।

## ৪. `fromFileString(String line)` (line 33–42) — file থেকে object ফেরত আনা

কে call করে: `PatientFileStorage.loadRecords()` প্রতিটা line-এর জন্য `Patient.fromFileString(line)`।

- **`static` কেন:** object বানানোর আগেই এই method লাগে, তাই কোনো existing patient ছাড়াই class-এর নামে call করা যায়। Static না হলে আগে একটা patient বানিয়ে তারপর আরেকটা বানাতে হতো — অসম্ভব/অর্থহীন।
- **Return type `Patient`, কিন্তু ভিতরে subclass:** line 36-এ `new RegularPatient(...)`, line 38-এ `new EmergencyPatient(...)` return হয়। Caller শুধু `Patient` হিসেবে পায় — এটাই polymorphism-এর ব্যবহারিক রূপ।
- **Line 34 — `line.split("\\|")`:** `|` regex-এ special character (OR), তাই escape করতে `\\|` লাগে। শুধু `"|"` দিলে প্রতিটা character-এ ভাঙত — viva trap। ফলাফল: `REGULAR|P1|Sara|25|Fever` → parts = [REGULAR, P1, Sara, 25, Fever]।
- **Line 35/37 — prefix check `parts[0].equals("REGULAR")`:** file-এ প্রথম field-টাই বলে দেয় কোন subclass বানাতে হবে। এই prefix না থাকলে restart-এর পর বোঝা যেত না patient-টা Regular না Emergency, emergency level-ও হারিয়ে যেত।
- **`Integer.parseInt(parts[3])`:** file থেকে সব String আসে, age/level int লাগে বলে convert। Line-এ age-এর জায়গায় লেখা থাকলে `NumberFormatException` — সেটা storage class catch করে line-টা skip করে, পুরো program crash করে না।
- **Line 41 — শেষে throw:** prefix মিলল না মানে line-টা নষ্ট/অজানা; `null` return করার বদলে throw করা হয় যাতে loader "Skipping invalid line" ছাপতে পারে। Null return করলে list-এ null ঢুকে পরে অন্য জায়গায় NullPointerException দিত।
- **Alternative:** Java serialization (binary)। তাহলে এই parsing লাগত না, কিন্তু file পড়া/debug করা যেত না, আর class বদলালে পুরনো file ভেঙে যেত। Text + prefix সহজ ও explainable।

```mermaid
flowchart TD
    subgraph Storage["PatientFileStorage"]
        A["১. নিজের ভিতরে: file থেকে একটা line পড়া"]
        I["৬. নিজের ভিতরে: exception catch করে line skip"]
        H["৫. Patient হিসেবে list-এ যোগ"]
    end
    subgraph Patient["Patient"]
        B["২. PatientFileStorage → Patient: fromFileString(line)"]
        C["৩. নিজের ভিতরে: split করে parts array"]
        D{"৪. parts[0] কী?"}
        E["new RegularPatient(id, name, age, illness)"]
        F["new EmergencyPatient(..., level)"]
        G["throw IllegalArgumentException"]
    end
    A --> B --> C
    C -->|"self-call"| C
    C --> D
    D -->|"REGULAR"| E --> H
    D -->|"EMERGENCY"| F --> H
    D -->|"অন্য কিছু"| G --> I
```

## ৫. `displayPatientDetails()` (line 44–47) — dynamic dispatch-এর কেন্দ্র

```java
return String.format("ID: %s | Name: %s | Age: %d | Illness: %s | Category: %s | Priority: %d",
        patientId, name, age, illness, getCategory(), calculateTreatmentPriority());
```

- `String.format`-এ `%s` String, `%d` int-এর জায়গা; পরের argument গুলো ক্রমে বসে। Concatenation (`+`) দিয়েও হতো, format-এ এক লাইনে পুরো কাঠামো দেখা যায়।
- **আসল পয়েন্ট:** এখানে `getCategory()` আর `calculateTreatmentPriority()` call হচ্ছে superclass-এর ভিতর থেকে, কিন্তু চলবে subclass-এর version — কারণ object-টা আসলে Regular/Emergency। এটাই dynamic dispatch: method কোনটা চলবে তা compile time-এ নয়, runtime-এ object-এর আসল type দেখে ঠিক হয়।
- এই method না থাকলে প্রতিটা জায়গায় (view, search, ward list) আলাদা করে Regular/Emergency চেক করে print করতে হতো — type-specific conditional ছড়িয়ে পড়ত।
- `toString()` (93–95) শুধু এটাকেই return করে, তাই `System.out.println(patient)` লিখলেই details ছাপে। Repository-র `displayAll()` এভাবেই কাজ করে, patient চেনার দরকার পড়ে না।

## ৬. RegularPatient (line 98–122)

- **Constructor (99–101):** শুধু `super(...)` — common validation/assignment parent-ই করে, duplicate নেই। `super` প্রথম line-এ থাকতেই হবে, Java-র নিয়ম।
- **`getCategory()` → "Regular" (104–106), `calculateTreatmentPriority()` → 1 (109–111):** standard priority। `@Override` annotation ভুল signature লিখলে compile error ধরিয়ে দেয়; না দিলেও চলত, কিন্তু trap থেকে বাঁচায়।
- **`displayPatientDetails()` (114–116):** `super.displayPatientDetails()` দিয়ে parent-এর লেখাটা নিয়ে শেষে `" | Status: Standard Queue"` যোগ। পুরোটা আবার না লিখে reuse — parent-এর format বদলালে এখানেও বদলে যাবে।
- **`toFileString()` (119–121):** `REGULAR|id|name|age|illness` — এই prefix-টাই `fromFileString` পড়ে চেনে। Getter ব্যবহার করা হয়েছে কারণ field গুলো parent-এর private, subclass সরাসরি ছুঁতে পারে না — encapsulation-এর প্রমাণ।

## ৭. EmergencyPatient (line 124–163)

- **নিজের field `emergencyLevel` (125):** শুধু এই category-র বাড়তি তথ্য, তাই parent-এ নয় এখানে। Parent-এ রাখলে Regular patient-এরও অপ্রয়োজনীয় level থাকত।
- **Constructor (127–130):** আগে `super(...)`, তারপর `setEmergencyLevel(emergencyLevel)` — setter-এর ভিতরের 1–5 validation-টাই reuse, দুই জায়গায় একই check লেখা হয়নি।
- **`calculateTreatmentPriority()` → `1 + emergencyLevel` (149–151):** ফল 2–6, সবসময় Regular-এর 1-এর উপরে। শুধু level return করলেও হতো, কিন্তু level 1 হলে Regular-এর সমান হয়ে যেত — এই `1 +` সেই ফাঁক বন্ধ করে।
- **Display (154–156) ও file string (159–162):** Regular-এর মতোই, বাড়তি level সহ। File line: `EMERGENCY|id|name|age|illness|level` — ছয়টা field, Regular-এর পাঁচটার চেয়ে একটা বেশি, তাই parsing-এ `parts[5]` লাগে।

## ৮. পুরো call flow এক নজরে

```mermaid
flowchart TD
    subgraph Main["Main"]
        A["১. নিজের ভিতরে (menu 6): type অনুযায়ী new Regular/EmergencyPatient"]
        B["২. Main → Hospital: addPatient(patient) — Patient reference"]
        H["৮. Main → Hospital: view patients"]
        K["১১. menu-তে ফেরত"]
    end
    subgraph Hospital["Hospital"]
        C["৩. Hospital → Repository: add()"]
        D["৪. Hospital → PatientFileStorage: saveRecords()"]
        I["৯. Hospital → Repository: displayAll()"]
    end
    subgraph Repo["Repository of Patient"]
        C2["নিজের ভিতরে: getId() দিয়ে duplicate ID check"]
        J["১০. Repository → Main: println(patient) → toString() → subclass-এর displayPatientDetails()"]
    end
    subgraph Storage["PatientFileStorage"]
        D2["নিজের ভিতরে: প্রতিটার toFileString() — polymorphic, subclass অনুযায়ী line"]
    end
    subgraph Restart["restart-এর পর"]
        F["৫. PatientFileStorage নিজের ভিতরে: line পড়ে Patient.fromFileString()"]
        G["৬. PatientFileStorage → Hospital: List of Patient ফেরত (ভিতরে subclass object)"]
        G2["৭. Hospital → Repository: setAll(list)"]
    end
    A -->|"self-call"| A
    A --> B --> C --> C2 --> D --> D2
    D2 --> F
    F -->|"self-call"| F
    F --> G --> G2 --> H --> I --> J --> K
```


## Patient lifecycle — state diagram

কেন stateDiagram-v2: patient object কোন অবস্থা থেকে কোন অবস্থায় যায় (তৈরি → repository → ward → discharge/remove, file-এ save/load) সেটা state হিসেবে সবচেয়ে পরিষ্কার বোঝা যায়।

```mermaid
stateDiagram-v2
    [*] --> Created : menu 6, new RegularPatient / EmergencyPatient
    Created --> InRepository : Hospital.addPatient, duplicate ID check pass
    Created --> Rejected : duplicate ID / invalid age-level, exception
    Rejected --> [*]
    InRepository --> InWard : menu 13 admitPatientToWard
    InWard --> InRepository : menu 14 discharge (object thake, shudhu ward list theke sore)
    InRepository --> Updated : menu 10 updatePatient, setter + save
    Updated --> InRepository
    InRepository --> Removed : menu 9 removePatient (sob ward thekeo discharge)
    InWard --> Removed : menu 9 removePatient
    Removed --> [*]
    InRepository --> SavedInFile : saveQuietly, patients.txt rewrite
    SavedInFile --> InRepository : restart, loadAllData + fromFileString
    note right of InWard
        Ward memory-tei thake, file-e save hoy na.
        Restart-e patient fire ashe, ward admission ashe na.
    end note
```

## Concrete trace — call কোন file থেকে কোথায় যায়

### Trace ১: Emergency patient add (menu 6, type 2, P2, Sadia, 30, Chest Pain, level 4)
1. `Main.java:108` `new EmergencyPatient("P2","Sadia",30,"Chest Pain",4)` — object তৈরির আগেই argument হিসেবে এই call, তারপর `hospital.addPatient(...)`।
2. ঢোকে `Patient.java:127` EmergencyPatient constructor → line 128 `super(...)` দিয়ে আগে `Patient.java:7` superclass constructor: line 8–19 validation, 20–23 field বসে। তারপর ফিরে line 129 `setEmergencyLevel(4)` → line 136–141, 1–5 check পাস, level বসে। Level 6 দিলে এখানেই exception, object তৈরি হয় না, `Main.java:203` catch-এ `Error: ...` print, addPatient পর্যন্ত পৌঁছায়ই না।
3. তৈরি object `Main.java:108` থেকে `Hospital.java:71` `addPatient` → line 72 `patientRepo.add(patient)` → `HospitalRepository.java:11` `add`: line 12 `searchById(item.getId())`, এখানে `getId()` মানে এই file-এর line 51–53 (Identifiable-এর প্রতিশ্রুতি)। Duplicate না হলে line 15 list-এ add।
4. ফিরে `Hospital.java:73` `saveQuietly()` → line 23–25 `saveAllData()` → line 194 `patientStorage.saveRecords(patientRepo.getAll())` → `PatientFileStorage.java:18–19` প্রতিটা patient-এর `toFileString()`; P2-এর ক্ষেত্রে polymorphic হয়ে এই file-এর line 159–161 Emergency version চলে, `patients.txt`-তে লেখা হয় `EMERGENCY|P2|Sadia|30|Chest Pain|4`। শেষে `Main.java:113` `Patient added.` print।

### Trace ২: Search ও print (menu 8, ID P2)
`Main.java:122` `hospital.searchPatient("P2")` → `Hospital.java:99–100` → `HospitalRepository.java:29` `searchById` loop-এ প্রতিটার `getId()` (এই file line 51) মিলিয়ে P2 object return → `Hospital.java:100` হয়ে `Main.java:122`-এর `p`-তে। Line 123 `println(p)` মানে `p.toString()` → এই file line 93–94 → `displayPatientDetails()`, কিন্তু object Emergency বলে line 154-এর override চলে → line 155 `super.displayPatientDetails()` দিয়ে line 44–46, যেখানে `getCategory()` line 144 থেকে `Emergency`, `calculateTreatmentPriority()` line 149–150 থেকে `1+4=5`। Print: `ID: P2 | Name: Sadia | Age: 30 | Illness: Chest Pain | Category: Emergency | Priority: 5 | Emergency Level: 4/5`। না পেলে repository `null` ফেরত দেয়, Main line 123 `Patient not found.` ছাপে।

### Trace ৩: Restart-এ load
`Main.java:25` `hospital.loadAllData()` → `Hospital.java:201` `patientStorage.loadRecords()` → `PatientFileStorage.java:38` প্রতি line-এ `Patient.fromFileString(line)` → এই file line 33–34 split, prefix `EMERGENCY` দেখে line 38–39 `new EmergencyPatient(...)` (Trace ১-এর constructor পথ আবার) → object ফিরে storage-এর list-এ → `Hospital.java:202` `patientRepo.setAll(patients)`। Prefix অজানা হলে line 41 exception, storage line 39–40 catch করে `Skipping invalid line...` ছেপে বাকিগুলো load চালিয়ে যায়।

## Viva প্রশ্ন-উত্তর (সংক্ষিপ্ত)

- **Patient abstract কেন, interface নয় কেন?** Common field + constructor + তৈরি method (display) share করতে হয় — interface field/constructor দিতে পারে না, abstract class পারে।
- **`Patient p = new EmergencyPatient(...); p.calculateTreatmentPriority();` কত?** Level অনুযায়ী 2–6; reference Patient হলেও object Emergency বলে ওর method-ই চলবে।
- **নতুন category ICU যোগ করলে?** নতুন subclass, তিন abstract method + display override, `fromFileString`-এ একটা branch, menu-তে একটা choice। Repository/ward/search/display বদলাতে হবে না।
- **`equals` বদলে double-equals দিলে?** String-এর ক্ষেত্রে double-equals reference তুলনা করে, file থেকে আসা নতুন String মিলবে না — prefix check সবসময় fail করত।
- **Emergency level 0 বা 6 দিলে?** Constructor-এই exception, object তৈরি হবে না, Main catch করে error দেখাবে।
- **Illness-এ `|` থাকলে?** File format ভেঙে যাবে, parsing-এ field সরে যাবে — এই সীমাবদ্ধতা জানা আছে, instructed scope-এ ঠিক আছে; সমাধান হতো অন্য separator/escaping, extra complexity।
