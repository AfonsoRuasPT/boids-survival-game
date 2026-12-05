# 🐟 Boids Survival Game

> An *agar.io*-style survival game in a simulated ecosystem: you control a boid and must survive among **autonomous agents** driven by steering behaviours.

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![Processing](https://img.shields.io/badge/Processing-006699?logo=processingfoundation&logoColor=white)

Final project for **Modelling and Simulation of Natural Systems (MSSN)** — BSc in Computer Engineering & Multimedia, ISEL.

## ✨ What's inside

- **Autonomous agents (boids)** with composable behaviours — `Wander`, `Seek`, `Flee`, `Pursuit`, `Separate`, `Align`, `Cohesion`
- **Vision** — each boid has an `Eye` (field of view) to perceive the player and neighbours
- **DNA** — per-agent parameters (speed, force, vision…)
- **Terrain from cellular automata** (majority rule) — `ca/`, `EcoSystem/`
- **Physics** — `Body`, `Mover`, `Particle` with forces and collisions
- Gameplay: energy, collisions, lifetime and best score, reset button (ControlP5)
- Tools: real-time histograms/sub-plots for analysis

```
src/
├── Entities/    # Boid, behaviours, DNA, Eye
├── Physics/     # Body, Mover, Particle
├── ca/          # cellular automata
├── EcoSystem/   # terrain, patches, world constants
├── JogoIO/      # the game
├── Setup/       # Processing bootstrap + menu (ProcessingSetup)
└── Tools/       # plots & histograms
```

## ▶️ Running

Add **Processing `core.jar`** and **ControlP5** to the classpath (IntelliJ/Eclipse) and run `Setup.ProcessingSetup`, then choose the game in the menu.

## 👤 Author
**Afonso Ruas** — [LinkedIn](https://www.linkedin.com/in/afonso-ruas-371bab398)
