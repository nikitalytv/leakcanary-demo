# 3. Meritve

Vse meritve so bile izvedene 14. 12. 2026 na emulatorju **Medium Phone, Android 15 (API 35)** na
MacBooku, z LeakCanary **2.14**. Emulator ni pravi telefon, zato so časi okvirni.

## Posnetek pomnilnika in analiza

Postopek: primer *Z uhajanjem* → *Zapri* → *Home*, nato smo iz Logcata prebrali vrstici
`Heap dump duration` in `Analysis duration`.

| Primer | Posnetek | Analiza | Zadržano |
|---|---|---|---|
| 1. Statična referenca | 1.709 ms | 5.624 ms | 256,6 kB, 2.282 objektov |
| 1. Statična referenca (ponovitev) | 2.540 ms | 7.114 ms | 256,5 kB, 2.288 objektov |
| 2. Neodjavljen poslušalec | 1.242 ms | 6.175 ms | 256,6 kB, 2.282 objektov |
| 3. Zakasnjeno opravilo | 1.148 ms | 4.978 ms | 256,6 kB, 2.282 objektov |
| 3. Zakasnjeno opravilo (ponovitev) | 1.288 ms | 5.076 ms | 256,6 kB |
| 4. Nit v ozadju | 921 ms | 4.758 ms | 256,6 kB, 2.282 objektov |
| Prvi zagon na sveže zagnanem emulatorju, aplikacija odprta | 11.631 ms | 47.785 ms | 265,4 kB |

- Velikost datoteke `.hprof`: 44,4–44,5 MB pri skupni velikosti kopice 28,8 MB.
- Posnetek vsebuje približno 222.000 primerkov objektov, 160.000 tabel primitivnih tipov in
  31.000 tabel objektov.
- Prvi posnetek je bistveno počasnejši, ker je bil emulator takrat sveže zagnan.

## Velikost APK

| Različica | Velikost | Referenc na LeakCanary |
|---|---|---|
| debug z LeakCanary | 9.376.318 B (9,38 MB) | 498 |
| debug brez LeakCanary | 7.981.958 B (7,98 MB) | 0 |
| release | 2.856.301 B (2,86 MB) | 0 |

LeakCanary poveča debug APK za približno **1,39 MB**. V release APK ga ni.

## Čas zagona

`adb shell am start -W`, hladen zagon (`TotalTime`), 5 ponovitev:

| | Zagoni (ms) | Mediana |
|---|---|---|
| z LeakCanary | 1.514, 934, 1.062, 1.065, 1.050 | 1.062 ms |
| brez LeakCanary | 1.036, 789, 958, 1.077, 1.497 | 1.036 ms |

Razlika je manjša od nihanja med posameznimi zagoni, zato vpliva na zagon nismo izmerili.

## Poraba pomnilnika

`adb shell dumpsys meminfo` po sproženem zbiralniku smeti (`run-as … kill -10 <pid>`):

| | Java kopica (PSS) | Skupaj PSS |
|---|---|---|
| v mirovanju, z LeakCanary | 10,4 MB | 54,1 MB |
| v mirovanju, brez LeakCanary | 10,1 MB | 51,5 MB |

LeakCanary v mirovanju porabi približno **2,6 MB** dodatnega pomnilnika.

## Rast pomnilnika pri uhajanju

Primer 2 (poslušalec) 10-krat odprt in zaprt, različica brez LeakCanary, da posnetki pomnilnika
ne vplivajo na meritev:

| | Živih aktivnosti | Java kopica (PSS) | Skupaj PSS |
|---|---|---|---|
| pred testom | 1 | 10,1 MB | 51,5 MB |
| po 10× *Z uhajanjem* | **11** | 13,0 MB | 67,1 MB |
| po 10× *Popravljeno* | **1** | 11,7 MB | 61,9 MB |

Najbolj zanesljiv kazalnik je število živih aktivnosti: pri uhajanju ostane v pomnilniku vsaka
zaprta aktivnost, pri popravljeni različici samo glavna. Razlika v PSS je manjša od pričakovanih
10 × 256 kB, ker si aktivnosti delijo veliko skupnih objektov in ker PSS meri tudi pomnilnik,
ki ga sistem sprosti z zamikom.
