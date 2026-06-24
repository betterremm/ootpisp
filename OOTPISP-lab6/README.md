# OOTPISP Lab 6 — Design patterns

Extends Lab 5 with a **classmate plugin** integrated through the **Adapter** pattern and two additional patterns.

## Build & run

JDK **22**, Gradle JVM **22**, then:

```bash
./gradlew run
```

In IntelliJ: **Reload Gradle Project** after opening the project.

---

## JAR одногруппника (`peer-guard-plugin.jar`)

Это **не** ваш формат lab 5 (`StorageProcessor` / `CHK1:`). У одногруппника свой контракт и свой заголовок файла.

### Структура JAR

| Элемент | Содержимое |
|---------|------------|
| Классы | `peer.PeerFileGuard` (интерфейс), `peer.Crc32FileGuard` (реализация) |
| Регистрация | `META-INF/services/peer.PeerFileGuard` → строка `peer.Crc32FileGuard` |
| Зависимости | **Нет** `plugin-api`, **нет** `StorageProcessorPlugin` |

Обычный Java JAR + **ServiceLoader** по интерфейсу `peer.PeerFileGuard`.

### API одногруппника (чужой)

```java
public interface PeerFileGuard {
    byte[] seal(byte[] plainData);    // аналог beforeSave, но другое имя
    byte[] unseal(byte[] sealedData); // аналог afterLoad
}
```

Ваш checksum (lab 5): `beforeSave` / `afterLoad`, заголовок `CHK1:SHA-256:...`  
Одногруппник: `seal` / `unseal`, заголовок `PEER:CRC32:<число>\n`

### Формат байтов на диске (после seal)

```text
PEER:CRC32:1234567890\n
<исходные сериализованные байты>
```

- Контрольная сумма: **CRC32** (не SHA-256).
- При `unseal` CRC32 пересчитывается; при несовпадении — ошибка.

### Как это подключается у вас (Adapter)

1. `ProcessorPluginManager` грузит JAR из `plugins/`.
2. Для каждого JAR вызывается `PeerAdapterLoader` → `ServiceLoader<PeerFileGuard>`.
3. Найденный `Crc32FileGuard` оборачивается в **`PeerFileGuardAdapter`**, который реализует **ваш** `StorageProcessor`:
   - `beforeSave` → `delegate.seal()`
   - `afterLoad` → `delegate.unseal()`
4. В Settings появляется пункт **«Classmate CRC32 (via Adapter)»** — его нужно включить.

Код одногруппника **не переписывается** — только адаптер в основном приложении.

---

## Design patterns

| Pattern | Where | Why |
|---------|-------|-----|
| **Adapter** | `PeerFileGuardAdapter` | Подключить чужой JAR с API `seal/unseal` к вашему `StorageProcessor` |
| **Observer** | `StorageSubject` + UI listener | Обновление списка без прямых вызовов из storage |
| **Command** | `AddTransportCommand`, `CommandInvoker` | Undo / Redo |

## Plugins in `plugins/`

- `bicycle-plugin.jar`, `submarine-plugin.jar` — transport (lab 4)
- `checksum-plugin.jar` — SHA/MD5 header `CHK1:` (lab 5, ваш плагин)
- `peer-guard-plugin.jar` — CRC32 header `PEER:CRC32:` (JAR одногруппника)
