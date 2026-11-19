# Apk Info 3

Przeglądarka zainstalowanych aplikacji Androida (lista, filtry, szczegóły pakietu) — wersja 3.0.0,
przepisana z XML/View (v2) na Jetpack Compose, MVVM i osobne UI dla telefonu i TV.

## Moduły

| Moduł | Opis |
|---|---|
| `:core:domain` | Czysty Kotlin (bez Androida i Compose): modele, interfejsy repozytoriów i akcji platformy, `AppListFilter`, `FilterKind`/`FilterChoice`, `ContentPolicy` |
| `:core:data` | Implementacje repozytoriów: PackageManager, SharedPreferences (klucze z v2), pliki APK/ZIP, Bugsnag |
| `:core:ui` | ViewModele + modele UI (`UiText`), mappery, implementacje akcji platformy (intencje), ikony aplikacji, wspólne zasoby (tłumaczenia, ikony) |
| `:core:di` | Composition root: moduł Hilt `AppModule` (wszystkie bindingi, `:core:data` i domena bez adnotacji DI), bazowa `ApkInfoApplication` |
| `:userinfo` | Anonimowe statystyki instalacji (UUID, wersja, install referrer) — ten sam serwer i te same klucze prefs co v2 |
| `:app` | Aplikacja mobilna — Compose Material 3 |
| `:app_tv` | Aplikacja Android TV — Compose for TV, obsługa pilota (D-pad) |

```
app, app_tv ──► core:di ──► core:ui ──► core:domain
                   └──────► core:data ──┘
```

Warstwy pilnuje kompilator: `core:ui` nie widzi `core:data`, a domena nie zna Androida ani Compose.

## MVVM

- ViewModel wystawia `StateFlow` z gotowym modelem UI (teksty jako `UiText`, bez dostępu do zasobów),
  ekran tylko go rysuje i przekazuje zdarzenia (`onQueryChange`, `onFilterChoice`, …).
- Ekrany są dzielone na stanowe `XxxScreen(viewModel)` i bezstanowe `XxxContent(state, callbacki)` z `@Preview`.
- ViewModele tworzy wpis nawigacji (Navigation 3, ViewModel per wpis) przez `hiltViewModel()`;
  `packageName` trafia do ViewModelu przez assisted injection — ekrany nie sięgają po zależności same.
- Akcje platformy (uruchom, odinstaluj, schowek, udostępnianie, URL) to osobne interfejsy z domeny,
  dostarczane jako `CompositionLocal` tylko tam, gdzie są potrzebne.
- Wspólne dla telefonu i TV: `AppListViewModel`, `AppDetailsViewModel`, `AppSettingsViewModel`;
  tylko telefon: `ApkFilesViewModel`.

## Technologie

- Kotlin 2.4, AGP 9.4 (wbudowany Kotlin), Gradle 9.6, Java 17, compile/target SDK 37, min SDK 24
- Jetpack Compose (BOM 2026.09), Material 3, Compose for TV (`tv-material`)
- Navigation 3 (back stack zapisywany przez `rememberSaveable`, ViewModel per wpis)
- Coroutines + `StateFlow`, `collectAsStateWithLifecycle`
- Hilt (KSP) jako DI; bez Picasso / OkHttp / Gson / WorkManager / AppCompat — własny loader ikon
  (`AppIconLoader` + `LruCache`), `HttpURLConnection` + `org.json` w `userinfo`
- R8 + shrink zasobów; Bugsnag (crash reporting; mapping R8 i build wysyłane przez `bugsnag-cli`, patrz niżej)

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

## Bugsnag

Wtyczka Bugsnag do Gradle nie działa z AGP 9, dlatego build release wywołuje [bugsnag-cli](https://docs.bugsnag.com/build-integrations/bugsnag-cli/)
(musi być w `PATH`, np. `x86_64-windows-bugsnag-cli.exe` z GitHub Releases zapisany jako `bugsnag-cli.exe`):

- `bundle<Flavor>Release` → `bugsnagUpload<Flavor>ReleaseBundle` (mapping z AAB + rejestracja buildu),
- `assemble<Flavor>Release` → `bugsnagUpload<Flavor>ReleaseApk` (mapping + rejestracja buildu).

Klucz API, wersję i commit CLI bierze z manifestu i z gita. Działa też przy „Generate Signed App Bundle” w Android Studio.

`-PskipBugsnagUpload` — build release bez wysyłania czegokolwiek do Bugsnag (lokalne testy, CI).

```bash
./gradlew test
```

## CI

GitHub Actions (`.github/workflows/android.yml`): testy jednostkowe, lint i buildy debug + release obu aplikacji
przy pushu na `main`, w pull requestach i ręcznie. Działa bez `secrets.properties` (release niepodpisany, bez wysyłki do Bugsnaga).

## Zgodność z v2

- te same pliki i klucze SharedPreferences (filtry, sortowanie, motyw, UUID statystyk),
- launcher pozostaje pod nazwą komponentu `com.wt.apkinfo.activities.StartActivity`
  (`activity-alias`), więc skróty na ekranie głównym przetrwają aktualizację,
- reguła z v2: brak listy aplikacji dla języków `ru` / `be` (`LocaleContentPolicy`).
