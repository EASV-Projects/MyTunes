<div align="center">

# MyTunes

**A desktop music player for your own audio files, built with JavaFX and SQL Server.**

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![JavaFX 21](https://img.shields.io/badge/JavaFX-21-3A75B0?style=for-the-badge)](https://openjfx.io/)
[![SQL Server](https://img.shields.io/badge/SQL_Server-JDBC-CC2927?style=for-the-badge)](https://learn.microsoft.com/sql/connect/jdbc/)
[![Maven](https://img.shields.io/badge/Maven-build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Last commit](https://img.shields.io/github/last-commit/EASV-Projects/MyTunes?style=for-the-badge&color=22C55E)](https://github.com/EASV-Projects/MyTunes/commits)

[Features](#features) · [Shortcuts](#shortcuts) · [Getting started](#getting-started) · [Architecture](#architecture) · [Team](#team)

<img src="docs/library.png" alt="The song library, with playlists in the sidebar and the player bar at the bottom" width="800">

</div>

## Features

- **Library:** add, edit and delete songs, and browse them by artist, album or genre. A new song's
  length is read from the audio file, and the file name is suggested as its title.
- **Playlists:** create, edit, delete and reorder playlists. The same song can be on a playlist more
  than once.
- **Player:** play, pause, seek, volume, shuffle and repeat. Previous restarts the song if it has
  played for more than three seconds.
- **Search:** press <kbd>Ctrl</kbd> + <kbd>K</kbd> to find songs, artists, albums and playlists while
  you type.

Supported in the file picker: `.mp3` `.wav` `.m4a` `.aif` `.aiff`

| Search | Playlist |
| :---: | :---: |
| <img src="docs/search.png" alt="The search popup with matching songs, artists and playlists"> | <img src="docs/playlist.png" alt="A playlist with buttons to move songs up and down or remove them"> |

<sub>Screenshots show demo data.</sub>

## Shortcuts

| Keys | Action |
| --- | --- |
| <kbd>Ctrl</kbd> + <kbd>K</kbd> or <kbd>Ctrl</kbd> + <kbd>F</kbd> | Open search |
| <kbd>Ctrl</kbd> + <kbd>N</kbd> | Add a song |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>N</kbd> | New playlist |
| <kbd>Ctrl</kbd> + <kbd>P</kbd> | Play or pause |
| <kbd>↑</kbd> <kbd>↓</kbd> <kbd>Enter</kbd> <kbd>Esc</kbd> | Move, open and close in search |

On macOS, use <kbd>Cmd</kbd> instead of <kbd>Ctrl</kbd>.

## Getting started

You need **JDK 21** or newer, and a **SQL Server** database you can connect to.

### 1. Create the tables

The app does not create its tables. They are described in
[`schema.sql`](src/main/resources/easvprojects/mytunes/dal/db/schema.sql), but that file uses SQLite
syntax.

<details>
<summary><b>What to change for SQL Server</b></summary>

- Change `INTEGER PRIMARY KEY AUTOINCREMENT` to `INT IDENTITY(1,1) PRIMARY KEY`
- Change `TEXT` to `NVARCHAR(255)`, or longer for `file_path` and `description`
- Change `CREATE TABLE IF NOT EXISTS` and `CREATE INDEX IF NOT EXISTS` to `CREATE TABLE` and `CREATE INDEX`

</details>

### 2. Add your database settings

Create a file called `db.properties` in the project folder:

```properties
url=jdbc:sqlserver://localhost:1433;databaseName=MyTunes;encrypt=true;trustServerCertificate=true
user=your_user
password=your_password
```

> [!NOTE]
> `db.properties` is ignored by Git, so your password stays on your computer.
> `trustServerCertificate=true` is for a local test server. Leave it out if your server has a valid
> certificate.

### 3. Run it

With [Maven](https://maven.apache.org/) installed, run this in the project folder:

```sh
mvn clean javafx:run
```

In IntelliJ IDEA you can use the built-in Maven instead: open the Maven panel and run
**Plugins > javafx > javafx:run**.

## Architecture

The code is split into three layers, and each layer only uses the one below it.

```mermaid
flowchart LR
    gui["<b>gui</b><br/>Views, controllers, models"] --> bll["<b>bll</b><br/>Managers and validation"]
    bll --> dal["<b>dal</b><br/>DAOs in plain JDBC"]
    dal --> db[("SQL Server")]
```

- **Shared entities:** `Song`, `Artist`, `Album`, `Genre` and `Playlist` live in `be` and are used by every layer.
- **Database behind an interface:** the DAOs get their connections from `IDBConnector`, so they don't depend on where the database is.
- **Safe reordering:** moving or removing a playlist song changes several rows, so it runs in a transaction and rolls back if a step fails.

## Team

Built by [Stan P. Goliszewski](https://github.com/stanpg), [Valentyna Hudyma](https://github.com/vlhudyma), and [Erik Poulsen](https://github.com/ErikPDev) as a group
project for the Computer Science AP degree at Syddansk Erhvervsakademi (SEA).
