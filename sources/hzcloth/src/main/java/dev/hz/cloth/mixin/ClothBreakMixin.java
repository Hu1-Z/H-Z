package dev.hz.cloth.mixin;

import com.raiiiden.fracturepoint.init.FPComponents;
import dev.hz.cloth.HZCloth;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Preserve contents of destroyed equipment. A non-breaking hit never changes stored items. */
@Mixin(ItemStack.class)
abstract class ClothBreakMixin {
    @Unique private List<ItemStack> hzcloth$contents;
    @Inject(method="hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",at=@At("HEAD"))
    private void hzcloth$before(int amount,ServerLevel level,LivingEntity wearer,Consumer<Item> onBreak,CallbackInfo ci){
        this.hzcloth$contents=null;
        ItemStack self=(ItemStack)(Object)this;
        if(!(wearer instanceof ServerPlayer)||amount<=0||HZCloth.key(self).isEmpty())return;
        ItemContainerContents pockets=self.get(DataComponents.CONTAINER),pack=self.get(FPComponents.STORAGE.get());
        if(pockets==null&&pack==null)return;
        List<ItemStack> contents=new ArrayList<>();
        if(pockets!=null)pockets.nonEmptyItemsCopy().forEach(contents::add);
        if(pack!=null&&pack!=pockets)pack.nonEmptyItemsCopy().forEach(contents::add);
        this.hzcloth$contents=contents;
    }
    @Inject(method="hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",at=@At("RETURN"))
    private void hzcloth$after(int amount,ServerLevel level,LivingEntity wearer,Consumer<Item> onBreak,CallbackInfo ci){
        List<ItemStack> contents=this.hzcloth$contents;this.hzcloth$contents=null;
        if(contents==null||!(wearer instanceof ServerPlayer player)||!((ItemStack)(Object)this).isEmpty())return;
        for(ItemStack item:contents)player.drop(item,false);
    }
}
