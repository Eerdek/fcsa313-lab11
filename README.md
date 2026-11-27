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
