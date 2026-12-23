package hz.performance.animation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
final class BoneNamesTest {
    @Test void readOnlyPartsMatchJavaSplit() {
        for(String regex:new String[]{"(?<=\\D)(?=\\d)","-"})
            for(String key:new String[]{"AmmoType2","Scope0","Grip10","AA00B1","","FB","Ea","1","x-3","A".repeat(150)})
                for(int i=0;i<2;i++) assertArrayEquals(key.split(regex),BoneNames.split(key,regex));
    }
}
