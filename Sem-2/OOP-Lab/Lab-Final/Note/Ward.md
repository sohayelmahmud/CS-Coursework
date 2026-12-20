# Ward.java — function ধরে ব্যাখ্যা

Ward-এর কাজ: একটা ward-এর নম্বর, একজন supervising doctor, আর সর্বোচ্চ 10 জন admitted patient ধরে রাখা; capacity ও duplicate admission-এর নিয়ম নিজের ভিতরেই enforce করা।

## Class-level জিনিস (line 4–9)

| Line | Code | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 5 | `public static final int MAX_CAPACITY = 10;` | Capacity এক জায়গায় constant। `static` = সব Ward object-এর জন্য একটাই মান, object বানানো ছাড়াই `Ward.MAX_CAPACITY`; `final` = runtime-এ বদলানো যাবে না। না দিলে 10 সংখ্যাটা admit/toString-এ ছড়িয়ে থাকত, এক জায়গা বদলালে আরেক জায়গা ভুলে যাওয়ার ঝুঁকি। | Constructor-এ capacity parameter নিলে প্রতি ward-এ আলাদা capacity হতো — requirement সবার জন্য 10, তাই extra। Trap: `static` মানে সব ward মিলিয়ে মোট 10 নয়, প্রতি ward-এর limit 10। |
| 7–9 | private `wardNumber`, `supervisingDoctor`, `admittedPatients` | Encapsulation: বাইরে থেকে সরাসরি বদলানো যাবে না, method দিয়ে যেতে হবে। Doctor object রাখা = association (doctor ward ছাড়াও থাকে, এক doctor অনেক ward supervise করতে পারে)। Patient list = aggregation (patient discharge হলেও hospital-এ registered থাকে)। | Doctor-এর শুধু ID রাখলে নাম দেখাতে প্রতিবার repository search লাগত। Object reference রাখায় `toString`-এ সরাসরি নাম পাওয়া যায়। |

## Constructor `Ward(int, Doctor)` (11–21)

| Line | কী হচ্ছে | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 12–13 | wardNumber ≤ 0 হলে `IllegalArgumentException` | ভুল নম্বরের ward তৈরি হওয়াই আটকায়। না দিলে ward 0 বা -5 তৈরি হয়ে যেত, পরে খুঁজতে গিয়ে confusion। | Menu-তে check করলেই হতো, কিন্তু তাহলে অন্য জায়গা থেকে `new Ward(-1,...)` আটকাত না। নিয়ম object-এর ভিতরে রাখাই শক্ত। |
| 15–16 | supervisingDoctor null হলে exception | Requirement: প্রতিটা ward-এর ঠিক একজন supervising doctor থাকতেই হবে। না দিলে পরে `toString`-এ `supervisingDoctor.getName()` NullPointerException দিত। | পরে setter দিয়ে doctor বসানো যেত, কিন্তু মাঝখানে doctor-ছাড়া ward থেকে যেত — requirement ভাঙত। |
| 18–19 | parameter দুটো field-এ বসানো; `this.` দিয়ে field বোঝানো | Parameter আর field-এর নাম এক, `this.` না দিলে parameter নিজেকেই assign হতো, field null/0 থেকে যেত। | আলাদা parameter নাম (`int no`) দিলে `this.` লাগত না, কিন্তু একই নাম রাখা Java convention, পড়তে সহজ। |
| 20 | `admittedPatients = new ArrayList<>()` | খালি list তৈরি। না দিলে field null থাকত, প্রথম `admitPatient`-এই NullPointerException। | Field declaration-এর জায়গাতেই initialize করা যেত; constructor-এ রাখলে object তৈরির সব setup এক জায়গায় দেখা যায়। |

Call flow: Main option 11 → `Hospital.createWard` (Hospital.java:108) duplicate ward number ও doctor আছে কিনা check করে → line 116-তে `new Ward(wardNumber, doc)` → এই constructor। অর্থাৎ Ward নিজে শুধু নিজের নিয়ম দেখে, hospital-level নিয়ম Hospital দেখে।

## `admitPatient(Patient)` (23–31)

| Line | কী হচ্ছে | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 24–25 | size ≥ 10 হলে `IllegalStateException` "Ward is full" | Capacity requirement। greater-or-equal ব্যবহার: কোনোভাবে size 10 ছাড়িয়ে গেলেও আটকাবে, শুধু double-equals দিলে 11 হয়ে গেলে আর আটকাত না। Exception type IllegalState কারণ argument ঠিক আছে, ward-এর অবস্থা (full) সমস্যা। | `return false` দিলে caller ভুলে যেতে পারত check করতে; exception Main-এর catch-এ ধরা পড়ে message দেখায়। |
| 27–28 | `findPatientById(patient.getPatientId()) != null` হলে duplicate exception | একই patient এক ward-এ দুইবার ঢুকতে পারবে না। নিজেরই `findPatientById` reuse — search logic দুই জায়গায় লেখা হয়নি। | Loop আবার লিখলে duplication। Trap: অন্য ward-এ already admitted কিনা Ward জানে না — সেটা Hospital.java:137–141 check করে, কারণ সব ward Hospital-এর কাছে। |
| 30 | `admittedPatients.add(patient)` | দুই check পাশ করার পরই list-এ যোগ। Check-এর আগে add করলে full ward-এও patient ঢুকে যেত। | — |

```mermaid
flowchart TD
    A["Main option 13: ward no + patient ID"] --> B["Hospital.admitPatientToWard: ward আছে? patient আছে? অন্য ward-এ admitted?"]
    B -->|সব ঠিক| C["Ward.admitPatient"]
    C --> D{"size >= 10?"}
    D -->|হ্যাঁ| E["IllegalStateException: Ward is full"]
    D -->|না| F{"findPatientById != null?"}
    F -->|হ্যাঁ| G["IllegalStateException: already admitted"]
    F -->|না| H["list-এ add"]
    E --> I["Main catch: Error message"]
    G --> I
```

## `dischargePatient(String)` (33–42)

- Line 34: index-সহ `for` loop। Index দরকার কারণ remove করতে position লাগবে।
- Line 35: `get(i)` দিয়ে patient বের করা, যাতে ID compare করা যায়।
- Line 36: `equalsIgnoreCase` — ID "p1" আর "P1" একই ধরা হয়। double-equals দিলে String-এর reference compare হতো, মান এক হলেও false আসতে পারত — classic trap।
- Line 37–38: পেলে `remove(i)` করে সঙ্গে সঙ্গে `return true`। Return না করলে loop চলতে থাকত, list বদলে যাওয়ায় index সরে গিয়ে পরের patient skip বা error হতে পারত।
- Line 41: পুরো loop শেষে না পেলে `false`। Caller (Hospital/Main) এই boolean দিয়ে "discharged / not found" message ঠিক করে। Exception না দিয়ে false, কারণ patient না থাকা স্বাভাবিক ঘটনা, ভুল নয়।
- Alternative: for-each loop দিয়ে remove করলে ConcurrentModificationException আসত — list ঘোরার সময় list বদলানো যায় না। Index loop এই কারণেই।
- আরেক call: patient remove করলে Hospital.java:80 প্রতিটা ward-এ `dischargePatient(id)` চালায়, যাতে মুছে যাওয়া patient ward-এ থেকে না যায়।

## `findPatientById(String)` (44–51)

- For-each loop (45): এখানে remove নেই, শুধু খোঁজা, তাই index লাগে না, for-each সহজ।
- Line 46–47: ID মিললেই সেই Patient object return। না মিললে loop শেষে line 50 `null`।
- ব্যবহার তিন জায়গায়: admit-এর duplicate check (27), Hospital-এর অন্য-ward check (Hospital.java:138)। Search logic এক জায়গায়।
- Trap: null return মানে caller-কে null check করতেই হবে; check ছাড়া `.getName()` জাতীয় call করলেই NullPointerException। দুই caller-ই check করে।
- Alternative: `Optional<Patient>` return — class-এ শেখানো হয়নি, extra জটিলতা।

## `setSupervisingDoctor` (61–66) ও বাকি access

- Setter-এও null check (62–63): constructor-এ doctor বাধ্যতামূলক করে পরে setter দিয়ে null বসানো গেলে নিয়মটা অর্থহীন হতো। বর্তমানে menu থেকে এটা call হয় না, কিন্তু ward-এর doctor বদলানোর বৈধ পথ এটাই।
- `getAdmittedPatients` (68–70) সরাসরি আসল list return করে — Main option 15 এটা দিয়ে admitted patient ছাপে। সতর্কতা: বাইরের code এই list-এ add/remove করলে capacity check bypass হয়ে যেত। Copy return করা নিরাপদ ছিল, কিন্তু তাহলে Main-এর দেখা list আর আসল list আলাদা হতো; এই project-এ শুধু পড়ার কাজে ব্যবহার, তাই simple রাখা। Viva-তে জিজ্ঞেস করলে এটাই বলবে।
- `getCurrentOccupancy` (72–74): occupancy আলাদা field না রেখে list size থেকে হিসাব — আলাদা counter রাখলে admit/discharge-এ update ভুলে গেলে মান মিলত না। একটাই source of truth।

## `toString()` (76–80)

- `@Override`: Object class-এর toString বদলে নিজেরটা। Ward object print করলেই (Hospital.displayAllWards) এই লেখা আসে।
- Line 78: `supervisingDoctor.getName()` — doctor object রাখার সুবিধা এখানেই; constructor null আটকায় বলে এখানে NullPointerException-এর ভয় নেই।
- Line 79: occupancy হিসেবে `admittedPatients.size()` আর `/MAX_CAPACITY` — "3/10" আকারে দেখায়।


## Ward occupancy — state diagram

কেন stateDiagram-v2: ward-এর অবস্থা শুধু occupancy দিয়ে বদলায় — খালি, আংশিক, পূর্ণ; কোন transition-এ exception আসে সেটা state diagram-এ স্পষ্ট।

```mermaid
stateDiagram-v2
    [*] --> Empty : menu 11 createWard, occupancy 0/10
    Empty --> Partial : admitPatient, occupancy 1-9
    Partial --> Partial : admit / discharge, occupancy 1-9 er moddhe
    Partial --> Full : admitPatient, occupancy 10/10
    Full --> Partial : dischargePatient, occupancy 9
    Partial --> Empty : discharge, occupancy 0
    Full --> Full : admit try korle IllegalStateException ward is full
    Empty --> Empty : discharge try korle false, keu nei
    note right of Full
        MAX_CAPACITY = 10, static final.
        Capacity check Ward-er bhitorei, menu-te na.
    end note
```

## Concrete trace — call কোন file থেকে কোথায় যায়

### Trace ১: Ward তৈরি (menu 11, Ward 101, doctor D1)
`Main.java:148` `hospital.createWard(101,"D1")` → `Hospital.java:108` `createWard`: line 109 `findWard(101)` (line 119 loop) আগে থেকে আছে কিনা, line 112 `searchDoctor("D1")` → `HospitalRepository.java:29` থেকে D1 object, না পেলে line 114 exception → Main catch। পেলে line 116 `wards.add(new Ward(101, doc))` — এখানে ঢোকে এই file-এর line 11 constructor: line 12 ward number, 15 doctor null check, 18–20 field ও খালি admitted list। Doctor-এর copy নয়, repository-তে থাকা একই object-এর reference বসে — পরে doctor update হলে ward-এও নতুন নাম দেখাবে। শেষে `Main.java:149` `Ward created.`। Ward file-এ save হয় না, restart-এ ward থাকে না।

### Trace ২: Admit (menu 13, Ward 101, patient P2)
`Main.java:160` `hospital.admitPatientToWard(101,"P2")` → `Hospital.java:128`: line 129 `findWard(101)`, line 133 `searchPatient("P2")` → repository থেকে P2 object, line 137–142 সব ward-এ `ward.findPatientById("P2")` (এই file line 44 loop, প্রতি admitted patient-এর `getPatientId()` মিলিয়ে) — অন্য ward-এ থাকলে এখানেই exception। তারপর line 143 `w.admitPatient(p)` → এই file line 23: line 24 capacity 10 check, line 27 নিজের ward-এ duplicate check (আবার `findPatientById`), line 30 list-এ add — patient object-এর reference, copy নয়। ফিরে `Main.java:161` `Patient admitted.`।

### Trace ৩: দেখা, discharge, patient remove
- Menu 15 (Ward 101): `Main.java:174` `hospital.findWard(101)` → line 177 `ward.getAdmittedPatients()` (এই file line 68) → line 180–181 প্রতি patient `println` মানে `Patient.toString()` → subclass অনুযায়ী display। এখানে Main সরাসরি Ward ধরেছে, Hospital হয়ে যায়নি।
- Menu 12: `Main.java:153` → `Hospital.java:154` loop-এ `println(w)` → এই file line 77 `toString()`: line 78 `supervisingDoctor.getName()` (`Doctor.java:30`), line 79 occupancy/10। Print যেমন `Ward 101 | Doctor: Rahman | Occupancy: 1/10`।
- Menu 14 (101, P2): `Main.java:168` → `Hospital.java:146–151` `findWard` করে `w.dischargePatient("P2")` → এই file line 33 loop, line 36 ID মিললে line 37 remove, `true` ফিরে Main line 169 `Patient discharged.`; না মিললে `false`, `Patient not found in this ward.`। Patient record মুছে না, শুধু ward থেকে নামে।
- Menu 9 (P2 remove): `Hospital.java:76` repository থেকে remove সফল হলে line 79–81 সব ward-এ `w.dischargePatient(id)` চালিয়ে ward থেকেও সরায়, তারপর save — নাহলে মুছে যাওয়া patient ward list-এ থেকে যেত।

## Viva সংক্ষেপ

- Capacity 15 করতে বললে: শুধু line 5-এর 10 বদলে 15; admit ও toString দুটোই constant ব্যবহার করে।
- Ward persist করতে বললে: ward number + doctor ID + admitted patient ID-গুলো file-এ লিখতে হবে, load-এর সময় doctor/patient আগে load করে reference মেলাতে হবে — এখন requirement-এ নেই বলে করা হয়নি।
- এক patient দুই ward-এ কেন ঢুকতে পারে না: Ward শুধু নিজের list জানে, তাই সব ward দেখে Hospital check করে।
