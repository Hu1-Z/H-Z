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
        float front=PlateStatus.resolve(status,armor,true),back=PlateStatus.resolve(status,armor,false);
        // Keep the existing vest-cell appearance; only the permanent HUD
        // shows placeholder outlines for absent/unsupported sides.
        if(front>=0f||Bridge.carrier(armor))TacticalUi.plateGauge(g,x,y,w,h,front,"F");
        if(back>=0f||Bridge.carrier(armor))TacticalUi.plateGauge(g,x+w+gap,y,w,h,back,"B");
    }
    static void plateHud(GuiGraphics g,Player player){
        int offhand=!player.getOffhandItem().isEmpty()&&player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?30:0;
        float x=Math.max(2,g.guiWidth()/2f-91-offhand-34),y=g.guiHeight()-20;
        plateHudAt(g,player,x,y,1f);
    }
    static void plateHudInventory(GuiGraphics g,Player player,float kitScale){
        float x=g.guiWidth()/2f-(92+34)*kitScale;
        plateHudAt(g,player,Math.max(2,x),g.guiHeight()-20*kitScale,kitScale);
    }
    private static void plateHudAt(GuiGraphics g,Player player,float x,float y,float scale){
        if(!Pockets.FP||player==null||player.isSpectator())return;
        var state=FieldMedicineClient.condition();
        var armor=player.getItemBySlot(EquipmentSlot.CHEST);
        float front=PlateStatus.resolve(state,armor,true),back=PlateStatus.resolve(state,armor,false);
        // Separate state, flush between the background and the text. Do not
        // translate in Z: GUI fill uses a different render type from textures.
        g.flush();
        g.pose().pushPose();
        try{
            g.pose().translate(x,y,0);
            g.pose().scale(scale,scale,1);
            RenderSystem.colorMask(true,true,true,true);
            RenderSystem.setShaderColor(1f,1f,1f,1f);
            g.setColor(1f,1f,1f,1f);
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            TacticalUi.plateGauge(g,0,0,13,18,front,"F");
            TacticalUi.plateGauge(g,16,0,13,18,back,"B");
            g.flush();
        }finally{g.pose().popPose();}
    }
    private static final class Bridge{
        static boolean carrier(ItemStack armor){return !armor.isEmpty()&&PlateCarrier.isCarrier(armor);}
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
