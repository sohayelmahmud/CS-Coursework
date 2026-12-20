# PatientFileStorage.java — function ধরে ব্যাখ্যা

DoctorFileStorage-এর একই pattern, কিন্তু patient-এর ক্ষেত্রে একটা বাড়তি ব্যাপার: Regular আর Emergency — দুই subclass, file থেকে পড়ার সময় কোনটা বানাতে হবে সেটা line-এর prefix বলে দেয়।

## Class ও constructor (8–13)

- `implements Recordable<Patient>`: save/load-এর প্রতিশ্রুতি, type Patient বলে ভুল করে Doctor list পাঠালে compile error।
- Private `filePath`, constructor-এ বাইরে থেকে আসে; Hospital.java:19 `"patients.txt"` পাঠায়। Hardcode না করায় নাম বদলানো/test সহজ।

## `saveRecords(List<Patient>)` (15–22)

- Line 17 `new PrintWriter(filePath)`: overwrite করে পুরো list নতুন করে লেখে। Append দিলে duplicate জমত, update/delete file-এ আসত না; full rewrite-এ file সবসময় list-এর হুবহু ছবি।
- Line 18–19 loop-এ `patient.toFileString()`: এখানেই polymorphism — list-এ Patient reference থাকলেও Regular object `REGULAR|id|name|age|illness` লেখে, Emergency লেখে `EMERGENCY|id|name|age|illness|level`। Storage class জানে না কোনটা কোন type, তবু ঠিক format লেখা হয়। Prefix না থাকলে load-এর সময় type বোঝা যেত না, emergency level হারিয়ে যেত।
- Line 21 `close()`: buffer flush; না করলে শেষ record file-এ নাও যেতে পারে। Try-with-resources alternative, exception হলেও auto-close হতো।
- `throws IOException` (16): ব্যর্থতা Hospital.saveQuietly ধরে message দেখায়, চুপচাপ data হারায় না।
- Call flow: patient add/remove/update → Hospital.saveQuietly → saveAllData:194 `patientStorage.saveRecords(patientRepo.getAll())` → এই method।

## `loadRecords()` (24–45; 46-এ method-এর closing brace)

| Line | কী হচ্ছে | কেন / না দিলে কী | Alternative / trap |
|---|---|---|---|
| 26 | খালি ArrayList | File না থাকলে খালি list; caller-এর null check লাগে না। | — |
| 27, 29–30 | exists check, না থাকলে খালি list return | প্রথম run-এ patients.txt নেই — স্বাভাবিক, crash নয়। Check ছাড়া Scanner exception দিত। | — |
| 33–35 | Scanner দিয়ে line ধরে পড়া | এক record এক line format। | BufferedReader দ্রুত, code বেশি। |
| 36 | blank line বাদ | খালি line record বানাতে গেলে error হতো। | — |
| 38 | `Patient.fromFileString(line)` list-এ add | Prefix দেখে Regular/Emergency object তৈরি হয়, return type Patient। Storage-কে type নিয়ে ভাবতে হয় না। ভুল prefix হলে Patient.java:41 exception ছোড়ে। | এখানে if-else দিয়ে type বাছলে সেই logic দুই জায়গায় থাকত। |
| 39–40 | catch-এ "Skipping invalid line" | এক নষ্ট line-এ পুরো load থামে না। ভুল হতে পারে: অজানা prefix, field কম, age/level সংখ্যা না হওয়া (NumberFormatException), level 1–5-এর বাইরে — সবই এই catch-এ পড়ে। | নির্দিষ্ট exception ধরলে message নিখুঁত, code বেশি। |
| 44–45 | close, list return | Hospital.java:202 `patientRepo.setAll(patients)` দিয়ে repository-তে বসে। | — |

```mermaid
flowchart TD
    subgraph Hospital["Hospital"]
        A["১. Hospital → PatientFileStorage: saveRecords(patientRepo.getAll())"]
        C["৩. program start-এ Hospital → PatientFileStorage: loadRecords()"]
        I["৮. Hospital → patientRepo: setAll(list)"]
        J["৯. Hospital: load শেষ, menu শুরু"]
    end
    subgraph Storage["PatientFileStorage"]
        B["২. নিজের ভিতরে loop: প্রতিটা patient-এর toFileString() — REGULAR/EMERGENCY line file-এ"]
        D["৪. নিজের ভিতরে loop: প্রতিটা line-এ Patient.fromFileString(line)"]
        E{"৫. Prefix ঠিক?"}
        G["৬. না, নিজের ভিতরে: exception ধরে Skipping invalid line"]
        H["৭. PatientFileStorage → Hospital: List of Patient ফেরত"]
    end
    subgraph Patient["Patient"]
        F["৬. হ্যাঁ: RegularPatient / EmergencyPatient object ফেরত"]
    end
    A --> B
    B -->|"self-call loop"| B
    B --> C --> D
    D -->|"self-call loop"| D
    D --> E
    E -- "হ্যাঁ" --> F --> H
    E -- "না" --> G --> H
    H --> I --> J
```


## Concrete cross-file trace

**Save — ধরো menu 6-এ Emergency patient P2 / Sadia / 30 / Chest Pain / level 4 add হলো:**
1. `Main.java:108` `new EmergencyPatient(...)` → `Patient.java:127` constructor: line 128 `super(...)` দিয়ে `Patient.java:7`-এ validation, line 129 `setEmergencyLevel(4)` (`Patient.java:136`, 1–5 check)। তারপর `Hospital.java:71` `addPatient`।
2. `Hospital.java:72` → `HospitalRepository.java:11` `add`: `Patient.java:51` `getId()` দিয়ে duplicate check, তারপর list-এ add। List-এর type `Patient`, object আসলে `EmergencyPatient`।
3. `Hospital.java:73` `saveQuietly()` → line 25 `saveAllData()` → line 194 `patientStorage.saveRecords(patientRepo.getAll())` → এই ফাইলের line 16।
4. line 17-তে `patients.txt` overwrite; line 19 `patient.toFileString()` — reference Patient হলেও object Emergency বলে `Patient.java:159` Emergency-র version চলে, লেখা হয় `EMERGENCY|P2|Sadia|30|Chest Pain|4`। Regular হলে `Patient.java:119` থেকে `REGULAR|...`। line 21 close, ফিরে `Main.java:113` "Patient added."।

**Load — restart-এ ওই line পড়া:**
1. `Main.java:25` → `Hospital.java:201` `patientStorage.loadRecords()` → এই ফাইলের line 25; line 35-এ line পড়ে line 38-এ `Patient.fromFileString(line)`।
2. `Patient.java:33`: line 34 split, prefix `EMERGENCY` মিললে line 38-39 `new EmergencyPatient(parts[1], parts[2], parseInt(parts[3]), parts[4], parseInt(parts[5]))` — age/level String থেকে int, constructor-এ আবার validation। Return type Patient, object Emergency।
3. Prefix অজানা বা level 9 হলে exception (`Patient.java:41` বা setter line 137) → এই ফাইলের line 39 catch, line 40 "Skipping invalid line..." print, বাকি line load চলতে থাকে।
4. line 45 list return (method-এর কাজ এখানেই শেষ, 46 closing brace) → `Hospital.java:202` `patientRepo.setAll(patients)` → `Main.java:26` "Data loaded successfully."। এরপর menu 7 দিলে `Hospital.java:104` → `HospitalRepository.java:38` displayAll → line 44 print-এ `Patient.java:93` `toString()` → Emergency-র `displayPatientDetails` (154) — levelসহ দেখায়, প্রমাণ type ঠিকমতো ফিরেছে।

## Viva সংক্ষেপ

- Ward/admission file-এ নেই কেন: requirement doctor/patient record persist করা; ward restart-এ আবার তৈরি করতে হয়। করতে বললে ward number + doctor ID + admitted patient ID লিখে, load-এর পর reference মেলাতে হতো।
- Doctor storage-এর সঙ্গে মিলিয়ে এক class কেন নয়: conversion আলাদা, generic conversion-এ advanced concept লাগত; দুটো ছোট class সহজে ব্যাখ্যা করা যায়, দুটোই একই Recordable interface মানে।
- Emergency level update menu-তে নেই: updatePatient শুধু name/age/illness বদলায়; level বদলাতে হলে Patient reference-কে EmergencyPatient-এ cast করে setter ডাকতে হতো — requirement-এ নেই।
