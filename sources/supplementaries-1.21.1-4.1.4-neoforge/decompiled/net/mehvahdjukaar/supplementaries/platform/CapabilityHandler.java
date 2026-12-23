package net.mehvahdjukaar.supplementaries.platform;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.block.OpenableContainerBlockTile;
import net.mehvahdjukaar.moonlight.api.platform.platform.ForgeHelperImpl;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.api.ICatchableMob;
import net.mehvahdjukaar.supplementaries.common.block.IAntiquable;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SackBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.platform.FluidHandlerItemCap;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;
import org.jetbrains.annotations.Nullable;

public class CapabilityHandler {
   public static final BlockCapability<IAntiquable, Void> ANTIQUE_TEXT_CAP = BlockCapability.createVoid(Supplementaries.res("antique_ink"), IAntiquable.class);
   public static final BlockCapability<IWashable, @Nullable Direction> WASHABLE_CAP = BlockCapability.create(
      Supplementaries.res("washable"), IWashable.class, Direction.class
   );
   public static final EntityCapability<ICatchableMob, Void> CATCHABLE_MOB = EntityCapability.createVoid(
      Supplementaries.res("antique_ink"), ICatchableMob.class
   );
   private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "supplementaries");
   private static final Supplier<AttachmentType<CapabilityHandler.AntiquableAttachment>> ANTIQUABLE_ATTACHMENT = ATTACHMENT_TYPES.register(
      "antique_ink",
      () -> AttachmentType.builder(() -> new CapabilityHandler.AntiquableAttachment(false)).serialize(CapabilityHandler.AntiquableAttachment.CODEC).build()
   );
   private static final Map<Class<?>, BaseCapability<?, ?>> TOKENS = Map.of(
      IAntiquable.class, ANTIQUE_TEXT_CAP, ICatchableMob.class, CATCHABLE_MOB, IWashable.class, WASHABLE_CAP
   );

   public static void init(IEventBus bus) {
      ATTACHMENT_TYPES.register(bus);
      bus.addListener(CapabilityHandler::register);
   }

   public static <T> BaseCapability<?, ?> getToken(Class<T> capClass) {
      return TOKENS.get(capClass);
   }

   public static void register(RegisterCapabilitiesEvent event) {
      Block[] signBlocks = BuiltInRegistries.BLOCK.stream().filter(SignBlock.class::isInstance).toArray(Block[]::new);
      if (signBlocks.length > 0) {
         event.registerBlock(
            ANTIQUE_TEXT_CAP,
            (level, pos, state, be, ctx) -> be instanceof SignBlockEntity sign ? CapabilityHandler.AntiquableAttachment.get(sign, ctx) : null,
            signBlocks
         );
      }

      event.registerEntity(ItemHandler.ENTITY, ModEntities.DISPENSER_MINECART.get(), (entity, ctx) -> new InvWrapper(entity));
      event.registerEntity(ItemHandler.ENTITY_AUTOMATION, ModEntities.DISPENSER_MINECART.get(), (entity, ctx) -> new InvWrapper(entity));

      for (BlockEntityType<? extends OpenableContainerBlockTile> type : List.of(
         ModRegistry.PRESENT_TILE.get(),
         ModRegistry.TRAPPED_PRESENT_TILE.get(),
         ModRegistry.SAFE_TILE.get(),
         ModRegistry.SACK_TILE.get(),
         ModRegistry.CANNON_TILE.get(),
         ModRegistry.LUNCH_BASKET_TILE.get()
      )) {
         event.registerBlockEntity(ItemHandler.BLOCK, type, (container, side) -> ForgeHelperImpl.makeDefaultInvHandler(container, side));
      }

      event.registerItem(FluidHandler.ITEM, (stack, ctx) -> new FluidBucketWrapper(stack), new ItemLike[]{(ItemLike)ModFluids.LUMISENE_BUCKET.get()});
      event.registerItem(
         FluidHandler.ITEM,
         (stack, ctx) -> new FluidHandlerItemCap(stack, 250, Items.GLASS_BOTTLE, ModFluids.LUMISENE_BOTTLE.get(), ModFluids.LUMISENE_FLUID.get()),
         new ItemLike[]{(ItemLike)ModFluids.LUMISENE_BOTTLE.get()}
      );
      event.registerItem(
         ItemHandler.ITEM,
         (stack, ctx) -> stack.getItem() instanceof SelectableContainerItem<?, ?> se ? new CapabilityHandler.SelectableContainerItemHandler<>(stack, se) : null,
         new ItemLike[]{(ItemLike)ModRegistry.LUNCH_BASKET_ITEM.get(), (ItemLike)ModRegistry.QUIVER_ITEM.get()}
      );
      event.registerItem(ItemHandler.ITEM, (stack, ctx) -> new ComponentItemHandler(stack, DataComponents.CONTAINER, SackBlockTile.getUnlockedSlots()) {
         public boolean isItemValid(int slot, ItemStack item) {
            return MiscUtils.isAllowedInShulker(item, null);
         }
      }, new ItemLike[]{(ItemLike)ModRegistry.SACK_ITEM.get()});
   }

   public static final class AntiquableAttachment implements IAntiquable {
      public static final Codec<CapabilityHandler.AntiquableAttachment> CODEC = Codec.BOOL.xmap(CapabilityHandler.AntiquableAttachment::new, a -> a.on);
      private boolean on;

      public AntiquableAttachment(boolean on) {
         this.on = on;
      }

      private static CapabilityHandler.AntiquableAttachment get(BlockEntity signBlockEntity, Void direction) {
         return (CapabilityHandler.AntiquableAttachment)signBlockEntity.getData(CapabilityHandler.ANTIQUABLE_ATTACHMENT);
      }

      @Override
      public boolean supplementaries$isAntique() {
         return this.on;
      }

      @Override
      public void supplementaries$setAntique(boolean hasInk) {
         this.on = hasInk;
      }
   }

   private static final class SelectableContainerItemHandler<C extends SelectableContainerContent<M>, M extends SelectableContainerContent.Mut<C>>
      implements IItemHandler {
      private final ItemStack stack;
      private final DataComponentType<C> componentType;

      SelectableContainerItemHandler(ItemStack stack, SelectableContainerItem<C, M> item) {
         this.stack = stack;
         this.componentType = item.getComponentType();
      }

      public int getSlots() {
         C c = (C)this.stack.get(this.componentType);
         return c != null ? c.getSize() : 0;
      }

      public ItemStack getStackInSlot(int slot) {
         C c = (C)this.stack.get(this.componentType);
         return c != null ? c.getStackInSlot(slot) : ItemStack.EMPTY;
      }

      public ItemStack insertItem(int slot, ItemStack item, boolean simulate) {
         C c = (C)this.stack.get(this.componentType);
         if (c == null) {
            return item;
         }

         M mutable = c.toMutable();
         ItemStack result = mutable.insertItem(slot, item, simulate);
         if (!simulate) {
            this.stack.set(this.componentType, mutable.toImmutable());
         }

         return result;
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         C c = (C)this.stack.get(this.componentType);
         if (c == null) {
            return ItemStack.EMPTY;
         }

         M mutable = c.toMutable();
         ItemStack result = mutable.extractItem(slot, amount, simulate);
         if (!simulate) {
            this.stack.set(this.componentType, mutable.toImmutable());
         }

         return result;
      }

      public int getSlotLimit(int slot) {
         C c = (C)this.stack.get(this.componentType);
         return c != null ? c.toMutable().getSlotLimit(slot) : 0;
      }

      public boolean isItemValid(int slot, ItemStack item) {
         C c = (C)this.stack.get(this.componentType);
         return c != null && c.toMutable().isItemValid(slot, item);
      }
   }
}
