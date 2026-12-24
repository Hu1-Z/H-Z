package dev.fieldmed.client;

import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.plate.PlateActions;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import dev.fieldmed.Pockets;
import net.minecraft.world.item.ItemStack;

/** Delegate to existing Fracture Point actions; never synthesize plate or goggle items. */
final class TacticalGear {
    private TacticalGear(){}
    static ItemStack plate(ItemStack armor,boolean front){
        return Pockets.FP?Bridge.plate(armor,front):ItemStack.EMPTY;
    }
    static ItemStack goggles(ItemStack helmet){return Pockets.FP?Bridge.goggles(helmet):ItemStack.EMPTY;}
    static boolean visor(ItemStack helmet){return Pockets.FP&&Bridge.visor(helmet);}
    static void removePlate(boolean front){if(Pockets.FP)Bridge.removePlate(front);}
    static void toggleVision(){if(Pockets.FP)Bridge.toggleVision();}
    static void toggleVisor(){if(Pockets.FP)Bridge.toggleVisor();}
    private static final class Bridge{
        static ItemStack plate(ItemStack armor,boolean front){
            if(!PlateCarrier.isCarrier(armor))return ItemStack.EMPTY;
            var data=PlateCarrier.get(armor,front?PlateCarrier.Side.FRONT:PlateCarrier.Side.BACK);
            return data==null?ItemStack.EMPTY:PlateActions.stackFor(data);
        }
        static ItemStack goggles(ItemStack helmet){return GoggleMount.canMount(helmet)?GoggleMount.goggles(helmet):ItemStack.EMPTY;}
        static boolean visor(ItemStack helmet){return Visor.toggle(helmet)!=null;}
        static void removePlate(boolean front){FPNetwork.sendToServer(new FPNetwork.RemovePlate(front?PlateCarrier.Side.FRONT:PlateCarrier.Side.BACK));}
        static void toggleVision(){VisionClient.toggle();}
        static void toggleVisor(){FPNetwork.sendToServer(new FPNetwork.ToggleVisor());}
    }
}
