package hz.performance.map;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class TopSectionTest {
    @Test void compareWithXaero() {
        Random random=new Random(21);
        for(int i=0;i<50000;i++) {
            Boolean[] air=new Boolean[random.nextInt(40)];
            for(int j=0;j<air.length;j++) air[j]=random.nextInt(5)!=0;
            int start=random.nextInt(900)-300, bottom=random.nextInt(256)-192;
            int pivot=Math.max(0,Math.min((start-bottom)>>4,air.length-1));
            int y=0;
            for(int j=pivot;j<air.length;j++) if(!air[j]) y=bottom+(j<<4)+15;
            if(y==0) for(int j=pivot-1;j>=0;j--) if(!air[j]) {y=bottom+(j<<4)+15;break;}
            assertEquals(y,TopSection.height(air,bottom,start,b->b));
        }
    }
}
