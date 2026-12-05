package ca;

import Tools.Histogram;

public class MajorityCell extends Cell {
    private Histogram hist;

    public MajorityCell(CellularAutomata ca, int row, int col) {
        super(ca, row, col);
    }

    public void computeHistogram() {    // faz o histograma da celula
        Cell[] neighbors = getNeighbours(); // calcula a vizinhanca
        // cria e preenche um data, array com os estados de todas as celulas da vizinhanca
        int[] data = new int[neighbors.length];
        for (int i = 0; i < neighbors.length; i++)
            data[i] = neighbors[i].getState();
        hist = new Histogram(data, ca.nStates); // cria o histograma

    }

    public boolean applyMajorityRule() { // aplica a regra da maioria
        int mode = hist.getMode(0);    // calcula a moda do histograma da celula
        boolean changed = false;
        if (getState() != mode) { // verifica se o estado atual é diferente do estado da celula
            setState(mode); // se for altera o estado
            changed = true;
        }
        return changed; // retorna o booleano que indica se o estado da celula foi alterado ou ao
    }

}