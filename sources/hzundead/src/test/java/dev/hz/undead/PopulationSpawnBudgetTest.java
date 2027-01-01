package dev.hz.undead;
public final class PopulationSpawnBudgetTest {
    public static void main(String[] args){
        if(PopulationSpawnBudget.limit(70)!=105||PopulationSpawnBudget.limit(200)!=264
            ||PopulationSpawnBudget.allow(105,70)||!PopulationSpawnBudget.allow(104,70)
            ||PopulationSpawnBudget.allow(0,0))throw new AssertionError("bounded cap");
        System.out.println("Overworld regional spawn headroom bounded");
    }
}
