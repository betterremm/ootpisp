# OOTPISP Lab 4 — Plugins (hierarchy)

Extends Lab 3 with **dynamic JAR plugins** that add new transport types to the hierarchy without recompiling the main application.

## Features

- `plugin-api` module: shared model, `TransportFactory`, `TransportPlugin` interface
- `PluginLoader` — loads JARs from `./plugins` or a path argument / file dialog
- Sample plugins: `bicycle-plugin` (Bicycle), `submarine-plugin` (Submarine)
- **Optional (10 pts):** `PluginSigner` / `PluginVerifier` — HMAC integrity + activation time (`PLUGIN.SIG` in JAR)

## Plugin JARs (ready to use)

Prebuilt plugins are already in the **`plugins/`** folder:

- `plugins/bicycle-plugin.jar`
- `plugins/submarine-plugin.jar`

They load automatically when the app starts (no extra steps).

Rebuild plugins after editing sources:

```bash
./build-plugins.sh
```

## Build & run

Use **JDK 22** (toolchain in `build.gradle`). Run via Gradle:

```bash
./gradlew run
```

or `./run.sh`

In IntelliJ use **Lab4 (Gradle run)**. A JavaFX unnamed-module warning may appear when running from IDE; use Gradle run to reduce it.

Or rebuild plugins via Gradle:

```bash
./gradlew copyPlugins run
```

Load one more plugin from CLI:

```bash
./gradlew run --args="plugins/bicycle-plugin.jar"
```

Sign plugins:

```bash
./gradlew signPlugins
```

## Structure

| Module | Role |
|--------|------|
| `plugin-api` | Interfaces and base transport hierarchy |
| root app | UI, storage, plugin loading |
| `bicycle-plugin`, `submarine-plugin` | Transport type plugins |
