# iCE Climber: Multiplayer Game with a C Server and Java Clients

Platform climbing game for up to two players, built for the Programming Paradigms course at Instituto Tecnológico de Costa Rica (TEC). An imperative C server controls the game world over TCP sockets, and object-oriented Java clients render the game, handle input and show live spectator views.

## Overview

The goal of the assignment was to combine two programming paradigms in one working system:

- **Imperative (C):** a Windows server that owns the enemy and fruit spawning, sends the game state to each client through Winsock sockets and offers an administrator window.
- **Object-oriented (Java):** a Swing client that draws the map, moves the players, detects collisions and applies classic design patterns (Factory, Observer and Facade).

Players climb the platforms, avoid or attack enemies and collect fruits for points. Touching the special block starts a 30-second bonus phase in which the server stops spawning enemies and only fruits can appear.

## Features

### Server (C, Win32)

- TCP server on port 8080 using Winsock, with one thread per client and up to 2 connected clients.
- Administrator window to spawn enemies (seal, bird, or falling ice at a chosen row and column) and fruits for every connected client, with an event log.

  | Fruit | Points |
  |---|---|
  | Orange | 100 |
  | Banana | 200 |
  | Eggplant | 300 |
  | Lettuce | 400 |

- Binary game-state messages (little-endian): a 24 x 26 tile map, the active enemies and fruits, and the score.
- Bonus phase control: when a client sends `BONUS`, the server stops spawning enemies and allows fruits until it receives `BONUSOFF`.

### Client (Java 21, Swing)

- One or two players on the same keyboard, each with 3 lives.
- Bonus phase with a countdown, started when a player touches the special block.
- Spectator windows that mirror the game in real time.
- Design patterns:
  - **Factory** (`factory/`): creates the enemy and fruit types.
  - **Observer** (`observer/`): spectator windows subscribe to game state changes.
  - **Facade** (`facade/NetworkManager`): hides the socket connection and message format.

## Architecture

```
                      game state (binary, TCP 8080)
 ┌────────────────────┐ ─────────────────────────────▶ ┌──────────────────┐
 │ C server (Win32)   │                                │ Java client      │
 │ admin window       │ ◀───────────────────────────── │ (Swing)          │
 │ spawns enemies and │   text messages (BONUS, ...)   │ + spectator      │
 │ fruits             │                                │   windows        │
 └────────────────────┘                                └──────────────────┘
```

## Repository structure

```
.
├── ServerModular/            C server
│   ├── main.c                Entry point: starts the window, the server and the client thread
│   ├── network.c / .h        Winsock server, client threads and message handling
│   ├── game_logic.c / .h     Game state, enemy and fruit spawning
│   ├── ui.c / .h             Administrator window (Win32 API)
│   ├── constants.h           Port, map size, scores and message types
│   └── Makefile
├── Client/                   Java client (Maven project)
│   └── src/main/java/iquick/client/
│       ├── Client.java       Main window, game loop and keyboard input
│       ├── Player.java       Movement, jumps, attacks and collisions
│       ├── facade/           NetworkManager
│       ├── factory/          Enemies and fruits
│       └── observer/         Spectator windows
├── game_server.exe           Prebuilt server (Windows)
├── Client-1.0-SNAPSHOT-jar-with-dependencies.jar   Prebuilt client
├── ManualDeUsuarioiCEClimbers.pdf                  User manual (Spanish)
└── DocumentaciónTarea4 (1).pdf                     Technical documentation (Spanish)
```

## Requirements

- Windows. The server uses Winsock and the Win32 API.
- Java 21 or newer to run the client.
- To build from source: GCC for Windows ([MinGW-w64](https://www.mingw-w64.org/), for example through MSYS2) with `make`, and [Maven](https://maven.apache.org/) 3.9 or newer.

## Usage

### Quick start with the prebuilt binaries

1. Run `game_server.exe`. The administrator window opens and the server starts listening on port 8080.
2. Start a client from the repository root:

   ```bash
   java -jar Client-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```

   A second client can be started the same way.
3. Use the buttons in the administrator window to spawn enemies and fruits.

### Build from source

Server, from an MSYS2 or MinGW shell:

```bash
cd ServerModular
mingw32-make
./game_server.exe
```

Client:

```bash
cd Client
mvn package
java -jar target/Client-1.0-SNAPSHOT-jar-with-dependencies.jar
```

The client connects to `localhost:8080`. To play against a server on another machine, change `SERVER_HOST` in `Client/src/main/java/iquick/client/facade/NetworkManager.java`.

## Controls

| Action | Player 1 | Player 2 |
|---|---|---|
| Move | `A` / `D` | `←` / `→` |
| Jump | `W` | `↑` |
| Attack | `X` | `P` |

| Key | Action |
|---|---|
| `I` | Activate player 2 |
| `O` | Open a spectator window |
| `R` | Restart the game |

## Authors

Fabricio Mena Mejía, José Daniel González Chaves and Braulio Retana Murillo.

Programming Paradigms, Instituto Tecnológico de Costa Rica, June 2025.
