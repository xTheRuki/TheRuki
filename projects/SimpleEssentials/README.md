# SimpleEssentials

A lightweight essentials plugin for Paper servers: custom welcome/join messages, AFK status, ping check, and per-player homes.

## Features

- Custom first-join welcome message, plus join/quit messages (toggleable in config)
- `/afk` — toggle AFK status with a server-wide message
- `/ping [player]` — show your ping or another player's ping
- `/sethome`, `/home`, `/delhome`, `/homes` — named homes per player, stored in `homes.yml`
- `/theruki reload` — reload the configuration without restarting

## Requirements

- Paper 1.20.6 or newer
- Java 17 or newer

## Building

```bash
mvn package
```

The plugin JAR is created at `target/SimpleEssentials-1.0.0.jar`. Copy it into your server's `plugins` folder and restart.

GitHub Actions also builds the JAR on every push — download it from the **Actions** tab artifacts of a workflow run.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/afk` | Toggle AFK status | `simpleessentials.afk` |
| `/ping [player]` | Show ping | `simpleessentials.ping` |
| `/sethome [name]` | Set a home | `simpleessentials.homes` |
| `/home [name]` | Teleport to a home | `simpleessentials.homes` |
| `/delhome [name]` | Delete a home | `simpleessentials.homes` |
| `/homes` | List your homes | `simpleessentials.homes` |
| `/theruki reload` | Reload config | `simpleessentials.admin` (op) |

Without a name, the `default` home is used.

## Configuration

Edit `plugins/SimpleEssentials/config.yml` after the first start. Messages support `&` color codes and placeholders such as `%player%`, `%ping%` and `%home%`. Homes are stored separately in `homes.yml` in the same folder — back this file up together with the config.

## License

MIT — see [LICENSE](LICENSE).
