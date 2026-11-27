# Real-Time Multiplayer 2D Pong Game

A Java-based arcade Pong game featuring local single-player gameplay, TCP multiplayer, tournament modes, player statistics, achievements, themes, and a 10-mission campaign.

## Features

- **Game themes:** Neon, Retro, Space, and Ocean.
- **Single player:** Play against a computer opponent with difficulty settings.
- **Standard TCP multiplayer:** Create or join a room, ready lobby, chat, ping display, and rematch.
- **Four-player online tournament:** Knockout bracket with semifinals and a final; players can spectate games.
- **Tournament leaderboard:** Shared match and tournament records served by the tournament host.
- **Local tournament:** Best-of-three match series against the computer.
- **Achievements:** Earn milestones such as First Match, First Win, Winner x5, Pong Master, and Tournament Champion.
- **Match history:** Local results and timestamps are saved.
- **10-mission campaign:** Missions with varied objectives, opponents, score targets, time limits, and power-up challenges. Completing missions unlocks the next one.
- **Settings and player profile/statistics.**

## Technologies Used

- Java
- Java Swing (GUI)
- TCP Socket Programming
- Multithreading
- Java I/O and local file storage

## Requirements

- JDK installed (Java compiler and runtime: `javac` and `java`)
- Windows PowerShell or another terminal

- Network access between computers for online modes; the server host must be reachable and the required ports allowed through the network/firewall.

## Project Structure

```text
RealTimePongGame/
├── src/
│   ├── Main.java
│   ├── client/       # Game screens, clients, UI, settings, campaign, tournament UI
│   ├── game/         # Core game logic and game panel
│   └── server/      # Multiplayer and tournament servers, client handlers, leaderboard
├── README.md
└── .gitignore
```

## Build (Windows PowerShell)

Open PowerShell in the project root and compile the Java source files:


```powershell
Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue
New-Item -ItemType Directory out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
```

## Run the Game

Start the main arcade menu:

```powershell
java -cp out client.GameModeWindow
```

## Run Online Multiplayer Servers

Run the relevant server in a separate terminal window from the project root. Keep the server terminal running while clients connect.


### Standard 2-player server

```powershell
java -cp out server.GameServer
```

Port: `5000`

### Four-player tournament server

```powershell
java -cp out server.TournamentServer
```

Ports used by the tournament service: `5001` (tournament game server) and `5002` (shared leaderboard service).

For online play between computers, configure clients to connect to the host computer's reachable IP address. The host must allow the relevant ports through its firewall/network. The tournament leaderboard is shared by clients connected to the same tournament host; it is not a public cloud service in this version.

## Controls

- **W** — Move the player paddle up
- **S** — Move the player paddle down

Controls and options may vary by game mode.

## Local Save Data

Local player statistics, achievements, match history, and mission progress are stored in the user's home directory:

```text
%USERPROFILE%\.realtime-pong\
```

Files include player statistics, achievements, match history, and mission progression. This data is stored locally on each computer.

## Tournament Data

The online tournament host stores shared leaderboard records in:

```text
data\online-leaderboard.csv
```

## GitHub Upload Notes

Do not commit compiled output (`out/`, `*.class`) or editor-specific settings. Source files and project documentation are sufficient for the repository.


## Author / Contributors

Add your name and team members here.


## License

No license has been selected yet. If you intend others to reuse or modify this project, choose and add an appropriate license file.
