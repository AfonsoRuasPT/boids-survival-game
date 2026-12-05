package Entities;

import java.util.ArrayList;
import java.util.List;

import Physics.Body;
import processing.core.PApplet;
import processing.core.PVector;
import Tools.SubPlot;

public class Eye {
    // Mantem 3 listas de boids
    private final List<Body> farSight; // lista de boids que estao no campo de visao ao longe
    private final List<Body> nearSight; // lista de boids que estao perto do boid, nos 360 graus do boid
    private final Boid me;
    protected Body target;
    private List<Body> allTrackingBodies; // todos os objetos que o boid "esta atento a posicao"

    public Eye(Boid me, List<Body> allTrackingBodies) {
        this.me = me;
        this.allTrackingBodies = allTrackingBodies;
        this.target = allTrackingBodies.get(0); // Assume que sempre há pelo menos um body, o target é o primeiro da lista
        this.farSight = new ArrayList<>();
        this.nearSight = new ArrayList<>();
    }

    public List<Body> getFarSight() {
        return farSight;
    } // retorna a lista farSight

    public List<Body> getNearSight() {
        return nearSight;
    }  // retorna a lista nearSight

    public void look() { // constroi a informacao para a lista farSight and nearSIght
        // reseta ambas as listas
        farSight.clear();
        nearSight.clear();
        for (Body b : allTrackingBodies) { // percorre todos os bodies
            // verifica se sao far e adiciona a lista respetiva se for esse o caso
            if (farSight(b.getPos())) {
                farSight.add(b);
            }
            // verifica se sao near e adiciona a lista respetiva se for esse o caso
            if (nearSight(b.getPos())) {
                nearSight.add(b);
            }
        }
    }

    public void setTrackingBodies(List<Body> trackingBodies) {
        this.allTrackingBodies = trackingBodies;
    }

    public void setTarget(Body target) {
        this.target = target;
    }

    private boolean inSight(PVector t, float maxDistance, float maxAngle) { // passa a informacao da posicao do boid,
                                                                            // assim como a mixama distancia -> raio
                                                                            // e o max angulo para estar no campo de visao
        if (me.dna == null) {
            return false; // Evitar NullPointerException
        }

        PVector r = PVector.sub(t, me.getPos()); // defenimos um vetor r que vai do boid até ao target
        float d = r.mag();  //calculamos a distancia, magnitude do vetor
        float angle = PVector.angleBetween(r, me.getVel()); // calculamos o angulo entre o vetor r a orientacao que é o vetor velocidade
        return (d > 0 && d < maxDistance && angle < maxAngle); // verificamos se esta dentro dos atributos passados, retorna bool
        // como analisamos para todos os boids "me" esta incluido entao adicionamos a condicao de distancia > 0
    }

    private boolean farSight(PVector t) { // utiliza o metodo inSight, utiliza os atributos "max"
        return inSight(t, me.dna.visionDistance, me.dna.visionAngle);
    }

    private boolean nearSight(PVector t) { // utiliza o metodo inSight, utiliza os atributos "min"
        return inSight(t, me.dna.visionSafeDistance, (float) Math.PI);
    }

    public void display(PApplet p, SubPlot plt) { // faz display do eye
        float[] posPixel = plt.getPixelCoord(me.getPos().x, me.getPos().y);
        float[] farSightRadius = plt.getDimInPixel(me.dna.visionDistance, me.dna.visionDistance);
        float[] nearSightRadius = plt.getDimInPixel(me.dna.visionSafeDistance, me.dna.visionSafeDistance);

        p.pushMatrix();
        p.translate(posPixel[0], posPixel[1]);
        p.noFill();

        // Desenhar o alcance de "farSight"
        p.stroke(0, 255, 0, 100);
        p.ellipse(0, 0, farSightRadius[0] * 2, farSightRadius[1] * 2);

        // Desenhar o alcance de "nearSight"
        p.stroke(255, 0, 0, 100);
        p.ellipse(0, 0, nearSightRadius[0] * 2, nearSightRadius[1] * 2);

        p.popMatrix();
    }
}