package Entities;

import EcoSystem.WorldConstants;
import Physics.Body;
import processing.core.*;
import Tools.SubPlot;

import java.util.ArrayList;
import java.util.List;

public class Boid extends Body {
    protected final SubPlot plt;
    private final List<Behaviour> behaviours; // Lista de comportamentos
    private final double[] window;
    private final PApplet p;
    private final float sizeFactor;
    public DNA dna;
    public int growthStage; // Track the current growth stage
    protected Eye eye;
    protected float phiWander;
    protected float radius;
    private int color;
    private PShape shape;
    private float sumWeights;
    private boolean isPredator;
    private long lastEatTime;

    protected float energy;
    private float movEnergyCost;
    private float growthProgress;
    private static boolean showEnergyBars = false;

    private long shrinkCooldown = 0; // Track shrink cooldown
    private static final long SHRINK_EAT_COOLDOWN = 3000; // 3 seconds cooldown

    public Boid(PVector pos, float mass, float radius, int color, PApplet p, SubPlot plt) {
        super(pos, new PVector(), mass, radius, color, new PImage());
        dna = new DNA();
        behaviours = new ArrayList<>(); // Inicializa a lista de comportamentos
        this.plt = plt;
        window = plt.getWindow();
        setShape(p, plt, radius, color); // Passando a cor para a forma
        this.eye = null; // O "eye" será configurado pelo Flock ou outra classe
        this.color = color; // Inicializa a cor
        this.radius = radius;
        this.isPredator = false;
        this.p = p;
        this.sizeFactor = 1.0f; // Inicializa o fator de tamanho

        this.growthStage = 0; // Start at the initial growth stage
        updateGrowthStage(); // Set initial size based on growth stage

        this.lastEatTime = 0; // Initialize lastEatTime
        this.energy = WorldConstants.INITIAL_BOID_ENERGY;
        this.growthProgress = 0.0f; // Initialize growth progress
    }

    // Update the boid's size based on the current growth stage
    private void updateGrowthStage() {
        this.radius = WorldConstants.GROWTH_STAGES[growthStage];
        this.mass = WorldConstants.MASS_STAGES[growthStage];
        this.energy = WorldConstants.ENERGY_STAGES[growthStage];
        this.movEnergyCost = WorldConstants.MOVEMENT_ENERGY_COST[growthStage];
        if (this.dna != null) {
            this.dna.updateVisionForGrowthStage(growthStage);
        }
        setShape(p, plt, radius, color);
    }


    public boolean hasReachedMaxSize() {
        return this.radius >= WorldConstants.MAX_BOID_RADIUS;
    }

    public float getRadius() {
        return radius;
    }

    public float getMaxSpeed() {
        return dna.maxSpeed;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public Eye getEye() {
        return eye;
    }

    public void setEye(Eye eye) {
        this.eye = eye;
    } // da set ao olho que é inicializado a null pelo boid

    // Define a forma do Boid
    public void setShape(PApplet p, SubPlot plt, float radius, int color) {
        this.radius = radius;
        this.color = color;
        float[] rr = plt.getDimInPixel(radius, radius);
        shape = p.createShape(PConstants.ELLIPSE, 0, 0, rr[0] * 2, rr[0] * 2); // Ensure both width and height are equal
        shape.setFill(color);
    }

    // Atualiza a soma dos pesos dos comportamentos
    private void updateSumWeights() {
        sumWeights = 0;
        for (Behaviour behaviour : behaviours)
            sumWeights += behaviour.getWeight();
    }

    // Adiciona comportamento ao boid
    public void addBehaviour(Behaviour behaviour) {
        behaviours.add(behaviour); // adiciona o comportamento a lista d ecomportamentos
        updateSumWeights();
    }

    // Aplica todos os comportamentos ao boid
    public void applyBehaviours(float dt) {
        if (eye != null) {
            eye.look(); // chama look para compor as listas de far sight e near sight
        } else {
            System.out.println("Aviso: 'eye' não configurado para este boid.");
        }

        PVector vd = new PVector();
        for (Behaviour behaviour : behaviours) {
            PVector vdd = behaviour.getDesiredVelocity(this); // metodo de qualquer behavior que retorna um vetor
            vdd.mult(behaviour.getWeight() / sumWeights); // Aplica o peso do comportamento
            vd.add(vdd); // soma o vetor, ou seja acaba por ser a soma dos vetores de todos os comportamentos
        }
        move(dt, vd); // Movimenta o boid com base na soma das velocidades desejadas
    }

    public void accelerate() {
        float maxVel = 62;
        if (getVel().mag() < maxVel) {
            setVel(getVel().mult(1.1f)); // Aumentando 20% na velocidade
        }
    }

    // Move o boid baseado no comportamento e no dt
    private void move(float dt, PVector vd) {
        vd.normalize().mult(dna.maxSpeed); // Aplica a velocidade máxima
        PVector fs = PVector.sub(vd, vel); // Calcula a força de separação
        applyForce(fs.limit(dna.maxForce)); // Limita a força à força máxima, aplica a forca

        // Limita as posições para garantir que o boid permaneça dentro da janela
        if (pos.x < window[0]) pos.x += (float) (window[1] - window[0]);
        if (pos.y < window[2]) pos.y += (float) (window[3] - window[2]);
        if (pos.x >= window[1]) pos.x -= (float) (window[1] - window[0]);
        if (pos.y >= window[3]) pos.y -= (float) (window[3] - window[2]);


        float movementCost = WorldConstants.MOVEMENT_ENERGY_COST[growthStage]; // calcula o custo de movimento
        float decayRate = WorldConstants.ENERGY_DECAY_RATE[growthStage]; // calcula a energia perdida, energia de "existir"

        // Apply energy costs
        energy -= movementCost * vel.mag() * dt; // Energy loss due to movement
        energy -= decayRate * dt; // Energy loss over time

        // Die if no energy
        if (energy <= WorldConstants.MIN_ENERGY_TO_LIVE) {
            energy = 0;
            // Handle death in jogoIO
            return;
        }
        super.move(dt); // Chama o movimento do `Body`
    }

    public static void setShowEnergyBars(boolean show) {
        showEnergyBars = show;
    }

    public static boolean isShowEnergyBars() {
        return showEnergyBars;
    }

    // Exibe o boid na tela
    public void display(PApplet p, SubPlot plt) {
        p.pushMatrix();
        p.pushStyle();

        float[] pp = plt.getPixelCoord(pos.x, pos.y);
        p.translate(pp[0], pp[1]);
        p.rotate(-vel.heading());
        p.fill(color); // Garante que está usando a cor atual
        p.shape(shape);

        // Make the arrow size proportional to the boid's radius
        float arrowSize = radius * 50; // Adjust the multiplier as needed
        p.stroke(0);
        p.line(0, 0, arrowSize, 0);
        p.line(arrowSize, 0, arrowSize - 2, -2);
        p.line(arrowSize, 0, arrowSize - 2, 2);

        if (showEnergyBars) {
            displayEnergyBar(p, plt);
        }

        p.popStyle();
        p.popMatrix();
    }

    public void gainEnergy(float amount) {
        energy += amount;
    }

    public float getEnergy() {
        return energy;
    }

    // Retorna a lista de comportamentos
    public List<Behaviour> getBehaviours() {
        return behaviours;
    }

    public boolean growAndCheckMax() {
        grow(1f);
        return hasReachedMaxSize();
    }

    public SubPlot getPlt() {
        return plt;
    }

    private long lastShrinkTime = 0; // Add this to track last shrink time

    public boolean canEat() {
        return System.currentTimeMillis() - lastShrinkTime >= WorldConstants.EAT_COOLDOWN;
    }

    public void setLastShrinkTime(long time) {
        this.lastShrinkTime = time;
    }

    public long getLastEatTime() {
        return lastEatTime;
    }

    public void setLastEatTime(long lastEatTime) {
        this.lastEatTime = lastEatTime;
    }

    public void grow(float growthAmount) {
        growthProgress += growthAmount;
        if (growthProgress >= 1.0f) {
            growthProgress -= 1.0f;
            if (growthStage < WorldConstants.GROWTH_STAGES.length - 1) {
                growthStage++;
                updateGrowthStage();
            }
        }
    }

    public void shrink() {
        if (growthStage > 0) {
            growthStage--;
            updateGrowthStage();
        }
    }

    private void displayEnergyBar(PApplet p, SubPlot plt) {
        float barWidth = 40;
        float barHeight = 5;
        float maxEnergy = WorldConstants.ENERGY_STAGES[growthStage]; // Energia máxima para o estágio de crescimento atual
        float energyPercentage = energy / maxEnergy;
        float filledWidth = barWidth * energyPercentage;

        p.pushStyle();
        p.noStroke();
        p.fill(255, 0, 0); // Red background for the energy bar
        p.rect(-barWidth / 2, -radius - 10, barWidth, barHeight);
        p.fill(0, 255, 0); // Green foreground for the energy bar
        p.rect(-barWidth / 2, -radius - 10, filledWidth, barHeight);
        p.popStyle();
    }

    public int getGrowthStage() {
        return growthStage;
    }
}