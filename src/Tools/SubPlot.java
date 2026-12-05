package Tools;
public class SubPlot {
    private final double mx;
    private final double bx;
    private final double my;
    private final double by;
    private double[] window;
    private float[] viewport;

    public SubPlot(double[] window, float[] viewport, float fullwidth, float fullheight) {
        this.window = window;
        this.viewport = viewport;
        mx = viewport[2] * fullwidth / (window[1] - window[0]);
        bx = viewport[0] * fullwidth;
        my = -viewport[3] * fullheight / (window[3] - window[2]);
        by = (1 - viewport[1]) * fullheight;
    }

    public float[] getPixelCoord(double x, double y) { // passamos coordenadas do WINDOW MUNDO
        float[] coord = new float[2];
        coord[0] = (float) (bx + mx * (x - window[0]));
        coord[1] = (float) (by + my * (y - window[2]));

        return coord; // retorna o array de floats, que é o x e y no VIWEPORT CANVAS
    }

    public float[] getPixelCoord(double[] xy) { // faz o mesmo que o de cima mas passamos um array de 2 doubles
        return getPixelCoord(xy[0], xy[1]);
    }

    public double[] getWorldCoord(float xx, float yy) { // passamos x y do CANVAS
        double[] coord = new double[2];
        coord[0] = window[0] + (xx - bx) / mx;
        coord[1] = window[2] + (yy - by) / my;

        return coord; // retornamos as coordenadas da WINDOW, MUNDO
    }

    public float[] getWorldCoord(float[] xy) { // msm cena que e mcima
        return getPixelCoord(xy[0], xy[1]);
    }

    public boolean isInside(float xx, float yy) { // passamos um ponto no VIWEPORT CANVAS
        double[] c = getWorldCoord(xx, yy);
        return (c[0] >= window[0] && c[0] <= window[1] && // retorna bool se estiver dentro do viewport
                c[1] >= window[2] && c[1] <= window[3]);
    }

    public boolean isInside(float[] xy) { // mesma cena que em cima
        return isInside(xy[0], xy[1]);
    }

    public float[] getBoundingBox() { // retorna as coordenadas da bounding box em px
        float[] c1 = getPixelCoord(window[0], window[2]);
        float[] c2 = getPixelCoord(window[1], window[3]);
        float[] box = {c1[0], c2[1], c2[0] - c1[0], c1[1] - c2[1]}; // canto inf esquerdo, e canto sup direito
        return box;

    }

    public float[] getBox(double cx, double cy, double dimx, double dimy) { // retangulo do VIEWPORT que corresponde ao retangulo do MUNDO
        float[] c1 = getPixelCoord(cx, cy);
        float[] c2 = getPixelCoord(cx + dimx, cy + dimy);
        float[] box = {c1[0], c2[1], c2[0] - c1[0], c1[1] - c2[1]};

        return box;
    }

    public float[] getBox(double[] b) { // msm cena mas so passa um array
        return getBox(b[0], b[1], b[2], b[3]);
    }

    public float[] getDimInPixel(double dxdy, double dxdy2) { // dimencao no MUNDO para dimencao em px
        float[] dim = new float[2];
        dim[0] = (float) (dxdy * mx);
        dim[1] = (float) (dxdy2 * -my);
        return dim;
    }

    public float[] getDimInPixel(double[] dxdy) {
        return getDimInPixel(dxdy[0], dxdy[1]);
    }

    public float[] getViewport() {
        return viewport;
    }

    public void setViewport(float[] viewport) {
        this.viewport = viewport;
    }

    public double[] getWindow() {
        return window;
    }

    public void setWindow(double[] window) {
        this.window = window;
    }


    public float[] getVectorCoord(double dx, double dy) { // recebe coord do vetor do MUNDO
        float[] v = new float[2];
        v[0] = (float) (dx * mx);
        v[1] = (float) (-dy * my);
        return v;       // retorna as coordenada do vetor no CANVAS VIEWPORT
    }

    public float[] getVectorCoord(double[] dxdy) {
        return getVectorCoord(dxdy[0], dxdy[1]);
    }
}