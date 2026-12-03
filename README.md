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

> Эх сурвалж: [`results/versions.txt`](results/versions.txt). `src/main` нь зөвхөн Хэсэг D2-ийн
> засварын commit-д өөрчлөгдсөн (`git diff Starter HEAD -- src/main` = 1 мөрийн засвар).
> `results/` дахь бүх гаралт Git Bash-ийн `tee`-ээр UTF-8 текст.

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

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр (`GumballMachineTest`) |
|---|---|---|---|---|---|
| S1 | [*] | `new GumballMachine(n)` | `n > 0` | IDLE | `t00a_new_positive_toIdle` |
| S2 | [*] | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `t00b_new_zero_toSoldOut` |
| T1 | IDLE | `insertCoin` | — | READY (true) | `t01_idle_insertCoin_toReady` |
| T2 | IDLE | `ejectCoin` | — | IDLE (false) | `t02_idle_ejectCoin_ignored` |
| T3 | IDLE | `turnCrank` | — | IDLE (false) | `t03_idle_turnCrank_ignored` |
| T4 | IDLE | `refill(n)` | `n > 0` | IDLE (true) | `t04_idle_refill_staysIdle` |
| T5 | READY | `insertCoin` | — | READY (false) | `t05_ready_insertCoin_ignored` |
| T6 | READY | `ejectCoin` | — | IDLE (true) | `t06_ready_ejectCoin_toIdle` |
| T7 | READY | `turnCrank` | `gumballs > 1` | IDLE (true) | `t07_ready_turnCrank_moreThanOne_toIdle` |
| T8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT (true) | `t08_ready_turnCrank_lastOne_toSoldOut` |
| T9 | READY | `refill(n)` | `n > 0` | READY (true) | `t09_ready_refill_staysReady` |
| T10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_rejected` |
| T11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| T12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| T13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE (true) | `t13_soldOut_refill_toIdle` |
| — | дурын | `refill(n)` | `n <= 0` | өөрчлөлтгүй (false) | `t14_any_refillNonPositive_ignored` |

Шилжилт бүрд нэг тест: эх төлөвт хүргэх богино бэлтгэл → event → **очих төлөв, буцаах утга,
үлдэгдэл/dispensed**-ийг assert хийдэг.

```bash
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

`results/mvn-test-B.txt`: **`Tests run: 16, Failures: 0, Errors: 0, Skipped: 0`**, BUILD SUCCESS — бүгд ногоон.

**Юу батлав, юу батлаж чадсангүй:** Эдгээр тестүүд загварын 13 шилжилт (+ эхлэлийн 2) бүр **ядаж нэг
удаа** кодод зөв ажиллаж, зөв төлөв, буцаах утга, бохины тоо өгч байгааг баталсан — өөрөөр хэлбэл
шилжилтийн 100% хамралт. Харин тест бүр нэг богино замыг л шалгадаг ба зөвхөн бидний assert хийсэн
талбаруудыг (state, буцаах утга, gumballs, dispensed) хардаг тул **инвариантууд БҮХ дараалал дээр**
биелэх эсэхийг, ялангуяа шалгаагүй талбарын (`hasCoin`) зөрүүг батлаж чадахгүй — алдаа энэ шатанд
«харагдаагүй».

---

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` — JUnit тест: 4 event (`insertCoin`, `ejectCoin`,
`turnCrank`, `refill(2)`), гүн 0–5 хүртэлх **бүх** дараалал × 3 эхлэл (0, 1, 3 бохь). Гүнийг 0, 1, 2…
гэж **өсгөж** хайдаг (iterative deepening) тул эхний олдсон зөрчил нь хамгийн богино. Дараалал бүрийн
дараа I1–I3-ийг шалгаж, зөрчил олдсон ч хайлтыг зогсоохгүй, эцэст нь `assertEquals(0, violations)`.

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

```
depth 0: 3 runs, violations 0
depth 1: 12 runs, violations 0
depth 2: 48 runs, violations 1
depth 3: 192 runs, violations 7
depth 4: 768 runs, violations 35
depth 5: 3072 runs, violations 153
TOTAL checked: 4095 (non-empty sequences: 4092)
TOTAL violating: 196
SHORTEST counterexample: start=1 gumballs, sequence=[insertCoin, turnCrank] -> I3: hasCoin <=> READY (state=SOLD_OUT, hasCoin=true, gumballs=0)
```

> Эх сурвалж: [`results/checker-bug.txt`](results/checker-bug.txt) — BUILD FAILURE.

**Шалгасан нийт: 4095** гүйцэтгэл (1365 дараалал × 3 эхлэл; хоосон дарааллыг тоолохгүй бол 4092),
**зөрчилтэй: 196**.

**Хамгийн богино сөрөг жишээ (2 алхам):** эхний бохь = **1**, дараалал = **`insertCoin` → `turnCrank`**
→ машин SOLD_OUT болсон атлаа `hasCoin = true` — **I3 (hasCoin ⇔ READY)** зөрчигдсөн.

**Хэсэг B яагаад алдсан бэ:** Яг энэ замыг T8 `t08_ready_turnCrank_lastOne_toSoldOut` тест
**ажиллуулсан** (1 бохьтой машинд зоос хийж бариул эргүүлсэн) — шилжилт хамрагдсан. Гэвч тэр тест
зөвхөн очих төлөв (SOLD_OUT), буцаах утга (true), үлдэгдэл (0), dispensed (1)-ийг шалгасан бөгөөд
`hasCoin`-ийг огт шалгаагүй. Шилжилтийн хамралт «зам ажилласан эсэх»-ийг хэмждэг, харин checker нь
**бүх** талбарын хоорондын хамаарлыг (инвариантыг) **бүх** дараалал дээр шалгадаг тул тестийн
oracle-д ороогүй талбарын алдааг олсон.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдааны шалтгаан:** `turnCrank()`-д `hasCoin = false` нь зөвхөн `gumballs > 0` (→ IDLE) салаанд байсан;
сүүлийн бохь гарч SOLD_OUT болох салаанд зоос «мартагдсан» — `hasCoin` талбар SOLD_OUT төлөвт true үлдсэн.

### D1 — Регресс тест (засахаас ӨМНӨ, улаан)

Сөрөг жишээг энгийн JUnit тест болгосон — `d1_regression_lastGumballSold_coinMustBeConsumed`:
`new GumballMachine(1)` → `insertCoin()` → `turnCrank()` → `assertFalse(hasCoin())`.

```bash
mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```

```
[ERROR] mn.edu.must.sqat.GumballMachineTest.d1_regression_lastGumballSold_coinMustBeConsumed <<< FAILURE!
org.opentest4j.AssertionFailedError: I3 violated: coin kept in SOLD_OUT (hasCoin <=> READY) ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

> Эх сурвалж: [`results/mvn-test-regression-red.txt`](results/mvn-test-regression-red.txt)

### D2 — Засвар (src/main зөвхөн энэ commit-д)

```diff
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;    // зоос бохь гарах бүрд зарцуулагдана — SOLD_OUT салаанд ч
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Засварын дараа:

| Гаралт | Үр дүн |
|---|---|
| [`results/checker-clean.txt`](results/checker-clean.txt) | `TOTAL checked: 4095 (non-empty sequences: 4092)`, **`TOTAL violating: 0`**, `none - no violation up to depth 5`, BUILD SUCCESS |
| [`results/mvn-test-final.txt`](results/mvn-test-final.txt) | **`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`** (16 шилжилтийн тест + регресс тест — одоо ногоон + checker), BUILD SUCCESS |

### «Гүн 5-д зөрчилгүй» = баталгаа мөн үү?

**Үгүй.** Энэ нь зөвхөн **шалгасан орон зай дотор** — 5 хүртэлх урттай дараалал, 3 эхлэлийн утга
(0, 1, 3), `refill`-ийн ганц аргумент (2) — инвариант зөрчигдөөгүйг баталдаг; 6+ алхамтай дараалал,
өөр эхлэлийн утга (жишээ нь 1000), `refill(1)` эсвэл маш том `n` (int-ийн overflow) шалгагдаагүй тул
тэнд алдаа байж болно. Bounded model checking нь «гүн k хүртэл алдаагүй» гэсэн **хязгаарлагдмал**
баталгаа өгдөг; гэхдээ энэ машины төлөвийн тоо бага тул богино дараалал нь ихэнх төлөв хослолд хүрдэг
бөгөөд алдаа 2 алхамд л олдсон нь «жижиг хамрах хүрээний таамаглал» (small scope hypothesis)-ийг дэмждэг.

---

## Дүгнэлт

**Загвараас тест гаргах** нь (Хэсэг B) загварын шилжилт бүрийг ядаж нэг удаа ажиллуулж, тус бүрдээ
тодорхой хүлээгдэх үр дүнтэй, уншихад ойлгомжтой 16 тест өгсөн — 100% шилжилтийн хамралт, гэвч бүгд
ногоон байхад нуугдмал алдаа амьд байсан. **Инвариант шалгалт** нь (Хэсэг C) тодорхой нэг замыг биш,
«ямар ч үед үнэн байх ёстой» шинжийг **бүх** 4095 гүйцэтгэл дээр шалгаж, тестийн oracle-д ороогүй
`hasCoin` талбарын алдааг 2 алхамтай хамгийн богино сөрөг жишээгээр шууд илрүүлсэн. Хоёр арга бие
биеэ нөхдөг: шилжилтийн тест нь *хүлээгдэх зан төлөвийг* алхам бүрт нарийн шалгадаг, харин инвариант
шалгалт нь *хэзээ ч эвдэрч болохгүй дүрмийг* бүх хослолд шалгадаг; сөрөг жишээг регресс тест болгож
хадгалснаар хоёрыг нэгтгэсэн. Энэ лабын checker нь бидний гараар бичсэн 30 орчим мөр код бөгөөд
дарааллыг нэг нэгээр нь бодитоор ажиллуулдаг тул гүн 5-аас цааш экспоненциал (4^k) өсдөг.
**TLA+** шиг багаж энэ лабын **Хэсэг C-г «том» болгоно**: загварыг тусдаа спецификацийн хэлээр бичиж,
TLC model checker нь давхардсан төлөвийг нэгтгэж (state hashing) **бүх хүрэх боломжтой төлөвийг**
дарааллын уртаас үл хамааран бүрэн хайдаг, `refill(n)`-ийн аргумент шиг утгын мужийг тохируулж, инвариантаас
гадна «эцэст нь бохь гарна» гэх мэт **цаг хугацааны шинж** (liveness)-ийг ч шалгадаг. Иймд TLA+
нь «гүн 5 хүртэл» биш «бүх хүрэх төлөвт» гэсэн илүү хүчтэй баталгаа өгөх боловч тусдаа загвар
бичих, түүнийг кодтой нийцүүлэх нэмэлт зардалтай.

---

## AI туслахын хэрэглээ

Энэ лабд **Claude Code (AI туслах)**-ыг ашигласан: шилжилтийн тестүүд ба `ExplorerTest` (checker)-ийг
бичих, Mermaid диаграмыг GitHub-д давхцалгүй рендерлэгдэхээр (Mermaid 11 + headless Chrome-оор
урьдчилан шалгаж) зохион байгуулах, README-ийн текстийг бичихэд. Бүх тест ба checker-ийг өөрийн машин
дээр ажиллуулж, бүх тоог `results/` доторх гаралтаас шалгаж оруулсан.
