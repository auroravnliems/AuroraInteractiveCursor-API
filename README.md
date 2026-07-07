# AuroraInteractiveCursor API

Public developer API for the **AuroraInteractiveCursor** Paper/Folia plugin — a camera-locked
interactive cursor with clickable holograms, groups/menus and NPCs.

This repository contains **only the `AuroraCursorApi` interface** (plus its nested types). Depend on
it at *compile time* to interact with the plugin; the running plugin supplies the implementation at
runtime via the Bukkit `ServicesManager`.

[![](https://jitpack.io/v/auroravnliems/AuroraInteractiveCursor-API.svg)](https://jitpack.io/#auroravnliems/AuroraInteractiveCursor-API)

---

## Requirements

- Java 21
- Paper/Spigot 1.21+ with **AuroraInteractiveCursor** installed on the server
- A server API on the classpath (Paper or Spigot) — the interface references `org.bukkit.entity.TextDisplay`

---

## Add the dependency (JitPack)

The API is published through [JitPack](https://jitpack.io). Use `compileOnly` / `provided` — never
bundle it, because the plugin already provides the classes at runtime.

### Gradle (Kotlin DSL — `build.gradle.kts`)

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.auroravnliems:AuroraInteractiveCursor-API:v1.1")
}
```

### Gradle (Groovy — `build.gradle`)

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.auroravnliems:AuroraInteractiveCursor-API:v1.1'
}
```

### Maven (`pom.xml`)

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.auroravnliems</groupId>
    <artifactId>AuroraInteractiveCursor-API</artifactId>
    <version>v1.1</version>
    <scope>provided</scope>
</dependency>
```

> The coordinate is `com.github.<user>:<repo>:<tag>`. Use a released tag (`v1.1`), a branch snapshot
> (`main-SNAPSHOT`), or a commit hash.

### Declare the soft-dependency in your `plugin.yml`

```yaml
softdepend: [AuroraInteractiveCursor]
```

---

## Getting the API instance

The plugin registers one implementation in the Bukkit `ServicesManager`.

```java
import com.aurora.interactivecursor.api.AuroraCursorApi;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class MyPlugin extends JavaPlugin {

    private AuroraCursorApi cursorApi;

    @Override
    public void onEnable() {
        RegisteredServiceProvider<AuroraCursorApi> rsp =
                Bukkit.getServicesManager().getRegistration(AuroraCursorApi.class);
        if (rsp == null) {
            getLogger().warning("AuroraInteractiveCursor is not installed — cursor features disabled.");
            return;
        }
        this.cursorApi = rsp.getProvider();
        getLogger().info("Hooked AuroraCursorApi v" + AuroraCursorApi.API_VERSION);
    }
}
```

---

## Usage examples

```java
UUID id = player.getUniqueId();

// Start an interactive cursor and open the "shop" menu.
cursorApi.startCursor(id, /* fake */ false, "shop");

// Is the cursor on for this player?
boolean on = cursorApi.hasActiveSession(id);

// Which menu/group are they viewing?
String menu = cursorApi.getActiveGroup(id);   // e.g. "shop", or "default"

// Switch / clear the active group.
cursorApi.switchGroup(id, "profile");
cursorApi.clearGroup(id);

// Live-edit a hologram's text (auto-picks real or fake backend).
AuroraCursorApi.HologramView view =
        cursorApi.resolveHologram(id, "center", AuroraCursorApi.BackendPreference.AUTO);
if (view != null && view.isValid()) {
    view.setText("§aBalance: §f" + balance);
}

// Multi-line fake hologram.
cursorApi.setSegmentedFakeText(id, "info", List.of("§eLine 1", "§7Line 2"), 0.28);

// Global hologram system toggle (same as /hologramtoggle).
cursorApi.setHologramSystemEnabled(true);

// Enumerate what's configured (API 1.1) — e.g. for your own tab-completion.
Set<String> menus = cursorApi.getMenuNames();        // e.g. [examples, shop, wish]
Set<String> classes = cursorApi.getClassGroupNames();
String canonical = cursorApi.resolveAlias("shop");   // "shop_menu", or null
if (cursorApi.isMenu("shop")) cursorApi.switchGroup(id, "shop");

// Which NMS module is serving this server (diagnostics, API 1.1).
getLogger().info("Cursor NMS: " + cursorApi.getServerVersionFamily());

// Stop the cursor.
cursorApi.stopCursor(id);
```

> **Thread-safety:** the mutating calls (`startCursor`, `stopCursor`, `switchGroup`, `clearGroup`)
> are marshalled onto the owning player's region thread, so they are safe from any thread and on Folia.

---

## API reference

### `AuroraCursorApi`

| Method | Description |
|---|---|
| `Collection<SessionView> getActiveSessions()` | Snapshot of every active cursor session. |
| `SessionView getSession(UUID)` | A player's session, or `null`. |
| `boolean hasActiveSession(UUID)` | Does the player have an active cursor? |
| `String getActiveGroup(UUID)` | Current menu/group (`"default"` on the base menu), or `null`. |
| `String getActiveClass(UUID)` | Active class name, or `null`. |
| `boolean startCursor(UUID, boolean fake, String group)` | Start the cursor (+ optional menu). |
| `boolean stopCursor(UUID)` | Stop and restore the player. |
| `boolean switchGroup(UUID, String)` | Switch to a group/class. |
| `boolean clearGroup(UUID)` | Restore the default static menu. |
| `boolean tryEnableFakeMode(UUID)` | (Re)build fake packet holograms. |
| `String getOriginalText(UUID, String hologramId)` | Original (pre-edit) hologram text. |
| `HologramView resolveHologram(UUID, String, BackendPreference)` | Live view onto a hologram. |
| `boolean setSegmentedFakeText(UUID, String, List<String>, double yStep)` | Multi-line fake text. |
| `void clearSegmentedFakeText(UUID, String)` | Remove segmented fake text. |
| `boolean isHologramSystemEnabled()` | Global hologram system state. |
| `void setHologramSystemEnabled(boolean)` | Toggle the global hologram system. |
| `Set<String> getMenuNames()` | *(1.1)* Canonical names of every registered menu (activable group). |
| `Set<String> getClassGroupNames()` | *(1.1)* Canonical names of every registered class group. |
| `boolean isMenu(String)` | *(1.1)* Is this name a registered menu? |
| `boolean isClassGroup(String)` | *(1.1)* Is this name a registered class group? |
| `String resolveAlias(String)` | *(1.1)* Alias (`alias:` key, e.g. `"shop"`) → canonical group name, or `null`. |
| `String getServerVersionFamily()` | *(1.1)* Label of the NMS module serving this server (diagnostics). |
| `String API_VERSION` | Constant — the API surface version (`"1.1"`). |

> The 1.1 additions are `default` methods: addons compiled against v1.0 keep working
> unchanged, and custom implementations/mocks of the interface still compile.

### `SessionView`
`getPlayerId()`, `getStaticHologramIds()`, `getFakeHologramIds()`, `getActiveGroup()`,
`getActiveClass()`, `isBedrock()`.

### `HologramView`
`getPlayerId()`, `getHologramId()`, `getBackend()`, `isValid()`, `getText()`, `setText(String)`,
`getTextDisplay()`, `getScaleY()`.

### Enums
`BackendType { REAL, FAKE }` · `BackendPreference { REAL, FAKE, AUTO }`

---

## PlaceholderAPI (no dependency needed)

If you only need read-only state, the plugin also exposes placeholders under the `auroracursor`
identifier — e.g. `%auroracursor_status%`, `%auroracursor_enabled%`, `%auroracursor_menu%`,
`%auroracursor_class%`, `%auroracursor_sessions%`.

---

## Versioning

Tags follow the plugin's API version. **The interface here is kept byte-identical to the copy shipped
inside the plugin** (same package `com.aurora.interactivecursor.api`), so code compiled against a tag
resolves against the classes the plugin loads at runtime. Pin a released tag in production; bump it
when you adopt new API methods.
