package EcoSystem;

public class WorldConstants {
    public final static double[] WINDOW = {-20, 20, -20, 20}; // Defines the boundaries of the world in terms of coordinates.

    // Define the number of rows and columns in the terrain grid.
    public final static int NROWS = 105;
    public final static int NCOLS = 140;

    // An enumeration that defines the different types of patches in the terrain (EMPTY, OBSTACLE, FERTILE, FOOD).
    public enum PatchType {
        EMPTY,      // Nothing happens
        OBSTACLE,   // Boids avoid these
        FERTILE,    // Boids grow slowly when passing
        FOOD       // Food particles spawn here
    }

    public final static int NSTATES = PatchType.values().length; // The number of different patch states, derived from the PatchType enumeration.

    // An array of RGB color values corresponding to each patch type for visualization.
    public static int[][] TERRAIN_COLORS = {
            {255, 255, 255},  // EMPTY (gray)
            {80, 80, 80},     // OBSTACLE (dark gray)
            {150, 200, 50},   // FERTILE (light green)
            {50, 150, 50}     // FOOD (darker green)
    };

    // Vision
    public static final float BASE_VISION_DISTANCE = 6.0f;
    public static final float BASE_VISION_SAFE_DISTANCE = 5f;
    public static final float[] VISION_MULTIPLIERS = {
            0.6f,   // Stage 0 - Lowest vision
            0.6f,
            0.6f,
            1.0f,
            1.0f,
            1.0f,
            1.0f,
            1.0f,
            1.0f,
            1.0f    // Stage 9 - Highest vision
    };


    // Growth
    public static final float MAX_BOID_RADIUS = 4.6f; // Boid Max growth stage
    public final static float INITIAL_BOID_RADIUS = 0.2f; // The initial radius of a boid.
    public static final float[] GROWTH_STAGES = {
            INITIAL_BOID_RADIUS,   // Stage 0 - Lowest growth stage
            0.6f,
            1.2f,
            1.6f,
            2.2f,
            2.6f,
            3.2f,
            3.6f,
            4.2f,
            MAX_BOID_RADIUS    // Stage 9 - Highest growth stage
    };

    public final static float INITIAL_BOID_MASS = 0.5f; // The initial mass of a boid.
    public final static float MAX_BOID_MASS = 5.9f; // The initial mass of a boid.
    public static final float[] MASS_STAGES = {
            INITIAL_BOID_MASS,   // Stage 0 - Lowest mass stage
            1.0f,
            1.5f,
            2.0f,
            2.5f,
            3.0f,
            3.5f,
            4.0f,
            4.5f,
            MAX_BOID_MASS    // Stage 9 - Highest mass stage
    };

    // Energy
    public static final float[] MOVEMENT_ENERGY_COST = {
            0.4f,  // Stage 0
            0.8f,  // Stage 1
            1.2f,  // Stage 2
            1.6f,  // Stage 3
            2.0f,  // Stage 4
            2.4f,  // Stage 5
            2.8f,  // Stage 6
            3.2f,  // Stage 7
            3.6f,  // Stage 8
            4.0f   // Stage 9
    };

    public static final float[] ENERGY_DECAY_RATE = {
            0.1f,  // Stage 0
            0.2f,  // Stage 1
            0.3f,  // Stage 2
            0.4f,  // Stage 3
            0.5f,  // Stage 4
            0.6f,  // Stage 5
            0.7f,  // Stage 6
            0.8f,  // Stage 7
            0.9f,  // Stage 8
            1.0f   // Stage 9
    };

    public static final float MIN_ENERGY_TO_LIVE = 0f; // Global energy constant to determine if a boid is alive
    public static final float INITIAL_BOID_ENERGY = 100f; // The initial energy of a boid.
    public static final float MAX_BOID_ENERGY = 650f;
    public static final float[] ENERGY_STAGES = {
            INITIAL_BOID_ENERGY,
            150f,
            200f,
            250f,
            300f,
            450f,
            500f,
            550f,
            600f,
            MAX_BOID_ENERGY
    };


    // Food
    public final static float[] REGENERATION = {3.f, 5.f}; // An array defining the minimum and maximum time range for patch regeneration
    public final static long EAT_COOLDOWN = 5000; // Cooldown period (in milliseconds)

    // Obstacle
    public final static float OBSTACLE_REPULSION = 2.0f; // The repulsion force applied to boids when they encounter obstacles
}