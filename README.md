# Motoring: A simple Game Engine for 2d local multiplayer games

## Team members

* **Member 1:** [Espejel Báez]
* **Member 2:** [Cristian Josue]
* **Member 3:** [Martinez Oviedo]
* **Member 4:** [Pimientel Casillas]
* **Member 5:** [Isaac Rivera]


## Executive Summary

Developing grid-based games (such as classic *roguelikes*) often forces developers to repeatedly implement low-level mechanics like input synchronization, matrix coordinate mapping, and custom rendering loops. This engine abstracts those mechanics so you can focus on gameplay. It also offers ways for you to create new mechanics, controllers, character movements, event triggering and more.


## Description

Extensible 2D/3D game engine oriented toward turn-based gameplay mechanics and inspired by classic *roguelikes* (such as NetHack). It provides the core infrastructure to manage grid-based maps, synchronize multi-entity actions, handle simplified cell-based movement, and perform flexible graphical rendering.

**Objective:** design and implement a modular, maintainable, and extensible game engine in Java that abstracts the complexity of managing matrix-based worlds, rendering, grid collision detection, and turn action synchronization.


## Technical Requirements

- **Language:** Java JDK 18 atleast
- **Build / IDE:** Any standard Java IDE (IntelliJ IDEA, Eclipse, VS Code) or the command line.
- **GUI / Graphics:** Standard Java Swing & AWT (included in the JDK).


## Quick Start

To try the engine the engine, verify grid rendering, and try collision detection with single-cell and multi-cell entities, we got demos!! so theres a build.sh folder and you can execute the commands


   ```java
	./build.sh demo
   ```

   ```java
	./build.sh demop
   ```

   you can clean the results with 

   ```java
	./build.sh clean
   ```

   Another option is simply to compile using javac.

   ```bash
   javac -d bin src/*.java src/World/*.java src/Physical/*.java src/Controller/*.java src/Inputs/*.java
   ```


### Want to know more?

This README only covers the basics. For detailed guides, architecture explanations, and examples, check the **[Wiki](../../wiki)**.


## System Architecture & Classes

### Master Controller & Canvas

- **`Scenery` (Master Controller):** the core controller of the engine. It captures user inputs, manages turn cycles, receives updated coordinate data from `Physical` instances, and instructs `World` on what to render.
- **`World` (Canvas & Matrix):** manages the static map and the list of active physical entities. Evaluates movement validity with `canMove()`, calculates collisions via `detectCollisions()`, and coordinates game updates in `update()`.
- **`Map` & `MapReader`:** `Map` represents the static environment as a two-dimensional character array. `MapReader` parses external text map files (e.g., `maps/map.txt`) to load level structures dynamically.
- **`CollisionInfo`:** encapsulates collision data during movement checks. Holds references to touched static map tiles (e.g., walls `#`) and other `Physical` objects intersected during a move.

### Entity Hierarchy

- **`Physical` (base entity class):** base class for all elements in the world. Holds coordinates (x, y) and sprite representation. Includes the `trackCollision` attribute and the `onCollision(CollisionInfo info)` callback to receive collision updates from `World`.
- **`ClusterPhysical`:** extends `Physical`. Supports entities that occupy multiple cells or non-rectangular shapes (such as 2×2 boxes, L-shaped walls, or large monsters) using a 2D character matrix.

### Inputs & Controllers (`src.Inputs`, `src.Controller` & `src.Actions`)

- **`Input` (interface), `ConsoleInput` & `JframeInput`:** abstract input handling for asynchronous terminal commands or Java Swing keyboard events (WASD, arrow keys, Space). `Input.getHeldKeys()` returns every key currently held, using locale-independent names (`"A"`, `"LEFT"`, `"SPACE"`), which is what lets several players share one input source. Its default implementation falls back to `getInput()`, so existing inputs keep working.
- **`Action`, `Translation` & `Jump` (`src.Actions`):** an `Action` applies itself to the world through `execute(Physical actor, World world)`, so `ControllerSystem` doesn't need to know concrete action types. Adding a new action only requires a new subclass.
- **`Controller` & `UserController`:** translate raw inputs into game actions associated with a specific `Physical` entity. `Controller` exposes a single `action()` method, which returns the action to run this tick, or `null`. The legacy `Controller(Physical, Input)` constructor is kept (deprecated) for compatibility with older games.
- **`PlayerController` & `Bindings`:** controller for one player in a multiplayer scene. Create one `PlayerController` per player; players share the same `Input` but each has its own `Bindings`.
  - `Bindings` maps command names (`"LEFT"`, `"JUMP"`) to keys, with `Bindings.wasd()` and `Bindings.arrows()` presets. A key can trigger only one command per instance.
  - `on(command, action)` fires once per key press; `onHeld(command, action)` fires every tick while the key is held.
  - Keys can be rebound at runtime with `startRebind(command)`: the next key pressed becomes the new binding.

### Presentation Layer (`src` package)

- **`Draw` & `MapPanel`:** Swing GUI implementation. `Draw` manages the `JFrame` window, while `MapPanel` performs grid rendering and sprite drawing via AWT `Graphics`.




## Project Status

**Current phase:** Architectural Design & Initial Implementation (Alpha)

- [x] SPIKE Research & ADR: architecture definition and technology stack validation.
- [x] Map Loading System: external map parsing (`MapReader`) to load dynamic n × m grid matrices (`Map`).
- [x] HitBox & World Collision Engine: `detectCollisions()` in `World` and `CollisionInfo` data passing.
- [x] Collision Tracking in Physical Objects: `trackCollision` attribute and `onCollision()` hook in `Physical`.
- [x] Multi-cell Entity Support: custom shape occupancy checking with `ClusterPhysical`.
- [x] Input & Controller Mapping: keyboard listening via `JframeInput`/`ConsoleInput` translated into `Translation` actions.
- [x] Swing Canvas & Rendering Loop: integrated `Draw` and `MapPanel` GUI window rendering.
- [x] Interactive Collision Responses: reactive logic on `onCollision()` (picking up items, taking damage, triggering events).
- [ ] Specialized Entity Classes: extend `Physical` into concrete classes (Player, NPC, Interactable, Wall).
- [ ] NPC AI & Pathfinding: automated controllers for enemy navigation toward target entities.
