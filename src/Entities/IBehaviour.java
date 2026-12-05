package Entities;

import processing.core.PVector;

public interface IBehaviour {
    PVector getDesiredVelocity(Boid me); // calcula a vecocidade desejada do boid passdo como atributo
    void setWeight(float weight); // dá set ao peso de um boid
    float getWeight(); // retorna o peso de um boid
    void apply(Boid b);
}