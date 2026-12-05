package ca;

import processing.core.PApplet;
import Tools.SubPlot;

public class MajorityCA extends CellularAutomata {
    public MajorityCA(PApplet p, SubPlot plt, int nrows, int ncols, int nStates, int radiusNeigh) {
        super(p, plt, nrows, ncols, nStates, radiusNeigh);
    }

    protected void createCells() { // cria as celulas
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j] = new MajorityCell(this, i, j); // cria celulas de maioria
            }
        }
        setMooreNeighbours(); // atribui os vizinhos a celula
    }

    public boolean majorityRule() {  // aplica a regra da maioria de cada celula a todas as celulas do CA
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                ((MajorityCell) cells[i][j]).computeHistogram(); // computa o histograma de cada celula
            }
        }
        boolean anyChanged = false;
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                boolean changed =
                        ((MajorityCell) cells[i][j]).applyMajorityRule(); // aplica a regra da maioria
                if (changed) anyChanged = true;
            }
        }
        return anyChanged; // retorna se a celula foi alterada, se alguma celula muda significa que o ponto fixo ainda n foi atingido
    }
}