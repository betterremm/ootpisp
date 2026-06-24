# OOTPISP Lab 5 — Plugins (functionality)

Builds on Lab 4. Adds **storage processor plugins** that transform data before save and after load.

## Variant: checksum

The `checksum-plugin` module computes a hash (SHA-256 by default) and prepends a `CHK1:` header to the serialized file. On load, the checksum is verified; mismatch raises an error.

## Settings menu

- **Settings → Storage processors** — enable/disable each loaded processor
- **Settings → Checksum algorithm** — choose SHA-256, SHA-512, or MD5 (10-point optional task)

## Plugins

Place JARs in `./plugins` (transport + storage plugins). Or use **Plugins → Load plugin from file**.

```bash
./gradlew copyPlugins run
```

Requires **JDK 22** (Gradle toolchain). In IntelliJ: **Gradle JVM = 22**, then **Reload Gradle Project**.

If `compileClasspath` fails to resolve, check `settings.gradle` has `pluginManagement` and `dependencyResolutionManagement`.
