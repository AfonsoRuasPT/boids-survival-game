package Tools;

public class Histogram {
    int[] hist;
    int nbins;

    public Histogram(int[] data, int nbins) { // data é os estados, nBins é o numero de estados
        this.nbins = nbins;
        hist = new int[nbins]; // array que vai ter a contagem de cada tipo de estado
        for(int i = 0; i < data.length; i++) { // itera sobre todos os dados e incrementa ao respetivo estado correspondente
            hist[data[i]]++;
        }
    }

    public int[] getDistribution() {
        return hist;
    }

    public int getMode(int preference) { // retorna a moda, que é o estado com maior contador
        int maxVal = 0;
        int mode = 0;
        for (int i = 0; i < nbins; i++) {
            if (hist[i] > maxVal) {
                maxVal = hist[i];
                mode = i;
            }
        }
        if (hist[preference] == hist[mode]) // em caso de empate a "preferencia" ganha
            return preference;
        return mode;
    }

    public void display() { // display, faz print do histograma
        for (int i = 0; i < nbins; i++) {
            System.out.println(hist[i]);
        }
        System.out.println();
    }

}