# 2. Demo aplikacija in navodila

Demo aplikacija prikazuje štiri pogoste vzroke uhajanja pomnilnika v Androidu. Vsak primer ima dve
različici:

- **Z uhajanjem**: koda, ki pušča pomnilnik. LeakCanary jo zazna.
- **Popravljeno**: ista koda s popravkom v `onDestroy`. LeakCanary ne najde ničesar.

| # | Primer | Vzrok | Popravek |
|---|---|---|---|
| 1 | Statična referenca | `LeakHolder.activity = this` | `LeakHolder.activity = null` v `onDestroy` |
| 2 | Neodjavljen poslušalec | `TourRepository.addListener(listener)` | `removeListener(listener)` v `onDestroy` |
| 3 | Zakasnjeno opravilo | `handler.postDelayed(task, 60_000)` | `handler.removeCallbacks(task)` v `onDestroy` |
| 4 | Nit v ozadju | nit 60 s uporablja `binding` | `worker.interrupt()` v `onDestroy` |

## Posnetki zaslona

| Glavni zaslon | Primer z uhajanjem | Popravljen primer |
|---|---|---|
| <img src="images/01_main.png" width="230"> | <img src="images/02_scenario_leak.png" width="230"> | <img src="images/03_scenario_fixed.png" width="230"> |

Po namestitvi debug različice sta na telefonu **dve ikoni**: naša aplikacija in aplikacija
**Leaks** (rumena ptica), ki jo doda LeakCanary in v kateri so vsa poročila.

<img src="images/04_launcher_icons.png" width="480">

| Obvestilo | Seznam uhajanj | Veriga referenc |
|---|---|---|
| <img src="images/05_notification.png" width="230"> | <img src="images/06_leaks_list.png" width="230"> | <img src="images/07_leak_trace.png" width="230"> |

## Navodila za uporabo

### Zagon

1. Odpri mapo `leakcanary-demo` v Android Studiu in počakaj na sinhronizacijo Gradla.
2. Izberi emulator ali telefon z Androidom 7.0 ali novejšim.
3. Zaženi modul `app` z gumbom **Run**. Uporabi različico **debug** (privzeta), samo v njej je
   LeakCanary.
4. Ko Android vpraša za obvestila, jih **dovoli**.

### Preizkus uhajanja

1. Na glavnem zaslonu izberi primer in pritisni **Z uhajanjem**.
2. Na zaslonu primera pritisni **Zapri**.
3. Pritisni **Home** (aplikacija gre v ozadje).
4. Počakaj 5–15 sekund, da LeakCanary naredi posnetek pomnilnika in ga analizira.
5. Poročilo odpri v aplikaciji **Leaks** ali v Logcatu.

Če aplikacijo pustiš odprto, LeakCanary čaka na 5 zadržanih objektov in pokaže obvestilo
*"N retained objects, tap to dump heap"*. Pritisk na obvestilo takoj sproži analizo.

### Preizkus popravka

Ponovi zgornje korake z gumbom **Popravljeno**. LeakCanary zapiše v Logcat, da spremlja uničeno
aktivnost, vendar se ta odstrani iz pomnilnika, zato posnetka in poročila ni.

### Kje so rezultati

| Kje | Kaj vidiš |
|---|---|
| Obvestilo | število zadržanih objektov in napredek analize |
| Aplikacija **Leaks** | seznam vseh uhajanj in veriga referenc za vsako |
| Logcat v Android Studiu, filter `tag:LeakCanary` | celotno poročilo v besedilu ter čas posnetka in analize |

### Kako brati poročilo

```text
├─ com.example.leakcanary_demo.LeakHolder class
│    Leaking: NO (a class is never leaking)
│    ↓ static LeakHolder.activity
│                        ~~~~~~~~
╰→ com.example.leakcanary_demo.StaticLeakActivity instance
     Leaking: YES (... received Activity#onDestroy() callback and Activity#mDestroyed is true)
     Retaining 256.6 kB in 2282 objects
```

- `Leaking: NO` pomeni, da objekt mora živeti, `Leaking: YES`, da bi moral biti že odstranjen.
- Vzrok je referenca med zadnjim `NO` in prvim `YES`, podčrtana z `~~~`.
- `Retaining` pove, koliko pomnilnika objekt zadrži.

## Izjeme in napake

### 1. Zaznana uhajanja (izpis iz Logcata)

Vsi štirje primeri so bili preizkušeni na emulatorju. Celotna poročila so v mapi [logs](logs/).

**Statična referenca**: objekt `LeakHolder` je koren, ki živi ves čas.
```text
├─ com.example.leakcanary_demo.LeakHolder class
│    ↓ static LeakHolder.activity
│                        ~~~~~~~~
╰→ com.example.leakcanary_demo.StaticLeakActivity instance
     Retaining 256.6 kB in 2282 objects
```

**Neodjavljen poslušalec**: seznam poslušalcev v singletonu hrani lambdo, ta pa aktivnost.
```text
│    ↓ static TourRepository.listeners
│                            ~~~~~~~~~
│    ↓ ArrayList[0]
│               ~~~
│    ↓ ListenerLeakActivity$$ExternalSyntheticLambda1.f$0
│                                                     ~~~
╰→ com.example.leakcanary_demo.ListenerLeakActivity instance
```

**Zakasnjeno opravilo**: sporočilo čaka v vrsti glavne niti.
```text
├─ android.os.MessageQueue instance
│    HandlerThread: "main"
│    ↓ MessageQueue[0]
│                  ~~~
├─ android.os.Message instance
│    ↓ Message.callback
│              ~~~~~~~~
│    ↓ HandlerLeakActivity$$ExternalSyntheticLambda1.f$0
│                                                    ~~~
╰→ com.example.leakcanary_demo.HandlerLeakActivity instance
```

**Nit v ozadju**: delujoča nit je koren (GC Root), njena naloga drži aktivnost.
```text
│ GC Root: Thread object
├─ java.lang.Thread instance
│    Thread name: 'Thread-2'
│    ↓ Thread.target
│             ~~~~~~
│    ↓ ThreadLeakActivity$$ExternalSyntheticLambda1.f$0
│                                                   ~~~
╰→ com.example.leakcanary_demo.ThreadLeakActivity instance
```

### 2. Posledica: pomnilnik raste

Primer 2 smo odprli in zaprli 10-krat, brez LeakCanary, nato sprožili zbiralnik smeti in
prebrali `dumpsys meminfo`:

| | Živih aktivnosti | Java kopica (PSS) |
|---|---|---|
| Pred testom | 1 | 10,1 MB |
| 10× **Z uhajanjem** | **11** | 13,0 MB |
| 10× **Popravljeno** | **1** | 11,7 MB |

Vsako odpiranje zaslona z uhajanjem pusti v pomnilniku eno aktivnost več. Če se to ponavlja
(npr. ob vsakem obratu zaslona), se aplikacija sčasoma upočasni in zruši z
`java.lang.OutOfMemoryError`.

### 3. Posebni primeri pri uporabi LeakCanary

| Primer | Kaj se zgodi |
|---|---|
| Aplikacija je odprta, zadržanih objektov je manj kot 5 | LeakCanary še ne analizira, pokaže obvestilo *"App visible, waiting until 5 retained objects"* |
| Ni dovoljenja za obvestila (Android 13+) | obvestil ni, poročilo je kljub temu v aplikaciji Leaks in v Logcatu |
| Začasno uhajanje (primer 3) | po 60 s se opravilo izvede in aktivnost sprosti; če je posnetek narejen pred tem, se uhajanje vseeno prijavi |
| Release različica | LeakCanary ni vključen (0 referenc v APK), uhajanje ostane nezaznano |
| Uhajanje v tuji knjižnici | prikaže se v razdelku *Library Leaks* in ga ni treba popravljati v naši kodi |

## Struktura projekta

```text
app/src/main/java/com/example/leakcanary_demo/
├── MainActivity.kt            glavni zaslon s štirimi primeri
├── Scenario.kt                skupni prikaz zaslona primera
├── LeakHolder.kt              objekt za primer 1
├── TourRepository.kt          singleton s poslušalci za primer 2
├── StaticLeakActivity.kt      primer 1
├── ListenerLeakActivity.kt    primer 2
├── HandlerLeakActivity.kt     primer 3
└── ThreadLeakActivity.kt      primer 4
```

LeakCanary je dodan samo v `app/build.gradle.kts`:

```kotlin
debugImplementation(libs.leakcanary.android)
```
