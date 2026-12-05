package Physics;

import processing.core.PVector;

public abstract class Mover {
    private static final double G = 6.67e-11;
    protected PVector pos;
    protected PVector vel;
    protected PVector acc;
    protected float mass;
    protected float radius;

    protected Mover(PVector pos, PVector vel, float mass) {
        this.pos = pos.copy();
        this.vel = vel;
        this.mass = mass;
        acc = new PVector();
    }

    public void applyForce(PVector force) {
        acc.add(PVector.div(force, mass)); // calcula a acelaracao do agente
    }

    public PVector attraction(Mover m) { // lei da gravitacao universal
        PVector r = PVector.sub(pos, m.pos); // vetor da posicao a pos do outro mover
        float dist = r.mag(); // calcula a magnitude
        float strength = (float) (G * mass * m.mass / Math.pow(dist, 2)); // random da forca
        return r.normalize().mult(strength); // multiplica r pela forca
    }

    public void move(float dt) { //
        vel.add(acc.mult(dt)); // aplicar ao vetor velocidade, ao acc* dt
        pos.add(PVector.mult(vel, dt)); //aplica a posicao o vetor vel*dt
        acc.mult(0); // acc = 0
    }

    public PVector getPos() {
        return pos;
    }

    public void setPos(PVector pos) {
        this.pos = pos;
    }

    public PVector getVel() {
        return vel;
    }

    public void setVel(PVector vel) {
        this.vel = vel;
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }
}