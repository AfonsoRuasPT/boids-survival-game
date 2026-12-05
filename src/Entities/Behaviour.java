package Entities;

import processing.core.PVector;

public abstract class Behaviour implements IBehaviour {
    private float weight;

    public Behaviour(float weight) {
        this.weight = weight;
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        return null;
    }

    @Override
    public float getWeight() {
        return weight;
    }

    @Override
    public void setWeight(float weight) {
        this.weight = weight;
    }

    // Adicionando o método apply com implementação padrão
    @Override
    public void apply(Boid b) {
        // Implementação padrão, pode ser vazia ou algo básico
    }
}