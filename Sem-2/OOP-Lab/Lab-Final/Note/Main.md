# Main.java — menu আর input layer

`Main`-এর কাজ তিনটা: menu দেখানো, user-এর input নেওয়া, switch দিয়ে ঠিক করা কোন operation চলবে। **কোনো hospital নিয়ম এখানে নেই** — duplicate, capacity, validation সব [[Hospital]] আর entity class-এ। এই ভাগের কারণ: GUI বানালে শুধু এই ফাইল বদলাবে, button-গুলো একই Hospital method call করবে।

```mermaid
flowchart TD
    subgraph User["User"]
        A["১. User → Main: option নম্বর + input"]
        H["৮. Main → User: message / error দেখা"]
    end
    subgraph Main["Main"]
        B["২. নিজের ভিতরে: readInt() দিয়ে নিরাপদে সংখ্যা পড়া"]
        C["৩. Main → Hospital: operation method call"]
        I["৯. আবার menu"]
    end
    subgraph Hospital["Hospital"]
        D["৪. Hospital → Repository / Ward: নিয়ম check + data change"]
        F["৬. Hospital → FileStorage: saveQuietly() — change হলে"]
        G["৭. Hospital → Main: true/false/object/exception ফেরত"]
    end
    subgraph RepoWard["Repository / Ward"]
        E["৫. Repository / Ward → Hospital: ফলাফল / exception ফেরত"]
    end
    A --> B
    B -->|"self-call"| B
    B --> C --> D --> E --> F --> G --> H --> I
```

## readInt() (7–17)

সংখ্যা পড়ার একমাত্র রাস্তা। পুরো line পড়ে `Integer.parseInt` দিয়ে সংখ্যায় বদলায়; letter দিলে `NumberFormatException` ধরে আবার চায়। `while(true)` loop থেকে বেরোনোর একমাত্র পথ সফল parse-এর `return`।

- **কেন `sc.nextInt()` নয়:** `nextInt()` letter পেলে crash করে, আর সংখ্যার পরের newline buffer-এ থেকে যায় — পরের `nextLine()` সেই ফাঁকা newline-টাই পড়ে ফেলে, নাম/illness ফাঁকা হয়ে যায়। এটা Java Scanner-এর সবচেয়ে পরিচিত trap। Line ধরে পড়লে দুটো সমস্যাই নেই।
- **Alternative:** প্রতিটা জায়গায় আলাদা try-catch — একই code সাত জায়গায়। একটা helper method-এ রাখায় menu choice, patient type, age, emergency level, ward number সব একইভাবে নিরাপদ।
- **Trap:** `trim()` না থাকলে " 5 " দিলে parse fail করত। আর বিশাল সংখ্যা (int-এর সীমার বাইরে) দিলেও NumberFormatException-ই আসবে, আবার চাইবে — crash নয়।

## main() — startup (20–29)

Scanner আর Hospital তৈরি, তারপর `loadAllData()` try-catch-এ। Load fail হলেও program থামে না, message দেখিয়ে খালি data নিয়ে menu-তে যায়।

- **না দিলে load:** প্রতিবার program খালি hospital দিয়ে শুরু হতো, file-এ save করা record কখনো ফিরত না — persistence-এর পুরো উদ্দেশ্যই ব্যর্থ।
- **Trap:** file না থাকলে load exception দেয় না, খালি list ফেরত দেয় (storage class সামলায়)। তাই প্রথম run-এও "Data loaded successfully" দেখায়।

## Menu loop (31–53)

`choice = 0` দিয়ে শুরু যাতে loop-এ ঢোকে; শর্ত `choice != 18` — 18 মানেই exit। প্রতিবার menu ছাপিয়ে `readInt` দিয়ে choice নেয়, তারপর পুরো switch একটা try-catch-এর ভিতরে (55–205)।

- **Try-catch switch-এর বাইরে কেন:** যেকোনো case-এ exception (duplicate ID, ward full, invalid age) এলে catch ধরে `Error: message` ছাপায়, loop ঘুরে আবার menu। একটা ভুল input-এ program মরে না — demo/viva-তে এটাই বাঁচায়।
- **Alternative:** প্রতিটা case-এ আলাদা catch — অকারণে লম্বা, আর একটা বাদ পড়লেই crash।
- **Trap:** `default` case না থাকলে 99 দিলে কিছুই হতো না, নীরবে আবার menu আসত — user বুঝত না ভুল হয়েছে।

## Case ধরে flow

### Doctor: case 1–5
- **1 Add:** ID/name/specialization পড়ে `new Doctor(...)` বানিয়ে সরাসরি `hospital.addDoctor(...)`-এ পাঠায়। Validation Doctor constructor-এ — খালি নাম দিলে object-ই তৈরি হয় না, exception catch-এ যায়, "Doctor added" ছাপা হয় না। Message-টা call-এর **পরে** বলেই সফল হলেই ছাপা হয়।
- **2 View / 3 Search:** search-এ ternary `d != null ? d : "Doctor not found."` — object print মানেই `toString()`। Null check না থাকলে "null" ছাপা হতো, user বুঝত না।
- **4 Remove / 5 Update:** Hospital `true/false` ফেরত দেয়, Main শুধু সেই অনুযায়ী message বাছে। Update-এ নতুন name/specialization আগেই পড়ে নেয় — doctor না থাকলেও input চাইবে, এটা ছোট UX খুঁত; আগে search করে তারপর input নেওয়া যেত, কিন্তু তখন Main-কে দুইবার Hospital call করতে হতো। Viva-তে জিজ্ঞেস করলে এভাবেই বলবে।

### Patient: case 6–10
- **6 Add** সবচেয়ে গুরুত্বপূর্ণ case। আগে type (1 Regular / 2 Emergency), তারপর সাধারণ তথ্য, Emergency হলেই কেবল level চায়। Type অনুযায়ী `new RegularPatient(...)` বা `new EmergencyPatient(...)` — **কোন class-এর object তৈরি হবে সেটা runtime-এ user-এর input ঠিক করে**, আর দুটোই `addPatient(Patient)`-এ যায়। এটাই polymorphism-এর জীবন্ত উদাহরণ।
- **Trap:** type 3 দিলে "Invalid patient type" ছাপিয়ে `break` — কিন্তু খেয়াল করো, ততক্ষণে ID/name/age/illness পড়া হয়ে গেছে। আরেকটা trap: level 6 দিলে EmergencyPatient constructor exception ছোড়ে, patient add হয় না।
- **7 View:** একই loop-এ Regular আর Emergency আলাদা display দেখায় — Main জানে না কে কোনটা, overridden method নিজে ঠিক করে। Dynamic dispatch দেখানোর সেরা জায়গা demo-তে।
- **8/9/10** doctor-এর মতোই pattern: search-এ null check, remove/update-এ boolean message।

### Ward: case 11–15
- **11 Create:** ward number `readInt`, doctor ID line-এ পড়ে `createWard`। Doctor না থাকলে/duplicate ward হলে exception message।
- **12 View:** occupancyসহ ward list।
- **13 Admit / 14 Discharge:** শুধু নম্বর আর ID পাঠায়; সব check Hospital/Ward-এ। Discharge-এ boolean দিয়ে "discharged" বনাম "not found in this ward" — ward-ই না থাকলে কিন্তু exception, দুটো আলাদা পথ। এই পার্থক্য viva-তে ধরতে পারে: ward না থাকা = ভুল input (exception), patient ward-এ না থাকা = স্বাভাবিক ফলাফল (false)।
- **15 View patients in ward:** একমাত্র case যেখানে Main সরাসরি Ward object ধরে (`hospital.findWard(...)`) নিজে loop চালায়। তিন অবস্থা: ward নেই / ward খালি / patient list। Alternative ছিল Hospital-এ `displayWardPatients()` method — সেটা বেশি পরিষ্কার হতো; এখনকারটা কাজ করে, কিন্তু "Main-এ logic নেই" দাবিটা এখানে একটু দুর্বল। সত্যি কথাটা জানা থাকলে viva-তে আটকাবে না।

### Report আর exit: case 16–18
- **16 Illness search / 17 Emergency list:** input পাঠিয়ে দেওয়া ছাড়া Main-এর কাজ নেই, print Hospital-এর ভিতরে।
- **18 Save & Exit:** `saveAllData()` আবার call করে — যদিও প্রতিটা change-এই save হয়েছে। এটা শেষ নিরাপত্তা: কোনো save fail হয়ে থাকলে exit-এর সময় আবার চেষ্টা। তারপর loop শর্ত `choice != 18` false হয়ে বেরিয়ে `sc.close()`।
- **Trap:** exit-এ save exception এলে catch ধরে error ছাপাবে, কিন্তু choice তখনো 18 — loop থেকে বেরিয়ে program বন্ধ হবেই। অর্থাৎ save fail হলেও আটকে থাকবে না।


## প্রতিটা case-এর call chain আলাদা করে

| Case | Chain (Main line → কোথায় → ফল) |
|---|---|
| 1 Add Doctor | 57–62 input → 63 `new Doctor` (Doctor:6 validation) → `Hospital:32` addDoctor → Repository:11 duplicate check → saveQuietly→file → 64 "Doctor added."। Duplicate/খালি হলে exception → 203 catch, 64 ছাপা হয় না |
| 2 View Doctors | 68 `Hospital:66` → Repository:38 displayAll → প্রতিটা print-এ Doctor:66 toString; খালি হলে "No records found." |
| 3 Search Doctor | 72–73 ID পড়ে `Hospital:62` → Repository:29 searchById → object/null → 74 ternary print বা "Doctor not found." |
| 4 Remove Doctor | 78–79 ID → `Hospital:37`: supervising হলে exception→203 error; নাহলে Repository:18 remove → true হলে save → 80 "Doctor removed." / false হলে "Doctor not found." |
| 5 Update Doctor | 84–89 ID+নতুন তথ্য আগে পড়ে → 90 `Hospital:51` → search, না পেলে false→91 "not found"; পেলে Doctor setter→save→91 "Doctor updated." |
| 6 Add Patient | 95 type readInt → 96–102 ID/name/age/illness → type 1 হলে 105 `new RegularPatient` (Patient:99), type 2 হলে 107 level পড়ে 108 `new EmergencyPatient` (Patient:127, level validation) → `Hospital:71` → Repository add → save (REGULAR/EMERGENCY line) → 113 "Patient added."। Type অন্য হলে 110 "Invalid patient type.", add হয় না |
| 7 View Patients | 117 `Hospital:103` → Repository:38 → প্রতিটা print-এ subclass display (Regular:114/Emergency:154) |
| 8 Search Patient | 121–122 ID → `Hospital:99` → Repository:29 → 123 print (subclass display) বা "Patient not found." |
| 9 Remove Patient | 127–128 ID → `Hospital:76`: Repository remove true হলে সব ward থেকে discharge+save → 129 "Patient removed."; false হলে "Patient not found.", save নেই |
| 10 Update Patient | 133–139 ID+নতুন name/age/illness → 140 `Hospital:87` → search→setter (Patient:63/74/85)→save → 141 "Patient updated." / "Patient not found." |
| 11 Create Ward | 145 ward number readInt, 146–147 doctor ID → 148 `Hospital:108`: duplicate ward/doctor না পেলে exception→203 error; ঠিক হলে `new Ward` (Ward:11) → 149 "Ward created."। File save নেই |
| 12 View Wards | 153 `Hospital:154` → খালি হলে message, নাহলে প্রতিটা Ward:77 toString (occupancy/10) |
| 13 Admit | 157 ward number, 158–159 patient ID → 160 `Hospital:128`: ward/patient না থাকলে বা অন্য ward-এ admitted হলে exception; তারপর Ward:23 capacity check+add → 161 "Patient admitted." |
| 14 Discharge | 165 ward number, 166–167 patient ID → 168 `Hospital:146`: ward না থাকলে exception→203 error; ward থাকলে Ward:33 → 169 "Patient discharged." / "Patient not found in this ward." |
| 15 View Ward Patients | 173 ward number → 174 `Hospital:119` findWard সরাসরি Ward object return → null হলে 176 "Ward not found.", `Ward:68` list খালি হলে 178 message, নাহলে 180–182 loop-এ প্রতিটা patient print (subclass display)। একমাত্র case যেখানে Main নিজে Ward ধরে |
| 16 Illness Search | 187 illness পড়ে 188 `Hospital:165` → getAll loop, match print, না মিললে সেখানেই message। Main-এ return/print নেই |
| 17 Emergency List | 192 `Hospital:178` → instanceof filter করে print বা "No emergency patients found." |
| 18 Save & Exit | 196 `Hospital:192` saveAllData → দুই storage পুরো file rewrite → 197 "Data saved. Exiting..." → loop শর্ত false → 207 scanner close। Save-এ IOException হলে 203 catch error ছাপায়, তবু choice 18 বলে program বন্ধ হয় |

**Concrete trace — menu 4, ID D01, কিন্তু D01 Ward 101-এর supervising:** 52 readInt choice 4 → 55 switch case 4 (77) → 79 `hospital.removeDoctor("D01")` → Hospital:38 ward loop → 39 ID মিলে IllegalStateException → switch থেকে লাফ দিয়ে 203 catch → "Error: Doctor supervises Ward 101. Assign another doctor first." → loop ঘুরে আবার menu। "Doctor removed." ছাপা হয় না, file-ও আগের মতোই। Supervising না হলে পথ: Hospital:44 Repository:18 remove → true → saveQuietly file rewrite → return true → 80 "Doctor removed."।

## Viva প্রশ্ন (সংক্ষিপ্ত)

- **Switch কেন, if-else নয়?** 18টা নির্দিষ্ট option-এ switch পড়তে পরিষ্কার; if-else chain-এ একই কাজ, শুধু লম্বা। নতুন option যোগ করা মানে নতুন case + Hospital-এ method।
- **`break` ভুলে গেলে?** পরের case-ও চলত (fall-through) — যেমন Add-এর পর View-ও চলত। প্রতিটা case-এর শেষে break সেই কারণেই।
- **GUI যোগ করলে কী বদলাবে?** শুধু এই ফাইল: button click-এ একই Hospital method। Hospital/entity/storage অপরিবর্তিত — separation-এর প্রমাণ।
- **একসাথে দুই user?** Console program একজনের জন্য; multi-user চাইলে server/database লাগবে, এই design-এর বাইরে।
