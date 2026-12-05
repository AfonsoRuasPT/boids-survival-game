package Entities;

import Physics.Body;
import processing.core.PVector;

//Um boid siga ou "persiga" um alvo em movimento
public class Pursuit extends Behaviour {

	public Pursuit(float weight) {
		super(weight);
	}
	
	public PVector getDesiredVelocity(Boid me) {
		Body bodyTarget = me.eye.target; // define o target
		PVector d = bodyTarget.getVel().mult(me.dna.deltaTPursuit); // vetor preve o deslocamento, multiplica a velocidade pelo deltaT
		PVector target = PVector.add(bodyTarget.getPos(), d); // adiciona o vetor do target ao deslocamento previsto
		return PVector.sub(target, me.getPos()); // cria um vetor do "me" ao target
	}
	
}
