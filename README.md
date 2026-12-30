# LeakCanary demo

Kolokvijska naloga pri predmetu **PORA** (FERI).
Demo aplikacija za Android prikazuje, kako knjižnica [LeakCanary](https://github.com/square/leakcanary)
zazna uhajanje pomnilnika in kako napako popravimo.

| Glavni zaslon | Seznam uhajanj | Veriga referenc |
|---|---|---|
| <img src="docs/images/01_main.png" width="230"> | <img src="docs/images/06_leaks_list.png" width="230"> | <img src="docs/images/07_leak_trace.png" width="230"> |

## Primeri

Vsak primer ima različico z uhajanjem in popravljeno različico.

1. Statična referenca na `Activity`
2. Neodjavljen poslušalec
3. Zakasnjeno opravilo (`Handler.postDelayed`)
4. Nit v ozadju

## Dokumentacija

1. [Primernost tehnologije](docs/01_primernost_tehnologije.md): izbira, prednosti in slabosti, licenca, uporabniki, zahtevnost, vzdrževanje, scenariji uporabe
2. [Demo in navodila](docs/02_demo_in_navodila.md): posnetki zaslona, navodila za uporabo, izjeme in napake
3. [Meritve](docs/03_meritve.md): čas analize, velikost APK, poraba pomnilnika

## Zagon

Odpri projekt v Android Studiu in zaženi modul `app` v različici **debug** (Android 7.0 ali novejši).
Podrobnosti so v [navodilih](docs/02_demo_in_navodila.md#navodila-za-uporabo).

LeakCanary je dodan samo v debug različico:

```kotlin
debugImplementation(libs.leakcanary.android)
```
