# Forestry Event Alert (RuneLite plugin)

Plays a sound and flashes / highlights the screen the moment a Forestry event appears near you.

## What it detects

Detection uses the NPCs and objects each event spawns (IDs from RuneLite's own `gameval` tables, the same ones the core Woodcutting plugin uses), so it works whether or not you are the one who triggered the event.

| Event | Detected by |
|---|---|
| Rising Roots | root objects |
| Struggling Sapling | sapling objects (all sizes, incl. withering) |
| Flowering Bush | flowering bush NPCs |
| Pheasant Control | Freaky Forester NPC |
| Bee Hive | beekeeper / bee box NPCs |
| Friendly Ent | entling NPCs |
| Poachers | fox NPC |
| Enchantment Ritual | dryad NPC |
| Woodcutting Leprechaun | leprechaun NPC |

## What happens on an alert

- **Sound**: built-in chime, any in-game sound effect ID, or your own `.wav` file. Volume and repeat count are configurable.
- **Screen flash**: solid tint, pulsing tint, or pulsing border, in a color and duration you choose.
- **Highlight**: outline, hull, or tile highlight on the event's NPCs/objects for as long as the event lasts, with an optional name label.
- **Banner**: a small panel at the top of the screen listing active events (new ones blink).
- **RuneLite notification** (tray / focus / etc., using your RuneLite notification settings) and an optional chat message.

Every event can be toggled on or off. "Max distance" limits alerts to events within N tiles. "Re-alert delay" stops the same event from alerting twice when it reloads after a loading screen.

## Idle alert

When you stop woodcutting (tree depleted, inventory full, interrupted...) for longer than the **Idle delay** (default 3 seconds), the plugin plays the alert sound, flashes the screen in a separate color (orange by default) and sends a RuneLite notification. It fires once per chopping session and, by default, stays quiet while a Forestry event is active so it doesn't nag you while you do the event. Everything is configurable under **Idle alert**. Type `::forestryidle` to preview it.

Type `::forestryalert` in the chatbox to preview your sound and visual settings.

> Tip: the core Woodcutting plugin also has per-event Forestry notifications. If you get two tray notifications, turn one of them off.

## Run it

You need a JDK 11 or newer (for example [Eclipse Temurin 17](https://adoptium.net/)). Gradle is downloaded automatically by the wrapper.

### Option A: run from the command line (Windows)

```bat
cd forestry-event-alert
gradlew.bat run
```

This builds the plugin and starts a RuneLite client with it loaded (developer mode). Enable it under the wrench icon: search for **Forestry Event Alert**.

### Option B: IntelliJ IDEA

Open the folder as a Gradle project, then run `src/test/java/com/forestryalert/ForestryAlertPluginTest.java` with the VM option `-ea`.

### Logging in with a Jagex account

A client started this way cannot use the Jagex Launcher login directly. Once, before running it:

1. Open the **RuneLite (configure)** shortcut from the Start menu.
2. Add `--insecure-write-credentials` to *Client arguments* and save.
3. Start RuneLite through the Jagex Launcher once. This writes `%USERPROFILE%\.runelite\credentials.properties`.
4. Remove the argument again. The development client now logs in with those credentials. Don't share that file.

### Option C: Plugin Hub

To use it from the normal client without developer mode, publish it to the RuneLite Plugin Hub: push this folder to a public GitHub repo and open a PR on [runelite/plugin-hub](https://github.com/runelite/plugin-hub) with a `plugins/forestry-event-alert` file pointing at the repo and commit. See the Plugin Hub README for the exact format.

## Build a jar

```bat
gradlew.bat build        :: plugin jar in build\libs
gradlew.bat shadowJar    :: standalone client + plugin, run with: java -ea -jar build\libs\forestry-event-alert-1.0.0-all.jar
```
