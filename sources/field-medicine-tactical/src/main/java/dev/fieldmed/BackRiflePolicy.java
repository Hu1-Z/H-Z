package dev.fieldmed;

/** Two long guns are displayed when the player is using neither of their slots. */
public final class BackRiflePolicy {
    private BackRiflePolicy(){}
    public static boolean show(int selected,boolean managed,boolean alive){
        return managed&&alive&&selected>=2&&selected<9;
    }
}
