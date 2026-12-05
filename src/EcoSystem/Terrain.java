package EcoSystem;

import Entities.Boid;
import Tools.SubPlot;
import ca.Cell;
import ca.MajorityCA;
import processing.core.PApplet;
import processing.core.PVector;

public class Terrain extends MajorityCA {
    private final double[] window = {-10, 10, -10, 10};

    public Terrain(PApplet p, SubPlot plt) {
        super(p, plt, WorldConstants.NROWS, WorldConstants.NCOLS, WorldConstants.NSTATES, 1);
    }

    @Override
    protected void createCells() {
        // quando crias as celulas inicialmente demora mais tempo para as celulas regenerarem
        int minRT = (int) (WorldConstants.REGENERATION[0] * 1000);
        int maxRT = (int) (WorldConstants.REGENERATION[1] * 1000);
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                // faz um rnd com o time to grow diferente para cada celula que vai entre o valor min e max
                int timeToGrow = minRT + (int) ((maxRT - minRT) * Math.random());
                cells[i][j] = new Patch(this, i, j, timeToGrow); //cria cada celula
            }
        }
        setMooreNeighbours(); // artribui os vizinhos de cada celula
    }


    @Override
    public void initRandom() { // metodo responsavel por atribuir estado aos patches, cada tipo de patch tem uma prob diferente
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                double rand = Math.random();
                if (rand < 0.25) { // chance de ser obstáculo
                    cells[i][j].setState(WorldConstants.PatchType.OBSTACLE.ordinal());
                } else if (rand < 0.40) { // chance de ser vazio
                    cells[i][j].setState(WorldConstants.PatchType.EMPTY.ordinal());
                } else if (rand < 0.65) { // chance de ser fértil
                    cells[i][j].setState(WorldConstants.PatchType.FERTILE.ordinal());
                }
            }
        }
    }

    public double[] getWorldCoordFromPatch(int row, int col) {  // retorna
        // Convert patch grid coordinates to world coordinates
        double[] window = plt.getWindow();
        double x = window[0] + (col + 0.5) * (window[1] - window[0]) / ncols;
        double y = window[2] + (row + 0.5) * (window[3] - window[2]) / nrows;
        return new double[]{x, y};
    }

    public void regenerate() {  // percorre todos os patches e verifica se os regenera
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                ((Patch) cells[i][j]).regenerate();
            }
        }
    }
    public PVector getObstacleRepulsion(Boid boid) {
        Patch patch = (Patch) pixel2Cell(boid.getPos().x, boid.getPos().y);  // vai buscar o patch em que o boid esta
        if (patch != null && patch.isObstacle()) {
            double[] center = getWorldCoordFromPatch(patch.getRow(), patch.getCol());

            // Calcular direção da força de repulsão
            PVector repulsion = new PVector(boid.getPos().x - (float) center[0], boid.getPos().y - (float) center[1]);

            // Calcular a distância do vetor
            float distance = repulsion.mag();

            // Para aumentar a aceleração, fazemos a força aumentar rapidamente conforme o boid se aproxima
            float strength = WorldConstants.OBSTACLE_REPULSION * (1 / Math.max(distance, 1)); // Intensidade maior à medida que se aproxima

            // Ajustar a direção da repulsão e aplicar aceleração com base na distância
            repulsion.normalize().mult(strength); // Normalizar e aplicar a aceleração proporcional

            // Aplicar aceleração no boid
            boid.accelerate(); // Acelera 20% mais rápido com a direção de repulsão

            return repulsion; // Retorna a aceleração como força de repulsão
        }
        return new PVector(); // Se não houver obstáculo, retorna um vetor nulo
    }





    public Cell pixel2Cell(float x, float y) {
        // Convert world coordinates to normalized coordinates (0 to 1)
        double[] window = plt.getWindow();

        // Fix Y coordinate mapping - flip the Y normalization
        double xNorm = (x - window[0]) / (window[1] - window[0]);
        double yNorm = 1.0 - ((y - window[2]) / (window[3] - window[2])); // Add 1.0 - to flip Y

        // Convert normalized coordinates to cell indices
        int col = (int) (xNorm * ncols);
        int row = (int) (yNorm * nrows);

        // Clamp values to valid range
        if (row >= nrows) row = nrows - 1;
        if (col >= ncols) col = ncols - 1;
        if (row < 0) row = 0;
        if (col < 0) col = 0;

        return cells[row][col];
    }

    public int[] getTerrainColors(PApplet p) { //retorna a cor de cada estado
        int[] colors = new int[WorldConstants.NSTATES]; // cria um array com o numero de estados posicoes
        for (int i = 0; i < WorldConstants.NSTATES; i++) {
            colors[i] = p.color(
                    WorldConstants.TERRAIN_COLORS[i][0],
                    WorldConstants.TERRAIN_COLORS[i][1],
                    WorldConstants.TERRAIN_COLORS[i][2]
            );
        }
        return colors;
    }
}