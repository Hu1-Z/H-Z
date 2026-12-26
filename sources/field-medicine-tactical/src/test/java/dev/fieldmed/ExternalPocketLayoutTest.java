package dev.fieldmed;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
class ExternalPocketLayoutTest {
    @Test void allTwentySevenUniqueAndInPanel(){
        var cells=new HashSet<String>();
        for(int i=9;i<36;i++){
            int x=ExternalPocketLayout.x(i),y=ExternalPocketLayout.y(i);
            assertTrue(cells.add(x+":"+y));
            assertTrue(x-1>=ExternalPocketLayout.RIGHT_X);
            assertTrue(x+17<ExternalPocketLayout.WIDTH);
            assertTrue(y+17<ExternalPocketLayout.HEIGHT);
            for(int j=9;j<i;j++)
                assertTrue(Math.abs(x-ExternalPocketLayout.x(j))>=18||Math.abs(y-ExternalPocketLayout.y(j))>=18);
        }
        assertEquals(27,cells.size());
        assertEquals(29,ExternalPocketLayout.y(27));
        assertEquals(86,ExternalPocketLayout.y(18));
        assertEquals(143,ExternalPocketLayout.y(9));
        assertFalse(ExternalPocketLayout.isPocketIndex(8));
        assertFalse(ExternalPocketLayout.isPocketIndex(36));
    }
    @Test void onlyRealWornGroupsAreAvailableInFieldKit(){
        for(int mask=0;mask<8;mask++){
            int state=ExternalPocketLayout.READY|ExternalPocketLayout.RESTRICTED|mask;
            for(int g=0;g<3;g++)
                assertEquals((mask&(1<<g))!=0,ExternalPocketLayout.available(state,g));
        }
        for(int g=0;g<3;g++){
            assertFalse(ExternalPocketLayout.available(0,g));
            assertTrue(ExternalPocketLayout.available(ExternalPocketLayout.READY,g));
        }
    }
}
