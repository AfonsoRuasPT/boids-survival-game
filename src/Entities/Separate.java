package Entities;

import Physics.Body;
import processing.core.PVector;

public class Separate extends Behaviour {

    public Separate(float weight) {
        super(weight);
    }

    @Override
    public PVector getDesiredVelocity(Boid me) { // retorna para o boid se afastar daqueles que estao muito proximos, para nao chocar
        PVector vd = new PVector();
        // Itera sobre os "Boids" próximos (na área de visão segura)
        for (Body b : me.eye.getNearSight()) {
            // Calcula a direção para afastar o Boid
            PVector r = PVector.sub(me.getPos(), b.getPos());
            float d = r.mag();  // Distância entre os Boids
            r.div(d * d);  // Atração maior para objetos mais próximos, inversamente porporcional a distancia
            vd.add(r);  // Soma todas as forças de separação
        }
        return vd;
    }

}