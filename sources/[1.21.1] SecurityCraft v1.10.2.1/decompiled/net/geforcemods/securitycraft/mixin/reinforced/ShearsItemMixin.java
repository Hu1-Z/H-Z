package net.geforcemods.securitycraft.mixin.reinforced;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.geforcemods.securitycraft.SCTags;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.component.Tool.Rule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShearsItem.class)
public class ShearsItemMixin {
   @WrapOperation(
      method = "createToolProperties",
      at = @At(value = "INVOKE", target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;")
   )
   private static List securitycraft$addReinforcedCobwebToShearsProperties(
      Object minesAndDropsCobweb, Object overrideLeavesSpeed, Object overrideWoolSpeed, Object overrideVineAndGlowLichenSpeed, Operation<List> original
   ) {
      List list = new ArrayList();
      list.add(Rule.minesAndDrops(SCTags.Blocks.REINFORCED_COBWEB, 15.0F));
      list.addAll((Collection)original.call(new Object[]{minesAndDropsCobweb, overrideLeavesSpeed, overrideWoolSpeed, overrideVineAndGlowLichenSpeed}));
      return list;
   }
}
