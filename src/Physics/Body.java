package Physics;

import processing.core.PApplet;
import processing.core.PImage;
import processing.core.PVector;
import Tools.SubPlot;

public class Body extends Mover {
    private final boolean useImage;
    protected int color;
    protected float radius;
    protected PImage img;

    public Body(PVector pos, PVector vel, float mass, float radius, int color, PImage img) {
        super(pos, vel, mass);
        this.color = color;
        this.radius = radius;
        this.img = img;
        this.useImage = img != null;
    }

    public void display(PApplet p, SubPlot plt) {
        p.pushStyle();
        float[] pp = plt.getPixelCoord(pos.x, pos.y);
        float[] r = plt.getDimInPixel(radius, radius);

        if (useImage && img != null) {

            p.imageMode(PApplet.CENTER);
            p.image(img, pp[0], pp[1], r[0], r[0]);
        } else {

            p.noStroke();
            p.fill(color);
            p.circle(pp[0], pp[1], r[0]);
        }
        p.popStyle();
    }
}