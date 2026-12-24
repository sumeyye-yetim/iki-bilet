# İki Bilet

An Android app that helps two people agree on a movie. Each person swipes through the same set of films on one phone, and the app shows the ones you both liked.

> 🚧 **Work in progress.** The setup screen is done; swiping, matching and the watchlist are in progress.

<p align="center">
  <img src="docs/screenshots/setup.png" width="280" alt="Setup screen">
</p>

## How it works

1. Enter both names, pick genres and a maximum length.
2. Pass the phone back and forth: each person swipes right on films they'd watch.
3. See your matches and save them to a shared watchlist.

## Tech stack

- **Kotlin** and **Jetpack Compose** with Material 3
- Custom theme (colors and typography in `ui/theme`)
- Separate portrait and landscape layouts
- State survives rotation with `rememberSaveable`

Planned: MVVM with ViewModel and StateFlow, Retrofit with the TMDB API, Room for the watchlist, unit and UI tests, GitHub Actions.

## Progress

- [x] Setup screen (names, genres, duration)
- [ ] Swipe cards
- [ ] Matching logic
- [ ] Real movie data from TMDB
- [ ] Watchlist with Room
- [ ] Tests and CI

## Run it

Open the project in Android Studio and press **Run**. Minimum SDK: API 26.
