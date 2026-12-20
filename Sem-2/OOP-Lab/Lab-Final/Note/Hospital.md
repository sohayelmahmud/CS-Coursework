# Hospital.java — controller class

`Hospital` হলো পুরো system-এর মাঝখানের class। [[Main]] শুধু menu দেখিয়ে এই class-এর method call করে; আসল নিয়ম (duplicate ID, ward capacity, supervising doctor, file save) এখান থেকে অন্য class-এ ছড়িয়ে যায়। এক কথায়: **Main = মুখ, Hospital = মাথা, Repository/Ward/Storage = হাত।**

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

## Field আর constructor (line 6–20)

পাঁচটা private field: দুইটা repository, ward-এর list, দুইটা file storage। Private কারণ বাইরে থেকে কেউ সরাসরি list ধরে বদলে ফেলতে পারবে না — সব change Hospital-এর method দিয়ে যাবে, যেখানে নিয়ম check হয়। Constructor-এ সবগুলো `new` করে খালি অবস্থায় তৈরি করা হয়; storage-কে file-এর নাম (`doctors.txt`, `patients.txt`) এখানেই বলে দেওয়া হয়, যাতে storage class নিজে file name hardcode না করে।

- **না দিলে:** field শুধু declare করে `new` না করলে প্রথম ব্যবহারেই `NullPointerException`।
- **Alternative:** field declare করার জায়গাতেই সমান চিহ্ন দিয়ে `new ...` লেখা যেত; constructor-এ রাখা পরিষ্কার, কারণ object তৈরির সব কাজ এক জায়গায়।
- **Trap:** constructor data load করে না। Load আলাদা `loadAllData()` — কারণ load fail হলে Main সেটা ধরে message দেখায়; constructor-এর ভিতরে load রাখলে Hospital object-ই তৈরি হতো না।

## saveQuietly() (23–29)

প্রতিটা change-এর পর `saveAllData()` call করে, কিন্তু `IOException` নিজেই catch করে message ছাপায়। নামের "Quietly" মানে: save fail হলেও program crash করবে না, শুধু জানিয়ে দেবে। Private, কারণ বাইরের কারো এটা call করার দরকার নেই — add/remove/update নিজেরাই save করে।

- **না দিলে:** হয় প্রতিটা method-এ try-catch লিখতে হতো (একই code বারবার), নয়তো শুধু exit-এ save হতো — program হঠাৎ বন্ধ হলে সব নতুন data হারাত।
- **Alternative:** প্রতিটা method `throws IOException` declare করে Main-কে সামলাতে দেওয়া। কিন্তু তখন "doctor added" message-এর আগেই error আসত, user বুঝত না add হয়েছে কিনা। এখানে add আগে, save পরে, save fail হলে আলাদা message।
- **Trap:** save fail হলেও memory-তে data থাকে, শুধু file-এ যায় না। পরের successful save-এ পুরো list আবার লেখা হয় বলে হারানো data ফিরে আসে।

## Doctor operation

### addDoctor (32–35)
`doctorRepo.add(doctor)` → repository duplicate ID check করে list-এ রাখে → `saveQuietly()` file-এ লেখে। Hospital নিজে duplicate check করে না, repository-র কাজ repository-কেই দেয়।
- **Trap:** duplicate ID হলে repository exception ছোড়ে, save পর্যন্ত পৌঁছায়ই না — file আগের অবস্থাতেই থাকে, ঠিক যেমনটা চাই।

### removeDoctor (37–49)
আগে সব ward ঘুরে দেখে এই doctor কোনো ward-এর supervising কিনা; হলে `IllegalStateException` — কারণ নিয়ম হলো প্রতিটা ward-এর ঠিক একজন supervising doctor থাকতেই হবে, doctor মুছে ফেললে ward doctor-ছাড়া হয়ে যেত। তারপর repository থেকে remove; সত্যিই remove হলে তবেই save। Return `true/false` দিয়ে Main বোঝে "removed" নাকি "not found" ছাপাবে।
- **Alternative:** doctor remove করে ward-গুলোও মুছে ফেলা, বা অন্য doctor auto-assign করা — দুটোই user-কে না জানিয়ে data বদলে ফেলে, তাই reject করাই নিরাপদ।
- **Trap:** `IllegalStateException` বনাম `IllegalArgumentException` — argument ঠিক আছে, কিন্তু system-এর বর্তমান অবস্থায় কাজটা করা যাচ্ছে না, তাই State। Viva-তে এই পার্থক্য জিজ্ঞেস করতে পারে।

### updateDoctor (51–60)
আগে `searchDoctor(id)`; না পেলে `false` return। পেলে setter দিয়ে name/specialization বদলায় — validation setter-এর ভিতরেই আছে, তাই খালি নাম দিলে exception। শেষে save, `true`।
- **ID update হয় না** — ID হলো identity; বদলালে ward-এর supervising reference আর file record-এর মিল ভেঙে যেত। Teacher ID বদলাতে বললে: remove করে নতুন ID দিয়ে add, অথবা সব reference খুঁজে বদলাতে হবে — এই design-এ ইচ্ছা করেই রাখা হয়নি।
- **Trap:** search করে পাওয়া object-টাই আসল object (reference), copy নয়। তাই setter বদলালেই list-এর ভিতরের doctor বদলে যায়, আলাদা করে list-এ আবার রাখতে হয় না।

### searchDoctor / displayAllDoctors (62–68)
শুধু repository-কে delegate করে। ছোট মনে হলেও দরকার: Main যেন repository-কে সরাসরি না চেনে। পরে storage বদলালে Main-এ হাত দিতে হবে না।

## Patient operation

Doctor-এর মতোই pattern, দুটো পার্থক্য:

### removePatient (76–85)
Repository থেকে remove হওয়ার পর **সব ward থেকে discharge** করে দেওয়া হয়। না করলে ward-এর list-এ এমন patient থেকে যেত যে hospital-এই নেই — "ghost admission"। Doctor-এর ক্ষেত্রে উল্টোটা (remove আটকানো), কারণ ward-এর doctor বাধ্যতামূলক, কিন্তু patient বাধ্যতামূলক নয়। এই অসামঞ্জস্যের কারণ viva-তে বলতে পারতে হবে।

### updatePatient (87–97)
Name/age/illness বদলায়। **Category আর emergency level বদলায় না** — Regular থেকে Emergency করতে হলে object-এর class-ই বদলাতে হতো, Java-তে object-এর class বদলানো যায় না; remove করে নতুন করে add করতে হবে। Teacher জিজ্ঞেস করলে এটাই উত্তর।

`addPatient`-এ parameter type `Patient`, কিন্তু আসে `RegularPatient`/`EmergencyPatient` object — polymorphism-এর শুরু এখানেই।

## Ward operation

### createWard (108–117)
তিন ধাপ: একই নম্বরের ward আছে কিনা check → doctor ID দিয়ে doctor খোঁজা, না পেলে exception → `new Ward(wardNumber, doc)` list-এ যোগ। খেয়াল করো: Ward-কে doctor-এর **ID নয়, আসল Doctor object** দেওয়া হয়। তাই পরে doctor-এর নাম update হলে ward-এর display-তেও নতুন নাম দেখায় — একটাই object, দুই জায়গা থেকে reference।
- **Alternative:** ward-এ শুধু doctorId রেখে প্রতিবার search করা — তখন প্রতিটা display-তে search লাগত, আর doctor remove হলে ward ভাঙা reference ধরে থাকত।
- **Trap:** ward file-এ save হয় না। Restart-এ ward আবার তৈরি করতে হয়। Requirement ছিল doctor/patient persist করা; ward persist করতে বললে ward number + doctorId + admitted patient ID-গুলো file-এ রেখে load-এর সময় doctor/patient load হওয়ার **পরে** reconstruct করতে হবে।

### findWard (119–126)
List ঘুরে নম্বর মিললে ward return, না মিললে `null`। `createWard`, `admitPatientToWard`, `dischargePatientFromWard` আর Main-এর option 15 — চার জায়গায় ব্যবহৃত, তাই আলাদা method।

### admitPatientToWard (128–144)
Check-এর ক্রমটাই আসল: ward আছে? → patient আছে? → patient অন্য কোনো ward-এ already admitted? → তারপর `w.admitPatient(p)`, যেখানে capacity 10 আর same-ward duplicate check হয়। অর্থাৎ **cross-ward নিয়ম Hospital-এ, নিজের ward-এর নিয়ম Ward-এ** — যার নিয়ম, তার কাছেই check।
- **না দিলে double-admission check:** একই patient দুই ward-এ থাকতে পারত, occupancy হিসাব ভুল হতো।
- **Trap:** capacity check Hospital-এ না করে Ward-এ কেন? কারণ capacity ward-এর নিজের property; অন্য জায়গা থেকে admit করলেও নিয়মটা Ward নিজেই রক্ষা করবে।

### dischargePatientFromWard / displayAllWards (146–162)
Discharge: ward খুঁজে Ward-কেই কাজটা দেয়, `true/false` ফেরত। Display: খালি হলে message, নাহলে প্রতিটা ward print — print মানেই `Ward.toString()` call, যেখানে occupancy/10 দেখায়।

## Report: searchPatientsByIllness (165–176), displayEmergencyPatients (178–189)

দুটোতেই `found` flag pattern: loop-এর আগে `false`, match পেলে print করে `true`, শেষে `false` থাকলে "not found" message। Flag না থাকলে বোঝা যেত না খোঁজা শেষে কিছু পাওয়া গেছে কিনা।
- Illness match `equalsIgnoreCase` + `trim()` — "fever", "Fever", " Fever " সব মিলবে। কিন্তু আংশিক match হবে না: "fev" লিখলে পাওয়া যাবে না। Teacher partial search চাইলে `contains` ব্যবহার করতে হবে — সেটা change scenario হিসেবে বলা যায়।
- Emergency filter-এ `instanceof EmergencyPatient` — এখানে `instanceof` শুধু **বাছাই** করার জন্য, display-এর জন্য নয়। Display polymorphic-ই থাকে। Viva trap: "instanceof ব্যবহার মানেই polymorphism ভাঙলে?" — উত্তর: না, category অনুযায়ী filter করতে type জানতেই হয়; আচরণের পার্থক্য (priority/display) এখনো overridden method দিয়েই হয়।

## File operation: saveAllData (192–195), loadAllData (197–203)

Save: দুই storage-কে repository-র list দিয়ে দেয়; প্রতিটা storage নিজের file পুরো rewrite করে। Load: দুই storage থেকে list এনে `setAll` দিয়ে repository-তে বসায়। দুটোই `throws IOException` — error সামলানোর দায়িত্ব caller-এর (Main startup-এ, saveQuietly মাঝখানে)।
- **ক্রম গুরুত্বপূর্ণ:** load-এ doctor আগে, patient পরে — যদিও এখন ward load হয় না বলে ক্রমে কিছু যায় আসে না; ward persist যোগ করলে ward সবার শেষে load করতে হবে, কারণ ward doctor/patient object reference ধরে।
- **Trap:** load-এর সময় duplicate ID check হয় না (`setAll` সরাসরি list বসায়)। File হাতে edit করে duplicate ID ঢোকালে দুটোই ঢুকে যাবে, search প্রথমটাকে পাবে। এটা জানা সীমাবদ্ধতা — file program-এর নিজের লেখা বলেই ধরে নেওয়া হয়েছে।


## প্রতিটা function-এর call chain আলাদা করে

Group করে বলা function-গুলোসহ সবকটার chain — কোন line থেকে কোথায় call, return/print/save কী:

| Function | Call chain |
|---|---|
| `addDoctor` 32 | Main:63 → Hospital:33 `doctorRepo.add` (Repository:11, duplicate হলে exception, save হয় না) → 34 `saveQuietly` → 25 `saveAllData` → 193/194 দুই storage save → Main:64 "Doctor added." |
| `removeDoctor` 37 | Main:79 → 38–42 ward loop: `Ward:57` supervising doctor-এর `Doctor:26` ID মিললে IllegalState exception → Main:204 "Error: ..."। না মিললে 44 `doctorRepo.remove` (Repository:18) → true হলে 46 save → 48 return → Main:80 message |
| `updateDoctor` 51 | Main:90 → 52 `searchDoctor` → 63 `doctorRepo.searchById` (Repository:29) → null হলে 54 false → Main:91 "not found"। পেলে 56–57 `Doctor:34/45` setter (খালি হলে exception) → 58 save → 59 true |
| `searchDoctor` 62 | Main:73 → 63 `doctorRepo.searchById` (Repository:29, `Doctor:22` getId মিলিয়ে) → object/null return → Main:74 print (object হলে `Doctor:66` toString) বা "not found" |
| `displayAllDoctors` 66 | Main:68 → 67 `doctorRepo.displayAll` (Repository:38) → খালি হলে "No records found.", নাহলে প্রতিটা print-এ `Doctor:66` toString। Return নেই |
| `addPatient` 71 | Main:105/108 (Regular/Emergency object তৈরি) → 72 `patientRepo.add` (Repository:11, `Patient:51` getId duplicate check) → 73 saveQuietly → storage-এ subclass অনুযায়ী REGULAR/EMERGENCY line → Main:113 "Patient added." |
| `removePatient` 76 | Main:128 → 77 `patientRepo.remove` (Repository:18) → false হলে 84 return, save নেই → Main:129 "not found"। true হলে 79–81 সব ward-এ `Ward:33` dischargePatient → 82 save → Main:129 "Patient removed." |
| `updatePatient` 87 | Main:140 → 88 `searchPatient` → 100 `patientRepo.searchById` → null হলে 90 false। পেলে 92–94 `Patient:63/74/85` setter (age ≤0 বা খালি হলে exception; মাঝপথে exception হলে আগের setter-এর change থেকে যায়, save হয় না) → 95 save → 96 true |
| `searchPatient` 99 | Main:122 → 100 `patientRepo.searchById` (Repository:29) → object/null → Main:123 print (`Patient:93` toString → subclass display) বা "not found" |
| `displayAllPatients` 103 | Main:117 → 104 `patientRepo.displayAll` (Repository:38) → প্রতিটা print-এ subclass-এর display (Regular:114 / Emergency:154) |
| `createWard` 108 | Main:148 → 109 `findWard` (119) duplicate হলে exception → 112 `searchDoctor` → 63 repository search, null হলে 114 exception → 116 `new Ward` (`Ward:11` validation) list-এ add → Main:149 "Ward created."। **Save হয় না** — ward file-এ নেই |
| `findWard` 119 | 120–124 wards loop, `Ward:53` নম্বর মিললে সেই Ward object, নাহলে 125 null। Caller: createWard:109, admit:129, discharge:147, Main case 15:174 |
| `admitPatientToWard` 128 | Main:160 → 129 findWard, null হলে exception → 133 searchPatient, null হলে exception → 137–142 সব ward-এ `Ward:44` findPatientById, কোথাও থাকলে IllegalState → 143 `Ward:23` admitPatient (capacity/duplicate check, তারপর add) → Main:161 "Patient admitted."। Save হয় না |
| `dischargePatientFromWard` 146 | Main:168 → 147 findWard, null হলে exception (Main:204 error) → 151 `Ward:33` dischargePatient → true/false return → Main:169 message। Save হয় না |
| `displayAllWards` 154 | Main:153 → 155 খালি হলে "No wards created." → নাহলে 160 প্রতিটা print-এ `Ward:77` toString (doctor-এর নাম `Doctor:30` getName, occupancy/10) |
| `searchPatientsByIllness` 165 | Main:188 → 167 `patientRepo.getAll()` (Repository:52) loop → 168 `Patient:81` getIllness equalsIgnoreCase+trim মিললে 169 print (subclass display) → একটাও না মিললে 174 "No patients found..." |
| `displayEmergencyPatients` 178 | Main:192 → 180 getAll loop → 181 `instanceof EmergencyPatient` হলে 182 print (Emergency display:154, levelসহ) → কেউ না থাকলে 187 message |
| `saveAllData` 192 | Caller দুইজন: saveQuietly:25 আর Main case 18:196। 193 `doctorStorage.saveRecords(doctorRepo.getAll())` → DoctorFileStorage:16; 194 একইভাবে PatientFileStorage:16। IOException উপরে যায় — saveQuietly ধরলে message, case 18-এ Main:203 catch |
| `loadAllData` 197 | Main:25 → 198 DoctorFileStorage:25 loadRecords → 199 `doctorRepo.setAll` (Repository:56) → 201 PatientFileStorage:25 → 202 `patientRepo.setAll` → Main:26 "Data loaded successfully." |

**Concrete trace — ধরো D1 Ward 101-এর supervising, menu 4-এ D1 remove চাইলে:** Main:79 call → Hospital:38 loop-এ Ward 101 → 39 `getSupervisingDoctor().getDoctorId()` = "D1" মিলে যায় → 40 IllegalStateException, repository পর্যন্ত পৌঁছায়ই না, file-ও বদলায় না → Main:203 catch → "Error: Doctor supervises Ward 101..." → আবার menu। অর্থাৎ doctor-ও থাকে, ward-ও থাকে।

## Viva প্রশ্ন (সংক্ষিপ্ত)

- **Hospital class কেন, সব Main-এ রাখলে হতো না?** হতো, কিন্তু তখন menu আর logic মিশে যেত; GUI যোগ করলে পুরোটা আবার লিখতে হতো। এখন GUI শুধু এই method-গুলোই call করবে।
- **Repository আলাদা কেন, Hospital-এই list রাখলে?** Doctor/patient দুই জায়গায় একই add/remove/search code লাগত; generic repository একবার লিখে দুইবার ব্যবহার।
- **Save প্রতিবার কেন, exit-এ একবার নয়?** হঠাৎ বন্ধ হলে data হারানো আটকাতে। খরচ: প্রতিবার পুরো file rewrite — এই scale-এ সমস্যা নয়, হাজার হাজার record হলে append/update আলাদা ভাবতে হতো।
- **নতুন entity (Nurse) যোগ করতে হলে?** Nurse class + `HospitalRepository<Nurse>` + storage + এখানে operation method + Main-এ option। Repository/storage pattern একই থাকবে।
