package dev.fieldmed.mixin;

import com.google.gson.JsonElement;
import me.xjqsh.lrtactical.item.index.ConsumableIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Scope the durability override to CAR First Aid Kit only. */
@Mixin(value=ConsumableIndex.class, remap=false)
abstract class CarMedkitIndexMixin {
    @Inject(method="deserialize(Lcom/google/gson/JsonElement;Ljava/lang/String;Ljava/lang/String;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/Item;I)Lme/xjqsh/lrtactical/item/index/ConsumableIndex;", at=@At("HEAD"), require=1)
    private static void fieldmed$threeUses(JsonElement data,String name,String tooltip,ResourceLocation id,Item item,int sort,CallbackInfoReturnable<ConsumableIndex> ci){
        if(id.getNamespace().equals("lrtactical") && id.getPath().equals("carfak") && data.isJsonObject()){
            data.getAsJsonObject().addProperty("max_durability",3);
            data.getAsJsonObject().addProperty("durability_damage",1);
        }
    }
}
