package net.mehvahdjukaar.supplementaries.integration;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.IKeyLockable;
import net.mehvahdjukaar.supplementaries.common.items.KeyItem;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.util.ICuriosHelper;

public class CuriosCompat {
   public static void init() {
      RegHelper.register(Supplementaries.res("curio"), () -> CuriosCompat.Curio.CODEC, SlotReference.TYPE_REGISTRY_KEY);
   }

   static IKeyLockable.KeyStatus getKey(Player player, String password) {
      List<SlotResult> found = CuriosApi.getCuriosHelper().findCurios(player, i -> i.is(ModTags.KEYS) || i.getItem() instanceof KeyItem);
      if (found.isEmpty()) {
         return IKeyLockable.KeyStatus.NO_KEY;
      }

      for (SlotResult slot : found) {
         ItemStack stack = slot.stack();
         if (IKeyLockable.getKeyStatus(stack, password).isCorrect()) {
            return IKeyLockable.KeyStatus.CORRECT_KEY;
         }
      }

      return IKeyLockable.KeyStatus.INCORRECT_KEY;
   }

   static SlotReference getQuiver(Player player) {
      ICuriosHelper curiosHelper = CuriosApi.getCuriosHelper();
      List<SlotResult> found = curiosHelper.findCurios(player, i -> i.is(ModRegistry.QUIVER_ITEM.get()));
      if (!found.isEmpty()) {
         SlotContext context = found.getFirst().slotContext();
         return new CuriosCompat.Curio(context.identifier(), context.index());
      } else {
         return SlotReference.EMPTY;
      }
   }

   public record Curio(String id, int index) implements SlotReference {
      public static final StreamCodec<RegistryFriendlyByteBuf, CuriosCompat.Curio> CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, CuriosCompat.Curio::id, ByteBufCodecs.INT, CuriosCompat.Curio::index, CuriosCompat.Curio::new
      );

      @Override
      public ItemStack get(LivingEntity player) {
         ICuriosHelper curiosHelper = CuriosApi.getCuriosHelper();
         return curiosHelper.findCurio(player, this.id, this.index).<ItemStack>map(SlotResult::stack).orElse(ItemStack.EMPTY);
      }

      @Override
      public StreamCodec<? super RegistryFriendlyByteBuf, ? extends SlotReference> getCodec() {
         return CODEC;
      }
   }
}
