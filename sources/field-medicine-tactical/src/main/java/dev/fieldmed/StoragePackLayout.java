package dev.fieldmed;

/** One page of nine actual backpack cells below the largest native double chest. */
public final class StoragePackLayout {
    public static final int COUNT=9, CELL_Y=141, BUTTON_Y=127, BUTTON_H=13;
    public static final int TOGGLE=200, PREVIOUS=201, NEXT=202;
    private StoragePackLayout(){}
    public static int pages(int capacity){return Math.max(1,(Math.max(0,capacity)+COUNT-1)/COUNT);}
    public static int index(int page,int cell){return page*COUNT+cell;}
    public static int x(int cell){return 8+18*cell;}
    public static boolean button(int id){return id==TOGGLE||id==PREVIOUS||id==NEXT;}
}
