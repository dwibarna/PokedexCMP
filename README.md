# PokedexCMP

Pokedex application built with Compose Multiplatform targeting Android and iOS, powered by PokeAPI.
## Features
- Local registration & login with SHA-256 password hashing
- Paginated Pokemon list (10 items per page, loads more on scroll)
- Search Pokemon by name (local cache + remote fallback)
- Pokemon detail showing artwork, ID, name, and abilities
- User profile & logout
- Offline support for previously loaded list and details

## Tech Stack
- **UI**: Compose Multiplatform (Material 3) & Type-safe Navigation
- **Architecture**: Clean Architecture (Domain, Data, Presentation)
- **Async**: Kotlin Coroutines & Flow
- **Network**: Ktor Client
- **Local Storage**: Room (KMP) & SQLite
- **DI**: Koin
- **Image Loading**: Coil 3

## Project Structure
- `shared` — Shared domain, data, DI, and Compose UI (`commonMain`, `androidMain`, `iosMain`)
- `androidApp` — Android entrypoint
- `iosApp` — iOS entrypoint

## How to Run
- **Android**: Open in Android Studio and run `androidApp`, or build via `./gradlew :androidApp:assembleDebug`
- **iOS**: Open `iosApp/iosApp.xcodeproj` in Xcode and run on a simulator or device