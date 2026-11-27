# Лаборатори №11 — Mutation testing: PIT-ээр тестийн чанараа хэмжих

**Оюутан:** Эрдэнэбаяр
**Оюутны код:** B232270136
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

---

## 1. Ажлын орчин

```
$ java -version
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Users\THE_FEDzUP\tools\apache-maven-3.9.9
Java version: 17.0.20.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

| Зүйл | Утга |
|---|---|
| Тест / хамралт / мутаци | JUnit Jupiter 5.10.2, JaCoCo 0.8.12, PIT (pitest-maven) 1.16.1 + pitest-junit5-plugin 1.2.1, `STRONGER` операторууд |
| ҮС | Windows 11 Pro (26200) |

> Starter-ийг (`lab11-pit/`) өөрчлөлгүй хуулж эхний **"Starter"** commit болгосон. `src/main`-ийг
> лабын турш өөрчлөөгүй, зөвхөн тест засна.
>
> **Windows дээрх саад (Лаб 9, 10-тай ижил).** Хавтасны зам кирилл үсэгтэй тул JaCoCo agent болон
> PIT-ийн minion JVM-ийн зам эвдэрдэг. `pom.xml`-ийг өөрчлөлгүй, ижил хавтас руу заасан ASCII junction
> (`C:\THE_FEDzUP\lab11-pit`) үүсгэж `mvn`-ийг тэндээс ажиллуулсан.
> Гаралтыг `> results\<файл> 2>&1` гэж хадгалсан (UTF-8/ASCII текст, PowerShell-ийн UTF-16 биш).

---

## 2. Эхний хэмжилт — Line 100% боловч...

```
mvn clean verify > results/mvn-verify-start.txt                                  (Tests run: 6)
cp target/site/jacoco/jacoco.csv results/jacoco-start.csv
mvn test-compile org.pitest:pitest-maven:mutationCoverage > results/pit-start.txt
```

![JaCoCo эхлэл: Line 25/25, Branch 38/41](images/jacoco-start.png)

| Хэмжүүр | Утга | Эх сурвалж |
|---|---|---|
| Line coverage (JaCoCo) | **25/25 = 100%** | `results/jacoco-start.csv`: LINE_MISSED 0, LINE_COVERED 25 |
| Branch coverage (JaCoCo) | **38/41 = 92.7%** | `results/jacoco-start.csv`: BRANCH_MISSED 3, BRANCH_COVERED 38 (дутуу 3 нь `scholarship`-д) |
| Mutation coverage (PIT) | **`>> Generated 63 mutations Killed 17 (27%)`** | `results/pit-start.txt` |
| | `>> Line Coverage (for mutated classes only): 25/25 (100%)` | |
| | `>> Mutations with no coverage 0. Test strength 27%` | |

**Ажиглалт:** Мөр бүр гүйцэтгэгдэж (Line 100%), 63 мутантын бүгд тесттэй хамрагдсан
("no coverage 0") атал **46 нь амьд** үлдсэн. Энэ нь тест код руу **хүрч** байгаа ч гаралтыг **шалгахгүй**
байгааг харуулж байна: `assertNotNull`, `assertTrue(0 ≤ x ≤ 4)` гэх мэт assertion-ууд мутантын буцаасан
буруу утгыг ч хүлээн авна. Хамралт "код ажилласан уу?" гэж асуудаг бол mutation score "буруу ажиллавал
тест мэдэх үү?" гэж асуудаг. Энэ хоёрын зөрүү (100% ба 27%) бол сул assertion-ийн хэмжээ юм.

---

## 3. Хэсэг A — Амьд (SURVIVED) мутантуудын ангилал

Эх сурвалж: эхлэлийн PIT ажиллуулалт, 63 мутантаас **46 SURVIVED**, 17 KILLED. Мутант бүрийг PIT-ийн
тайлангаас мөр, мутатороор нь үзсэн. Мөрийн дугаар нь `ScholarshipCalculator.java`-гийн мөр.
Ижил шалтгаантай мутантуудыг нэг мөрөнд нэгтгэсэн. Баганын "#" нь тэр мөрийн амьд мутантын тоо.

| Мөр | Код | # | Мутаци (PIT-ийн тайлбар) | Ангилал | Үндэслэл (нэг өгүүлбэр) | Арга хэмжээ |
|---|---|---|---|---|---|---|
| 20 | `score < 0 \|\| score > 100` | 2 | changed conditional boundary (`<` → `<=`, `>` → `>=`) | Тест дутуу | `<=` болбол letterGrade(0), `>=` болбол letterGrade(100) exception шиднэ. Зан төлөв өөрчлөгдөх ч 0 ба 100-г шалгах тест алга | B2: letterGrade(0) = "F", letterGrade(100) = "A" |
| 23 | `score >= 90 → "A"` | 1 | changed conditional boundary (`>=` → `>`) | Тест дутуу | 90 нь "B" болно. Зан төлөв өөрчлөгдөх ч 90-ийг шалгах тест алга | B2: 90 = "A", 89.99 = "B" |
| 23–26 | `score >= 90/80/70/60` | 8 | removed conditional – replaced comparison check with **false** / **true** | Тест дутуу (сул assertion) | Нөхцөл үргэлж худал/үнэн болбол 95 нь "B" эсвэл 85 нь "A" болно. Утга өөрчлөгдөх ч `assertNotNull` ямар ч мөрийг хүлээн авдаг | B1: `assertEquals("A", letterGrade(95))` гэх мэт яг утга |
| 23–27 | `return "A"/"B"/"C"/"D"/"F"` | 5 | replaced return value with `""` | Тест дутуу (сул assertion) | Хоосон мөр буцаах нь өөр зан төлөв ч `""` нь null биш тул `assertNotNull` давдаг | B1: яг үсгэн дүнгийн assertEquals |
| 24 / 25 / 26 | `score >= 80 / 70 / 60` | 3 | changed conditional boundary | Тест дутуу | 80, 70, 60 нь доод үсэг рүү шилжинэ. Зааг утгын тест алга | B2: 80/79.99, 70/69.99, 60/59.99 |
| 36 | `switch (letterGrade(s))` | 1 | Changed switch default to be first case | Тест дутуу (сул assertion) | F дүн default-ын оронд "A"-ийн салаа руу орж +4 болно. gpa([40]) = 4.0 гарах ч `0 ≤ g ≤ 4` шалгалт давна | B1: `assertEquals(0.0, gpa([40]))` |
| 38 / 40 | `total += 3` / `total += 1` | 2 | Replaced double addition with subtraction | Тест дутуу (сул assertion) | gpa([95,85]) 3.5-ын оронд 0.5, gpa([75,65]) 1.5-ын оронд 0.5 гарах ч хоёулаа 0–4 мужид байна | B1: голчийн яг утга (3.5, 1.5) |
| 44 | `return total / scores.length` | 1 | replaced double return with 0.0d | Тест дутуу (сул assertion) | 0.0 нь 0–4 мужид багтдаг тул муж шалгах assertion барихгүй | B1: яг голчийн assertEquals |
| 48 | `gpa < 0 \|\| gpa > 4 \|\| credits < 0` | 3 | changed conditional boundary ×2 (`gpa < 0` → `<=`, `credits < 0` → `<=`); removed conditional – replaced comparison check with true ×1 | Тест дутуу | Хүчинтэй хил gpa = 0, credits = 0 exception шидэх болно. Мөн `gpa < 0` нөхцлийг (сөрөг голч) шалгах тест огт алга. `4.1` ба `credits = -1` л байна | B2: scholarship(0.0, 0, false) = 0, scholarship(-0.1, …) throws, scholarship(4.0, …) зөв |
| 51 | `if (hasViolation) return 0` | 2 | removed conditional – replaced equality check with false / true | Тест дутуу (сул assertion) | false болбол зөрчилтэй (4.0, 20) оюутан 100 авна, true болбол бүгд 0 авна. Аль аль нь 0–100 мужид багтдаг | B1: `assertEquals(0, scholarship(4.0, 20, true))` + бусад яг утга |
| 52 | `gpa >= 3.8 && credits >= 15 → 100` | 7 | conditional boundary ×2, removed conditional false ×2 / true ×2, replaced int return with 0 | Тест дутуу (boundary + сул assertion) | 100-ын оронд 0/70 буцаах эсвэл 3.8/15 хил шилжих нь өөр зан төлөв. 3.9/16 → 100 гэдгийг ч шалгадаггүй | B1: 3.9/16 → 100. B2: 3.8/15 → 100, 3.79/15 → 70, 3.8/14 → 70 |
| 53 | `gpa >= 3.4 && credits >= 12 → 70` | 7 | мөн адил 7 төрөл | Тест дутуу (boundary + сул assertion) | Ижил шалтгаан: 70-ыг яг шалгадаггүй, 3.4/12 хил байхгүй | B1: 3.5/13 → 70. B2: 3.4/12 → 70, 3.39/12 → 50, 3.4/11 → 50 |
| 54 | `gpa >= 3.0 → 50` | 4 | conditional boundary, removed conditional false / true, replaced int return with 0 | Тест дутуу (boundary + сул assertion) | 50-ын оронд 0 буцаах эсвэл 3.0 хил шилжих нь өөр зан төлөв | B1: 3.1/5 → 50. B2: 3.0 → 50, 2.99 → 0 |
| **Нийт** | | **46** | | **46 тест дутуу, 0 equivalent** | | |

**Ангиллын дүгнэлт:**
- **Equivalent гэж ангилсан мутант байхгүй.** 46 мутант бүрд эх кодоос өөр гаралт өгөх оролт олдсон.
  Тиймээс бүгд "тест дутуу" (сул assertion эсвэл зааг утгын тест байхгүй).
- **"Replaced return value" (9: `""` ×5, `0.0d` ×1, `0` ×3), "removed conditional" (21), math/switch (3)**
  нь assertion сул байгааг заадаг. Тест код руу хүрсэн ч гаралтыг нь яг шалгадаггүй.
- **"Changed conditional boundary" (13)** нь зааг утгын (0, 60, 70, 80, 90, 100, 3.0/3.4/3.8,
  12/15) тест байхгүй байгааг заадаг.
- **Анхааруулга:** 36-р мөрийн `switch` мутант анх харахад "хор хөнөөлгүй" мэт санагдсан. Гэхдээ
  `javap`-аар bytecode-ыг харахад String switch хоёр давхар compile хийгддэг. PIT индексийн
  `tableswitch`-ийн default-ийг өөрчилсөн тул F дүн +4 оноо болж бодит зан төлөв өөрчлөгддөг.

---

## 4. Хэсэг B — Тестүүдээ хүчтэй болгох

### B1 — Assertion-уудыг яг утгын болгосон

Starter-ийн **оролтыг огт өөрчлөөгүй**, зөвхөн oracle-ийг хүчтэй болгосон. Тест нэмээгүй, нийт 6 хэвээр:
- `assertNotNull(letterGrade(95))` → `assertEquals("A", letterGrade(95))`, бусад 4 үсэг ч мөн адил;
- `assertTrue(0 ≤ gpa ≤ 4)` → `assertEquals(3.5 / 1.5 / 0.0, gpa(...), 1e-9)`;
- `assertTrue(0 ≤ s ≤ 100)` → `assertEquals(100 / 70 / 50 / 0 / 0, scholarship(...))`.

`results/pit-B1.txt`: **`>> Generated 63 mutations Killed 45 (71%)`** (Test strength 71%).

Ганц энэ алхмаар **28 мутант** нэмж устсан (17 → 45). Үүнд:
- "replaced return value" 9-үүд бүгд;
- 23–26-р мөрийн "removed conditional" 8;
- math/switch 3;
- hasViolation 2 болон бусад.

Үлдсэн **18 мутант** бүгд **зааг утгын** төрлийнх:
- `changed conditional boundary` 12: мөр 20 ×2, 23–26 ×4, 48 ×2, 52 ×2, 53 ×2, 54 ×1;
- `replaced comparison check with true` 5: мөр 48 ×1, 52 ×2, 53 ×2.

Хоёрдахь бүлэг жишээ нь `gpa >= 3.8`-ыг "үргэлж үнэн" болгоно. Starter-ийн (3.5, 13) оролтод кредит
< 15 тул ялгаа гарахгүй. **gpa < 3.8 ба кредит ≥ 15** хослол хэрэгтэй.

### B2 — Зааг утгын тестүүд нэмсэн

B1-ийн 6 тест дээр 6 тестийн метод нэмсэн. Parameterized мөрүүдийг тооцвол 26 тестийн тохиолдол:

| Тест | Оролт | Онилсон мутант (мөр) |
|---|---|---|
| `letterGrade_boundaries_matchSpec` | 100, 90, 89.99, 80, 79.99, 70, 69.99, 60, 59.99, 0 | boundary 20 (`>100`), 23–26 (`>=90/80/70/60`) |
| `letterGrade_justOutsideRange_throws` | −0.01, 100.01 | 20-ын хоёр нөхцлийн яг хил |
| `gpa_everyLetterOfTheSwitch` | [95], [85], [75], [65], [30], [95,85,75,65,30] | switch-ийн бүх салаа тус тусдаа |
| `scholarship_boundaries_matchSpec` | (3.8,15)→100, (3.79,15)→70, (3.8,14)→70, (3.4,12)→70, (3.39,12)→50, (3.4,11)→50, (3.0,0)→50, (2.99,20)→0, (0.0,0)→0, (4.0,15)→100, (4.0,0)→50 | 48 (gpa = 0, credits = 0), 52–54-ийн boundary ба `&&`-ийн тал тус бүрийг "true" болгосон мутант |
| `scholarship_justOutsideInputLimits_throws` | (−0.01,10), (4.01,10), (3.0,−1) | 48-ын `gpa < 0` нөхцөл (starter-т огт шалгагдаагүй) |

`results/pit-B2.txt`: **`>> Generated 63 mutations Killed 63 (100%)`**, `Test strength 100%`,
`Ran 179 tests (2.84 tests per mutation)`.

![PIT эцсийн тайлан: Mutation Coverage 63/63](images/pit-final.png)

### Гурван хэмжилтийн явц

| Хэмжилт | Файл | Тест (метод) | Line | Mutation coverage | Test strength | Амьд |
|---|---|---|---|---|---|---|
| Эхлэл (starter) | `results/pit-start.txt` | 6 | 25/25 (100%) | **63 → Killed 17 (27%)** | 27% | 46 |
| B1: яг утгын assertion | `results/pit-B1.txt` | 6 | 25/25 (100%) | **63 → Killed 45 (71%)** | 71% | 18 |
| B2: зааг утгын тест | `results/pit-B2.txt` | 12 | 25/25 (100%) | **63 → Killed 63 (100%)** | 100% | 0 |

- Line coverage гурван хэмжилтэд **ижил 100%**, харин mutation coverage 27% → 71% → 100% болж өссөн.
- Зорилт ≥ 85% хангагдсан. Амьд мутант үлдээгүй тул equivalent гэж хасах мутант ч байхгүй
  (Test strength = Mutation coverage = 100%).
- B1 нь тест нэмэлгүй +28 мутант устгасан. Энэ нь **assertion-ийн чанар** тестийн тооноос чухал
  болохыг харуулж байна.
- B2-ын үлдсэн 18 мутантыг зөвхөн **зааг утга** л устгасан.
