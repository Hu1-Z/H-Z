package dev.fieldmed.client;

import dev.fieldmed.CarriedLoad;
import dev.fieldmed.GunLoad;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid="fieldmed",value=Dist.CLIENT)
public final class LoadTooltip {
    @SubscribeEvent public static void tooltip(ItemTooltipEvent event){
        var r=CarriedLoad.rating(event.getItemStack());
        if(r==null){
            int weight=GunLoad.percent(event.getItemStack());
            if(weight>0)event.getToolTip().add(Component.literal("Оружие · нагрузка +"+weight+"%").withStyle(ChatFormatting.GOLD));
            return;
        }
        String grade=switch(r.tier()){case 1->"Лёгкая";case 2->"Средняя";default->"Тяжёлая";};
        var color=switch(r.tier()){case 1->ChatFormatting.GREEN;case 2->ChatFormatting.YELLOW;default->ChatFormatting.RED;};
        event.getToolTip().add(Component.literal(grade+" броня · нагрузка +"+r.percent()+"%").withStyle(color));
    }
}

