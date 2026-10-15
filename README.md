# Apk Info 3

Przeglądarka zainstalowanych aplikacji Androida (lista, filtry, szczegóły pakietu) — wersja 3.0.0,
przepisana z XML/View (v2) na Jetpack Compose, MVVM i osobne UI dla telefonu i TV.

## Moduły

| Moduł | Opis |
|---|---|
| `:core` | Domena (modele, interfejsy repozytoriów, `AppListFilter`), dane (PackageManager, SharedPreferences), ViewModele, wspólne zasoby (tłumaczenia, ikony), ręczne DI (`AppContainer`) |
| `:userinfo` | Anonimowe statystyki instalacji (UUID, wersja, install referrer) — ten sam serwer i te same klucze prefs co v2 |
| `:app` | Aplikacja mobilna — Compose Material 3 |
| `:app_tv` | Aplikacja Android TV — Compose for TV, obsługa pilota (D-pad) |

Zależności: `app` / `app_tv` → `core`, `userinfo`. ViewModele nie znają platformy UI — mobile i TV
korzystają z tych samych (`AppListViewModel`, `AppDetailsViewModel`, `ApkFilesViewModel`).

## Technologie

- Kotlin 2.4, AGP 9.4 (wbudowany Kotlin), Gradle 9.6, Java 17, compile/target SDK 37, min SDK 24
- Jetpack Compose (BOM 2026.09), Material 3, Compose for TV (`tv-material`)
- Navigation 3 (back stack zapisywany przez `rememberSaveable`, ViewModel per wpis)
- Coroutines + `StateFlow`, `collectAsStateWithLifecycle`
- Bez Hilt / Picasso / OkHttp / Gson / WorkManager / AppCompat — ręczne DI, własny loader ikon
  (`AppIconLoader` + `LruCache`), `HttpURLConnection` + `org.json` w `userinfo`
- R8 + shrink zasobów; Bugsnag (crash reporting, upload mappingu przez plugin Gradle)

## Wersjonowanie (zgodne z konsolą Google Play)

Wersja ustawiana w jednym miejscu — `gradle.properties`:

```properties
APP_VERSION_NAME=3.0.0
APP_VERSION_CODE=300
```

| Moduł / flavor | versionCode | versionName |
|---|---|---|
| `app` gms (Play, telefon) | `300` | `3.0.0` |
| `app_tv` gms (Play, TV) | `300 × 10000 = 3000000` | `3.0.0_tv` |
| `app` apk (poza Play) | `300 × 1000 = 300000` | `3.0.0` |
| `app_tv` apk (poza Play) | `300 × 1000 = 300000` | `3.0.0_tv` |

## Flavory

- `gms` — Google Play, podpis upload key
- `apk` — dystrybucja poza Play, podpis app signing key (zgodny z wersją z Play), dodatkowo
  udostępnianie plików APK / ZIP (FileProvider tylko w tym flavorze)

## Sekrety i podpisy

Plik `secrets.properties` w katalogu głównym (poza gitem, wzór: `secrets.properties.example`):
klucz API dla `userinfo` oraz ścieżki/hasła keystore'ów (debug, upload, app signing).
Brak pliku = buildy release bez podpisu.

## Budowanie

```bash
./gradlew :app:bundleGmsRelease :app_tv:bundleGmsRelease
```

```bash
./gradlew :app:assembleApkRelease :app_tv:assembleApkRelease
```

`-PskipBugsnagUpload` — build release bez wysyłania mappingu R8 do Bugsnag (np. lokalne testy).

```bash
./gradlew :core:testDebugUnitTest
```

## Zgodność z v2

- te same pliki i klucze SharedPreferences (filtry, sortowanie, motyw, UUID statystyk),
- launcher pozostaje pod nazwą komponentu `com.wt.apkinfo.activities.StartActivity`
  (`activity-alias`), więc skróty na ekranie głównym przetrwają aktualizację,
- reguła z v2: brak listy aplikacji dla języków `ru` / `be` (`LocaleContentPolicy`).
