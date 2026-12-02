# exCombat

A lightweight combat log plugin for Paper and Folia servers with a force field that repels fighters from WorldGuard safezones.

## Requirements

- Java 21
- Paper or Folia 1.21.4 or newer
- WorldGuard 7.x, optional
- Velocity 3.4+, optional for multi-server networks
- PlaceholderAPI, optional

Safezones are WorldGuard regions with `pvp: deny` and the cuboids under `safezone.cuboids` in `config.yml`.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/excombat reload` | `excombat.admin` | Reloads `config.yml` and `language.yml` |

## Permissions

| Node | Default | Effect |
|---|---|---|
| `excombat.admin` | `op` | Use `/excombat reload` |
| `excombat.bypass` | `false` | Never gets combat tagged |

Missing keys in `config.yml` / `language.yml` are added automatically on startup and on `/excombat reload` (a `.bak` backup is kept); your own values are never overwritten.

## Placeholders

| Placeholder | Value |
|---|---|
| `%excombat_in_combat%` | `true` or `false` |
| `%excombat_remaining%` | Remaining combat seconds |

## API

Registered as a Bukkit service: `getServer().getServicesManager().load(ExCombatApi.class)`.

| Event | Cancellable | Fired |
|---|---|---|
| `CombatTagEvent` | yes | Before a player is tagged or refreshed |
| `CombatEndEvent` | no | After combat ends, with a `CombatEndReason` |
| `CombatLogoutEvent` | yes | Before a combat logger is punished |

## Build

| Command | Description |
|---|---|
| `./gradlew build` | Runs the tests and builds the plugin and Velocity jars |
| `./gradlew runServer` | Starts a local Paper test server |
