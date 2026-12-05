package EcoSystem;

import ca.MajorityCell;

public class Patch extends MajorityCell { // especializacao de celula de maioria
    private final int timeToGrow;
    private long eatenTime;
    private int usageCount;

    public Patch(Terrain terrain, int row, int col, int timeToGrow) {
        super(terrain, row, col);
        this.timeToGrow = timeToGrow;
        this.eatenTime = System.currentTimeMillis();
        this.usageCount = 0;
    }

    public void setFertile() { // muda o estado da celula para fertil
        state = WorldConstants.PatchType.FERTILE.ordinal();
        eatenTime = System.currentTimeMillis();
//        usageCount = 0; // Reset usage count when patch becomes fertile
    }

    public void incrementUsage() {
        usageCount++; // incrementa a contagem
        System.out.println("Patch at (" + row + ", " + col + ") usage count: " + usageCount);
        if (usageCount >= 2) { // se a "utilizacao" for >= 2 muda para o estado EMPTY
            setState(WorldConstants.PatchType.EMPTY.ordinal());
            System.out.println("Patch at (" + row + ", " + col + ") has turned EMPTY.");
            usageCount = 0; // Reset count only after turning empty
        }
    }

    public void regenerate() { // regenara a comida
        // Regenerate fertile patches to food
        if (state == WorldConstants.PatchType.FERTILE.ordinal() // verifica se o estado da celula é FERTILE
                && System.currentTimeMillis() > (eatenTime + timeToGrow)) { // verifica se o tempo de regeneracao ja passou
            state = WorldConstants.PatchType.FOOD.ordinal(); // se as condicoes se verificarem muda o estado para FOOD
        }
    }

    public boolean isObstacle() { // verifica se é um OBSTACLE
        return state == WorldConstants.PatchType.OBSTACLE.ordinal();
    }

    public boolean isFood() { // verifica se é FOOD
        return state == WorldConstants.PatchType.FOOD.ordinal();
    }

    public void setState(int newState) { // da set ao novo estado
        this.state = newState;
        if (newState != WorldConstants.PatchType.FERTILE.ordinal()) { // se nao for FERTILE reseta/comeca o usage time
            usageCount = 0; // Reset usage count if not fertile
        }
    }
}