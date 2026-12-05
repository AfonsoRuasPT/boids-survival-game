package Entities;

import EcoSystem.WorldConstants;

public class DNA {
    public float maxSpeed;
    public float maxForce;
    public float visionDistance; // distancia a que o boid vê
    public float visionSafeDistance; // distancia de protecao para nao chocar com obstacul0s
    public float visionAngle;  // anglo de visao do boid
    public float deltaTPursuit;
    public float radiusArrive;
    public float deltaTWander;
    public float radiusWander;
    public float deltaPhiWander;

    public DNA() {
        //Physics
        maxSpeed = 0.7f;
        maxForce = 0.3f;
        //Vision
        visionDistance = WorldConstants.BASE_VISION_DISTANCE;
        visionSafeDistance = WorldConstants.BASE_VISION_SAFE_DISTANCE;
        visionAngle = (float) (Math.PI) * 2;
        //Pursuit
        deltaTPursuit = random(0.5f, 1f);
        //Arrive
        radiusArrive = 2.0f;
        //Wander
        radiusWander = random(3f, 3f);
        deltaTWander = random(1f, 1f);
        deltaPhiWander = (float) Math.PI / 4;
    }

    public static float random(float min, float max) {
        return (float) (min + (max - min) * Math.random());
    }

    // Add method to update vision based on growth stage
    public void updateVisionForGrowthStage(int stage) {
        visionDistance = WorldConstants.BASE_VISION_DISTANCE *
                WorldConstants.VISION_MULTIPLIERS[stage];
        visionSafeDistance = WorldConstants.BASE_VISION_SAFE_DISTANCE *
                WorldConstants.VISION_MULTIPLIERS[stage];
    }
}