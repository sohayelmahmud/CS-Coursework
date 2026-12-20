# HospitalRepository.java — function ধরে ব্যাখ্যা

একটাই generic class দিয়ে Doctor আর Patient — দুই ধরনের record-এর add/remove/search/display। Hospital-এ দুটো object: `HospitalRepository<Doctor>` আর `HospitalRepository<Patient>` (Hospital.java:14–15)।

## Class declaration (4–9)

| Line | Code | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 4 | `HospitalRepository<T extends Identifiable> implements Searchable<T>` | `T` = পরে ঠিক হবে এমন type। `extends Identifiable` bound থাকায় compiler জানে প্রতিটা T-এর `getId()` আছে। Bound না দিলে line 12/20/31-এর `getId()` compile error দিত, কারণ সাধারণ T সম্পর্কে compiler কিছু জানে না। `implements Searchable<T>` মানে searchById দেওয়ার প্রতিশ্রুতি। | Bound ছাড়া `Object` list রেখে cast করা যেত, কিন্তু ভুল type ঢুকলে runtime-এ ClassCastException, আর cast-এর code বাড়ত। Generics compile time-এই ভুল ধরে। |
| 5 | `private List<T> items` | Interface type `List` দিয়ে declare, ভিতরে ArrayList। পরে LinkedList বদলাতে চাইলে শুধু constructor বদলালেই হয়। Private: বাইরে থেকে সরাসরি list বদলানো যাবে না, duplicate check bypass হবে না। | `ArrayList<T>` সরাসরি লিখলেও চলত, কিন্তু List লেখা ভালো অভ্যাস — implementation লুকানো থাকে। |
| 7–8 | Constructor-এ `items = new ArrayList<>()` | না দিলে items null, প্রথম add-এই NullPointerException। Diamond `<>`: বাম দিক থেকে type বোঝা যায় বলে আবার লিখতে হয় না। | Field-এর জায়গায় initialize করলেও হতো। |

## `add(T item)` (11–16)

- Line 12: যোগ করার আগে `searchById(item.getId())` — নিজের search method reuse। ফল null না মানে একই ID আগে থেকেই আছে।
- Line 13: duplicate হলে `IllegalArgumentException` ID-সহ message। না দিলে একই ID-র দুটো record থাকত, search কোনটা ফেরত দেবে অনিশ্চিত, update/remove ভুলটায় লাগতে পারত। Unique ID requirement এখানেই enforce হয় — Doctor/Patient দুটোর জন্যই এক জায়গায়।
- Line 15: check পাশ হলে তবেই add। Order উল্টালে duplicate ঢুকে যেত।
- Call flow: Main option 1/6 → Hospital.addDoctor/addPatient → এখানে add → সফল হলে Hospital file save করে। Exception উঠলে save হয় না, Main catch-এ message দেখায়।

## `remove(String id)` (18–26)

- Index loop (19): remove-এর জন্য position দরকার। For-each দিয়ে remove করলে ConcurrentModificationException — trap।
- Line 20: `items.get(i).getId().equalsIgnoreCase(id)` — T যাই হোক, Identifiable bound-এর জন্য getId() নিশ্চিত। Case-insensitive, যাতে "d1" দিলেও D1 মুছে।
- Line 21–22: remove করে সঙ্গে সঙ্গে `return true` — list বদলে গেছে, loop চালালে index সরে যাবে।
- Line 25: না পেলে `false`; Hospital এই boolean দিয়ে save করবে কিনা ও Main message ঠিক করে।

## `searchById(String id)` (28–36)

- `@Override` (28): Searchable interface-এর method — বানান ভুল হলে compiler ধরবে, নতুন method হয়ে যাবে না।
- For-each (30): শুধু পড়া, index লাগে না।
- Line 31–32: মিললেই object return; শেষে line 35 `null`।
- Linear search: একে একে দেখা, O(n)। Record কম বলে যথেষ্ট; HashMap দিলে দ্রুত হতো কিন্তু order থাকত না আর code জটিল হতো — class-এর সহজ approach এটাই।
- এই এক method ব্যবহার হয় add-এর duplicate check, Hospital-এর search/update, সব জায়গায়।

## `displayAll()` (38–46)

- Line 39–41: empty হলে "No records found." বলে return। না দিলে খালি screen দেখে user ভাবত program আটকে গেছে কিনা।
- Line 43–44: প্রতিটা item print; `System.out.println(item)` object-এর `toString()` call করে — Doctor হলে doctor details, Patient হলে subclass অনুযায়ী regular/emergency display। Repository জানে না ভিতরে কী আছে, তবু ঠিকমতো ছাপে — polymorphism-এর সুবিধা।

## `count / getAll / setAll` (48–58)

- `count`: list size; আলাদা counter field নেই, তাই মান কখনো মিলবে না এমন হয় না।
- `getAll` (52–54): আসল list return করে। Hospital এটা দিয়ে file save (Hospital.java:193–194) আর illness/emergency report loop (167, 180) চালায়। সতর্কতা: বাইরে থেকে এই list বদলালে duplicate check bypass হয়; এখানে শুধু পড়া হয় বলে simple রাখা।
- `setAll` (56–58): load করা list বসিয়ে দেয় (Hospital.java:199, 202)। একটা একটা `add` না করে সরাসরি বসানো, কারণ file থেকে আসা record আগেই valid ধরা হয়। Trap: file-এ duplicate ID থাকলে setAll আটকাবে না — add দিয়ে load করলে আটকাত, কিন্তু তখন একটা duplicate-এ পুরো load থামত।

```mermaid
flowchart TD
    subgraph Main["Main"]
        A["১. Main → Hospital: addDoctor / addPatient"]
        E["৫. হ্যাঁ: exception Main-এর catch-এ, error message"]
        H["৭. menu-তে ফেরত"]
    end
    subgraph Hospital["Hospital"]
        B["২. Hospital → HospitalRepository: add(item)"]
        G["৬. Hospital → FileStorage: saveRecords(getAll())"]
    end
    subgraph Repo["HospitalRepository"]
        C["৩. নিজের ভিতরে: searchById(item.getId())"]
        D{"৪. Duplicate ID?"}
        F["৫. না, নিজের ভিতরে: items.add(item)"]
    end
    A --> B --> C
    C -->|"self-call"| C
    C --> D
    D -- "হ্যাঁ" --> E --> H
    D -- "না" --> F --> G --> H
```


## Concrete trace — call কোন file থেকে কোথায় যায়

ধরো doctorRepo-তে আগে থেকে D1 (Rahman) আছে, এখন D2 add, তারপর search/remove — একই code patientRepo-তেও চলে, শুধু `getId()`-এর আসল line বদলায় (Doctor হলে `Doctor.java:22`, Patient হলে `Patient.java:51`)।

### Trace ১: Add (menu 1, D2, Karim, Surgery)
`Main.java:63` `new Doctor("D2","Karim","Surgery")` তৈরি হয়ে `hospital.addDoctor(...)` → `Hospital.java:32–33` `doctorRepo.add(doctor)` → এই file line 11 `add`: line 12 `searchById(item.getId())` — আগে `item.getId()` মানে `Doctor.java:22` থেকে `"D2"`, তারপর নিজেরই line 29 `searchById` loop-এ D1-এর `getId()`-এর সঙ্গে মিলিয়ে দেখে, মিল নেই বলে `null` → line 15 `items.add(item)`। ফিরে `Hospital.java:34` `saveQuietly()` file save করে, `Main.java:64` `Doctor added.`। আবার D1 add করতে গেলে line 12-তে D1 মিলে যায়, line 13 exception, list বদলায় না, save-ও হয় না, `Main.java:203` catch-এ `Error: Duplicate ID found: D1`।

### Trace ২: Search (menu 3, ID d1 — ছোট হাতের)
`Main.java:73` → `Hospital.java:62–63` `doctorRepo.searchById("d1")` → এই file line 29: loop-এ line 31 `item.getId().equalsIgnoreCase("d1")`, D1-এর ID `"D1"` case উপেক্ষা করে মিলে যায়, line 32 সেই object-টাই return (copy নয় — তাই update-এ setter বদলালে list-এর object-ই বদলায়) → `Hospital.java:63` হয়ে `Main.java:73`-এর `d`, line 74 print-এ `Doctor.toString()`। পুরো loop ঘুরে না পেলে line 35 `null`, Main ছাপে `Doctor not found.`।

### Trace ৩: Remove, display, load-এ setAll
- Remove (menu 4, D1): `Main.java:79` → `Hospital.java:37` ward-supervision check পেরিয়ে line 44 `doctorRepo.remove("D1")` → এই file line 18: index loop-এ line 20 `getId()` মিললে line 21 `items.remove(i)`, `true` return → Hospital line 45–46 save → Main line 80 `Doctor removed.`। না পেলে line 25 `false`, save হয় না, `Doctor not found.`।
- Display (menu 2): `Main.java:68` → `Hospital.java:66–67` `doctorRepo.displayAll()` → এই file line 38: খালি হলে line 40 `No records found.`, নাহলে line 43–44 প্রতি item `println(item)` মানে Doctor/Patient-এর নিজের `toString()` — repository জানে না ভিতরে কী ছাপা হচ্ছে, এটাই polymorphism-এর সুবিধা।
- Load: `Hospital.java:198–199` storage থেকে পাওয়া `List<Doctor>` সরাসরি `doctorRepo.setAll(doctors)` → এই file line 56–57 পুরনো খালি list বদলে ওই list-টাই বসে; duplicate check এখানে চলে না, file-এ duplicate থাকলে সেটা ঢুকে যাবে — জানা সীমাবদ্ধতা। উল্টো দিকে save-এর সময় `Hospital.java:193` `doctorRepo.getAll()` (line 52–53) আসল list-টাই storage-কে দেয় পড়ার জন্য।

## Viva সংক্ষেপ

- Nurse record যোগ করতে বললে: Nurse class-কে Identifiable implement করিয়ে `HospitalRepository<Nurse>` বানালেই add/remove/search তৈরি — repository code বদলাতে হয় না। Generics-এর মূল পয়েন্ট এটাই।
- `T extends Identifiable` তুলে দিলে: getId() call-গুলো compile হবে না।
- দুটো আলাদা DoctorRepository/PatientRepository লিখলে একই logic দুইবার, এক জায়গায় bug fix করলে আরেক জায়গা বাদ পড়ার ঝুঁকি।
