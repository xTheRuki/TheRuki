# DeadLoot

Your loot is stored in a chest when you die, and other players can open it and take your items.

DeadLoot is a death-chest plugin for Paper servers. When a player dies, everything they were carrying — inventory, armor and offhand — is stored in a chest placed at their death location instead of dropping on the ground. Whoever reaches the chest first can loot it. When the chest is empty, it is removed automatically.

## Features

- All drops (including armor and offhand) stored in a chest at the death location
- Chest placed safely: if the death spot is blocked, nearby free spots are searched automatically
- Only one player can loot a chest at a time — no item duplication
- Death chests are protected from explosions, pistons, and (by default) breaking
- Contents persist across restarts in `chests.yml`
- Optional expiry: unlooted chests expire after a configurable time and their contents drop as items
- Fully configurable messages with `&` color codes

## Requirements

- Paper 1.20.6 or newer
- Java 17 or newer

## Building

```bash
mvn package
```

The plugin JAR is created at `target/DeadLoot-1.0.0.jar`. Copy it into your server's `plugins` folder and restart.

GitHub Actions also builds the JAR on every push — download it from the **Actions** tab artifacts of a workflow run.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/deadloot reload` | Reload config and stored chests | `deadloot.admin` |
| `/deadloot list` | List active death chests | `deadloot.admin` |

## Permissions

| Permission | Description | Default |
| --- | --- | --- |
| `deadloot.use` | Death creates a chest; can loot death chests | everyone |
| `deadloot.admin` | Admin commands | op |

## Configuration

Settings live in `plugins/DeadLoot/config.yml`:

- `settings.enabled` — turn the plugin on or off
- `settings.broadcast-created` — announce new death chests in chat
- `settings.drop-experience` — keep the normal experience drop on death
- `settings.allow-breaking` — allow breaking a death chest; its contents drop as items
- `settings.expiry-minutes` — remove unlooted chests after this many minutes (0 = never)

Death chest data is stored in `chests.yml` in the same folder. Back it up together with the config.

## License

MIT — see [LICENSE](LICENSE).
