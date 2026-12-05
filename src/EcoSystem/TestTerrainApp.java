package EcoSystem;

import Physics.Particle;
import Setup.IProcessingApp;
import ca.Cell;
import processing.core.PApplet;
import Tools.SubPlot;

import java.util.List;

public class TestTerrainApp implements IProcessingApp {
    private final float[] viewport = {0f, 0f, 1f, 1f};
    private SubPlot plt;
    private Terrain terrain;

    @Override
    public void setup(PApplet p) {
        plt = new SubPlot(WorldConstants.WINDOW, viewport, p.width, p.height);
        List<Particle> food = List.of();
        terrain = new Terrain(p, plt);
        terrain.setStateColors(getColors(p));
        terrain.initRandom();
        for (int i = 0; i < 5; i++) terrain.majorityRule();
    }

    @Override
    public void draw(PApplet p, float dt) {
        terrain.regenerate();
        terrain.display(p);
    }

    @Override
    public void mousePressed(PApplet p) {
        double[] window = WorldConstants.WINDOW;
        float worldX = (float) (window[0] + (p.mouseX / (double) p.width) * (window[1] - window[0]));
        float worldY = (float) (window[2] + ((p.height - p.mouseY) / (double) p.height) * (window[3] - window[2]));

        Cell cell = terrain.pixel2Cell(worldX, worldY);

        if (cell == null) return;

        if (cell.getState() == WorldConstants.PatchType.EMPTY.ordinal()) {
            cell.setState(WorldConstants.PatchType.FERTILE.ordinal());
        } else if (cell.getState() == WorldConstants.PatchType.FERTILE.ordinal()) {
            cell.setState(WorldConstants.PatchType.FOOD.ordinal());
        } else if (cell.getState() == WorldConstants.PatchType.FOOD.ordinal()) {
            cell.setState(WorldConstants.PatchType.OBSTACLE.ordinal());
        } else if (cell.getState() == WorldConstants.PatchType.OBSTACLE.ordinal()) {
            cell.setState(WorldConstants.PatchType.EMPTY.ordinal());
        }
    }


    @Override
    public void keyPressed(PApplet p) {

    }

    @Override
    public void mouseDragged(PApplet p) {

    }

    private int[] getColors(PApplet p) {
        int[] colors = new int[WorldConstants.NSTATES];
        for (int i = 0; i < WorldConstants.NSTATES; i++)
            colors[i] = p.color(
                    WorldConstants.TERRAIN_COLORS[i][0],
                    WorldConstants.TERRAIN_COLORS[i][1],
                    WorldConstants.TERRAIN_COLORS[i][2]);
        return colors;
    }
}