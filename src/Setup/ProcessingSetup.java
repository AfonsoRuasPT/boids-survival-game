package Setup;

import EcoSystem.TestTerrainApp;
import JogoIO.jogoIOApp;
import TestPlayer.TestPlayerBoidAPP;
import ca.TestCA;
import ca.TestMajorityCA;
import processing.core.PApplet;
import processing.core.PFont;

//FASE DE EXPERIMENTO

public class ProcessingSetup extends PApplet {

    private static IProcessingApp app;
    // Cores de fundo
    private final int bgColor = color(22,22,22);
    private long lastUpdateTime;
    private PFont font;
    private boolean menuActive = true; // Flag to display the menu
    // Variáveis para animação do texto
    private float alphaText = 255;
    private boolean fadeOut = false;

    public static void main(String[] args) {
        PApplet.main(ProcessingSetup.class);
    }

    @Override
    public void setup() {
        windowResizable(false);
        font = createFont("Arial", 32); // Cria uma fonte para os botões
        textAlign(CENTER, CENTER);
        noStroke(); // Desliga o contorno
        lastUpdateTime = millis();
    }

    @Override
    public void draw() {
        background(bgColor); // Limpa a tela com cor de fundo

        if (menuActive) {
            drawMenu(); // Desenha o menu de escolha
        } else {
            long currentTime = millis();
            float dt = (currentTime - lastUpdateTime) / 100f; // Convert to seconds
            app.draw(this, dt); // Desenha a aplicação escolhida
            lastUpdateTime = currentTime;
        }

        // Efeito de fade no texto
        if (fadeOut) {
            alphaText -= 5;
            if (alphaText <= 0) {
                fadeOut = false;
                alphaText = 0;
            }
        }
    }

    // Função para desenhar o menu
    private void drawMenu() {
        // Minimalist light background
        background(245);

        // Title text
        fill(0, alphaText);
        textFont(createFont("SansSerif", 36));
        text("Escolha uma aplicação:", (float) width / 2, (float) height / 4);

        // Buttons with ample spacing
        textSize(24);
        drawButton("1 - TestCA", (float) width / 2, (float) height / 2 - 80);
        drawButton("2 - TestMajorityCA", (float) width / 2, (float) height / 2 - 20);
        drawButton("3 - TestTerrainApp", (float) width / 2, (float) height / 2 + 40);
        drawButton("4 - TestPlayerBoidAPP", (float) width / 2, (float) height / 2 + 100);
        drawButton("5 - JogoIOApp", (float) width / 2, (float) height / 2 + 160);
    }

    private void drawButton(String text, float x, float y) {
        // Hover effect
        if (mouseOver(x, y, (float) 250, (float) 50)) {
            fill(180);
        } else {
            fill(220);
        }
        noStroke();
        rect(x - (float) 250 / 2, y - (float) 50 / 2, (float) 250, (float) 50, 10);

        // Button text
        fill(0);
        textAlign(CENTER, CENTER);
        text(text, x, y);
    }

    // Função que verifica se o mouse está sobre o botão
    private boolean mouseOver(float x, float y, float w, float h) {
        return mouseX > x - w / 2 && mouseX < x + w / 2 && mouseY > y - h / 2 && mouseY < y + h / 2;
    }

    @Override
    public void settings() {
        size(displayWidth - 150, displayHeight - 150);
    }

    @Override
    public void mousePressed() {
        if (menuActive) {
            // Verifica qual botão foi pressionado para selecionar a aplicação

            if (mouseOver((float) width / 2, (float) height / 2 - 50, 200, 50)) {
                app = new TestCA();
                menuActive = false;
                app.setup(this);
                fadeOut = true;
                lastUpdateTime = millis();

            }
            else if (mouseOver((float) width / 2, (float) height / 2, 200, 50)) {
                app = new TestMajorityCA();
                menuActive = false;
                app.setup(this);
                fadeOut = true;
                lastUpdateTime = millis();

            }else if (mouseOver((float) width / 2, (float) height / 2 +50, 200, 50)) {
                app = new TestTerrainApp();
                menuActive = false;
                app.setup(this);
                fadeOut = true;
                lastUpdateTime = millis();

            } else if (mouseOver((float) width / 2, (float) height / 2 + 100, 200, 50)) {
                app = new TestPlayerBoidAPP();
                menuActive = false;
                app.setup(this);
                fadeOut = true;
                lastUpdateTime = millis();
            } else if (mouseOver((float) width / 2, (float) height / 2 + 150, 200, 50)) {
                app = new jogoIOApp();
                menuActive = false;
                app.setup(this);
                fadeOut = true;
                lastUpdateTime = millis();
            }
        } else {
            app.mousePressed(this); // Chama o método mousePressed() da aplicação selecionada
        }
    }

    @Override
    public void mouseDragged() {
        if (!menuActive && app != null) {
            app.mouseDragged(this); // Chama o método mouseDragged() da aplicação selecionada
        }
    }

    @Override
    public void keyPressed() {
        if (!menuActive && app != null) {
            app.keyPressed(this); // Chama o método keyPressed() da aplicação selecionada
        }
    }
}
