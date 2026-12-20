# DoctorFileStorage.java — function ধরে ব্যাখ্যা

কাজ শুধু একটা: doctor record `doctors.txt`-তে লেখা আর সেখান থেকে পড়া। Hospital logic এখানে নেই, file logic Hospital-এ নেই — separation।

## Class ও constructor (8–13)

- Line 8: `implements Recordable<Doctor>` — interface-এর saveRecords/loadRecords দুটোই দিতে বাধ্য; একটা বাদ গেলে compile error।
- Line 9: private `filePath` — কোন file-এ লিখবে সেটা object মনে রাখে।
- Line 11–12: constructor path বাইরে থেকে নেয়। Hospital.java:18 `"doctors.txt"` পাঠায়। Path class-এর ভিতরে hardcode করলে test-এর জন্য অন্য file ব্যবহার বা নাম বদলানো যেত না।

## `saveRecords(List<Doctor>)` (15–22)

| Line | কী হচ্ছে | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 16 | `throws IOException` | File লিখতে ব্যর্থ হলে (disk/permission) exception caller-এর কাছে যাবে; Hospital.saveQuietly ধরে message দেখায়। এখানে catch করে চুপ থাকলে data save না হলেও user জানত না। | ভিতরেই try-catch করা যেত, কিন্তু তাহলে Hospital জানত না save ব্যর্থ হয়েছে। |
| 17 | `new PrintWriter(filePath)` | File না থাকলে তৈরি করে, থাকলে পুরোনো content মুছে নতুন করে লেখে (overwrite)। পুরো list আবার লেখায় update/delete-এর পরও file হুবহু list-এর মতো থাকে। | Append mode (`FileWriter(path, true)`) দিলে প্রতিবার save-এ সব record আবার যোগ হয়ে duplicate জমত। শুধু নতুন record append করলে update/delete file-এ প্রতিফলিত হতো না। Requirement: file consistent থাকা — তাই full rewrite সহজ ও নিরাপদ। |
| 18–19 | Loop-এ প্রতিটা doctor-এর `toFileString()` এক line করে লেখা | Format Doctor class ঠিক করে (`id\|name\|specialization`), storage শুধু লেখে। Format বদলাতে হলে Doctor বদলালেই হয়। | এখানে field ধরে ধরে লিখলে format দুই জায়গায় ছড়িয়ে যেত। |
| 21 | `out.close()` | Buffer-এর লেখা file-এ flush করে ও file ছেড়ে দেয়। Close না করলে শেষের লেখা file-এ নাও পৌঁছাতে পারে, program বন্ধ হলে data হারাত। | Try-with-resources `try (PrintWriter out = ...)` দিলে auto-close হতো, exception হলেও। এখানে simple close; মাঝখানে exception হলে close নাও হতে পারে — viva-তে জিজ্ঞেস করলে এটাই সীমাবদ্ধতা বলবে। |

Call flow: যেকোনো add/remove/update → Hospital.saveQuietly (23) → saveAllData (192) → line 193 `doctorStorage.saveRecords(doctorRepo.getAll())` → এই method। Exit option 18-তেও একই পথ।

## `loadRecords()` (24–46)

| Line | কী হচ্ছে | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 26 | খালি `ArrayList` তৈরি | File না থাকলেও খালি list return করা যায়; caller-কে null check করতে হয় না। | Null return করলে Hospital-এর setAll-এ null বসে পরে সব operation-এ NullPointerException। |
| 27, 29–30 | `File` object বানিয়ে `exists()` check; না থাকলে খালি list return | প্রথমবার program চালালে doctors.txt থাকে না — সেটা error নয়, স্বাভাবিক। Check না দিলে Scanner FileNotFoundException দিত, প্রথম run-ই crash করত। | Exception ধরে সামলানো যেত, কিন্তু exists check পড়তে সহজ। |
| 33 | `new Scanner(file)` | File পড়ার জন্য খোলা। Scanner class-এ শেখানো, line ধরে পড়া সহজ। | BufferedReader দ্রুততর, কিন্তু code বেশি; এই scale-এ দরকার নেই। |
| 34–35 | `hasNextLine` যতক্ষণ আছে, `nextLine` করে এক line নেওয়া | এক record = এক line, এই format-এর সঙ্গে মেলে। | — |
| 36 | blank line বাদ (`trim().isEmpty()`) | File-এর শেষে বা মাঝে খালি line থাকলে সেটা record বানাতে গিয়ে error হতো। | — |
| 37–38 | try-তে `Doctor.fromFileString(line)` করে list-এ add | Line ভেঙে Doctor বানানোর কাজ Doctor class-এর; storage শুধু line পাঠায়। | — |
| 39–40 | catch-এ "Skipping invalid line" message | একটা নষ্ট line-এর জন্য পুরো load থামবে না, বাকি record আসবে, আর কোন line বাদ গেল user জানবে। Catch না দিলে একটা ভুল line-এ program crash। `Exception` ধরা হয়েছে কারণ ভুলটা নানা রকম হতে পারে: field কম হলে ArrayIndexOutOfBounds, খালি field হলে constructor-এর IllegalArgumentException। | নির্দিষ্ট exception আলাদা করে ধরলে message নিখুঁত হতো, কিন্তু code বাড়ত। |
| 44–45 | Scanner close করে list return | Close না করলে file lock থেকে যেতে পারে। Return করা list Hospital.java:199-এ `doctorRepo.setAll(doctors)` দিয়ে repository-তে বসে। | — |

```mermaid
flowchart TD
    A["Program start: Main loadAllData"] --> B["Hospital.loadAllData"]
    B --> C["DoctorFileStorage.loadRecords"]
    C --> D{"doctors.txt আছে?"}
    D -->|না, প্রথম run| E["খালি list return"]
    D -->|হ্যাঁ| F["Scanner: line ধরে পড়া"]
    F --> G{"blank line?"}
    G -->|হ্যাঁ| F
    G -->|না| H["Doctor.fromFileString(line)"]
    H -->|ঠিক আছে| I["list-এ add"]
    H -->|ভুল line| J["Skipping invalid line message"]
    I --> F
    J --> F
    E --> K["Hospital: doctorRepo.setAll(list)"]
    F -->|line শেষ| K
```


## Concrete cross-file trace

**Save — ধরো menu 1-এ D1 / Rahman / Cardiology add হলো:**
1. `Main.java:63` `hospital.addDoctor(new Doctor(...))` → আগে `Doctor.java:6` constructor validation/trim, তারপর `Hospital.java:32` `addDoctor`।
2. `Hospital.java:33` → `HospitalRepository.java:11` `add`: line 12-এ `searchById(item.getId())` (`Doctor.java:22` `getId`) দিয়ে duplicate check, না থাকলে line 15-এ list-এ add।
3. ফিরে `Hospital.java:34` `saveQuietly()` → line 25 `saveAllData()` → line 193 `doctorRepo.getAll()` (`HospitalRepository.java:52`, আসল list-টাই return) নিয়ে `doctorStorage.saveRecords(...)` call।
4. এই ফাইলের line 16-তে ঢুকে line 17-তে `doctors.txt` overwrite খোলে; line 19-এ প্রতিটা doctor-এর জন্য `Doctor.java:56` `toFileString()` call হয়ে `D1|Rahman|Cardiology` line লেখা হয়; line 21 close। তারপর control ফিরে `Main.java:64`-এ "Doctor added." print। Save-এ IOException হলে সেটা `Hospital.java:26`-এ catch হয়ে message, কিন্তু add বাতিল হয় না।

**Load — program আবার চালালে:**
1. `Main.java:25` `hospital.loadAllData()` → `Hospital.java:198` `doctorStorage.loadRecords()` → এই ফাইলের line 25।
2. `doctors.txt`-তে `D1|Rahman|Cardiology` থাকলে line 35-এ line পড়ে line 38-এ `Doctor.fromFileString(line)` → `Doctor.java:60`: line 61 split, line 62 constructor দিয়ে Doctor object return; সেটা line 38-এর list-এ add।
3. নষ্ট line, ধরো `D2|Karim` (field কম): `Doctor.java:62`-তে `parts[2]` নেই বলে exception → এই ফাইলের line 39 catch → line 40 "Skipping invalid line..." print, loop চলতে থাকে।
4. line 45-এ list return → `Hospital.java:199` `doctorRepo.setAll(doctors)` (`HospitalRepository.java:56`) → repository-র list বদলে যায় → `Main.java:26` "Data loaded successfully."। File-ই না থাকলে line 29-30 খালি list, একই পথে setAll হয়ে খালি hospital নিয়ে menu।

## Viva সংক্ষেপ

- Text file কেন, binary নয়: চোখে দেখা যায়, debug সহজ, PrintWriter/Scanner class-এ শেখানো। Binary/serialization-এ data লুকানো থাকে, নষ্ট হলে উদ্ধার কঠিন।
- Patient storage থেকে আলাদা কেন: conversion আলাদা (Doctor.fromFileString বনাম Patient-এর prefix-সহ format); এক class-এ generic conversion আনতে advanced concept লাগত, দুটো ছোট class ব্যাখ্যা করা সহজ।
- Save-এর মাঝখানে program বন্ধ হলে: file অর্ধেক লেখা থাকতে পারে; পরের load-এ নষ্ট line skip হয়ে বাকিটা আসে — এই কারণেই invalid-line handling।
