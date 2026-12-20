# Program Flow — প্রতিটা option ধাপে ধাপে trace

এই নোটে প্রতিটা menu option একটা concrete example input ধরে trace করা হয়েছে: কোন file-এর কোন line থেকে কোন file-এর কোন line-এ যাচ্ছে, সেখানে কী কাজ হচ্ছে, return কী আসছে, শেষে print কী হচ্ছে, আর error হলে কী হয়। Line number বর্তমান code অনুযায়ী যাচাই করা।

ধরে নিচ্ছি program-এ আগে থেকে এই data আছে (demo-র ধারাবাহিকতা বোঝার জন্য):

- Doctor: `D01 | Rahman | Cardiology`
- Regular patient: `P01 | Karim | 40 | Fever`
- Emergency patient: `P02 | Sadia | 30 | Chest Pain | level 4`
- Ward 101, supervising doctor D01, P02 admitted

## এক নজরে পুরো flow (Mermaid)

```mermaid
flowchart TD
    A[Program start<br/>Main.java:19] --> B[Hospital object তৈরি<br/>Hospital.java:13]
    B --> C[loadAllData<br/>Hospital.java:197]
    C --> D[doctors.txt / patients.txt পড়া<br/>FileStorage loadRecords]
    D --> E[Menu print + choice নেওয়া<br/>Main.java:32-52]
    E --> F{switch choice<br/>Main.java:55}
    F -->|1-5 Doctor| G[Hospital doctor method]
    F -->|6-10 Patient| H[Hospital patient method]
    F -->|11-15 Ward| I[Hospital ward method / Ward]
    F -->|16-17 Report| J[Hospital report method]
    F -->|18 Exit| K[saveAllData<br/>Hospital.java:192]
    G --> L[HospitalRepository / entity]
    H --> L
    I --> L
    J --> L
    L --> M{data বদলেছে?}
    M -->|হ্যাঁ add/remove/update| N[saveQuietly<br/>Hospital.java:23]
    N --> O[দুইটা .txt file rewrite]
    M -->|না view/search/report/ward| P[Main-এ print]
    O --> P
    P --> E
    K --> Q[Scanner close<br/>Main.java:207<br/>Program শেষ]
    F -->|exception| R[catch Main.java:203<br/>Error print]
    R --> E
```

মূল pattern টা মনে রাখলেই পুরো project বোঝা যায়: **Main শুধু input নেয় আর print করে → Hospital নিয়ম check করে আর কাজটা ভাগ করে দেয় → Repository/Ward/entity আসল কাজটা করে → data বদলালে saveQuietly file-এ লিখে দেয় → return value Main-এ ফিরে আসে → Main message print করে → আবার menu।**

## Menu branch flow — gitGraph দিয়ে

কেন gitGraph: menu-টা main line, প্রতিটা option group একটা branch-এর মতো বের হয়ে কাজ শেষে আবার menu-তে merge হয়ে ফেরে — এই branch-merge ছবিটা gitGraph-এ সবচেয়ে সুন্দর বোঝা যায়, যদিও এটা আসলে git নয়।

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
    commit id: "9 Remove ward thekeo discharge"
    checkout main
    merge patient-6-10 id: "menu again: patient done"
    branch ward-11-15
    commit id: "11 Create 13 Admit 14 Discharge"
    commit id: "ward memory only, save nei"
    checkout main
    merge ward-11-15 id: "menu again: ward done"
    branch report-16-17
    commit id: "16 Illness 17 Emergency list"
    checkout main
    merge report-16-17 id: "menu again: report done"
    commit id: "18 Save and Exit"
```

Error হলে branch-এর কাজ মাঝপথে থামে, exception Main-এর catch-এ ধরা পড়ে, তারপরও merge হয়ে menu-তেই ফেরে — program crash করে না।

## Startup / Load — program চালু হলে যা হয়

**ধাপ ১: Main.java:19-21 — শুরু**

```java
public static void main(String[] args) {      // 19
    Scanner sc = new Scanner(System.in);       // 20
    Hospital hospital = new Hospital();        // 21
```

- Line 20: keyboard থেকে input নেওয়ার জন্য `Scanner` তৈরি হয়।
- Line 21: `new Hospital()` call হওয়ায় program চলে যায় **Hospital.java:13** constructor-এ।

**ধাপ ২: Hospital.java:13-20 — Hospital constructor**

```java
doctorRepo = new HospitalRepository<Doctor>();    // 14
patientRepo = new HospitalRepository<Patient>();  // 15
wards = new ArrayList<>();                        // 16
doctorStorage = new DoctorFileStorage("doctors.txt");   // 18
patientStorage = new PatientFileStorage("patients.txt"); // 19
```

- দুইটা খালি repository তৈরি হয় (প্রতিটার ভিতরে খালি `ArrayList`, HospitalRepository.java:7-9), ward-এর খালি list তৈরি হয়।
- দুইটা storage object শুধু file-এর নামটা মনে রাখে; এই মুহূর্তে কোনো file পড়া/লেখা হয় না।
- Constructor শেষ হলে program ফিরে আসে **Main.java:25**-এ।

**ধাপ ৩: Main.java:24-29 → Hospital.java:197-203 — পুরনো data load**

```java
try {                                  // Main:24
    hospital.loadAllData();            // Main:25
    System.out.println("Data loaded successfully."); // Main:26
} catch (IOException e) {              // Main:27
    System.out.println("Could not load data: " + e.getMessage()); // Main:28
}
```

`loadAllData()` (Hospital.java:197) পরপর দুইটা কাজ করে:

1. Line 198: `doctorStorage.loadRecords()` → **DoctorFileStorage.java:25**। File না থাকলে (প্রথমবার run) line 29-31 খালি list return করে — crash করে না। File থাকলে line 33-43 `Scanner` দিয়ে এক লাইন করে পড়ে, প্রতিটা লাইন `Doctor.fromFileString(line)` (Doctor.java:60)-এ পাঠায়, যেটা `D01|Rahman|Cardiology` কে `split("\\|")` করে তিন টুকরো করে নতুন `Doctor` object বানিয়ে return করে। কোনো লাইন নষ্ট থাকলে Doctor constructor বা array index থেকে exception আসে, সেটা DoctorFileStorage.java:39-41 catch করে `Skipping invalid line in doctors.txt: ...` print করে, বাকি লাইনগুলো ঠিকমতো load হয়।
2. Line 199: `doctorRepo.setAll(doctors)` — load হওয়া list টা repository-র `items` হয়ে যায় (HospitalRepository.java:56-58)।
3. Line 201-202: একই কাজ patient-এর জন্য। পার্থক্য শুধু `Patient.fromFileString(line)` (Patient.java:33): লাইন `REGULAR|P01|Karim|40|Fever` হলে `RegularPatient`, `EMERGENCY|P02|Sadia|30|Chest Pain|4` হলে levelসহ `EmergencyPatient` বানিয়ে return করে। অচেনা prefix হলে Patient.java:41 exception throw করে, PatientFileStorage.java:39-41 সেটা catch করে লাইনটা skip করে।

সব ঠিক থাকলে Main.java:26 `Data loaded successfully.` print হয়। File পড়তে গিয়ে `IOException` হলে Main.java:28 message print হয়, কিন্তু program থামে না — খালি data নিয়ে menu-তে চলে যায়।

খেয়াল করো: **ward load হয় না।** Ward শুধু RAM-এ থাকে, তাই restart-এর পর ward আবার তৈরি করতে হয়। Doctor/patient file থেকে ফিরে আসে।

**ধাপ ৪: Main.java:31-52 — menu loop**

```java
int choice = 0;                 // 31
while (choice != 18) {          // 32
    // 33-51: 18টা option print
    choice = readInt(sc, "Enter choice: ");  // 52
```

- `readInt` (Main.java:7-17) পুরো লাইন পড়ে `Integer.parseInt` দিয়ে সংখ্যা বানায়। User অক্ষর দিলে `NumberFormatException` catch করে (line 13-15) `Please enter a valid number.` print করে আবার জিজ্ঞেস করে — crash করে না, আর `nextInt()`-এর leftover newline-এর ঝামেলাও নেই।
- তারপর Main.java:54-55 `try { switch (choice) {` — choice অনুযায়ী case-এ ঢোকে। পুরো switch try-এর ভিতরে, তাই যেকোনো case-এ exception হলে সেটা Main.java:203-205 catch-এ গিয়ে `Error: <message>` print করে, তারপর loop ঘুরে আবার menu আসে। Program কখনো মাঝপথে মরে না।
- 1-17 ছাড়া অন্য সংখ্যা (যেমন 99) দিলে default case (Main.java:200-201) `Invalid choice.` print করে।

## বারবার আসা তিনটা common flow

প্রতিটা option-এ এই তিনটা জিনিস বারবার ঘটে, তাই আগে বুঝে নাও:

**১. saveQuietly flow (data বদলালেই):** Hospital-এর add/remove/update method সফল হলে `saveQuietly()` (Hospital.java:23-29) call হয় → সেটা `saveAllData()` (Hospital.java:192-195) call করে → `doctorStorage.saveRecords(doctorRepo.getAll())` (DoctorFileStorage.java:16-22: `PrintWriter` দিয়ে doctors.txt পুরোটা নতুন করে লেখে, প্রতি doctor এক লাইন `toFileString()` আকারে) এবং একইভাবে patients.txt। অর্থাৎ **exit পর্যন্ত অপেক্ষা করতে হয় না** — প্রতিটা পরিবর্তনের সাথে সাথে file update হয়ে যায়, program হঠাৎ বন্ধ হলেও data হারায় না। File লিখতে ব্যর্থ হলে saveQuietly নিজেই catch করে `Could not save data: ...` print করে (Hospital.java:26-28), মূল কাজটা কিন্তু হয়ে গেছে।

**২. searchById flow:** `HospitalRepository.searchById(id)` (HospitalRepository.java:29-36) list-এর প্রতিটা item-এর `getId()`-এর সাথে `equalsIgnoreCase` দিয়ে মেলায় (বড়/ছোট হাতের অক্ষর ব্যাপার না, `d01` দিলেও D01 মিলবে)। মিললে সেই object-টাই return করে — copy না, **আসল object-এর reference**। তাই update-এ search করে পাওয়া object-এর setter call করলেই list-এর ভিতরের object-ই বদলে যায়। না মিললে `null` return করে।

**৩. print flow:** `System.out.println(object)` লিখলেই Java নিজে থেকে ওই class-এর `toString()` call করে। Doctor-এর ক্ষেত্রে Doctor.java:66-68 → `displayDoctorDetails()` (Doctor.java:52-54)। Patient-এর ক্ষেত্রে Patient.java:92-94 → `displayPatientDetails()`, কিন্তু কোন version চলবে সেটা object-এর আসল type ঠিক করে: Regular হলে Patient.java:114-116, Emergency হলে Patient.java:154-156। এটাই dynamic dispatch।

---

## Option 1 — Add Doctor

ধরো user menu-তে `1` চাপল, তারপর দিলো ID `D02`, name `Hasan`, specialization `Neurology`।

**ধাপ ১: Main.java:56-63 — input নেওয়া**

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

Line 63-তে দুইটা কাজ একসাথে হয়: আগে `new Doctor("D02","Hasan","Neurology")` তৈরি হয়, তারপর সেই object `hospital.addDoctor(...)`-এ যায়।

**ধাপ ২: Doctor.java:6-19 — constructor validation**

Constructor তিনটা field-ই check করে: null বা খালি (শুধু space হলেও `trim()`-এর পর খালি) হলে `IllegalArgumentException` throw করে, যেমন `Doctor ID cannot be empty.`। সব ঠিক থাকলে trim করে field-এ বসায় (line 16-18)। এই validation-এর কারণে ভুল data দিয়ে Doctor object তৈরি হওয়াই সম্ভব না।

**ধাপ ৩: Hospital.java:32-35 → HospitalRepository.java:11-16 — list-এ যোগ**

```java
public void addDoctor(Doctor doctor) {   // Hospital:32
    doctorRepo.add(doctor);              // Hospital:33
    saveQuietly();                       // Hospital:34
}
```

`doctorRepo.add(...)` গেলে HospitalRepository.java:11-16: প্রথমে `searchById(item.getId())` দিয়ে দেখে D02 আগে থেকে আছে কিনা। থাকলে line 13 `Duplicate ID found: D02` exception throw করে — তখন saveQuietly পর্যন্ত পৌঁছায়ই না, list-ও বদলায় না। না থাকলে line 15 `items.add(item)` দিয়ে list-এ যোগ হয়।

**ধাপ ৪: saveQuietly → file**

Hospital.java:34 `saveQuietly()` → Hospital.java:192-195 `saveAllData()` → doctors.txt-তে এখন দুই লাইন:

```
D01|Rahman|Cardiology
D02|Hasan|Neurology
```

patients.txt-ও আবার লেখা হয় (বদলায়নি, তবু rewrite হয় — simple রাখার জন্য)।

**ধাপ ৫: Main.java:64-65 — print ও menu**

সব সফল হলে ফিরে এসে `Doctor added.` print হয়, `break` দিয়ে switch থেকে বের হয়ে loop আবার menu দেখায়।

**Error হলে:** খালি ID দিলে Doctor.java:8, duplicate ID দিলে HospitalRepository.java:13 exception throw করে → সেটা সোজা Main.java:203 catch-এ গিয়ে `Error: ...` print করে → menu। মাঝখানের কোনো ধাপই অর্ধেক অবস্থায় থাকে না।

## Option 2 — View All Doctors

User `2` চাপল।

**ধাপ ১: Main.java:67-69**

```java
case 2:
    hospital.displayAllDoctors();   // 68
    break;
```

**ধাপ ২: Hospital.java:66-68 → HospitalRepository.java:38-46**

Hospital নিজে print করে না, `doctorRepo.displayAll()`-কে দিয়ে দেয়। Repository-তে list খালি হলে line 39-41 `No records found.` print করে return করে। না হলে line 43-45 loop চালিয়ে প্রতিটা Doctor object print করে — প্রতিবার `toString()` (Doctor.java:66) → `displayDoctorDetails()` (Doctor.java:52) call হয়ে এমন লাইন আসে:

```
ID: D01 | Dr. Rahman | Specialization: Cardiology
ID: D02 | Dr. Hasan | Specialization: Neurology
```

খেয়াল করো: নামের আগে `Dr.` code নিজে বসায়, তাই input-এ নামের সাথে "Dr" লিখলে "Dr. Dr Rahman" দেখাবে — viva demo-তে শুধু নাম দেবে।

**ধাপ ৩:** Print শেষে Main.java:69 break → menu। এই option-এ data বদলায় না, তাই save-ও হয় না।

## Option 3 — Search Doctor

ধরো user `3` চাপল, ID দিলো `D01`।

**ধাপ ১: Main.java:71-75 — input ও call**

```java
case 3:                                                  // 71
    System.out.print("Enter Doctor ID: ");               // 72
    Doctor d = hospital.searchDoctor(sc.nextLine());     // 73
    System.out.println(d != null ? d : "Doctor not found."); // 74
    break;                                               // 75
```

`sc.nextLine()` দিয়ে `"D01"` নেওয়া হয়, সেটা `hospital.searchDoctor("D01")`-এ যায়, return value `d` variable-এ জমে।

**ধাপ ২: Hospital.java:62-64 — মাঝখানে pass করা**

```java
public Doctor searchDoctor(String id) {
    return doctorRepo.searchById(id);
}
```

Hospital নিজে খোঁজে না; ID-টা repository-তে পাঠিয়ে যা ফিরে আসে তাই return করে।

**ধাপ ৩: HospitalRepository.java:29-36 — আসল খোঁজা**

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

Loop প্রতিটা Doctor-এর `getId()` (Doctor.java:22-24) বের করে `equalsIgnoreCase("D01")` দিয়ে মেলায়। প্রথমটাই D01, তাই সাথে সাথে সেই Doctor object return হয়, বাকি list আর দেখা হয় না। পুরো list ঘুরেও না মিললে line 35 `null` return করে।

**ধাপ ৪: Main.java:74 — print**

Ternary operator: `d != null` হলে `d` print হয় — মানে `toString()` call হয়ে `ID: D01 | Dr. Rahman | Specialization: Cardiology` আসে। `d == null` হলে `Doctor not found.` print হয়। তারপর break → menu।

## Option 4 — Remove Doctor

ধরো user `4` চাপল, ID দিলো `D02`। (D01 দিলে কী হয় সেটা error অংশে আছে — এটাই এই option-এর আসল trap।)

**ধাপ ১: Main.java:77-81**

```java
case 4:                                                        // 77
    System.out.print("Enter Doctor ID to remove: ");           // 78
    boolean dRemoved = hospital.removeDoctor(sc.nextLine());   // 79
    System.out.println(dRemoved ? "Doctor removed." : "Doctor not found."); // 80
    break;                                                     // 81
```

**ধাপ ২: Hospital.java:37-43 — আগে ward check (এটাই গুরুত্বপূর্ণ)**

```java
public boolean removeDoctor(String id) {                              // 37
    for (Ward w : wards) {                                            // 38
        if (w.getSupervisingDoctor().getDoctorId().equalsIgnoreCase(id)) { // 39
            throw new IllegalStateException(                          // 40
                "Doctor supervises Ward " + w.getWardNumber() + ". Assign another doctor first."); // 41
        }
    }
```

Remove করার আগে সব ward ঘুরে দেখা হয় এই doctor কোনো ward-এর supervising doctor কিনা। D02 কোনো ward চালায় না, তাই loop পার হয়ে যায়। কিন্তু **D01 দিলে** Ward 101-এর supervising doctor D01 বলে line 40 exception throw করে → Main.java:203 catch → print হয় `Error: Doctor supervises Ward 101. Assign another doctor first.` Doctor মোছেও না, file-ও বদলায় না। কারণ: ward-এর সবসময় একজন supervising doctor থাকতেই হবে — doctor মুছে ফেললে ward doctor-ছাড়া হয়ে যেত।

**ধাপ ৩: Hospital.java:44-48 → HospitalRepository.java:18-26 — আসল মোছা**

```java
boolean removed = doctorRepo.remove(id);   // Hospital:44
if (removed) { saveQuietly(); }            // Hospital:45-47
return removed;                            // Hospital:48
```

Repository-র `remove` (HospitalRepository.java:18-26) index ধরে loop চালায়: `items.get(i).getId().equalsIgnoreCase(id)` মিললে `items.remove(i)` করে `true` return করে। Index-ওয়ালা loop ব্যবহারের কারণ: for-each loop চলার মধ্যে list থেকে remove করলে `ConcurrentModificationException` আসতে পারে, index loop-এ সেই ঝুঁকি নেই আর remove করেই return করে দেওয়া হয়। না মিললে পুরো loop শেষে `false` return করে।

**ধাপ ৪: save ও print**

D02 পাওয়া গেলে removed = true → saveQuietly doctors.txt rewrite করে (এখন শুধু D01-এর লাইন থাকে) → Main.java:80 `Doctor removed.` print হয়। ID না থাকলে removed = false → save হয় না → `Doctor not found.` print হয়। দুই ক্ষেত্রেই break → menu।

অর্থাৎ doctor শুধু RAM থেকে মোছে না — সাথে সাথে file থেকেও মোছে, exit-এর অপেক্ষা লাগে না।

## Option 5 — Update Doctor

ধরো user `5` চাপল, ID `D01`, new name `Rahman`, new specialization `Cardiology & Medicine`।

**ধাপ ১: Main.java:83-92 — তিনটা input**

ID, new name, new specialization পরপর `nextLine()` দিয়ে নিয়ে line 90-তে `hospital.updateDoctor(updateDId, newDName, newSpec)` call হয়, return boolean `dUpdated`-এ জমে।

**ধাপ ২: Hospital.java:51-60 — search, তারপর setter**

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

- Line 52: নিজেরই `searchDoctor` call হয় → repository searchById → D01-এর আসল object-এর reference ফিরে আসে।
- না পেলে line 54 `false` return — Main.java:91 `Doctor not found.` print করে, কোনো input-ই কাজে লাগে না (input আগেই নেওয়া হয়ে গেছে, এটা এই design-এর ছোট্ট অপচয়, কিন্তু simple)।
- পেলে line 56-57 setter দুটো call হয় (Doctor.java:34-39 আর 45-50)। Setter-ও constructor-এর মতো validation করে: খালি name দিলে exception throw করে → Main catch → `Error: Doctor name cannot be empty.`। একটা খেয়াল করার বিষয়: setName সফল হওয়ার পর setSpecialization ব্যর্থ হলে name কিন্তু বদলে গেছে, অথচ save হয়নি — RAM আর file তখন আলাদা থাকে, পরের যেকোনো save-এ RAM-এরটাই file-এ যাবে। Viva-তে এই partial-update trap টা ধরতে পারলে ভালো।
- ID বদলানো যায় না — ID-র কোনো setter-ই নেই, update-এ ID শুধু খোঁজার কাজে লাগে।
- Line 58 saveQuietly file rewrite করে, line 59 `true` return → Main.java:91 `Doctor updated.` print → menu।

## Option 6 — Add Patient

ধরো user `6` চাপল, type দিলো `2` (Emergency), ID `P03`, name `Rina`, age `55`, illness `Stroke`, level `5`। Regular-এর flow-ও একই, পার্থক্য যেখানে সেখানে বলা আছে।

**ধাপ ১: Main.java:94-102 — input**

```java
int type = readInt(sc, "Patient Type (1 = Regular, 2 = Emergency): "); // 95
String pId = sc.nextLine();        // 97  -> "P03"
String pName = sc.nextLine();      // 99  -> "Rina"
int age = readInt(sc, "Age: ");    // 100 -> 55
String illness = sc.nextLine();    // 102 -> "Stroke"
```

Type আর age সংখ্যা বলে `readInt`, বাকিগুলো `nextLine`। Age-তে অক্ষর দিলে readInt আবার জিজ্ঞেস করে।

**ধাপ ২: Main.java:104-112 — type অনুযায়ী object**

- type 1 হলে line 105: `hospital.addPatient(new RegularPatient(pId, pName, age, illness))` — level জিজ্ঞেসই করা হয় না।
- type 2 হলে line 107 আগে level নেওয়া হয় `readInt` দিয়ে, তারপর line 108 `new EmergencyPatient(pId, pName, age, illness, level)`।
- type অন্য কিছু (যেমন 3) হলে line 110 `Invalid patient type.` print করে line 111 break — খেয়াল করো, এই break শুধু switch থেকে বের করে, তাই line 113-এর `Patient added.` print হয় না। কিন্তু ID/name/age/illness input আগেই নেওয়া হয়ে গেছে — type ভুল দিলে সেগুলো নষ্ট হয়।

**ধাপ ৩: Patient.java constructor chain**

`new EmergencyPatient(...)` (Patient.java:127) প্রথমে `super(patientId, name, age, illness)` (line 128) দিয়ে Patient constructor (Patient.java:7-24) চালায়: ID/name/illness খালি কিনা, age positive কিনা check করে। তারপর line 129 `setEmergencyLevel(level)` (Patient.java:136-141) level 1-5-এর মধ্যে কিনা check করে। Level 6 দিলে এখানেই exception → Main catch → `Error: Emergency level must be between 1 and 5.` — object তৈরি হয় না, list/file কিছুই বদলায় না। Regular-এর ক্ষেত্রে শুধু super constructor-টাই চলে (Patient.java:99-101)।

**ধাপ ৪: Hospital.java:71-74 → repository → save**

`addPatient` doctor-এর মতোই: `patientRepo.add(patient)` duplicate ID check করে (আগে P03 থাকলে `Duplicate ID found: P03` error), তারপর saveQuietly। Save-এর সময় `patient.toFileString()` polymorphic ভাবে চলে: Emergency বলে Patient.java:159-162 থেকে লাইন হয় `EMERGENCY|P03|Rina|55|Stroke|5`, Regular হলে Patient.java:119-121 থেকে `REGULAR|...`। এই prefix-টাই restart-এর সময় বলে দেয় কোন subclass বানাতে হবে।

**ধাপ ৫: Main.java:113-114** — `Patient added.` print, break, menu।

## Option 7 — View All Patients

User `7` চাপল। Main.java:116-118 → `hospital.displayAllPatients()` (Hospital.java:103-105) → `patientRepo.displayAll()` (HospitalRepository.java:38-46)।

Option 2-এর সাথে হুবহু একই flow, পার্থক্য শুধু print-এর সময়: list-এ Regular আর Emergency মিশে আছে, কিন্তু প্রতিটা object নিজের `displayPatientDetails()` চালায়। তাই একই loop থেকে এমন output আসে:

```
ID: P01 | Name: Karim | Age: 40 | Illness: Fever | Category: Regular | Priority: 1 | Status: Standard Queue
ID: P02 | Name: Sadia | Age: 30 | Illness: Chest Pain | Category: Emergency | Priority: 5 | Emergency Level: 4/5
```

ভেঙে বললে: print → Patient.java:92 `toString()` → `displayPatientDetails()`। Regular object হলে Patient.java:114 version: আগে `super.displayPatientDetails()` (Patient.java:44-47) মূল অংশটা বানায়, তার ভিতরে `getCategory()` আর `calculateTreatmentPriority()`-ও subclass version-ই চলে (Regular / 1), শেষে `| Status: Standard Queue` যোগ হয়। Emergency হলে Patient.java:154 version: category Emergency, priority `1 + level` = 5, শেষে level যোগ হয়। **একই method call, object অনুযায়ী আলাদা আচরণ — এটাই viva-তে dynamic dispatch দেখানোর সবচেয়ে ভালো জায়গা।**

List খালি হলে `No records found.`। Data বদলায় না, save হয় না।

## Option 8 — Search Patient

ধরো user `8` চাপল, ID দিলো `P02`।

Flow option 3-এর হুবহু: Main.java:120-124 input নিয়ে `hospital.searchPatient(...)` → Hospital.java:99-101 `patientRepo.searchById(id)` → HospitalRepository.java:29-36 loop মিলিয়ে object বা null return → Main.java:123 ternary print।

পার্থক্য print-এ: P02 Emergency বলে output-এ level আর priority 5 আসে (option 7-এর মতোই polymorphic display)। ID না থাকলে `Patient not found.`।

## Option 9 — Remove Patient

ধরো user `9` চাপল, ID দিলো `P02` — যে ward 101-এ admitted আছে। এখানেই doctor remove-এর সাথে পার্থক্য।

**ধাপ ১: Main.java:126-130** — ID নিয়ে `hospital.removePatient(...)`, boolean return ধরে message print-এর প্রস্তুতি।

**ধাপ ২: Hospital.java:76-85 — আগে repository, তারপর সব ward**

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

- Line 77: repository থেকে P02 মোছে (HospitalRepository.java:18-26 index loop), removed = true।
- Line 79-81: **সব ward ঘুরে** `dischargePatient("P02")` call হয় (Ward.java:33-42)। Ward 101-এ P02 ছিল, সেখান থেকে সরে যায়, occupancy 1 কমে। অন্য ward-এ না থাকলে discharge false return করে, সেটা ignore করা হয় — কোনো error না।
- এই ধাপটা না থাকলে ward-এর list-এ এমন patient থেকে যেত যে hospital-এই নেই — ghost admission। Doctor remove-এ উল্টোটা হয়: সেখানে remove **আটকে** দেওয়া হয়, কারণ ward-এর doctor থাকতেই হবে; patient-এর ক্ষেত্রে ward খালি থাকতে পারে, তাই আটকানোর বদলে পরিষ্কার করে দেওয়া হয়।
- Line 82 saveQuietly patients.txt rewrite করে। Ward file-এ save হয় না বলে ward-এর পরিবর্তন শুধু RAM-এ।

**ধাপ ৩: Main.java:129** — `Patient removed.` print → menu। ID না থাকলে removed = false, ward loop-ও চলে না, save-ও হয় না, print হয় `Patient not found.`।

## Option 10 — Update Patient

ধরো user `10` চাপল, ID `P01`, new name `Karim Uddin`, new age `41`, new illness `Flu`।

**ধাপ ১: Main.java:132-142** — চারটা input (age `readInt` দিয়ে), line 140 `hospital.updatePatient(...)` call, boolean ধরে message।

**ধাপ ২: Hospital.java:87-97**

```java
Patient patient = searchPatient(id);   // 88
if (patient == null) { return false; } // 89-91
patient.setName(name);                 // 92
patient.setAge(age);                   // 93
patient.setIllness(illness);           // 94
saveQuietly();                         // 95
return true;                           // 96
```

- Search করে আসল object-এর reference পাওয়া যায়, setter তিনটা (Patient.java:63, 74, 85) validationসহ field বদলায়। Age 0 বা negative দিলে Patient.java:75-76 exception → `Error: Age must be positive.`। তবে option 5-এর মতোই partial-update trap আছে: setName হয়ে যাওয়ার পর setAge ব্যর্থ হলে name বদলে গেছে কিন্তু save হয়নি।
- **Category বদলানো যায় না:** Regular-কে Emergency করা বা level বদলানো এই option-এ নেই, কারণ object-এর class তৈরি হওয়ার পর বদলায় না — category বদলাতে হলে remove করে নতুন করে add করতে হবে। Viva-তে এটা জিজ্ঞেস করলে এটাই উত্তর।
- Save হয়ে `true` return → Main.java:141 `Patient updated.`। ID না থাকলে `Patient not found.`।

## Option 11 — Create Ward

ধরো user `11` চাপল, ward number `102`, supervising doctor ID `D01`।

**ধাপ ১: Main.java:144-150** — ward number `readInt` দিয়ে, doctor ID `nextLine` দিয়ে নিয়ে line 148 `hospital.createWard(102, "D01")` call।

**ধাপ ২: Hospital.java:108-117 — দুইটা check, তারপর তৈরি**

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

- Line 109: `findWard(102)` (Hospital.java:119-126) ward list ঘুরে দেখে 102 আগে আছে কিনা। থাকলে error, ward তৈরি হয় না। (101 দিলে এই error-টাই আসবে।)
- Line 112: doctor ID দিয়ে আসল Doctor object খোঁজা হয়। D99-এর মতো ভুল ID দিলে doc = null → line 114 error। খেয়াল করো: ward-এ doctor-এর ID না, **Doctor object-টাই** রাখা হয় — তাই পরে doctor-এর নাম update করলে ward print-এও নতুন নাম দেখায়, কারণ একই object।
- Line 116: `new Ward(102, doc)` → Ward constructor (Ward.java:11-20) আবার check করে ward number positive কিনা (0 বা negative দিলে এখানে error: `Ward number must be positive.`) আর doctor null কিনা, তারপর খালি admitted listসহ ward তৈরি হয়ে Hospital-এর ward list-এ যোগ হয়।

**ধাপ ৩: Main.java:149** — `Ward created.` print → menu। **Save হয় না** — ward শুধু RAM-এ, restart হলে এই ward থাকবে না।

## Option 12 — View All Wards

User `12` চাপল। Main.java:152-154 → `hospital.displayAllWards()` (Hospital.java:154-162)।

Ward list খালি হলে line 155-157 `No wards created.` print করে return। না হলে line 159-161 loop-এ প্রতিটা ward print হয় — `toString()` (Ward.java:77-80) থেকে এমন লাইন আসে:

```
Ward 101 | Doctor: Rahman | Occupancy: 1/10
Ward 102 | Doctor: Rahman | Occupancy: 0/10
```

Occupancy হলো admitted list-এর size, পাশে `/10` হলো `MAX_CAPACITY`। একই doctor দুই ward চালাতে পারে — সেটা এখানেই দেখা যাচ্ছে। Save হয় না।

## Option 13 — Admit Patient to Ward

ধরো user `13` চাপল, ward number `102`, patient ID `P01`। এই option-এ check সবচেয়ে বেশি — তিন জায়গায় তিন রকম নিয়ম।

**ধাপ ১: Main.java:156-162** — ward number আর patient ID নিয়ে line 160 `hospital.admitPatientToWard(102, "P01")` call।

**ধাপ ২: Hospital.java:128-143 — hospital-স্তরের check**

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

1. Ward আছে কিনা (102 আছে, ঠিক আছে)। না থাকলে error।
2. Patient আছে কিনা (P01 আছে)। না থাকলে error।
3. **সব ward ঘুরে** দেখা হয় patient ইতিমধ্যে কোথাও admitted কিনা। P01 কোথাও নেই, তাই পার হয়ে যায়। কিন্তু P02 দিলে সে ward 101-এ আছে বলে error আসতো: `Patient already admitted in Ward 101.` — একজন patient একসাথে দুই ward-এ থাকতে পারে না। এই নিয়মটা Hospital-এ, কারণ একটা ward নিজে অন্য ward-এর খবর জানে না।

**ধাপ ৩: Ward.java:23-31 — ward-স্তরের check**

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

- Capacity check: ward-এ ইতিমধ্যে 10 জন থাকলে `Ward 102 is full.` error। এই নিয়ম Ward class-এর ভিতরে, তাই menu ছাড়া অন্য কোথা থেকে admit call হলেও capacity ভাঙা যাবে না।
- একই ward-এ duplicate check-টা আসলে ধাপ ২-এর cross-ward check-এর পর আর দরকার পড়ে না, তবু Ward নিজের সুরক্ষার জন্য রেখেছে — Ward class একা ব্যবহার হলেও সে নিজের নিয়ম নিজে রক্ষা করে।
- সব পার হলে line 30 patient ward-এর list-এ যোগ হয়। এখানেও আসল Patient object-এর reference-ই যায়, copy না।

**ধাপ ৪: Main.java:161** — `Patient admitted.` print → menu। Save হয় না (ward RAM-এ)।

## Option 14 — Discharge Patient from Ward

ধরো user `14` চাপল, ward `101`, patient `P02`।

**ধাপ ১: Main.java:164-170** — ward number ও patient ID নিয়ে line 168 `hospital.dischargePatientFromWard(101, "P02")`, boolean return `discharged`-এ জমে।

**ধাপ ২: Hospital.java:146-152** — `findWard(101)` দিয়ে ward খোঁজে; ward না থাকলে line 149 exception → `Error: Ward not found: ...`। থাকলে line 151 `return w.dischargePatient(patientId);` — কাজটা ward-কেই দিয়ে দেয়।

**ধাপ ৩: Ward.java:33-42** — index loop-এ admitted list ঘুরে P02 পেলে remove করে `true`, না পেলে `false` return করে।

**ধাপ ৪: Main.java:169** — true হলে `Patient discharged.`, false হলে `Patient not found in this ward.`।

খেয়াল করো: discharge মানে শুধু ward থেকে বের হওয়া — patient record hospital-এ থেকেই যায়, option 7/8-এ তাকে পাওয়া যাবে, অন্য ward-এ আবার admit-ও করা যাবে। Record মুছতে হলে option 9। Save হয় না।

## Option 15 — View Patients in Ward

ধরো user `15` চাপল, ward number `101`।

**ধাপ ১: Main.java:172-184** — এই একটা option-এ Main নিজে একটু বেশি কাজ করে:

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

**ধাপ ২:** `hospital.findWard(101)` (Hospital.java:119-126) ward object-টা return করে। Main তারপর ward-এর admitted list ধরে প্রতিটা patient print করে — print-এ আবার polymorphic display, তাই Emergency patient-এর levelসহ লাইন আসে।

তিনটা সম্ভাব্য output: ward না থাকলে `Ward not found.`, ward আছে কিন্তু খালি হলে `No patients admitted in this ward.`, না হলে patient-দের তালিকা।

সৎভাবে বললে এটা design-এর দুর্বল জায়গা: অন্য option-এ Main শুধু Hospital-কে call করে, এখানে Main সরাসরি Ward object ধরে তার list ঘাঁটছে। Hospital-এ `displayWardPatients(wardNumber)` জাতীয় method থাকলে pattern-টা পুরোপুরি একরকম হতো। Viva-তে teacher ধরলে এটা স্বীকার করে বলা যায় কীভাবে ঠিক করা যেত।

## Option 16 — Search Patients by Illness

ধরো user `16` চাপল, illness দিলো `fever` (ছোট হাতের)।

**ধাপ ১: Main.java:186-189** — illness নিয়ে `hospital.searchPatientsByIllness("fever")` call। Return value নেই, print Hospital-এর ভিতরেই হয়।

**ধাপ ২: Hospital.java:165-176**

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

- সব patient ঘুরে illness মেলানো হয় `equalsIgnoreCase` দিয়ে, তাই `fever` দিলেও Karim-এর `Fever` মিলে যায়। Input-এর দুই পাশে space থাকলে `trim()` সেটা কেটে দেয়।
- এটা **exact match**: `Fev` বা `Fever and cold` দিলে মিলবে না, partial search এখানে নেই।
- একাধিক patient-এর একই illness হলে সবাই print হয় — searchById-র মতো প্রথমটায় থামে না, পুরো list ঘোরে। `found` flag দিয়ে বোঝা হয় একজনও মিলল কিনা; না মিললে line 174 message।
- Print polymorphic, save হয় না।

## Option 17 — View Emergency Patients

User `17` চাপল। কোনো input নেই।

**ধাপ ১: Main.java:191-193** — `hospital.displayEmergencyPatients()` call।

**ধাপ ২: Hospital.java:178-189**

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

- List-এ সবাই `Patient` reference হিসেবে আছে, তাই কে Emergency সেটা জানতে `instanceof` দিয়ে আসল type check করা হয়। P02 আর P03 (option 6-এ যোগ করা) print হবে, P01 হবে না।
- `instanceof` এখানে শুধু **filter** করার জন্য; print-এর কাজটা polymorphic display-ই করে। Viva trap: "instanceof ব্যবহার করলে তো polymorphism-এর সুবিধা গেল?" — উত্তর: display/priority-র জন্য কোনো if-else নেই, শুধু কোনগুলো দেখাব সেই বাছাইয়ে type জানা দরকার, সেখানেই instanceof।
- Emergency কেউ না থাকলে line 187 message। Save হয় না।

## Option 18 — Save & Exit

User `18` চাপল।

**ধাপ ১: Main.java:195-198**

```java
case 18:                          // 195
    hospital.saveAllData();       // 196
    System.out.println("Data saved. Exiting..."); // 197
    break;                        // 198
```

**ধাপ ২: Hospital.java:192-195** — `saveAllData()` দুইটা file-ই rewrite করে: doctors.txt-তে প্রতি doctor এক লাইন, patients.txt-তে প্রতি patient এক লাইন (prefixসহ)। আসলে প্রতিটা add/remove/update-এই saveQuietly দিয়ে save হয়ে গেছে, তাই এই শেষ save-টা মূলত নিশ্চিতকরণ — তবু রাখা হয়েছে যাতে exit-এর মুহূর্তের অবস্থাটাই file-এ থাকে।

**ধাপ ৩: loop শেষ** — break-এর পর while শর্ত `choice != 18` false হয়ে যায়, loop থেকে বেরিয়ে Main.java:207 `sc.close()` Scanner বন্ধ করে, main শেষ, program বন্ধ।

**Error হলে:** saveAllData `IOException` throw করতে পারে, সেটা Main.java:203 catch-এ গিয়ে `Error: ...` print করে — কিন্তু তবু loop শেষ হয়ে program বন্ধই হবে, কারণ choice তখন 18। অর্থাৎ file লিখতে ব্যর্থ হলেও program আটকে থাকে না; তবে আগের saveQuietly গুলো সফল হয়ে থাকলে data এমনিতেই file-এ আছে।

Restart করলে startup flow অনুযায়ী doctor/patient ফিরে আসে, ward আসে না — demo-তে persistence দেখাতে exit-এর পর আবার run করে option 2 আর 7 দেখালেই হবে।

---

## Error flow — এক জায়গায় সব

যেকোনো option-এ exception হলে পথ একটাই: যেখানে throw হয়েছে সেখান থেকে সোজা Main.java:203-205 catch → `Error: <message>` print → menu আবার। মাঝখানের method গুলো অর্ধেক পথে থেমে যায়, কিন্তু সাধারণত data অর্ধেক বদলায় না, কারণ check গুলো change-এর আগেই হয়: duplicate ID check add-এর আগে, capacity check admit-এর আগে, supervising-doctor check remove-এর আগে। দুইটা ব্যতিক্রম মনে রাখো:

1. **Partial update:** update-এ প্রথম setter সফল, দ্বিতীয়টা ব্যর্থ হলে RAM বদলে যায় কিন্তু save হয় না (option 5 আর 10)।
2. **Input আগেই নেওয়া:** update/search-এ ID না থাকলেও বাকি input গুলো আগেই নেওয়া হয়ে যায়, তারপর "not found" আসে (option 5, 6-এর ভুল type, 10)।

## Viva demo order

এই order-এ দেখালে সব concept একবারে cover হয়:

1. Option 1: doctor যোগ (D01, Rahman, Cardiology) — constructor validation, repository, save।
2. Option 6: Regular patient (P01, Karim, 40, Fever), তারপর আবার 6: Emergency (P02, Sadia, 30, Chest Pain, level 4)।
3. Option 7: দুজনের আলাদা display/priority — dynamic dispatch।
4. Option 11: ward 101, doctor D01। Option 13: P02-কে admit। Option 15: ward-এর patient। Option 12: occupancy 1/10।
5. Option 4-এ D01 remove করতে গিয়ে error দেখানো — supervising doctor trap।
6. Option 16: illness `fever` search। Option 17: emergency list।
7. Option 18: exit → আবার run → option 2/7 দিয়ে persistence, option 12 দিয়ে ward যে থাকে না সেটাও সৎভাবে বলা।
