# Task

Research video games that can be played entirely from a terminal and abstract their main elements to identify reusable design patterns for the graphics engine.

---

## Description

A small *spike* was carried out on video games whose interaction can be done entirely from a terminal, using ASCII/Unicode characters and keyboard input.

### 1. NetHack

**Type:** Roguelike / dungeon exploration.

NetHack can be played through a character-based interface. The map is represented with symbols, and each visible element belongs to a specific category.

#### General features of NetHack

- World represented on a grid.
- Turn-based gameplay.
- Exploration of levels or rooms.
- Combat against enemies.
- Inventory and usable items.
- Interaction with doors, stairs, traps and map elements.
- Characters used to represent entities.

#### Basic objects that can be abstracted from NetHack

- `Player`
- `Enemy`
- `Item`
  - weapon, armor, food, potion, tools
- `Cell`
  - floor
  - wall
  - door
  - stairs
  - trap

#### Main movement and controls in NetHack

- Movement in 8 directions.
  - up, down, left, right and diagonally.
- Movement with the numeric keypad or configured keys.
- Interactions through single keys.
- Actions such as pick up, drop, use, attack, open or close.
- Each movement or action normally takes one turn.

---

### 2. Angband

**Type:** Roguelike / exploration and combat.

Angband uses a grid-based map and can be played through a terminal interface. The player explores a procedurally generated dungeon and fights enemies while collecting equipment.

#### General features of Angband

- Turn-based gameplay.
- Grid map.
- Procedural generation.
- Health, attribute and equipment system.
- Enemies with different behaviors.
- Inventory.
- Usable and equippable items.

#### Basic objects that can be abstracted from Angband

- `Player`
- `Monster`
- `Item`
- `Weapon`
- `Armor`
- `Consumable`
- `Wall`
- `Door`
- `Trap`
- `Stairs`

#### Main movement and controls in Angband

- Arrow keys or numeric keypad.
- The roguelike keyset also uses:
  - `h`: left
  - `j`: down
  - `k`: up
  - `l`: right
  - `y`, `u`, `b`, `n`: diagonals
- If the player tries to move into a cell occupied by an enemy, the movement can turn into an attack.
- There are additional commands to run, rest, use items and explore.

---

### 3. Dungeon Crawl Stone Soup (console mode)

**Type:** Roguelike / strategy and exploration.

Dungeon Crawl Stone Soup has a classic ASCII/console version that can be played entirely with the keyboard.

#### General features of Dungeon Crawl Stone Soup

- Turn-based gameplay.
- Movement on a grid.
- Dungeon exploration.
- Melee, ranged and magic combat.
- Different types of enemies.
- Inventory and equipment.
- Consumable items.
- Stairs, doors, traps and shops.
- Automatic exploration available as a command.

#### Basic objects that can be abstracted from Dungeon Crawl Stone Soup

- `Player`
- `Enemy`
- `Item`
- `Weapon`
- `Armor`
- `Potion`
- `Scroll`
- `Wand`
- `MapCell`
- `Door`
- `Stairs`
- `Trap`

#### Main movement and controls in Dungeon Crawl Stone Soup

- Movement in eight directions.
  - Same as NetHack: up, down, left, right and diagonally.
- Arrow keys, numeric keypad or configured keys.
- Keyboard commands to attack, pick up, use or equip items.
- Commands to rest and explore automatically.
- One player action normally represents one game turn.

---

## General abstraction

By reducing these video games to their basic components, we get the following:

### Entities

Entity

- position
- symbol
- state

An entity represents any element that occupies or appears at a position on the map.

Examples:

- `player`
- `enemy`
- `food`
- `item`
- `projectile`

### Position

Position

- x
- y

Most games are modeled on a two-dimensional matrix, so we only need the x and y axes.

### Player

Player : Entity

- health
- direction
- inventory
- score

Not every game needs all of these attributes. For example, Snake may need direction and score, while a roguelike needs health and inventory.

### Item

Item : Entity

- type
- effect
- collectible

Examples:

- food
- weapon
- key
- potion
- coin

### Map cell

```text
Cell
├── type
├── walkable
└── symbol
```

Examples of types:

- FLOOR
- WALL
- DOOR
- TRAP
- EXIT

## Goal

Identify video games that work entirely through a terminal interface and analyze their main mechanics in order to abstract the most basic structures, entities and interactions that can later be reused in the graphics engine.

Based on the analysis, the most frequently recurring components are:

- a map or game space;
- a position (x, y);
- a player;
- entities or items;
- movement and controls;
- collision detection;
- interaction rules between entities;
- overall game state;
- attributes and behaviors associated with each type of object;
- a loop responsible for processing input and updating the game state.

The main purpose of this spike is to obtain a reference of the fundamental structures and behaviors shared by different video games, regardless of whether their original representation uses characters in a terminal. These abstractions can later be used as a basis for defining components within the graphics engine.

---

## Acceptance criteria

- [x] Identify at least three video games that can be played through a terminal interface.
- [x] Document their general features and main objects.
- [x] Abstract the common elements into a basic structure to be used for the terminal graphics engine.

---

## Dependencies

No code implementation is required to carry out this research.

---

### Sources consulted

- NetHack Guidebook — <https://www.nethack.org/>
- Angband Manual — <https://angband.readthedocs.io/>
- Dungeon Crawl Stone Soup — <https://github.com/crawl/crawl>
