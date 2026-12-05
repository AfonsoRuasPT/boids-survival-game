package Tools;

public class TestHistogram {
    private static final int nclasses = 5;
    private static final int nsamples = 10;

    public static void main(String[] args) {
        int[] data = new int[nsamples];
        for (int i = 0; i < nsamples; i++)
            data[i] = (int) (nclasses * Math.random());

        Histogram h = new Histogram(data, nclasses);
        int[] d = h.getDistribution();
        for (int i = 0; i < nclasses; i++)
            System.out.println(d[i]);
        System.out.println();
        System.out.println(h.getMode(0));
    }
}