package TestPlayer;

import EcoSystem.WorldConstants;
import Entities.Boid;
import processing.core.PApplet;
import processing.core.PVector;
import Tools.SubPlot;

public class PlayerBoid extends Boid {
    private static final float MAX_SPEED = 2.0f;
    private static final float MAX_FORCE = 0.5f;
    private static final float SLOWING_RADIUS = 4.0f;

    public PlayerBoid(PVector pos, float mass, float radius, int color, PApplet p, SubPlot plt) {
        super(pos, mass, radius, color, p, plt);
    }

    public void handleInput(PApplet p) { // trata do movimento do player boid e do tratamento da energia
        // Existing movement code
        double[] worldCoord = plt.getWorldCoord(p.mouseX, p.mouseY);
        PVector mousePos = new PVector((float) worldCoord[0], (float) worldCoord[1]);
        PVector desired = PVector.sub(mousePos, pos);
        float distance = desired.mag();

        // Add energy depletion based on movement
        float dt = 1.0f/60.0f; // Or pass dt as parameter
        float movementCost = WorldConstants.MOVEMENT_ENERGY_COST[growthStage];
        float decayRate = WorldConstants.ENERGY_DECAY_RATE[growthStage];

        // Apply energy costs
        energy -= movementCost * vel.mag() * dt;
        energy -= decayRate * dt;

        if (energy <= WorldConstants.MIN_ENERGY_TO_LIVE) {
            energy = 0;
            return;
        }

        // Rest of movement code
        float targetSpeed = MAX_SPEED;
        if (distance < SLOWING_RADIUS) {
            targetSpeed = MAX_SPEED * (distance / SLOWING_RADIUS);
        }
        desired.normalize().mult(targetSpeed);
        PVector steering = PVector.sub(desired, vel);
        steering.limit(MAX_FORCE);
        applyForce(steering);
    }

    @Override
    public void move(float dt) { // chama o metodo mvoe do mover
        vel.limit(MAX_SPEED);
        super.move(dt);
    }

    @Override
    public void display(PApplet p, SubPlot plt) {
        // Call the parent display method first
        super.display(p, plt);

        // Add an arrow above the player
        p.pushMatrix();
        p.pushStyle();

        float[] pp = plt.getPixelCoord(pos.x, pos.y);
        p.translate(pp[0], pp[1]);

        // Draw dot above the player
        p.stroke(255, 0, 0); // Red color for the dot
        p.strokeWeight(5);
        float yOffset = -20; // Position above the boid

        // Draw dot
        p.point(0, yOffset);

        // Add "Player" text
        p.fill(255, 0, 0); // Red color for text
        p.textAlign(PApplet.CENTER);
        p.textSize(12);
        p.text("Player", 0, yOffset - 10); // Position text above the dot

        p.popStyle();
        p.popMatrix();
    }
}