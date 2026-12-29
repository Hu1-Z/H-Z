package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StoragePackLayoutTest {
    @Test void visiblePageFitsBelowDoubleChestAndAboveHotbar(){
        assertTrue(StoragePackLayout.BUTTON_Y>=18+5*18+18);
        assertTrue(StoragePackLayout.BUTTON_Y+StoragePackLayout.BUTTON_H<=StoragePackLayout.CELL_Y);
        assertTrue(StoragePackLayout.CELL_Y+18<ExternalPocketLayout.HOTBAR_Y-12);
        assertTrue(StoragePackLayout.x(8)+17<ExternalPocketLayout.LEFT_WIDTH);
    }
    @Test void pageMappingPreservesEveryIndex(){
        for(int capacity:new int[]{1,9,10,27,54,108}){
            int pages=StoragePackLayout.pages(capacity);
            assertTrue(pages*9>=capacity);
            assertTrue((pages-1)*9<capacity);
            for(int i=0;i<capacity;i++)assertEquals(i,StoragePackLayout.index(i/9,i%9));
        }
    }
}
