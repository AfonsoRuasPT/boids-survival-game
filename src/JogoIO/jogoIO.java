package JogoIO;

import EcoSystem.Patch;
import EcoSystem.Terrain;
import EcoSystem.WorldConstants;
import Entities.*;
import Physics.Particle;
import TestPlayer.PlayerBoid;
import Physics.Body;
import Tools.SubPlot;
import ca.Cell;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PVector;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

import static processing.core.PApplet.lerp;

public class jogoIO {

    private final float[] viewport = {0, 0, 1, 1};
    private final double[] window = WorldConstants.WINDOW;
    private final List<Particle> particles = new ArrayList<>();
    private List<Boid> boids;
    private Terrain terrain;
    private SubPlot plt;
    private PlayerBoid playerBoid;
    private long startTime; // Tempo de início do jogo
    private float playerLifetime; // Tempo de vida do jogador
    private float bestLifetime = 0.0f; // Melhor tempo de vida registado
    private boolean isPlayerAlive = true; // Estado do jogador (vivo/morto)

    private float fps = 0;
    private int numBoids = 31; // Default number of boids

    //WorldConstants
    private static final float INIT_BOID_RADIUS = WorldConstants.INITIAL_BOID_RADIUS;
    private static final float INIT_BOID_MASS = WorldConstants.INITIAL_BOID_MASS;
    private static final float INIT_BOID_ENERGY = WorldConstants.INITIAL_BOID_ENERGY;
    private static final int[][] TERRAIN_COLORS = WorldConstants.TERRAIN_COLORS;
    private static final float EMPTY_PATCH = WorldConstants.PatchType.EMPTY.ordinal();
    private static final float FERTILE_PATCH = WorldConstants.PatchType.FERTILE.ordinal();
    private static final float[] GROWTH_STAGES = WorldConstants.GROWTH_STAGES;
    private static final float EAT_COOLDOWN = WorldConstants.EAT_COOLDOWN;

    public void setup(PApplet p) {

        plt = new SubPlot(window, viewport, p.width, p.height);

        startTime = System.currentTimeMillis();
        playerLifetime = 0.0f;

        boids = new ArrayList<>();


        // cria player
        PVector pos1 = new PVector(0, 0); // Posição inicial do Player
        int color = p.color(253, 189, 1); // Cor do Player Boid
        playerBoid = new PlayerBoid(pos1, INIT_BOID_MASS, INIT_BOID_RADIUS, color, p, plt);



        // cria terreno
        terrain = new Terrain(p, plt);
        terrain.setStateColors(terrain.getTerrainColors(p));
        terrain.initRandom();
        for (int i = 0; i < 5; i++) terrain.majorityRule();

        // criar boids
        for (int i = 0; i < numBoids; i++) {
            PVector pos = new PVector(p.random((float) window[0], (float) window[1]),
                    p.random((float) window[2], (float) window[3]));
            // All boids get the same radius but different colors
            Boid boid = new Boid(pos, INIT_BOID_MASS, INIT_BOID_RADIUS, p.color(p.random(255), p.random(255), p.random(255), 100), p, plt);

            // Only add wander behavior initially
            boid.addBehaviour(new Wander(0.5f));
            boids.add(boid);
        }
        boids.add(playerBoid);
        // Converter as boids para uma lista de Body
        List<Body> bodies = new ArrayList<>(boids);

        // Definir Eye para cada boid
        for (Boid boid : boids) {
            boid.setEye(new Eye(boid, bodies));
        }

        // Debug print
        System.out.println("Created " + boids.size() + " boids.");
    }

    public void keyPressed(PApplet p) {
        if (p.key == 'r' || p.key == 'R') {
            reset(p);
        } else if (p.key == ' ' && playerBoid.getGrowthStage() > 0) {
            evasiveShrink(p);
        } else if (p.key == 'e' || p.key == 'E') {
            Boid.setShowEnergyBars(!Boid.isShowEnergyBars());
        } else if (p.keyCode == PApplet.UP) {
            numBoids++;
            reset(p);
        } else if (p.keyCode == PApplet.DOWN && numBoids > 1) {
            numBoids--;
            reset(p);
        }
    }

    public void draw(PApplet p, float dt) {
        p.background(TERRAIN_COLORS[(int) EMPTY_PATCH][0],
                TERRAIN_COLORS[(int) EMPTY_PATCH][1],
                TERRAIN_COLORS[(int) EMPTY_PATCH][2]);

        if (isPlayerAlive) {
            p.noCursor();
            playerLifetime = (System.currentTimeMillis() - startTime) / 1000.0f; // Em segundos
        }else {
            p.cursor();
        }

        // Update e mostrar terreno
        terrain.regenerate();
        terrain.display(p);

        // Update e mostrar boids
        for (Boid boid : boids) {
            // Update behaviors before applying them
            updateBehaviors(boid);
            boid.applyBehaviours(dt);
            boid.display(p, plt);
//            boid.getEye().display(p,plt);
        }

        // Check player energy death before handling input
        if (playerBoid.getEnergy() <= WorldConstants.MIN_ENERGY_TO_LIVE) {
            playerDied();
            return;
        }
        playerBoid.handleInput(p);
        playerBoid.move(dt);

        // Verifica colisões
        checkCollisions(p);

        // Update and display particles
        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            particle.move(dt);
            particle.display(p, plt);
            if (particle.isDead()) {
                iterator.remove();
            }
        }
        // Exibir a scoreboard no canto superior esquerdo
        p.fill(22,22,22); // Cor branca para o texto
        p.textAlign(PConstants.CENTER);
        p.textSize(18);
        p.text("Melhor Tempo:\n" + bestLifetime + " segundos", (float) p.displayWidth-250, p.displayHeight-300);
        p.fill(22,22,22); // Cor branca para o texto
        p.text("Tempo Vivo:\n" + playerLifetime + " segundos", (float) p.displayWidth-250, p.displayHeight-255);
        p.fill(22,22,22); // Cor branca para o texto
        p.text("A jogar com:\n" + numBoids + " boids", (float) p.displayWidth/2, p.displayHeight-250);



        // Mostrar FPS
        float currentFPS = p.frameRate;
        fps = lerp(fps, currentFPS, 0.1f);

        p.textAlign(PConstants.CENTER);
        p.textSize(16);
        p.fill(22,22,22);
        p.text(String.format("FPS: %.1f", fps), p.displayWidth-250, p.displayHeight-1400);


    }

    private void calculateScore() {
        if (!isPlayerAlive) { // Se o jogador morreu
            // Calcula o tempo de vida atual
            playerLifetime = (System.currentTimeMillis() - startTime) / 1000.0f; // Convertendo para segundos

            // Verifica se o tempo de vida atual é o melhor tempo
            if (playerLifetime > bestLifetime) {
                bestLifetime = playerLifetime; // Atualiza o melhor tempo
                System.out.println("Novo recorde! Melhor tempo de vida: " + bestLifetime + " segundos");
            } else {
                System.out.println("O jogador morreu. Tempo de vida: " + playerLifetime + " segundos");
                System.out.println("Melhor tempo de vida permanece: " + bestLifetime + " segundos");
            }

        }
    }

    private void updateBehaviors(Boid boid) {
        if (boid == playerBoid) {
            boid.getBehaviours().clear();
            return;
        }

        boid.getBehaviours().clear();
        boid.addBehaviour(new Wander(0.3f)); // Base wander behavior

        // First check if there's any food or boids left
        if (boids.size() == 1) {
            System.out.println("No more targets available, only wandering");
            return;
        }

        // Energy-based decision making
        if (boid.getEnergy() < INIT_BOID_ENERGY * 0.3f) {
            // Low energy - prioritize finding food
            boid.addBehaviour(new Seek(2.0f)); // Seek food patches
            boid.addBehaviour(new Flee(1.5f)); // Avoid predators
            boid.addBehaviour(new Wander(0.1f)); // Minimal wandering
        } else if (boid.getEnergy() > INIT_BOID_ENERGY * 0.8f) {
            // High energy - can risk hunting/reproducing
            if (boid.getEye() != null) {
                // First handle bigger boids (predators)
                if (boid.getRadius() > INIT_BOID_RADIUS) {
                    Boid closestSmallerBoid = findClosestSmallerBoid(boid);

                    if (closestSmallerBoid != null) {
                        boid.getEye().setTarget(closestSmallerBoid);
                        boid.addBehaviour(new Seek(4.5f)); // Higher weight for chasing prey
                    }
                }
                // Handle smaller boids (prey)
                else {
                    // Check for bigger boids first (priority is to survive)
                    Boid biggerBoid = findClosestBiggerBoid(boid);
                    if (biggerBoid != null) {
                        boid.getEye().setTarget(biggerBoid);
                        boid.addBehaviour(new Flee(2.0f)); // Highest weight for fleeing
                        // Skip food seeking if fleeing
                    }
                }
            } else boid.addBehaviour(new Wander(0.3f)); // Base wander behavior
        }
    }

    private Boid findClosestBoid(Boid boid, Predicate<Boid> condition) {
        Boid closest = null;
        float minDist = Float.MAX_VALUE;

        if (boid.getEye() == null) {
            return null;
        }

        for (Body body : boid.getEye().getFarSight()) {
            if (body instanceof Boid otherBoid && body != boid) {
                if (condition.test(otherBoid)) {
                    float dist = boid.getPos().dist(body.getPos());
                    if (dist < minDist && dist < boid.dna.visionDistance) {
                        minDist = dist;
                        closest = otherBoid;
                    }
                }
            }
        }

        // Verify if the target still exists in the boids list
        if (closest != null && !boids.contains(closest)) {
            return null;
        }

        return closest;
    }

    private Boid findClosestBiggerBoid(Boid boid) {
        return findClosestBoid(boid, otherBoid -> otherBoid.getRadius() > boid.getRadius());
    }

    private Boid findClosestSmallerBoid(Boid boid) {
        // First, check if any smaller Boids exist to maintain original logic
        boolean smallerBoidExists = boids.stream()
                .anyMatch(otherBoid -> otherBoid != boid && otherBoid.getRadius() < boid.getRadius());

        if (!smallerBoidExists) {
            return null;
        }

        return findClosestBoid(boid, otherBoid -> otherBoid.getRadius() < boid.getRadius());
    }

    private void checkCollisions(PApplet p) {
        // Verificar colisões entre Boids e entre Boid e Terreno
        checkBoidCollisions(p);
        checkTerrainCollisions();
    }

    private void checkBoidCollisions(PApplet p) {
        List<Boid> boidsToRemove = new ArrayList<>(); // Lista para armazenar Boids a remover

        for (int i = 0; i < boids.size(); i++) {
            for (int j = i + 1; j < boids.size(); j++) {
                Boid predator = boids.get(i);
                Boid prey = boids.get(j);

                // Ignorar colisões se ambos os Boids estão no primeiro estágio de crescimento
                if (predator.getRadius() == GROWTH_STAGES[0] &&
                        prey.getRadius() == GROWTH_STAGES[0]) {
                    continue;
                }

                // Verificar colisão entre os Boids
                if (predator.getPos().dist(prey.getPos()) < predator.getRadius() + prey.getRadius()) {
                    if (predator.getRadius() > prey.getRadius()) {
                        // Predador come a presa
                        handleBoidCollision(predator, prey, boidsToRemove, p);

                    } else if (prey.getRadius() > predator.getRadius()) {
                        // Presa come o predador
                        handleBoidCollision(prey, predator, boidsToRemove, p);
                    } else {
                        // Colisão de tamanhos iguais
                        handleEqualSizeCollision(predator, prey, boidsToRemove, p);
                    }
                }
            }
        }
        // Remover Boids que foram consumidos ou atingiram o tamanho máximo
        boids.removeAll(boidsToRemove);
    }

    private void handleBoidCollision(Boid predator, Boid prey, List<Boid> boidsToRemove, PApplet p) {
        if (!boidsToRemove.contains(predator) && !boidsToRemove.contains(prey)) {
            if (predator == playerBoid && !predator.canEat()) {
                return; // Skip collision if player is in eat cooldown
            }

            if (predator.getRadius() > prey.getRadius()) {
                predatorEatsPrey(predator, prey, boidsToRemove, p);
            } else if (prey.getRadius() > predator.getRadius()) {
                preyEatsPredator(prey, predator, boidsToRemove, p);
            } else {
                handleEqualSizeCollision(predator, prey, boidsToRemove, p);
            }
        }
    }

    private void predatorEatsPrey(Boid predator, Boid prey, List<Boid> boidsToRemove, PApplet p) {
        // Atualizar energia do predador e verificar resultados
        updateEnergy(predator, prey, boidsToRemove, p, true);

        // Adicionar a presa à lista de remoção
        boidsToRemove.add(prey);
        if (prey == playerBoid) {
            playerDied();
        }
        // Verificar crescimento do predador
        if (predator.growAndCheckMax()) {
            handleMaxGrowth(predator, boidsToRemove, p);
        }
    }

    private void preyEatsPredator(Boid prey, Boid predator, List<Boid> boidsToRemove, PApplet p) {
        // Atualizar energia da presa e verificar resultados
        updateEnergy(prey, predator, boidsToRemove, p, false);

        // Adicionar o predador à lista de remoção
        boidsToRemove.add(predator);
        if (predator== playerBoid) {
            playerDied();
        }

        // Verificar crescimento da presa
        if (prey.growAndCheckMax()) {
            handleMaxGrowth(prey, boidsToRemove, p);
        }
    }

    /**
     * Gere a colisão entre dois boids de tamanho igual.
     *
     * @param boid1         O primeiro boid.
     * @param boid2         O segundo boid.
     * @param boidsToRemove Lista de boids a serem removidos.
     * @param p             O PApplet principal.
     */

    private void handleEqualSizeCollision(Boid boid1, Boid boid2, List<Boid> boidsToRemove, PApplet p) {
        createParticleExplosion(boid1.getPos(), p);

        float energyDiff = Math.abs(boid1.getEnergy() - boid2.getEnergy());
        float bothSurviveChance = Math.max(0.1f, Math.min(1.0f, 0.7f - (energyDiff * 0.005f)));

        if (Math.random() < bothSurviveChance) {
            // --- CENÁRIO DE EMPATE ---
            // 1. PRIMEIRO: Encolher (isto faz reset à energia para o valor base do novo tamanho)
            boid1.shrink();
            boid2.shrink();

            // 2. DEPOIS: Aplicar a penalidade de cansaço sobre essa nova energia base
            boid1.gainEnergy(-boid1.getEnergy() * 0.1f);
            boid2.gainEnergy(-boid2.getEnergy() * 0.1f);

        } else {
            // --- CENÁRIO DE MORTE ---
            Boid winner, loser;

            if (boid1.getEnergy() >= boid2.getEnergy()) {
                winner = boid1;
                loser = boid2;
            } else {
                winner = boid2;
                loser = boid1;
            }

            // 1. PRIMEIRO: O vencedor encolhe e faz reset à energia
            winner.shrink();

            // 2. DEPOIS: O vencedor recebe o bónus de energia (adiciona ao valor base)
            float energyTransfer = loser.getEnergy() * 0.5f;
            winner.gainEnergy(energyTransfer);

            // Remover perdedor e verificar Player
            boidsToRemove.add(loser);
            if (loser == playerBoid) {
                playerDied();
            }
        }
    }

    private void evasiveShrink(PApplet p) { // no caso de clicar no espaco
        if (playerBoid.getGrowthStage() > 0) {
            playerBoid.shrink();
            playerBoid.setLastShrinkTime(System.currentTimeMillis()); // Start eat cooldown

            System.out.println("Player shrunk to growth stage: " + playerBoid.getGrowthStage());
        } else {
            System.out.println("Player is already at the smallest growth stage.");
        }
        spawnBoids(p, playerBoid);
    }

    private void spawnBoids(PApplet p, Boid playerBoid) {
        float spreadRadius = 5.0f;
        for (int i = 0; i < 5; i++) {
            PVector offset = PVector.random2D().mult(p.random(spreadRadius));
            PVector newPos = PVector.add(playerBoid.getPos(), offset);
            createNewBoid(newPos, p);
        }
    }

    private void updateEnergy(Boid receiver, Boid giver, List<Boid> boidsToRemove, PApplet p, boolean isPredator) {
        if (receiver.getEnergy() <= 0) {
            handleBoidDeath(receiver, boidsToRemove, p);
            return;
        }

        float energyTransfer = giver.getEnergy() * (isPredator ? 0.8f : 0.5f);
        receiver.gainEnergy(energyTransfer);

        // Calculate growth amount based on the size of the giver
        float growthAmount = giver.getRadius() / WorldConstants.MAX_BOID_RADIUS;
        receiver.grow(growthAmount);
    }

    private void handleBoidDeath(Boid boid, List<Boid> boidsToRemove, PApplet p) {
        boidsToRemove.add(boid);
        createFoodExplosion(boid.getPos(), p);

    }

    private void handleMaxGrowth(Boid boid, List<Boid> boidsToRemove, PApplet p) {
        boidsToRemove.add(boid);
        createFoodExplosion(boid.getPos(), p);
        if (boid == playerBoid) {
            playerDied();
        }
        spawnBoids(p, boid);
    }


    private void createParticleExplosion(PVector position, PApplet p) {
        int numberOfParticles = 5; // Adjust the number as needed
        for (int i = 0; i < numberOfParticles; i++) {
            // Generate random velocity for each particle
            PVector velocity = PVector.random2D().mult(p.random(0.1f, .15f));
            float lifespan = p.random(5, 15); // Lifespan in frames
            Particle particle = new Particle(position.copy(), velocity, 0.1f, p.color(255, 0, 0), lifespan);
            particles.add(particle);
        }
    }

    private void createFoodExplosion(PVector position, PApplet p) {
        int numberOfFoodPatches = 10; // Adjust the number as needed
        float spreadRadius = 1.0f; // Distance from the collision point

        for (int i = 0; i < numberOfFoodPatches; i++) {
            // Generate random offset within the spread radius
            PVector offset = PVector.random2D().mult(p.random(spreadRadius * 0.5f, spreadRadius));
            PVector foodPosition = PVector.add(position, offset);

            // Convert pixel coordinates to boid coordinates
            Cell terrainCell = terrain.pixel2Cell(foodPosition.x, foodPosition.y);
            if (terrainCell instanceof Patch patch) {
                // Set the patch state to FOOD
                patch.setState((int) FERTILE_PATCH);
                System.out.println("Food patch created at (" + patch.getRow() + ", " + patch.getCol() + ").");
            } else {
                System.out.println("Failed to create food patch: No patch found at the position.");
            }
        }
    }

    private void createNewBoid(PVector position, PApplet p) {
        // Create new boid with fresh properties
        Boid newBoid = new Boid(
                position,
                INIT_BOID_MASS,
                INIT_BOID_RADIUS,
                p.color(p.random(255), p.random(255), p.random(255), 100),
                p,
                plt
        );

        // Set initial energy
        newBoid.gainEnergy(INIT_BOID_ENERGY*0.25f);

        // Add behavior before adding to lists
        newBoid.addBehaviour(new Wander(0.3f));

        // Setup eye with current state
        List<Body> currentBodies = new ArrayList<>(boids);
        newBoid.setEye(new Eye(newBoid, currentBodies));

        // Add to lists
        boids.add(newBoid);

        // Update other boids' eyes once
        for (Boid b : boids) {
            if (b != newBoid && b.getEye() != null) {
                b.getEye().setTrackingBodies(new ArrayList<>(boids));
            }
        }
    }

    private void checkTerrainCollisions() {
        // Verificar colisões entre todos os Boids e o terreno
        if ( boids== null) {
            System.out.println("Bodies list is null!");
            return;
        }
        for (Boid boid : boids) {

                Cell terrainCell = terrain.pixel2Cell(boid.getPos().x, boid.getPos().y);
                if (terrainCell instanceof Patch patch) {
                    if (patch.isObstacle()) {
                        // Aplicar força de repulsão do obstáculo
                        PVector repulsion = terrain.getObstacleRepulsion(boid);
                        boid.applyForce(repulsion);
                    } else if (patch.isFood()) {
                        long currentTime = System.currentTimeMillis();
                        if (currentTime - boid.getLastEatTime() >= EAT_COOLDOWN) {
                            boid.grow(0.5f);
                            patch.setFertile();
                            patch.incrementUsage();
                            boid.setLastEatTime(currentTime);
                        }
                    }
                }

        }
    }

    public void reset(PApplet p) {
        System.out.println("Game has been reset!");
        boids.clear();
        particles.clear();
        isPlayerAlive = true;
        setup(p); // Reutiliza o metodo setup para reconfigurar o estado inicial do jogo
    }

    private void playerDied() {
        isPlayerAlive = false; // Atualiza o estado do jogador
        playerBoid.growthStage = 0;
        calculateScore(); // Calcula o score final
        System.out.println("O jogador morreu!");
        // Outras ações de final de jogo, como exibir mensagem ou reiniciar
    }

    public void mousePressed(PApplet p) {
        // Implement mousePressed logic if needed
    }

    public void mouseDragged(PApplet p) {
        // Implement mouseDragged logic if needed
    }

}