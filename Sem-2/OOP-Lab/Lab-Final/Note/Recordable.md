# Recordable.java — তিনটা interface, function ধরে ব্যাখ্যা

এই ফাইলে কোনো class নেই, তিনটা interface: `Recordable<T>` (4–8), `Searchable<T>` (10–12), `Identifiable` (14–16)। Interface মানে method-এর প্রতিশ্রুতি — কী করতে হবে বলে দেয়, কীভাবে সেটা implementing class-এর কাজ। শুধু `Recordable` public, কারণ ফাইলের নামের সঙ্গে public type-এর নাম মিলতে হয়; বাকি দুটো package-private, একই package-এর ভিতরেই ব্যবহার হয় বলে সমস্যা নেই।

## ১. `Recordable<T>` (line 4–8)

```java
public interface Recordable<T> {
    void saveRecords(List<T> records) throws IOException;
    List<T> loadRecords() throws IOException;
}
```

- **কে implement করে:** `DoctorFileStorage implements Recordable<Doctor>`, `PatientFileStorage implements Recordable<Patient>`। দুটোর কাজ একই ধরনের (save/load), কিন্তু ভিতরের conversion আলাদা — interface সেই common আকারটা ঠিক করে দেয়।
- **`<T>` generic কেন:** একই interface Doctor-এর list-ও নেবে, Patient-এর list-ও, কিন্তু type মেশানো যাবে না — `Recordable<Doctor>`-এ Patient ঢোকালে compile error। Generic ছাড়া `List<Object>` লিখতে হতো, তখন cast আর runtime error-এর ঝুঁকি।
- **`throws IOException` কেন ঘোষণায়:** file পড়া/লেখা fail হতে পারে, interface আগেই বলে দেয় caller-কে সেটা সামলাতে হবে। এটা না থাকলে implementing class IOException throw-ই করতে পারত না, হয় চুপচাপ গিলে ফেলতে হতো নয়তো unchecked exception বানাতে হতো — দুটোই খারাপ। Caller `Hospital.saveAllData/loadAllData` হয়ে শেষে `Main`-এর catch-এ message দেখায়।
- **Method body নেই কেন:** interface শুধু চুক্তি। Body দিয়ে দিলে (default method) দুটো storage-কেই একইভাবে save করতে হতো, অথচ conversion আলাদা — তাই body implementing class-এ।
- **Alternative:** একটাই storage class দুটো type সামলানো। তাহলে ভিতরে type check/branch বাড়ত; আলাদা class + common interface সহজ ও explainable। আরেক alternative abstract class — কিন্তু storage class গুলোর common field/state নেই, শুধু আচরণের মিল, তাই interface-ই ঠিক পছন্দ।

## ২. `Searchable<T>` (line 10–12)

```java
interface Searchable<T> {
    T searchById(String id);
}
```

- **কে implement করে:** `HospitalRepository<T>`। Requirement Part C-তে search-এর interface চাওয়া হয়েছিল, এটাই সেটা।
- **Return type `T` কেন:** Doctor repository খুঁজলে Doctor ফেরত, Patient repository খুঁজলে Patient — cast ছাড়াই। `Object` return করলে প্রতিবার cast লাগত আর ভুল type-এ runtime crash হতো।
- **না পেলে কী:** interface সেটা বলে না, implementation ঠিক করেছে `null` return। Alternative ছিল exception throw করা — কিন্তু "খুঁজে পাওয়া যায়নি" স্বাভাবিক ঘটনা, caller null check করে "not found" ছাপে, এটাই সহজ।
- **Search শুধু ID দিয়ে কেন:** ID unique, তাই একটা ফলাফলই আসে। নাম দিয়ে খুঁজলে একাধিক মিলতে পারত, return type list হতে হতো — instructed না।

## ৩. `Identifiable` (line 14–16)

```java
interface Identifiable {
    String getId();
}
```

- **কে implement করে:** `Doctor` আর `Patient` (তাই Regular/Emergency-ও উত্তরাধিকারে পায়)।
- **এটার আসল কাজ generics চালানো:** `HospitalRepository<T extends Identifiable>` — এই bound-এর কারণে repository-র ভিতরে `item.getId()` লেখা যায়, compiler জানে T যাই হোক তার `getId()` আছেই। Identifiable না থাকলে হয় repository শুধু Doctor/Patient-এর জন্য আলাদা করে লিখতে হতো (duplicate), নয়তো `Object` ধরে cast করতে হতো।
- **Generic নয় কেন:** ID সবসময় String, type বদলানোর কিছু নেই — `<T>` যোগ করলে অপ্রয়োজনীয় জটিলতা।
- **নতুন entity (যেমন Nurse) যোগ করলে:** শুধু `implements Identifiable` করে `getId()` লিখলেই repository, search, duplicate-check সব বিনা বদলে কাজ করবে — এটাই এই ছোট interface-টার লাভ।

## ৪. তিনটা interface একসঙ্গে কীভাবে জোড়া লাগে

```mermaid
flowchart TD
    ID["Identifiable: getId()"] --> DOC["Doctor implements"]
    ID --> PAT["Patient implements"]
    DOC --> REPO["HospitalRepository of T extends Identifiable"]
    PAT --> REPO
    SEA["Searchable of T: searchById()"] --> REPO
    REPO --> H["Hospital: doctorRepo + patientRepo"]
    REC["Recordable of T: save/load"] --> DS["DoctorFileStorage"]
    REC --> PS["PatientFileStorage"]
    DS --> H
    PS --> H
    H --> M["Main: menu থেকে Hospital call"]
```

পড়ার নিয়ম: উপরের interface প্রতিশ্রুতি দেয়, নিচের class সেটা পূরণ করে, আর `Hospital` শুধু প্রতিশ্রুতির উপর ভরসা করে কাজ চালায় — ভিতরে file কীভাবে লেখা হচ্ছে বা list কীভাবে খোঁজা হচ্ছে তা Hospital-এর জানার দরকার নেই।


## Concrete trace — interface নিজে চলে না, call implementation-এ যায়

Interface-এর কোনো body নেই, তাই trace মানে: কে কোন প্রতিশ্রুতি ধরে call করল, আর আসলে কোন class-এর কোন line চলল।

### Trace ১: `Recordable<T>` — save (menu 1-এ D1 add-এর পর)
`Hospital.java:34` `saveQuietly()` → line 25 `saveAllData()` → line 193 `doctorStorage.saveRecords(doctorRepo.getAll())`। এই call-এর আকারটা এই file-এর line 5-এর প্রতিশ্রুতি (`saveRecords(List<T>) throws IOException`, এখানে T=Doctor), কিন্তু আসলে চলে `DoctorFileStorage.java:16` — line 17 PrintWriter, 18–19 প্রতি doctor-এর `toFileString()`, 21 close। Patient-এর বেলায় একই প্রতিশ্রুতি, `Hospital.java:194` থেকে চলে `PatientFileStorage.java:16`। File লিখতে গিয়ে IOException হলে প্রতিশ্রুতির `throws` থাকায় সেটা `Hospital.java:26` catch-এ ধরা পড়ে, `Could not save data: ...` print হয়, program crash করে না।

### Trace ২: `Recordable<T>` — load (program শুরুতে)
`Main.java:25` `hospital.loadAllData()` → `Hospital.java:198` `doctorStorage.loadRecords()` (প্রতিশ্রুতি এই file line 7) → আসলে `DoctorFileStorage.java:25`, line 38-এ `Doctor.fromFileString(line)` দিয়ে object বানিয়ে list return → `Hospital.java:199` `doctorRepo.setAll(doctors)`। তারপর line 201–202-এ patient-এর জন্য একই পথ `PatientFileStorage.java:25` → `Patient.fromFileString`। Return type `List<T>` বলেই Hospital জানে একটা `List<Doctor>`, আরেকটা `List<Patient>` আসবে — cast লাগে না।

### Trace ৩: `Searchable<T>` + `Identifiable` — search (menu 3, ID D1)
`Main.java:73` → `Hospital.java:63` `doctorRepo.searchById("D1")` — method-এর আকার এই file-এর line 11-এর প্রতিশ্রুতি, আসলে চলে `HospitalRepository.java:29`। Loop-এর line 31 `item.getId()` — এই call বৈধ কারণ repository-র `T extends Identifiable` (HospitalRepository line 4) আর Identifiable-এর প্রতিশ্রুতি এই file-এর line 15; আসলে চলে `Doctor.java:22` `getId()`। Patient search-এ (menu 8) একই repository code, শুধু `getId()` চলে `Patient.java:51` থেকে। মিললে object ফিরে Main-এ print, না মিললে `null`।

## Viva প্রশ্ন-উত্তর (সংক্ষিপ্ত)

- **Interface আর abstract class-এর তফাত?** Abstract class field/constructor/তৈরি method দিতে পারে, একটাই extend করা যায়; interface শুধু আচরণের চুক্তি, এক class অনেকগুলো implement করতে পারে। Patient-এর common field লাগে বলে abstract class, storage/search-এর শুধু আচরণ মেলে বলে interface।
- **Interface-এ নতুন method যোগ করলে?** সব implementing class-এ সেটা লিখতেই হবে, না হলে compile error — এটাই চুক্তির শক্তি, আবার বদলানোর খরচও।
- **`Recordable`-এ `throws IOException` বাদ দিলে?** Implementing class file error throw করতে পারবে না; হয় ভিতরে catch করে চুপ থাকতে হবে (data হারালেও কেউ জানবে না), নয়তো unchecked exception — দুটোই খারাপ design।
- **Searchable আর Recordable এক interface-এ মেশালে?** তাহলে storage class-কেও search, repository-কেও save/load লিখতে হতো — যার কাজ নয় তাকে বাধ্য করা, interface ছোট ও আলাদা রাখাই ভালো।
- **`T` মানে কী?** Type parameter — class/interface লেখার সময় type ঠিক না করে, ব্যবহারের সময় `Recordable<Doctor>` বলে ঠিক করে দেওয়া। একই code, type-safe।
