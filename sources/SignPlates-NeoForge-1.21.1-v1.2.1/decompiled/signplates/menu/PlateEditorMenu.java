package signplates.menu;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import signplates.PlateAppearance;
import signplates.PlateLayers;
import signplates.PlateStyle;
import signplates.PlateTint;
import signplates.VisualCost;
import signplates.block.PlateBlock;
import signplates.block.PlateBlockEntity;

public final class PlateEditorMenu extends AbstractContainerMenu {
   public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, "sign_plates");
   public static final DeferredHolder<MenuType<?>, MenuType<PlateEditorMenu>> TYPE = REGISTRY.register(
      "plate_editor_v4", () -> IMenuTypeExtension.create(PlateEditorMenu::new)
   );
   private final SimpleContainerData data = new SimpleContainerData(6);
   private final Player owner;
   private final Level level;
   private final BlockPos pos;
   private final Direction hitFace;
   private final int initialSymbol;
   private final int initialMaterial;
   private BlockState expectedState;
   private PlateBlockEntity expectedEntity;
   private long expectedRevision;

   public PlateEditorMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
      super((MenuType)TYPE.get(), id);
      this.owner = inventory.player;
      this.level = this.owner.level();
      this.pos = buffer.readBlockPos();
      this.hitFace = Direction.UP;
      int symbol = buffer.readVarInt();
      int frame = buffer.readVarInt();
      int background = buffer.readVarInt();
      int tint = buffer.readVarInt();
      PlateAppearance a = new PlateAppearance(
         symbol, frame, background, PlateTint.values()[Math.max(0, Math.min(tint, PlateTint.values().length - 1))], buffer.readBoolean(), buffer.readVarInt()
      );
      this.initialSymbol = a.symbol();
      this.initialMaterial = a.frame();
      this.syncAppearance(a);
      this.addInventorySyncSlots(inventory);
      this.addDataSlots(this.data);
   }

   private PlateEditorMenu(int id, Inventory inventory, BlockPos pos, Direction face) {
      super((MenuType)TYPE.get(), id);
      this.owner = inventory.player;
      this.level = this.owner.level();
      this.pos = pos.immutable();
      this.hitFace = face;
      this.expectedState = this.level.getBlockState(pos);
      this.expectedEntity = (PlateBlockEntity)this.level.getBlockEntity(pos);
      this.expectedRevision = this.expectedEntity.revision();
      PlateAppearance a = this.expectedEntity.appearance();
      this.initialSymbol = a.symbol();
      this.initialMaterial = a.frame();
      this.syncAppearance(a);
      this.addInventorySyncSlots(inventory);
      this.addDataSlots(this.data);
   }

   public static void openBlock(ServerPlayer player, BlockPos pos, Direction face) {
      if (player.mayBuild()
         && !player.isSpectator()
         && player.level().mayInteract(player, pos)
         && player.level().getBlockEntity(pos) instanceof PlateBlockEntity plate
         && !(Boolean)player.level().getBlockState(pos).getValue(PlateBlock.WAXED)) {
         player.openMenu(
            new SimpleMenuProvider((id, inv, p) -> new PlateEditorMenu(id, inv, pos, face), Component.translatable("screen.sign_plates.editor")), b -> {
               b.writeBlockPos(pos);
               PlateAppearance.STREAM_CODEC.encode(b, plate.appearance());
            }
         );
      }
   }

   public int initialSymbol() {
      return this.initialSymbol;
   }

   public int initialMaterial() {
      return this.initialMaterial;
   }

   public int symbol() {
      return this.data.get(0);
   }

   public int material() {
      return this.data.get(1);
   }

   public int background() {
      return this.data.get(4);
   }

   public PlateTint tint() {
      return PlateTint.values()[Math.max(0, Math.min(this.data.get(2), PlateTint.values().length - 1))];
   }

   public boolean glow() {
      return this.data.get(3) != 0;
   }

   public int light() {
      return this.data.get(5);
   }

   public PlateAppearance appearance() {
      return new PlateAppearance(this.symbol(), this.material(), this.background(), this.tint(), this.glow(), this.light());
   }

   private void syncAppearance(PlateAppearance a) {
      this.data.set(0, a.symbol());
      this.data.set(1, a.frame());
      this.data.set(2, a.tint().ordinal());
      this.data.set(3, a.glow() ? 1 : 0);
      this.data.set(4, a.background());
      this.data.set(5, a.light());
   }

   public int count(Item item) {
      return PlateStyle.count(this.owner, item);
   }

   public int dyeCount(PlateTint tint) {
      return this.count(PlateStyle.dye(tint));
   }

   public int glowCount() {
      return this.count(Items.GLOW_INK_SAC);
   }

   private void addInventorySyncSlots(Inventory inventory) {
      for (int i = 0; i < inventory.getContainerSize(); i++) {
         this.addSlot(new Slot(inventory, i, -1000, -1000) {
            public boolean isActive() {
               return false;
            }

            public boolean mayPlace(ItemStack stack) {
               return false;
            }

            public boolean mayPickup(Player player) {
               return false;
            }
         });
      }
   }

   public void clicked(int slot, int button, ClickType type, Player player) {
   }

   public boolean clickMenuButton(Player player, int button) {
      return false;
   }

   public ItemStack quickMoveStack(Player player, int slot) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return this.level.isClientSide()
         ? true
         : player == this.owner
            && player.level() == this.level
            && player.isAlive()
            && !player.isSpectator()
            && player.mayBuild()
            && this.level.hasChunkAt(this.pos)
            && !(Boolean)this.level.getBlockState(this.pos).getValue(PlateBlock.WAXED)
            && this.level.getBlockState(this.pos) == this.expectedState
            && this.level.getBlockEntity(this.pos) == this.expectedEntity
            && this.expectedEntity.revision() == this.expectedRevision
            && this.level.mayInteract(player, this.pos)
            && player.distanceToSqr(Vec3.atCenterOf(this.pos)) <= 64.0;
   }

   private boolean affordable(Player player, List<VisualCost.Material> costs) {
      return player.getAbilities().instabuild || costs.stream().allMatch(c -> this.count(c.item()) >= c.amount());
   }

   public boolean applyVisuals(Player player, PlateAppearance next) {
      if (player instanceof ServerPlayer server && player.containerMenu == this && this.stillValid(player)) {
         PlateAppearance current = this.expectedEntity.appearance();
         if (current.equals(next)) {
            return true;
         }

         if (next.light() != current.light() && !PlateAppearance.isLightOption(next.light())) {
            return false;
         }

         if (next.tint() != current.tint() && next.tint() != PlateTint.NONE && PlateStyle.dye(next.tint()) == Items.AIR) {
            return false;
         }

         if (next.frame() != current.frame() && !PlateLayers.frameAvailable(next.frame())) {
            return false;
         }

         if (next.background() != current.background() && !PlateLayers.backgroundAvailable(next.background())) {
            return false;
         }

         List<VisualCost.Material> costs = VisualCost.between(current, next);
         if (!this.affordable(player, costs)) {
            return false;
         }

         RightClickBlock event = CommonHooks.onRightClickBlock(
            player, InteractionHand.MAIN_HAND, this.pos, new BlockHitResult(Vec3.atCenterOf(this.pos), this.hitFace, this.pos, false)
         );
         if (event.isCanceled() || event.getUseBlock() == TriState.FALSE) {
            player.displayClientMessage(Component.translatable("screen.sign_plates.denied"), true);
            server.closeContainer();
            return false;
         }

         if (this.stillValid(player) && this.affordable(player, costs) && this.expectedEntity.update(next)) {
            this.expectedState = this.level.getBlockState(this.pos);
            this.expectedRevision = this.expectedEntity.revision();
            if (!player.getAbilities().instabuild) {
               for (VisualCost.Material cost : costs) {
                  for (int i = 0; i < cost.amount(); i++) {
                     PlateStyle.consume(player, cost.item());
                  }
               }
            }

            this.syncAppearance(next);
            this.broadcastChanges();
            player.inventoryMenu.broadcastChanges();
            server.playNotifySound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
