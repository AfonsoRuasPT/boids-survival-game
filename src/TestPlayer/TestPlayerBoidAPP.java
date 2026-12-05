package TestPlayer;

import Physics.Body;
import Setup.IProcessingApp;
import Tools.SubPlot;
import processing.core.PApplet;
import processing.core.PVector;

import java.util.ArrayList;
import java.util.List;



public class TestPlayerBoidAPP implements IProcessingApp {
    private final double[] window = {-10, 10, -10, 10}; // Janela padrão
    private final float[] viewport = {0, 0, 1, 1};     // Viewport padrão
    // Variáveis do botão
    int buttonX = 50, buttonY = 50, buttonWidth = 200, buttonHeight = 50;
    boolean isButtonPressed = false;
    private SubPlot plt;                         // SubPlot global
    private PlayerBoid playerBoid;
    private List<Body> obstacles;

    @Override
    public void setup(PApplet p) {
        // Inicializar SubPlot com dimensões padrão
        plt = new SubPlot(window, viewport, p.width, p.height);

        // Criar obstáculos
        obstacles = new ArrayList<>();
        createObstacles();
    }

    private void createObstacles() {
        for (int i = 0; i < 10; i++) {
            // Gerar posições aleatórias para os obstáculos
            PVector pos = new PVector(
                    (float) (Math.random() * (window[1] - window[0]) + window[0]),
                    (float) (Math.random() * (window[3] - window[2]) + window[2])
            );
            float mass = 10;
            float radius = 3;
            int color = 200; // Cor dos obstáculos
            obstacles.add(new Body(pos, new PVector(), mass, radius, color, null));
        }
    }

    @Override
    public void draw(PApplet p, float dt) {
        p.background(255);

        // Desenhar obstáculos
        for (Body obstacle : obstacles) {
            obstacle.display(p, plt);
        }

        // Desenha o botão
        fillButton(p);

        // Verifica se o playerBoid foi criado, se sim, desenha ele
        if (playerBoid != null) {
            playerBoid.handleInput(p);
            playerBoid.move(dt);
            playerBoid.display(p, plt);
        }
    }

    @Override
    public void mousePressed(PApplet p) {
        if (p.mouseX > buttonX && p.mouseX < buttonX + buttonWidth && p.mouseY > buttonY && p.mouseY < buttonY + buttonHeight) {
            isButtonPressed = true;
            p.fill(255, 150, 150); // Efeito visual ao clicar
            createPlayerBoid(p);
        }
    }


    @Override
    public void mouseDragged(PApplet p) {
    }

    @Override
    public void keyPressed(PApplet p) {
    }

    // Função para criar o PlayerBoid
    private void createPlayerBoid(PApplet p) {
        if (isButtonPressed && playerBoid == null) {
            PVector startPos = new PVector(0, 0);  // Posição inicial no centro da tela ou onde você desejar
            float mass = 10;
            float radius = 5;
            int color = p.color(255, 0, 0); // Cor do Player Boid
            playerBoid = new PlayerBoid(startPos, mass, radius, color, p, plt);
            System.out.println("PlayerBoid criado!");
        }
    }

    // Função para desenhar o botão
    private void fillButton(PApplet p) {
        if (p.mouseX > buttonX && p.mouseX < buttonX + buttonWidth && p.mouseY > buttonY && p.mouseY < buttonY + buttonHeight) {
            p.fill(255, 100, 100); // Cor diferente ao passar o mouse
        } else {
            p.fill(200, 0, 0);
        }
        p.stroke(0);
        p.strokeWeight(2);
        p.rect(buttonX, buttonY, buttonWidth, buttonHeight, 15); // Canto arredondado

        p.noStroke();
        p.fill(255);
        p.textAlign(PApplet.CENTER, PApplet.CENTER);
        p.text("Criar PlayerBoid", buttonX + (float) buttonWidth / 2, buttonY + (float) buttonHeight / 2);
    }
}
