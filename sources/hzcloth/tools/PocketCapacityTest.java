import dev.fieldmed.ClothPocketCapacity;
public final class PocketCapacityTest {
 public static void main(String[] args) {
  for(int a=0;a<=9;a++)for(int b=0;b<=9;b++)for(int c=0;c<=9;c++){
   int m=ClothPocketCapacity.encode(ClothPocketCapacity.encode(ClothPocketCapacity.encode(0,0,a),1,b),2,c);
   if(ClothPocketCapacity.decode(m,0)!=a||ClothPocketCapacity.decode(m,1)!=b||ClothPocketCapacity.decode(m,2)!=c||m>4095)throw new AssertionError(m);
  }
  if(ClothPocketCapacity.slots("tshirt")!=0||ClothPocketCapacity.slots("shirt")!=2||ClothPocketCapacity.slots("police_rig")!=9||ClothPocketCapacity.slots("tactical_pants")!=6)throw new AssertionError("catalog");
  System.out.println("1000 combinations of synced pocket capacities passed");
 }
}
