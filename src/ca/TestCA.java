package ca;

import Setup.IProcessingApp;
import processing.core.PApplet;
import Tools.SubPlot;

public class TestCA implements IProcessingApp {
    private final int nrows = 15;
    private final int ncols = 20;
    private final int nStates = 4;
    private final int radiusNeigh = 2;
    private final double[] window = {0, 10, 0, 10};
    private final float[] viewport = {0.3f, 0.3f, 0.5f, 0.6f};
    private CellularAutomata ca;
    private SubPlot plt;

    @Override
    public void setup(PApplet p) {
        plt = new SubPlot(window, viewport, p.width, p.height);
        ca = new CellularAutomata(p, plt, nrows, ncols, nStates, radiusNeigh);
        ca.initRandom();
    }

    @Override
    public void draw(PApplet p, float dt) {
        ca.display(p);
    }

    @Override
    public void mousePressed(PApplet p) {
        Cell cell = ca.pixel2Cell(p.mouseX, p.mouseY);
        Cell[] neigh = cell.getNeighbours();
        for (int i = 0; i < neigh.length; i++) {
            neigh[i].setState(nStates - 1);
        }
    }

    @Override
    public void keyPressed(PApplet p) {
    }

    @Override
    public void mouseDragged(PApplet p) {
    }
}