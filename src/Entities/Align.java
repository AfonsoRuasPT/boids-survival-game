package Entities;

import Physics.Body;
import processing.core.PVector;

//Ajusta a sua direção de acordo com a média das direções dos boids vizinhos
public class Align extends Behaviour {

    public Align(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) { // retorna a velocidade media dos boids que observa
        PVector vd = me.getVel().copy(); // copia o vertor velocidade de "me", se n estiver a ver ninguem
        int count = me.eye.getFarSight().size(); // retorna o size da lista de farSight boids
        if (count > 0) {
            for (Body b : me.eye.getFarSight()) {
                vd.add(b.getVel());
            }
            vd.div(count); // divide a velocidade pelo numero de boids, media de vel
        }
        return vd;
    }


}