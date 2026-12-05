package Entities;

import processing.core.PVector;

public class Wander extends Behaviour {

    public Wander(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) {
        PVector center = me.getPos().copy(); // copia o vetor do "me", centro da circunferencia
        center.add(me.getVel().copy().mult(me.dna.deltaTWander)); // adiciona ao centro a multiplicacao do centro com o deltaTWander
        // Contri o vetor atravez do seno e cos, dado que estamos num circulo, multiplica oelo fator de estala "phiWander"
        PVector target = new PVector(me.dna.radiusWander * (float) Math.cos(me.phiWander), me.dna.radiusWander * (float) Math.sin(me.phiWander));
        target.add(center); // acicionamos o centro ao target
        me.phiWander += (Math.random() - 0.5) * me.dna.deltaPhiWander * 0.9; // altera o valor de phiWander, faz varear o angulo
        // retornamos a velocidade que é diferenca entre o target imaginario e a posicao de "me"
        return PVector.sub(target, me.getPos());
    }

}