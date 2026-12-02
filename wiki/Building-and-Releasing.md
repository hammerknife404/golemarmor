# Building and Releasing

## Building

Requires JDK 21. If it isn't installed, Gradle downloads it.

```sh
./gradlew build       # jar goes to build/libs/
./gradlew runClient   # dev client with the mod
./gradlew runServer   # dev server, no GUI
```

Versions live in `gradle.properties`:

| Property | Meaning |
|---|---|
| `mod_version` | Mod version; drives releases |
| `neo_version` | NeoForge version built against |
| `neo_version_range` | Oldest NeoForge players need (`[21.1.257,)`) |
| `minecraft_version` | `1.21.1` |

## Releasing

1. Bump `mod_version` in `gradle.properties`.
2. Merge to `main`.

CI builds the jar and, if no `v<version>` tag exists yet, publishes a GitHub release with the jar attached and notes generated from the merged PRs. Pushes that don't change the version don't create a release.

## Wiki

These pages live in the `wiki/` folder of the main repo. A workflow mirrors that folder to the GitHub wiki whenever it changes on `main`. Edit pages there, not on the wiki website, because the sync overwrites the wiki.
