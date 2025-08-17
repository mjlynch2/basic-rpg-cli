# Design

## Functional Requirements
1. As a player I want to create a character
2. As a player I want to explore
3. As a player I want to gain experience through fighting
4. As a player I want to save and resume a game

## Technical Constraints
1. Use Java
2. Libraries and Frameworks are only allowed for testing and build pipelines
3. Use best in industry agile engineering practices
4. Please build for the command line

## Considerations
1. Time to deliver should be less than 5 engineering hours
2. Initial version should be a minimum viable product
3. Approach should be generic and extensible to support new features easily
4. Include adequate test coverage
5. My personal preference is to use a functional programming style where possible

## Models

### Character

- Abstract, base class for all characters

### PlayerCharacter (PC)
- Inherits from Character
- Represents the user-controlled hero
- For future extensibility, should be simple to add different character classes, like Warrior, Mage, etc.

### NonPlayerCharacter (NPC)
- Inherits from Character
- Represents enemies or NPCs in the game

### Enemy
- Inherits from NonPlayerCharacter
- Represents hostile characters that the player can fight
- For future extensibility, can have different types of enemies with varying attributes

### World
- The space that the player can explore
- In simple terms, this is a collection of zones
- There are many possible data structures to represent the world, but I prefer a graph structure
- Each zone can be a node in the graph
- Edges can represent connections between zones
- For future extensibility, zones can have different attributes, like difficulty level, type of enemies, etc.
- The requirements call for no dependencies, but for future extensibility, I think it would be nice for the world to be configurable as a yaml file, and read into the game at runtime

### Zone
- Represents a specific area in the world
- Contains a collection of NPCs, including enemies
- For future extensibility, zones can have equipment, resources, or quests

### Game
- The main class that manages the game state
- The game state includes the player character, and the world
- Saving a game should write the current state to a file
- Resuming a game should read the state from a file

## Actions
### Create Character
- User can create a new character by supplying a name
- The new character begins with default attributes in the starting zone

### Explore
- If the current zone has NPCs, the player can choose to fight them or move to an adjacent zone
- If the current zone has no NPCs, the player can move to an adjacent zone
- The player can only move to zones that are connected in the graph structure
- Moving to a new zone will restore the player's health to full

### Fight
- The player can choose to fight an enemy in the current zone
- The fight will involve a simple combat system where the player and enemy take turns attacking
- The player gains experience points (XP) for defeating enemies
- If the player dies, the game ends and the player can choose to restart or exit

### Save Game
- The player can save the current game state to a file
- The save file should include the player's character, current zone, and any other relevant state

### Resume Game
- The player can load a previously saved game state from a file
- The game should restore the player's character, current zone, and any other relevant state