# rn2kmp Pokédex demo

A deeper demo than [`rn2kmp/demo`](https://github.com/rn2kmp/demo), which only shows the setup. Here a React Native app and a Kotlin Multiplatform
module share a Pokédex, and a **Settings** screen switches, live, who does what.

Same layout as the base demo: `react-native-app/` (Expo, expo-router) and `kotlin-multiplatform-app/` (KMP + Compose
Multiplatform), linked by the rn2kmp Gradle plugin. Setup steps are not repeated here: see the base demo README.

## Settings

Each screen (List, Detail) independently chooses its UI, state owner, and HTTP client.

| UI | State | HTTP | How it works |
| --- | --- | --- | --- |
| React Native | React | axios | JavaScript calls [`pokenode-ts`](https://github.com/Gabb-c/pokenode-ts). |
| React Native | React | Ktor | JavaScript calls the exported `fetchPokemonPage` and `fetchPokemonDetail` functions. |
| React Native | Kotlin | Ktor | React observes a Kotlin ViewModel through a generated StateFlow hook. |
| Compose | Kotlin | Ktor | Compose observes the same Kotlin ViewModels directly. |

Selecting Compose requires Kotlin state. Selecting Kotlin state requires Ktor ([`PokeKotlin`](https://github.com/PokeAPI/pokekotlin)). Settings are saved with AsyncStorage.

The Kotlin state mode acquires a presenter handle in a React effect. The presenter owns a ViewModelStore, and the screen observes the presenter through `usePokemonListState` or `usePokemonDetailState`. On cleanup, the screen clears the store and releases the handle.
The two variants share the same design tokens (`src/theme.ts` and `PokedexTheme.kt`, to keep in sync), light and dark.

Navigation always belongs to React Native (expo-router). The KMP list screen reports taps with `onPokemonClick(id)`.

## Code

```
react-native-app/src
├── app/                 expo-router routes: list, pokemon/[id], settings
├── components/          RN list/detail screens, UI bits
├── pokedex/api.ts       axios (pokenode-ts) or Ktor (rn2kmp) behind one interface
├── settings/            settings context, persistence and dependency rules
└── theme.ts             design tokens

kotlin-multiplatform-app/shared/src/commonMain/kotlin/me/nathanfallet/pokedex
├── domain/              models, PokemonRepository, use cases (pure Kotlin)
├── data/                PokeKotlin repository + mappers
├── presentation/        Compose screens, ViewModels, theme, components
├── di/                  manual dependency graph
└── bridge/              the only place with rn2kmp annotations (exported functions, StateFlows and components)
```

## Standalone KMP app (no React Native shell)

`kotlin-multiplatform-app` also runs on its own, to show how the Kotlin side behaves without the RN shell: `App()`
hosts a full Compose app with **Navigation 3** (`navigation3-ui`, typed `NavKey` routes, ViewModel-scoped entries):
list → detail → back, no React Native involved.

```bash
cd kotlin-multiplatform-app
./gradlew :androidApp:installDebug     # installs me.nathanfallet.pokedex.kmp (coexists with the RN app)
# iOS: open iosApp/iosApp.xcodeproj in Xcode and run (TEAM_ID is set in iosApp/Configuration/Config.xcconfig)
```

Notes:

- HTTP uses Ktor 3.6.2 with the common `ktor-client-engine-defaults` dependency (picks OkHttp / Darwin per platform).
- PokeKotlin `3.0.0-pre4` cannot decode the live `/pokemon/{id}` response (`sprites.versions` drifted), so
  `data/remote/PokeApiClient.kt` installs a small Ktor plugin that stubs `sprites.versions`. The app does not use it.
  `PokeApiPokemonRepositoryTest` (androidHostTest) calls the live API to guard this.

## Run

```bash
cd kotlin-multiplatform-app
./gradlew :shared:generateReactNativeBindings   # generates react-native-app/packages/kotlin-multiplatform-app

cd ../react-native-app
npm install
npx expo prebuild                               # only if ios/ and android/ are missing
npm run ios        # or: npm run android
```

Needs a development build (not Expo Go), and a physical device or simulator. The iOS team is set in `app.json`
(`appleTeamId`).
