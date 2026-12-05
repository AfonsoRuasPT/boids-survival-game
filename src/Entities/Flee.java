package Entities;

import processing.core.PVector;

// O boid tenta fugir de um alvo, mas depois de uma certa distância começa a vaguear.
public class Flee extends Behaviour {
    public Flee(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        // Basic null checks
        if (me.getEye() == null || me.getEye().target == null) {
            return new PVector(0, 0);
        }

        // Get positions
        PVector targetPos = me.getEye().target.getPos();
        PVector myPos = me.getPos();

        // Calculate direction AWAY from target
        PVector desired = PVector.sub(myPos, targetPos); // Note the reversed subtraction

        // Set magnitude to max speed
        desired.setMag(me.dna.maxSpeed);

        return desired;
    }
}