# KingdomNameTags 1.0.0 — Paper 26.3

An original lightweight name-tag plugin project inspired by common nametag plugins. It is not a copy of UnlimitedNameTags.

## Features
- Configurable MiniMessage prefix and suffix on player name tags.
- Automatic refresh task.
- Optional below-name scoreboard stat: kills, deaths, health, or level.
- Built-in placeholders: `%player_name%`, `%player_world%`, `%player_kills%`, `%player_deaths%`, `%player_health%`, `%player_level%`, `%player_ping%`.
- Optional PlaceholderAPI expansion if PlaceholderAPI is installed.
- `/kogtags reload` (permission: `kingdomnametags.admin`).

## Requirements
- Paper 26.3
- Java 25
- Maven 3.9+
- Optional: PlaceholderAPI

## Build
Open a terminal in this folder and run:
```bash
mvn clean package
```
The plugin JAR will be created in `target/KingdomNameTags-1.0.0.jar`.

## Install
1. Build the project with Java 25 and Maven.
2. Put `target/KingdomNameTags-1.0.0.jar` into the server's `plugins` folder.
3. Start the server once to create `plugins/KingdomNameTags/config.yml`.
4. Edit config and run `/kogtags reload`.

## Important notes
- The source archive is intentionally small; it does not include the Paper API or a compiled JAR.
- Build it against the exact Paper 26.3 build used by your server. The Maven `26.3.build.+` selector resolves a published 26.3 API build.
- Prefix/suffix display is controlled by the server scoreboard team system. Another plugin that constantly replaces player scoreboards/teams may conflict.
- This first release is a clean base, not a promise of feature-for-feature parity with any third-party plugin. Test on a backup server before production.
