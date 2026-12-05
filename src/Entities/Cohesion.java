package Entities;

import Physics.Body;
import processing.core.PVector;

//Boid se mova em direção ao centro de massa de seus vizinhos
public class Cohesion extends Behaviour {

    public Cohesion(float weight) {
        super(weight);
    }

    public PVector getDesiredVelocity(Boid me) { // retorna a velocidade desejada tendo em conta a media das posicoes, mantem-se em grupo
        PVector target = me.getPos().copy(); // copia a posicao de "me"
        for (Body b : me.eye.getFarSight()) {
            target.add(b.getPos()); // adiciona ao target a posicao de cada boid em farSight
        }
        target.div(me.eye.getFarSight().size() + 1); // faz a media, o +1 é porque conta com ele mesmo
        return PVector.sub(target, me.getPos());
    }

}