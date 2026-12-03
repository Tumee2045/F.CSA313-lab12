# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Оюутан:** Х.Түмэн-Амгалан
**Код:** B232270063
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
$ java -version
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Users\tumee\tools\apache-maven-3.9.9
Java version: 17.0.20.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

> `src/main` нь зөвхөн Хэсэг D2-ийн засварын commit-д өөрчлөгдөнө.

---

## Хэсэг A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    IDLE : IDLE
    IDLE : self-loops (stay IDLE)
    IDLE : T2 ejectCoin / ignore (false)
    IDLE : T3 turnCrank / ignore (false)
    IDLE : T4 refill(n) [n > 0] / gumballs += n (true)
    READY : READY
    READY : self-loops (stay READY)
    READY : T5 insertCoin / return extra coin (false)
    READY : T9 refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT : SOLD_OUT
    SOLD_OUT : self-loops (stay SOLD_OUT)
    SOLD_OUT : T10 insertCoin / return coin (false)
    SOLD_OUT : T11 ejectCoin / ignore (false)
    SOLD_OUT : T12 turnCrank / ignore (false)
    [*] --> IDLE : S1 new(n) [n > 0]
    [*] --> SOLD_OUT : S2 new(n) [n == 0]
    IDLE --> IDLE : T2 T3 T4
    READY --> READY : T5 T9
    SOLD_OUT --> SOLD_OUT : T10 T11 T12
    IDLE --> READY : T1 insertCoin / hasCoin=true (true)
    READY --> IDLE : T6 ejectCoin / return coin (true)<br/>T7 turnCrank [gumballs > 1] / dispense (true)
    READY --> SOLD_OUT : T8 turnCrank [gumballs == 1] / dispense (true)
    SOLD_OUT --> IDLE : T13 refill(n) [n > 0] / gumballs += n (true)
    note left of IDLE : any state + refill(n) [n <= 0] / no change (false)
```

**13 шилжилт + эхлэлийн 2** (S1, S2): IDLE — 4 (T1–T4), READY — 5 (T5–T9), SOLD_OUT — 4 (T10–T13).
Шошго нь лекцийн `event [guard] / activity (буцаах утга)` хэлбэртэй. READY + turnCrank нь guard-аараа
хоёр өөр шилжилт: T7 `[gumballs > 1]` → IDLE, T8 `[gumballs == 1]` → SOLD_OUT.

**Зураглалын тэмдэглэл:** Mermaid нэг хос төлөвийн хоорондох олон сумыг давхарлан зурж шошгыг нь
нуудаг тул нэг хос төлөвт нэг сум тавьж, шилжилт бүрийг шошгон дээр тусдаа мөрөөр бичсэн. Үл
тоомсорлогдох (өөр рүүгээ буцах) 9 шилжилтийг давталтын сумаар (`T2 T3 T4` г.м.) харуулж, бүрэн
`event [guard] / activity`-ийг давхцалгүй харагдуулахын тулд төлөвийн хайрцаг дотор бичсэн.
`refill(n <= 0)` (дурын төлөвт өөрчлөлтгүй, false)-ийг тэмдэглэлээр (note) үзүүлэв.
