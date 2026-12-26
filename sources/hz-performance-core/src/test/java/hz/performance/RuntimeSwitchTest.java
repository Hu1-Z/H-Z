package hz.performance;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RuntimeSwitchTest {
 @Test void switchesBothWays(){
  boolean before=RuntimeSwitch.enabled();
  try{RuntimeSwitch.set(false);assertFalse(RuntimeSwitch.enabled());RuntimeSwitch.set(true);assertTrue(RuntimeSwitch.enabled());}
  finally{RuntimeSwitch.set(before);}
 }
}
