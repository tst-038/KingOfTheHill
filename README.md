# KingOfTheHill

King of the Hill for [Paper](https://papermc.io), in a world of its own. On a schedule, one hill opens in the KOTH
world. Whoever stands on it alone for a few seconds takes it and earns points for as long as they hold it. Spend the
points in a shop (`/koth shop`) on items, saved items such as crate keys, or console commands such as a permission.

It is a plugin of its own that builds on [MiniGami](https://github.com/tst-038/MiniGami): kills, deaths, captures and points show up in
MiniGami's stats, leaderboards and placeholders under the game `koth`.

## Contents

- [Requirements and installation](#requirements-and-installation)
- [Setting it up](#setting-it-up)
- [config.yml](#configyml)
- [Schedule examples](#schedule-examples)
- [shop.yml](#shopyml)
- [Messages](#messages)
- [Commands](#commands)
- [Permissions](#permissions)
- [Placeholders](#placeholders)
- [Events for other plugins](#events-for-other-plugins)
- [Building](#building)

## Requirements and installation

| | |
|---|---|
| Server | Paper **26.3**, Java **25** |
| Required | MiniGami **1.7** or later, which KingOfTheHill loads after and uses for stats, saved items, bans and to know who is in a match |
| Optional | [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/), for `%koth_...%` |
| Optional | [WorldEdit](https://enginehub.org/worldedit) or [FastAsyncWorldEdit](https://www.spigotmc.org/resources/fastasyncworldedit.13932/), to set the hill and the colour box by command |

1. Put `MiniGami-<version>.jar` and `KingOfTheHill-<version>.jar` in `plugins/`.
2. Start the server. KingOfTheHill creates `plugins/KingOfTheHill/` with `config.yml`, `shop.yml` and `messages/en.yml`.
3. Set up the world and the hill (below), then run `/kotha reload`.

Players who are in a MiniGami match can't join KOTH, shop or receive purchases; the match comes first.

KOTH takes part in MiniGami's bans with the scope `koth`: `/mga ban <players> koth [length] [reason...]` (or a ban from
`all`) keeps players out. A banned player can't `/koth join` or use the chat link, is sent out of the KOTH world when
banned and whenever they come in by any route, and doesn't count on the hill. `/mga unban <player> koth` lifts it.

## Setting it up

1. Have a world folder for KOTH, for example `koth`, next to your other worlds. KingOfTheHill loads it if it isn't
   loaded already. It never generates a world: a name with no folder is reported as a problem.
2. In `config.yml`, set `world.name` and run `/kotha reload`. Problems are listed in chat and in the log. A file with
   problems isn't used, and the previous one stays in use.
3. In the KOTH world, select the hill with WorldEdit and run `/kotha setup point set`; likewise `/kotha setup colours set`
   for the box whose dyed blocks change colour, if the hill and the layer under it (the default) aren't what you want.
   Stand where `/koth join` should put players and run `/kotha setup spawn`. In another world, stand where players
   sent out of KOTH (`/koth leave`, `/kotha kick`, a ban) should go and run `/kotha setup leave`; without it they go to
   the main world's spawn. Each command writes `config.yml`, keeping
   its comments, and reloads. A change that would give the file problems, such as a hill that is too big, isn't written. You can also set `point.region`,
   `point.colour-blocks`, `world.spawn` and `world.leave` in the file by hand and run `/kotha reload`.
4. Try it with `/kotha start 5` (a five minute round, whatever the timetable and restrictions say), and `/kotha stop`.

## config.yml

| Section | What it sets |
|---|---|
| `world` | The `name` of the world, the `spawn` for `/koth join` (left out: the world's spawn), `respawn-here`: players who die in the world come back at that spawn, and `leave`: where players sent out of the world go, `{ world: <name>, x, y, z, yaw, pitch }` in another world (left out: the main world's spawn) |
| `schedule` | When it runs, as `cron` or `cycle` (see below), and `warn-minutes`: chat warnings that long before a start |
| `point` | The hill's `region`, `capture-seconds` to take it, `colour-blocks`, a box whose dyed blocks change colour on each capture (left out: the hill and the layer under it), and `neutral-colour` for while nobody holds the hill and KOTH isn't running |
| `scoring` | `points` for the holder every `every-seconds`, wherever they are in the world |
| `announce` | `join-link-minutes`: how long the `[Go there]` link in a start announcement keeps working (left out: 720, twelve hours; at most a week) |
| `restrictions` | `min-online`: a window waits, with an announcement, while fewer players are online, and starts as soon as there are enough; one that ends first is skipped. A forced start ignores it |
| `sidebar` | The title and lines shown to players in the KOTH world, for when it runs, when it waits for players and when it doesn't; `%balance%` there is each player's own points. It goes through MiniGami's boards, so a match's sidebar comes first and players get their own board back on leaving the world |

A holder who leaves the world or the server drops the hill. The round that is running keeps the config it started
with, so a reload changes the next round.

Every value can also be changed in game: `/kotha config set point.capture-seconds 10` writes it to `config.yml`, keeping
the file's comments, and reloads; a value that would give the file a problem is refused and the file stays as it was.
The value is YAML: `5`, `true`, `[60, 15, 2]`, `{ x: 0.5, y: 80, z: 0.5 }`, text in quotes when it holds `:` or `#`,
and `here` for where you stand, such as `/kotha config set world.spawn here`. A key that wants a list takes a single
value as a list of one. `/kotha config unset <key>` takes a key out, so its default applies, and `/kotha config info`
lists the values in use, each to click to change. Keys and values complete as you type. `/kotha shop config
info|set|unset` does the same for `shop.yml`, such as `/kotha shop config set editor.new-cost 250`.

## Schedule examples

Three times a week for an hour, in server time (`minute hour day-of-month month day-of-week`):

```yaml
schedule:
  type: cron
  when:
    - "0 20 * * 1"   # Mondays 20:00
    - "0 20 * * 3"   # Wednesdays 20:00
    - "0 18 * * 6"   # Saturdays 18:00
  length-minutes: 60
  warn-minutes: [60, 15, 2]
```

A line can have a start and an end of its own, as `{ start: "<line>", end: "<line>" }`: a window starts at each time
of the start line and ends at the first time of the end line after it, at most 7 days later. A plain line lasts
`length-minutes`. A window that runs past midnight needs the end line's own weekday:

```yaml
schedule:
  type: cron
  when:
    - { start: "0 20 * * 1-4", end: "0 21 * * 1-4" }   # Monday to Thursday 20:00-21:00
    - { start: "0 20 * * 5", end: "0 22 * * 5" }       # Friday 20:00-22:00
    - { start: "0 23 * * 6", end: "0 1 * * 0" }        # Saturday 23:00 to Sunday 1:00
    - "0 18 * * 3"                                     # Wednesday 18:00, length-minutes long
  length-minutes: 60
```

Around the clock, 15 minutes on and 5 minutes off, counted from midnight:

```yaml
schedule:
  type: cycle
  active-minutes: 15
  break-minutes: 5
  warn-minutes: [2]
```

Times are the server's local wall-clock time, like MiniGami's own cron schedules. When the clocks change for
daylight saving time, a warning can be given twice or skipped. To avoid that, run the server in a time zone without
daylight saving time, such as UTC.

## shop.yml

The shop is a double chest: five rows of entries a page, and a bar with arrows to the other pages and the player's own
head showing their points. Each entry has a `cost` in points, an `icon`, and `rewards`, all of which are given on
purchase:

- `{ item: diamond, amount: 8 }`, an item;
- `{ saved: <name>, amount, name }`, an item saved in MiniGami with `/mga loot save <name>`, such as a crate key;
- `{ command: "...", name: "..." }`, run from the console, with `%player%` being the buyer.

The `icon` is either `{ item: <item>, name, lore }`, with the `name` required, or `{ saved: <name>, name, lore }`, an
item saved in MiniGami with `/mga loot save <name>`. A saved icon shows the item as saved; give a `name` or `lore` to
replace the saved ones. Give one of `item` and `saved`, not both. The shop adds the cost line, and the owned line, under
the item's own lore. If the saved item is deleted after the shop was read, the entry shows a barrier and a warning is
logged each time the shop is opened. Either icon may also have `amount` (how many it shows), `glow: true` (the
enchantment glint without an enchantment), `item-model: <key>` (another item's model or one from a resource pack, such
as `myserver:ruby`) and `custom-model-data: <number>`; on a saved icon these go on top of how it was saved.

An entry goes where its `page` (from 1, default 1) and `slot` (0 to 44) say; two entries in one place are a problem.
Entries without a `slot` fill the free slots in the order of the file, adding pages as needed.

An entry with `owned-permission` can't be bought again by someone who has that permission. Points are taken first,
and given back if the rewards can't be delivered. Run `/kotha reload` after editing.

The `/kotha shop` commands edit the file for you, keeping its comments, and reload. `/kotha shop add <id> <cost>` sells
the item you hold: it is saved in MiniGami as `koth-<id>`, and the entry gets the next free slot, that item as its icon,
named as the item is, and the item, as many as you hold, as its reward. `/kotha shop command <id> <cost> <command...>`
sells a command instead, with the held item saved as the icon. Change the rest, such as `lore` or `owned-permission`, in
the file.

`/kotha shop` on its own opens the shop editor: the shop as players see it, where clicks change `shop.yml` the same way
(nothing is bought there). Left click an entry to pick it up, then left click an empty slot to move it there, or
another entry to swap the two; left click it again to put it back. Shift-left and shift-right click raise and lower its
cost by `editor.cost-step` (default 10), right click twice removes it. To add an entry, hold the item before opening
the editor and left click an empty slot: it is sold as with `/kotha shop add`, for `editor.new-cost` (default 100),
under an id made from the item's type. Each entry's lore shows how, and the book in the bar says how to add one.

## Messages

Every text is in `plugins/KingOfTheHill/messages/en.yml`, in [MiniMessage](https://docs.advntr.dev/minimessage/) format.
Keys you remove fall back to the bundled text. Use `%prefix%` for the shared prefix.
`/kotha messages set <key> <text>` changes a text in game, such as `/kotha messages set prefix <gold>[Hill]</gold> `
(MiniMessage or `&` colour codes), `/kotha messages info <key>` shows it as written and as players see it, and
`/kotha messages unset <key>` brings back the bundled text. The file keeps its comments and the messages reload at once.
The sidebar's title and lines are in `config.yml`, under `sidebar`, so `/kotha config set sidebar.title ...` changes them.
In the announcements, `<join>...</join>` makes the text a link that sends whoever clicks it to the KOTH world at once
(they need `koth.play`), without the client asking them to confirm a command.

## Commands

For players, with `koth.play`:

| Command | |
|---|---|
| `/koth` | Whether KOTH is running, who holds the hill and how long is left, that it is waiting for players, or when it next starts |
| `/koth shop` | Open the shop |
| `/koth balance` | Your points |
| `/koth join` | Go to the KOTH world's spawn; not while in a MiniGami match or banned from KOTH |
| `/koth leave` | Leave the KOTH world, for `world.leave` |

For staff, with `koth.admin`:

| Command | |
|---|---|
| `/kotha reload` | Read `config.yml`, `shop.yml` and the messages again |
| `/kotha start [minutes]` | Start a round now, for the given length or the timetable's, whatever the restrictions say |
| `/kotha stop` | End the running round, or stop waiting for players in this window |
| `/kotha kick <players>` | Send players (a name or a selector such as `@a[distance=..10]`) out of the KOTH world, dropping the hill if they hold it |
| `/kotha status` | State (running, waiting or idle), holder, who is taking the hill, next start, players online, and whether the config and shop are loaded |
| `/kotha points show <player>` | A player's points |
| `/kotha points give <player> <amount>` | Give points |
| `/kotha points take <player> <amount>` | Take points, down to zero at the lowest |
| `/kotha setup point set\|select\|show` | Set the hill to your WorldEdit selection, select it with WorldEdit, or outline it in particles for a few seconds |
| `/kotha setup colours set\|select\|show` | The same for the box of blocks that change colour |
| `/kotha setup spawn` | Set the spawn of `/koth join` to where you stand |
| `/kotha setup leave` | Set where players sent out of the KOTH world go to where you stand, in another world |
| `/kotha shop` | Open the shop editor (from the console: list the entries) |
| `/kotha shop add <id> <cost>` | Sell the item you hold, saved in MiniGami as `koth-<id>` |
| `/kotha shop command <id> <cost> <command...>` | Sell a command, run from the console with `%player%` being the buyer; the item you hold is its icon and gives it its name |
| `/kotha shop cost <id> <cost>` | Change what an entry costs |
| `/kotha shop slot <id> <page> <slot>` | Move an entry to a slot (0-44) of a page (from 1) no other entry has |
| `/kotha shop remove <id>` | Remove an entry; its saved item stays, for `/mga loot delete koth-<id>` |
| `/kotha shop list` | List the entries of the shop in use |
| `/kotha shop config info\|set\|unset <key> [value]` | Show, set or take out a value of `shop.yml`, such as `editor.new-cost` |
| `/kotha config info` | List the values of `config.yml` in use, each to click to change, and its problems |
| `/kotha config set <key> <value>` | Set a value in `config.yml` and reload, refused if the file would then have a problem |
| `/kotha config unset <key>` | Take a key out of `config.yml`, so its default applies |
| `/kotha messages set <key> <text>` | Change a message, `prefix` included |
| `/kotha messages unset <key>` | Bring back a message's bundled text |
| `/kotha messages info <key>` | Show a message as written and as players see it |

For `points`, the player must have been on the server before; names are looked up from the server's user cache.
`setup` is done in the KOTH world, except `setup leave`, and `set` and `select` need WorldEdit or FastAsyncWorldEdit. An entry `id` is
lower-case letters, digits, `_` and `-`.

## Permissions

| Permission | Default | |
|---|---|---|
| `koth.play` | everyone | hearing when KOTH starts and ends, `/koth`, the shop, your points, and going to and leaving the KOTH world |
| `koth.admin` | op | `/kotha`: reload, start and stop, sending players out, giving and taking points, setting up, editing the shop, and changing config, shop and messages by command |
| `minigami.ban` (MiniGami's) | op | Ban players from KOTH with `/mga ban <players> koth` |

## Placeholders

With PlaceholderAPI installed, KingOfTheHill's own:

| Placeholder | |
|---|---|
| `%koth_active%` | `true` while a round runs, otherwise `false` |
| `%koth_holder%` | Name of the holder, empty if none |
| `%koth_held_for%` | How long the holder has held the hill, such as `2m 5s`; empty if nobody holds it |
| `%koth_waiting%` | `true` while a window is open but waiting for enough players, otherwise `false` |
| `%koth_time_left%` | Time left in the round, or in the window while it waits; empty otherwise |
| `%koth_next_start%` | When it next starts, empty if nothing is planned |
| `%koth_next_in%` | How long until then |
| `%koth_balance%` | The viewer's points to spend |
| `%koth_balance_formatted%` | The same, with thousands grouped: 1,250 |

KOTH's stats are `points` (everything earned on the hill, spent or not), `kills`, `deaths` and `captures`. They live
in MiniGami, so use its placeholders with the game `koth`:

| Placeholder | |
|---|---|
| `%mg_stat_koth_<stat>%` | The viewer's own amount |
| `%mg_weekly_stat_koth_<stat>%` / `%mg_monthly_stat_koth_<stat>%` | The viewer's amount this week (from Monday) / this month |
| `%mg_top_koth_<stat>_<place>_name%` / `…_value%` | A place on the leaderboard |
| `%mg_weekly_top_koth_<stat>_<place>_name%` / `…_value%` | A place on the leaderboard of this week |
| `%mg_monthly_top_koth_<stat>_<place>_name%` / `…_value%` | A place on the leaderboard of this month |

For example `%mg_weekly_top_koth_captures_1_name%` is who took the hill most often this week.

## Events for other plugins

KingOfTheHill fires synchronous events on the server thread, not cancellable, in `io.github.tst_038.koth.api`
(`round`, `hill`, `shop` and `combat`). Getters that can be empty return `Optional`.

| Event | Data |
|---|---|
| `KothRoundStartEvent` | `getRoundId()`, `getEnds()` (an `Instant`), `isForced()` (staff `/kotha start`) |
| `KothRoundEndEvent` | `getRoundId()`, `getReason()`, `getStandings()` (ranked), `getWinnerId()` |
| `KothHillCaptureEvent` | `getRoundId()`, `getPlayerId()`, `getPlayer()`, `getPreviousHolderId()` |
| `KothHoldEndEvent` | `getRoundId()`, `getPlayerId()`, `getPlayer()`, `getHeldSeconds()`, `getReason()` |
| `KothPointsEarnEvent` | `getRoundId()`, `getPlayerId()`, `getPlayer()`, `getPoints()` (this interval), `getRoundPoints()` (their total) |
| `KothPurchaseEvent` | `getPlayer()`, `getEntryId()`, `getCost()`, `getBalance()` (after the spend) |
| `KothDeathEvent` | `getRoundId()`, `getVictim()`, `getKiller()` |

A hold ends because `OVERTAKEN` (another player took the hill), `LEFT` (`/koth leave`), `KICKED` (`/kotha kick`),
`BANNED` (a `koth` ban, sent out or found at the next second), `QUIT` (went offline), `WORLD_CHANGED` (left the world
another way), `MATCH_JOINED` (now in a MiniGami match) or `ROUND_ENDED`. A round ends on `SCHEDULE` (its window
ended, or a `/kotha start` round's length ran out), `STOPPED` (`/kotha stop`) or `SHUTDOWN`. New reasons can be
added in a minor version, so switch with a `default`.

The promises:

- Exactly one end per round start, with the same round id, and exactly one hold end per capture, before the round end.
- Within a second: the hold end for another reason, the hold end for `OVERTAKEN`, the capture, then the points. At
  round end: the hold end for `ROUND_ENDED`, then the round end. A listener that calls back into KOTH has its own
  events queued after those already on their way. This order covers the round, hill and points events, not death or
  purchase.
- Held seconds count as owner, on or off the hill: the capture second counts 0, contested seconds count, and a dead
  holder keeps the hill.
- The winner is the top scorer if they have more than 0 points; it is empty on a tie or when nobody scored. The
  standings are `KothStanding` records (id, points, captures, held seconds), sorted by points, held seconds,
  captures, then player id.
- A purchase fires only after its rewards are delivered: not for an unaffordable purchase, a refund or a partial
  delivery. Admin `points give` and `points take` fire nothing.
- `KothDeathEvent` fires exactly when KOTH counts a death, and its killer is present exactly when it counts a kill.

There is no event every second while the hill is held, because nothing changes; use the points event, the
placeholders or `/koth` for that. The points event carries no balance: MiniGami's wallet is written asynchronously, so
the purchase event, raised after a spend, is the one that knows it. Plugins that depend on KingOfTheHill are disabled
first on shutdown and miss the end events; treat a missing round end as an abandoned round.

In `paper-plugin.yml`, name KingOfTheHill as a dependency, so it loads first and its classes are on your classpath:

```yaml
dependencies:
  server:
    KingOfTheHill:
      load: BEFORE
      required: false
      join-classpath: true
```

Compile against the published api, with the same GitHub Packages credentials as [Building](#building):

```kotlin
repositories {
    maven("https://maven.pkg.github.com/tst-038/KingOfTheHill") {
        credentials {
            username = providers.gradleProperty("GitHubPackagesUsername").orNull
            password = providers.gradleProperty("GitHubPackagesPassword").orNull
        }
    }
}

dependencies {
    compileOnly("io.github.tst-038:kingofthehill-api:1.2.0")
}
```

Keep the listener in a class of its own and register it only when the plugin is there, so the class is never loaded
without KingOfTheHill:

```java
if (getServer().getPluginManager().isPluginEnabled("KingOfTheHill")) {
    getServer().getPluginManager().registerEvents(new KothBattlePass(pass), this);
}
```

A battle pass that rewards taking the hill, holding it and earning on it:

```java
public final class KothBattlePass implements Listener {

    private final BattlePass pass;

    public KothBattlePass(BattlePass pass) {
        this.pass = pass;
    }

    @EventHandler
    public void onCapture(KothHillCaptureEvent event) {
        event.getPlayer().ifPresent(player -> pass.addXp(player, 50));
    }

    @EventHandler
    public void onHoldEnd(KothHoldEndEvent event) {
        event.getPlayer().ifPresent(player -> pass.addXp(player, (int) event.getHeldSeconds()));
    }

    @EventHandler
    public void onPoints(KothPointsEarnEvent event) {
        event.getPlayer().ifPresent(player -> pass.addXp(player, (int) event.getPoints()));
    }
}
```

## Building

KingOfTheHill compiles against MiniGami's api. Every MiniGami release is on GitHub Packages; reading it needs a
GitHub token with `read:packages`, in `~/.gradle/gradle.properties`:

```properties
GitHubPackagesUsername=<your GitHub name>
GitHubPackagesPassword=<the token>
```

To build against a MiniGami that isn't released yet, run `./gradlew publishToMavenLocal` in the MiniGami repo
first; a local copy wins. The MiniGami version is set in `gradle/libs.versions.toml`.

`./gradlew build` makes `build/libs/KingOfTheHill-<version>.jar`, and `./gradlew runServer` starts a test server
with that MiniGami and PlaceholderAPI. `./gradlew publishToMavenLocal` here also publishes `kingofthehill-api` and
`kingofthehill-plugin` to the local Maven repository.
