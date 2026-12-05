package Entities;

import Physics.Body;
import processing.core.PVector;
//fazer com que o boid se mova em direção a um alvo
public class Seek extends Behaviour {
    public Seek(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        // Basic null checks
        if (me.getEye() == null || me.getEye().target == null) { // verifica se existe target ou se olho
            return new PVector(0, 0); // se a condicao em cima se verificar retorna um vetor (0,0)
        }

        PVector targetPos = me.getEye().target.getPos(); // vetor do target
        PVector myPos = me.getPos(); // vetor do boid

        PVector desired = PVector.sub(targetPos, myPos); // faz um vetos que vai da posicao do target a posicao do boid


        desired.setMag(me.dna.maxSpeed); // calcula a magnitude, que é o vetor velocidade

        return desired;
    }
}