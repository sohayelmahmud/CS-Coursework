# Doctor.java — function ধরে ব্যাখ্যা

একটাই class, কোনো subclass নেই — doctor-এর category নেই, specialization শুধু একটা attribute। Getter/setter encapsulation-এর জন্য, ID-এর setter নেই যাতে identity বদলানো না যায়।

## ১. Class declaration ও field (line 1–4)

```java
public class Doctor implements Identifiable {
    private String doctorId;
    private String name;
    private String specialization;
```

- **`implements Identifiable` কেন:** `HospitalRepository<Doctor>`-এর bound `T extends Identifiable` — এই promise ছাড়া repository Doctor নিতেই পারত না, আর ভিতরে `item.getId()` call compile হতো না।
- **Field private কেন:** বাইরে থেকে সরাসরি বদলানো যাবে না, constructor/setter-এর validation পেরোতে হবে। Public field alternative ছিল, কিন্তু তখন ফাঁকা নামের doctor-ও তৈরি হয়ে যেত।
- **Subclass নেই কেন:** Patient-এর মতো এখানে behaviour বদলায় না specialization অনুযায়ী — Cardiologist আর Surgeon-এর method একই। Subclass বানালে শুধু class বাড়ত, কাজ বাড়ত না। Teacher যদি বলে "specialization অনুযায়ী subclass করো" — উত্তর: behaviour এক হলে inheritance অপ্রয়োজনীয়, attribute-ই যথেষ্ট।

## ২. Constructor `Doctor(...)` (line 6–19)

কে call করে: `Main` menu 1-এ `new Doctor(dId, dName, spec)`, আর file load-এ `Doctor.fromFileString` (line 62)।

- **Line 7, 10, 13 — null/blank check:** আগে `null`, তারপর `trim().isEmpty()` — ক্রম উল্টালে NullPointerException। শুধু space দেওয়া নামও আটকায় `trim()`-এর কারণে। Check না থাকলে ফাঁকা ID-র doctor repository-তে ঢুকে duplicate-check/search ভেঙে দিত।
- **Throw `IllegalArgumentException`:** invalid doctor object-ই তৈরি হয় না। Print করে এগিয়ে যাওয়া alternative ছিল, কিন্তু তাহলে ভাঙা data system-এ থেকে যেত। Exception `Main`-এর catch-এ গিয়ে error message দেখায়, menu ফিরে আসে।
- **Line 16–18 — `this.x = x.trim()`:** parameter আর field-এর নাম এক, তাই `this.` দিয়ে field বোঝানো; না দিলে parameter নিজেকেই assign হয়ে field null থাকত। Trim না করলে `" D1 "` আর `"D1"` আলাদা ID মনে হতো, duplicate check ফাঁকি যেত।
- **Validation এখানে কেন:** menu হোক বা file load, সব পথেই একই নিয়ম। Main-এ রাখলে file-এর ভাঙা line চেক ছাড়া ঢুকত।

## ৩. `displayDoctorDetails()` (line 52–54) ও `toString()` (65–68)

```java
return String.format("ID: %s | Dr. %s | Specialization: %s", doctorId, name, specialization);
```

- এক লাইনে পুরো পরিচয় String আকারে return করে, নিজে print করে না — caller ঠিক করে ছাপবে কিনা। সরাসরি `System.out.println` alternative ছিল, কিন্তু তাহলে এই লেখা অন্য কোথাও (search result, ward display) reuse করা যেত না।
- `toString()` এটাকেই return করে বলে `println(doctor)` লিখলেই details আসে। Repository-র `displayAll()` আর search-এর print এভাবেই চলে — ওদের Doctor-এর field জানার দরকার নেই।
- `toString` override না করলে print হতো `Doctor@1a2b3c` ধরনের object address — viva-তে এটা জিজ্ঞেস করবেই।

## ৪. `toFileString()` (line 56–58) — object থেকে file line

```java
return doctorId + "|" + name + "|" + specialization;
```

- কে call করে: `DoctorFileStorage.saveRecords()` প্রতিটা doctor-এর জন্য, line আকারে `doctors.txt`-তে লেখে। যেমন `D1|Ali|Cardiology`।
- `|` separator কেন: নাম/specialization-এ সাধারণত থাকে না, চোখে পড়ে, split করা সহজ। Comma দিলে নামে comma থাকলেই ভাঙত — CSV-র একই সমস্যা। তবু নামে `|` থাকলে format ভাঙবে, এটা জানা সীমাবদ্ধতা।
- এই method Doctor class-এ কেন, storage class-এ নয়: নিজের field নিজেই সবচেয়ে ভালো জানে; storage শুধু line লেখে/পড়ে। Format বদলালে শুধু এই class বদলাতে হয়।

## ৫. `fromFileString(String line)` (line 60–63) — file line থেকে object

```java
String[] parts = line.split("\\|");
return new Doctor(parts[0], parts[1], parts[2]);
```

- কে call করে: `DoctorFileStorage.loadRecords()` প্রতিটা line-এ। `static` কারণ object বানানোর আগেই লাগে, class-এর নামে call হয়।
- `split("\\|")`-এ escape জরুরি: `|` regex-এ OR, শুধু `"|"` দিলে প্রতি character-এ ভাঙত — trap।
- সরাসরি `new Doctor(...)` — মানে file-এর data-ও constructor validation পেরিয়ে আসে। ফাঁকা field থাকলে exception, storage সেটা catch করে line skip করে। আলাদা করে এখানে check লেখা হয়নি, reuse হয়েছে।
- Line-এ field কম থাকলে `parts[2]`-তে `ArrayIndexOutOfBoundsException` — সেটাও storage-এর catch-এ ধরা পড়ে, program crash করে না। এখানে length check যোগ করা যেত, কিন্তু ফল একই (line skip), extra code হতো।
- Patient-এর `fromFileString`-এর সঙ্গে তফাত: এখানে prefix/branch নেই, কারণ Doctor একটাই type — কোন subclass বানাতে হবে সেই সিদ্ধান্তই লাগে না।

## ৬. পুরো call flow

```mermaid
flowchart TD
    subgraph Main["Main"]
        A["১. নিজের ভিতরে: new Doctor(id, name, spec) — constructor validation"]
        B["২. Main → Hospital: addDoctor(doctor)"]
        J["১০. Main → Hospital: search/view doctor"]
        L["১২. menu-তে ফেরত"]
    end
    subgraph Hospital["Hospital"]
        C["৩. Hospital → Repository: add()"]
        D["৪. Hospital → DoctorFileStorage: saveRecords()"]
        K["১১. Hospital → Main: println(doctor), toString() → displayDoctorDetails()"]
    end
    subgraph Repo["Repository of Doctor"]
        C2["নিজের ভিতরে: getId() দিয়ে duplicate ID check"]
    end
    subgraph Storage["DoctorFileStorage"]
        E["৫. DoctorFileStorage → Doctor object: toFileString()"]
        F["৬. নিজের ভিতরে: doctors.txt-তে line লেখা"]
    end
    subgraph Restart["restart-এর পর"]
        H["৭. DoctorFileStorage → Doctor: Doctor.fromFileString(line)"]
        I["৮. Doctor → DoctorFileStorage: নতুন Doctor object ফেরত"]
        I2["৯. DoctorFileStorage → Hospital: list ফেরত, setAll()"]
    end
    A --> B --> C --> C2
    C2 --> D --> E --> F
    F --> H --> I --> I2 --> J --> K --> L
```


## Concrete trace — call কোন file থেকে কোথায় যায়

### Trace ১: Doctor add (menu 1, D1, Rahman, Cardiology)
1. `Main.java:63` `hospital.addDoctor(new Doctor("D1","Rahman","Cardiology"))` — আগে `new Doctor` মানে এই file-এর line 6 constructor: line 7–15 validation, 16–18 field বসে। কোনো field ফাঁকা হলে এখানেই exception, `Main.java:203` catch-এ error print, Hospital পর্যন্ত যায় না।
2. Object `Hospital.java:32` `addDoctor` → line 33 `doctorRepo.add(doctor)` → `HospitalRepository.java:11` `add`: line 12 `searchById(item.getId())`, `getId()` এই file-এর line 22–24। Duplicate ID হলে line 13 exception → Main catch; না হলে line 15 list-এ add।
3. ফিরে `Hospital.java:34` `saveQuietly()` → line 25 `saveAllData()` → line 193 `doctorStorage.saveRecords(doctorRepo.getAll())` → `DoctorFileStorage.java:18–19` প্রতি doctor-এর `toFileString()` = এই file-এর line 56–57, `doctors.txt`-তে লেখা হয় `D1|Rahman|Cardiology`। শেষে `Main.java:64` `Doctor added.` print।

### Trace ২: Search ও print (menu 3, ID D1)
`Main.java:73` `hospital.searchDoctor("D1")` → `Hospital.java:62–63` → `HospitalRepository.java:29` `searchById` loop-এ প্রতিটার `getId()` (এই file line 22) মিলিয়ে D1 object return → `Main.java:73`-এর `d`-তে। Line 74 `println(d)` মানে `d.toString()` → এই file line 66–67 → line 52–53 `displayDoctorDetails()`। Print: `ID: D1 | Dr. Rahman | Specialization: Cardiology` — নামে নিজে "Dr" লিখলে "Dr. Dr Rahman" দেখাবে, কারণ "Dr." code-ই বসায়। না পেলে `null` ফিরে Main `Doctor not found.` ছাপে।

### Trace ৩: Update, remove আর restart-load
- Update (menu 5, D1, Rahman, Neurology): `Main.java:90` → `Hospital.java:51` `updateDoctor` → line 52 `searchDoctor` (Trace ২-এর পথ) → পেলে line 56–57 setter দিয়ে একই object বদলায় (list-এ থাকা object-টাই, copy নয়) → line 58 `saveQuietly()` পুরো `doctors.txt` নতুন করে লেখে, পুরনো line থাকে না → `true` ফিরে `Main.java:91` `Doctor updated.`।
- Remove (menu 4, D1): `Main.java:79` → `Hospital.java:37` আগে সব ward check (line 38–43, D1 কোনো ward-এর supervising doctor হলে exception, remove হয় না) → line 44 `doctorRepo.remove(id)` → `HospitalRepository.java:18` loop-এ `getId()` মিললে line 21 remove, `true` → Hospital line 45–46 save → Main line 80 `Doctor removed.`।
- Load: `Main.java:25` → `Hospital.java:198` `doctorStorage.loadRecords()` → `DoctorFileStorage.java:38` প্রতি line-এ `Doctor.fromFileString(line)` → এই file line 60–62 split করে `new Doctor(parts[0],parts[1],parts[2])`, constructor validation আবার চলে → list ফিরে `Hospital.java:199` `doctorRepo.setAll(doctors)`। ভাঙা line হলে exception storage line 39–40 catch করে skip করে।

## Viva প্রশ্ন-উত্তর (সংক্ষিপ্ত)

- **Doctor-এর subclass নেই কেন, Patient-এর আছে কেন?** Patient category অনুযায়ী behaviour বদলায় (priority, display, file format), Doctor-এর বদলায় না।
- **`getId()` আর `getDoctorId()` দুটোই কেন?** `getId()` interface-এর বাধ্যবাধকতা, repository ওটাই চেনে; `getDoctorId()` পড়তে পরিষ্কার। একটা রাখলেও চলত, দুটো থাকায় দুই জায়গাতেই সুবিধা।
- **নাম update করলে file-এ কীভাবে যায়?** `Hospital.updateDoctor` setter দিয়ে বদলে আবার save করে — পুরো file নতুন করে লেখা হয়, তাই পুরনো line থেকে যায় না।
- **একই ID দিয়ে দুই doctor?** Constructor আটকায় না, repository-র `add()` duplicate check আটকায় — uniqueness একটা object-এর নয়, collection-এর নিয়ম, তাই ওখানেই রাখা।
- **Specialization-এ `|` দিলে?** Save হবে, কিন্তু load-এর সময় field বেশি হয়ে parsing সরে যাবে — জানা সীমাবদ্ধতা।
