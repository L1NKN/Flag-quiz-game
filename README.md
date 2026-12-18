# Flag Quiz

An offline Android quiz. A flag is shown, and you name the country.

## Play

On the home screen, pick a difficulty and a question style.

- **Easy** uses about 40 familiar flags. Multiple choice answers come from other parts of the world.
- **Medium** adds a wider set. Multiple choice answers come from the same region.
- **Hard** uses the full set: UN members, plus Vatican City, Palestine, Taiwan, and Kosovo. Multiple choice answers prefer flags that look alike.
- **Choices** shows four country names.
- **Typed** asks you to type the country. After the first letter, up to five suggestions appear. They match the start of a name (`Fra` → France), an alias (`UK` → United Kingdom), or a later word (`Korea` → North Korea and South Korea). Tap a suggestion to fill the official name, then submit. `USA`, `Britain`, and other common aliases also count, and spelling ignores case, accents, punctuation, and a leading "the".
- **Mixed** uses both styles in one round.

A round is 10 flags with no repeats. The best score for each difficulty and style is saved on the device.

## Build

Open the project in Android Studio and run the `app` module. From the command line, with the Android SDK installed:

```shell
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## Flags

Flag images are 320-pixel PNGs from [flagcdn](https://flagcdn.com/), which serves the MIT-licensed [flag-icons](https://github.com/lipis/flag-icons) artwork. The license is in [third_party/flag-icons/LICENSE](third_party/flag-icons/LICENSE).
