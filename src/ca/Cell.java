package ca;

import processing.core.PApplet;

public class  Cell {

    protected CellularAutomata ca;
    protected int row, col;
    protected int state;
    protected Cell[] neighbours;


    public Cell(CellularAutomata ca, int row, int col) {
        this.ca = ca;
        this.row = row;
        this.col = col;
        state = 0;
        this.neighbours = null;
    }


    public CellularAutomata getCa() {
        return ca;
    }

    public void setCa(CellularAutomata ca) {
        this.ca = ca;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public Cell[] getNeighbours() {
        return neighbours;
    }

    public void setNeighbours(Cell[] neighbours) {
        this.neighbours = neighbours;
    }

    public void display(PApplet p) {
        p.pushStyle();
        p.noStroke();
        p.fill(ca.getStateColors()[state]);
        p.rect(ca.xmin + col * ca.cellWith, ca.ymin + row * ca.cellHeight, ca.cellWith, ca.cellHeight);
        p.popStyle();
    }
}