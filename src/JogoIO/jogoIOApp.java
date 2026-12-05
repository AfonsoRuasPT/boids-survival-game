package JogoIO;

import Setup.IProcessingApp;
import controlP5.Button;
import controlP5.ControlP5;
import controlP5.ControllerStyle;
import processing.core.PApplet;
import processing.core.PFont;

public class jogoIOApp implements IProcessingApp {
    ControlP5 cp5;
    private jogoIO logic;

    @Override
    public void setup(PApplet p) {
        logic = new jogoIO();
        logic.setup(p);
        cp5 = new ControlP5(p);

        // Load a custom font matching the main menu
        PFont customFont = p.createFont("SansSerif", 24);

        // Add the Reset button
        Button resetButton = cp5.addButton("Reset")
                .setPosition(20, 20)
                .setSize(125, 45) // Width and height matching main menu buttons
                .setFont(customFont)
                .setLabel("Reset")
                .onClick(event -> logic.reset(p));

        // Customize button style to match the main menu
        resetButton.getCaptionLabel().setColor(p.color(0)); // Text color: black

        // Set button colors
        resetButton.setColorBackground(p.color(220)); // Normal state
        resetButton.setColorForeground(p.color(180)); // Hover state
        resetButton.setColorActive(p.color(180));    // Active state (pressed)
    }


    @Override
    public void draw(PApplet p, float dt) {
        logic.draw(p, dt);
    }

    @Override
    public void mousePressed(PApplet p) {
        logic.mousePressed(p);
    }

    @Override
    public void keyPressed(PApplet p) {
        logic.keyPressed(p);
    }

    @Override
    public void mouseDragged(PApplet p) {
        logic.mouseDragged(p);
    }
}