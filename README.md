# Galaxy Trucker — Distributed Multiplayer Game

An unofficial Java implementation of the Galaxy Trucker board game, developed by a four-person team at Politecnico di Milano for the final Software Engineering project (academic year 2024–2025).

## Features

- Distributed client–server architecture supporting multiple simultaneous matches.
- Model–View–Controller (MVC) design with Socket and Java RMI communication.
- Graphical interface built with JavaFX and a terminal-based interface.
- Automated tests with JUnit and Mockito.

## Architecture

| Layer | Responsibility |
| --- | --- |
| Model | Game state, rules, cards and ship components |
| Controller | Game logic orchestration |
| Network | Server, clients, messages, Socket and RMI transports |
| View | JavaFX GUI and text-based interface |

My main contributions were the graphical user interface and parts of the application backend. This is a collaborative project, not a solo implementation.

The original team reported line coverage of 94% for the model, 93% for the controller and 51% overall. These are historical project results, not newly measured coverage. Multiple simultaneous games were implemented; persistence and training flights were not completed, and disconnection handling remained partial.

## Build and run

Prerequisites: JDK 23 and Maven. Maven resolves JavaFX and the other dependencies listed in `pom.xml`.

From the repository root, on macOS or Linux:

```sh
mvn test
mvn compile dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
```

Start the server in one terminal:

```sh
java -cp "target/classes:$(cat target/classpath.txt)" it.polimi.ingsw.galaxytrucker.network.StartServer
```

Start a client in another terminal:

```sh
java -cp "target/classes:$(cat target/classpath.txt)" it.polimi.ingsw.galaxytrucker.network.StartClient
```

Select GUI or TUI, then Socket or RMI. Enter the server's IP address and the corresponding port (Socket: 12345; RMI: 1099). Repeat for additional clients. Use a trusted local network. The commands are based on the original project's configuration and entry points; the portfolio copy has not been independently built or tested.

## Academic context

- **University:** Politecnico di Milano
- **Course:** Software Engineering
- **Degree:** BSc in Computer Engineering
- **Academic year:** 2024–2025
- **Team:** Emanuele Boccolini, Lorenzo Bona, Matteo Botti and Giuseppe Gioffreda
- **My project grade:** 27/30

## Copyright & disclaimer

This is an unofficial, non-commercial academic implementation. [Galaxy Trucker](https://www.czechgames.com/games/galaxy-trucker) was designed by Vlaada Chvátil and published by Czech Games Edition (CGE). The original game artwork, illustrations, branding and other third-party graphical assets remain the property of their respective copyright holders.

This project is not affiliated with or endorsed by Czech Games Edition. No official licence or permission to redistribute third-party assets is claimed. No open-source licence has been granted for this portfolio copy. The original course materials and game rulebooks are not redistributed.
