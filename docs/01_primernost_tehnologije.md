# 1. Primernost izbrane tehnologije: LeakCanary

**LeakCanary** je knjižnica za Android, ki med razvojem samodejno zazna **uhajanje pomnilnika** (memory leak).
Ko se zaslon (`Activity`), fragment ali `ViewModel` uniči, preveri, ali ga je zbiralnik smeti odstranil.
Če ga ni, naredi posnetek pomnilnika, ga analizira in pokaže verigo referenc, ki objekt drži v pomnilniku.

| | |
|---|---|
| Spletna stran | https://square.github.io/leakcanary/ |
| Repozitorij | https://github.com/square/leakcanary |
| Uporabljena različica | 2.14 (zadnja stabilna) |
| Avtor | Square (Block, Inc.) |

## Zakaj LeakCanary

- Uhajanje pomnilnika je ena najpogostejših napak v Android aplikacijah, ker ima `Activity` kratek
  življenjski cikel, na zaslon pa se pogosto vežejo objekti, ki živijo dlje (singletoni, niti,
  poslušalci). Napaka se ne pokaže takoj, ampak šele, ko aplikacija postane počasna ali se zruši
  z `OutOfMemoryError`.
- Ročno iskanje takih napak (Android Studio Profiler, ročna analiza `.hprof`) je zamudno.
  LeakCanary to naredi sam in pokaže točno vrstico, ki jo je treba popraviti.
- Tehnologija je neposredno povezana z razvojem za Android: z življenjskim ciklom aktivnosti,
  z zbiralnikom smeti v ART in z debug/release različicami gradnje.
- Na predavanjih smo obravnavali življenjski cikel aktivnosti, nismo pa obravnavali zaznavanja
  uhajanja pomnilnika in analize posnetka pomnilnika.

## Prednosti

- **Namestitev z eno vrstico** (`debugImplementation`), brez dodatne kode.
- **Samodejno spremlja** aktivnosti, fragmente in njihove poglede, `ViewModel`-e in storitve.
- **Berljivo poročilo**: veriga referenc od korena (GC Root) do objekta, ki pušča, verjetni vzrok
  je podčrtan z `~~~`.
- **Loči napake v naši kodi** (Application Leaks) od znanih napak v tujih knjižnicah in v samem
  Androidu (Library Leaks).
- **Ni prisoten v izdani aplikaciji**: v naši release različici je 0 referenc na LeakCanary.
- Odprtokoden, brezplačen, z aktivno skupnostjo.
- Analizator **Shark** se lahko uporablja tudi samostojno (npr. za analizo `.hprof` iz drugega
  telefona ali v avtomatskih testih).

## Slabosti

- **Posnetek pomnilnika za trenutek zamrzne aplikacijo** (pri nas 0,9–2,5 s, ob prvem zagonu
  emulatorja celo 11,6 s).
- **Datoteka posnetka je velika** (pri nas približno 44 MB) in se shrani na napravo.
- Deluje **samo med razvojem**: ne zazna uhajanja, ki se zgodi pri uporabnikih.
- Samodejno spremlja samo znane vrste objektov. Za lastne objekte je treba poklicati
  `AppWatcher.objectWatcher.expectWeaklyReachable(...)`.
- **Začasno uhajanje** (npr. zakasnjeno opravilo, ki se čez minuto izvede) prijavi enako kot trajno.
- Ko je aplikacija na zaslonu, privzeto čaka na **5 zadržanih objektov**, šele nato analizira.
- Na Androidu 13+ potrebuje dovoljenje za obvestila, sicer obvestil ni (poročilo je še vedno v
  Logcatu in v aplikaciji Leaks).
- Zadnja stabilna različica (2.14) je iz aprila 2024, različica 3.0 je še v fazi alpha.
  Na Androidu 15 smo opazili, da prvi element seznama v aplikaciji Leaks deloma prekrije naslovna
  vrstica.

## Licenca

**Apache License 2.0** (odprta koda). Knjižnico lahko uporabljamo, spreminjamo in vključimo tudi v
komercialne aplikacije, ohraniti pa moramo obvestilo o licenci.

## Število uporabnikov

Square uradnega števila uporabnikov ne objavlja. Ker se LeakCanary vključi samo v debug različico,
ga tudi storitve, ki štejejo knjižnice v aplikacijah v trgovini Google Play, ne vidijo.
Uporabo zato ocenjujemo posredno (podatki z GitHuba, 14. 12. 2026):

| Kazalnik | Vrednost |
|---|---|
| Zvezdice na GitHubu | 30.021 |
| Kopije repozitorija (fork) | 3.985 |
| Spremljevalci (watchers) | 973 |
| Javne datoteke `build.gradle` z `leakcanary-android` | približno 6.400 |
| Javne datoteke `libs.versions.toml` z `leakcanary-android` | približno 2.300 |
| Javne datoteke `build.gradle.kts` z `leakcanary-android` | približno 760 |

Številke iz iskanja kode zajemajo samo javne repozitorije in se lahko delno prekrivajo, zato
pomenijo spodnjo mejo. Graf odvisnosti na GitHubu kaže samo 19 repozitorijev, ker ne razbere
odvisnosti iz Gradla, zato ga ne upoštevamo.

## Časovna in prostorska zahtevnost

### Teoretično

| Korak | Čas | Prostor |
|---|---|---|
| Spremljanje uničenega objekta (šibka referenca) | O(1) | O(1) na objekt |
| Posnetek pomnilnika (`Debug.dumpHprofData`) | O(velikost kopice), aplikacija med tem stoji | datoteka, večja od kopice |
| Analiza (Shark): iskanje najkrajše poti od korenov do objekta | O(V + E), kjer je V število objektov in E število referenc | indeksi in predpomnilnik (LRU, 3000 objektov) |

### Izmerjeno

Emulator Pixel (Android 15, API 35) na MacBooku. Podrobnosti in metoda so v
[03_meritve.md](03_meritve.md).

| Meritev | Rezultat |
|---|---|
| Trajanje posnetka pomnilnika | 0,9–2,5 s (prvi zagon emulatorja: 11,6 s) |
| Trajanje analize | 4,8–7,1 s (prvi zagon emulatorja: 47,8 s) |
| Velikost datoteke `.hprof` | približno 44 MB pri kopici 28,8 MB |
| Pomnilnik, ki ga zadrži ena uničena aktivnost | 256,6 kB v približno 2.280 objektih |
| Povečanje debug APK | +1,39 MB (9,38 MB namesto 7,98 MB) |
| Povečanje release APK | 0 B (LeakCanary ni vključen) |
| Poraba pomnilnika aplikacije v mirovanju | +2,6 MB PSS (54,1 MB namesto 51,5 MB) |
| Hladen zagon aplikacije (mediana 5 zagonov) | 1.062 ms z LeakCanary, 1.036 ms brez (razlika v okviru šuma) |

## Vzdrževanje

| | |
|---|---|
| Vzdrževalec | Square (Block, Inc.), odprtokodni projekt |
| Prva objava repozitorija | 29. 4. 2015 |
| Število sodelujočih | 173 (od tega 145 z računom na GitHubu) |
| Zadnja sprememba v repozitoriju | 14. 12. 2026 |
| Število sprememb (commitov) v zadnjih 12 mesecih | 713 |
| Zadnja stabilna izdaja | 2.14 (18. 4. 2024) |
| Zadnja izdaja | 3.0-alpha-9 (25. 6. 2026) |
| Odprte prijave napak | 135 |

Projekt se aktivno razvija (v zadnjem letu predvsem analizator Shark in različica 3.0),
stabilna različica pa se že dlje časa ni spremenila.

## Scenariji uporabe

1. **Obračanje zaslona.** Ob vsakem obratu se `Activity` ustvari znova. LeakCanary zazna, če
   staro aktivnost še kaj drži, npr. statična spremenljivka.
2. **Neodjavljeni poslušalci.** Poslušalci senzorjev, lokacije ali `BroadcastReceiver`-ji, ki se
   prijavijo v `onCreate` ali `onStart` in se ne odjavijo.
3. **Niti in korutine v ozadju.** Nit ali korutina v `GlobalScope`, ki teče dlje od zaslona in
   uporablja njegove poglede.
4. **Zakasnjena opravila.** `Handler.postDelayed`, časovniki in animacije, ki niso preklicani v
   `onDestroy`.
5. **Singletoni s `Context`.** Objekt, ki živi ves čas delovanja aplikacije in hrani `Activity`
   namesto `applicationContext`.
6. **Fragmenti.** ViewBinding fragmenta, ki ni nastavljen na `null` v `onDestroyView`.
7. **ViewModel.** Preverjanje, ali se `ViewModel` po `onCleared` res odstrani.
8. **Avtomatski testi.** Modul `leakcanary-android-instrumentation` po vsakem UI testu preveri,
   ali je prišlo do uhajanja, in test v tem primeru pade (npr. na strežniku za CI).
9. **Analiza tuje naprave.** Datoteko `.hprof`, posneto na telefonu testerja, analiziramo s
   Shark CLI na računalniku.
10. **Pregled pred izdajo.** Med ročnim testiranjem debug različice LeakCanary teče v ozadju in
    zbira poročila o vseh uhajanjih.

## Viri

- Dokumentacija: https://square.github.io/leakcanary/
- Kako LeakCanary deluje: https://square.github.io/leakcanary/fundamentals-how-leakcanary-works/
- Repozitorij in statistika: https://github.com/square/leakcanary
- Licenca: https://github.com/square/leakcanary/blob/main/LICENSE.txt
