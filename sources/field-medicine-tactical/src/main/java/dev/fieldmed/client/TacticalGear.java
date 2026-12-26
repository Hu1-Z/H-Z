package dev.fieldmed.client;

import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.plate.PlateActions;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import dev.fieldmed.Pockets;
import dev.fieldmed.PlateStatus;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import com.raiiiden.fracturepoint.config.FPConfig;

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
    static void plateIndicators(GuiGraphics g,ItemStack armor,int x,int y,int w,int h,int gap){
        if(!Pockets.FP)return;
        var status=FieldMedicineClient.condition();
        TacticalUi.plateGauge(g,x,y,w,h,PlateStatus.resolve(status,armor,true),"F");
        TacticalUi.plateGauge(g,x+w+gap,y,w,h,PlateStatus.resolve(status,armor,false),"B");
    }
    static void plateHud(GuiGraphics g,Player player){
        if(!Pockets.FP||player==null||player.isSpectator()||!Bridge.hudEnabled())return;
        int offhand=player.getOffhandItem().isEmpty()?0:30;
        int x=Math.max(2,g.guiWidth()/2-91-offhand-34),y=g.guiHeight()-20;
        // Isolate from the preceding textured vitals and FP hit-feedback state.
        g.flush();
        g.pose().pushPose();
        try{
            g.pose().translate(0,0,400);
            RenderSystem.colorMask(true,true,true,true);
            RenderSystem.setShaderColor(1f,1f,1f,1f);
            g.setColor(1f,1f,1f,1f);
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            plateIndicators(g,player.getItemBySlot(EquipmentSlot.CHEST),x,y,13,18,3);
            g.flush();
        }finally{g.pose().popPose();}
    }
    private static final class Bridge{
        static boolean hudEnabled(){return FPConfig.PLATE_HUD.get();}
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
