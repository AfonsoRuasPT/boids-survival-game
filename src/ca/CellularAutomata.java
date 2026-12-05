package ca;

import processing.core.PApplet;
import Tools.SubPlot;


public class CellularAutomata {

    private final int radiusNeigh;
    public int nrows;
    public int ncols;
    public Cell[][] cells;
    protected int nStates;
    protected float cellWith, cellHeight;//pixeis
    protected float xmin, ymin;
    protected PApplet p;
    protected SubPlot plt;
    private int[] colors;

    public CellularAutomata(PApplet p, SubPlot plt, int nrows, int ncols, int nStates, int radiusNeigh) {
        this.p = p;
        this.ncols = ncols;
        this.nrows = nrows;
        this.radiusNeigh = radiusNeigh;
        this.nStates = nStates;
        this.plt = plt;
        cells = new Cell[nrows][ncols];
        colors = new int[nStates];
        float[] bb = plt.getBoundingBox();
        xmin = bb[0];
        ymin = bb[1];
        cellWith = bb[2] / ncols;
        cellHeight = bb[3] / nrows;
        createCells();
        setStateColors(p);
    }

    public int[] getStateColors() {
        return colors;
    }

    public void setStateColors(PApplet p) {
        for (int i = 0; i < nStates; i++) {
            colors[i] = p.color(p.random(255), p.random(255), p.random(255));
        }
    }

    public void setStateColors(int[] colors) {
        this.colors = colors;
    }

    protected void setMooreNeighbours() {

        int NN = (int) Math.pow(2 * radiusNeigh + 1, 2);
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                Cell[] neigh = new Cell[NN];
                int n = 0;
                for (int ii = -radiusNeigh; ii <= radiusNeigh; ii++) {
                    int row = (i + ii + nrows) % nrows;
                    for (int jj = -radiusNeigh; jj <= radiusNeigh; jj++) {
                        int col = (j + jj + ncols) % ncols;
                        neigh[n++] = cells[row][col];
                    }
                }
                cells[i][j].setNeighbours(neigh);
            }
        }

    }

    protected void createCells() {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j] = new Cell(this, i, j);
            }
        }
        setMooreNeighbours();
    }

    public void initRandom() {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j].setState((int) (nStates * Math.random()));
            }
        }
    }

    public Cell pixel2Cell(float x, float y) {

        int row = (int) ((y - ymin) / cellHeight); // subtrai a margem superior (ymin) e divide pela altura de cada célula
        int col = (int) ((x - xmin) / cellWith); // subtrai a margem esquerda (xmin) e divide pela largura de cada célula

        // verifica que o índice não ultrapassa o tamanho máximo da matriz
        if (row >= nrows) row = nrows - 1;
        if (col >= ncols) col = ncols - 1;

        // verifica que o índice seja negativo
        if (row < 0) row = 0;
        if (col < 0) col = 0;
        return cells[row][col]; // retorna a celula correspondente

    }

    public void display(PApplet p) {
        for (int i = 0; i < nrows; i++) {
            for (int j = 0; j < ncols; j++) {
                cells[i][j].display(p);
            }
        }
    }
}