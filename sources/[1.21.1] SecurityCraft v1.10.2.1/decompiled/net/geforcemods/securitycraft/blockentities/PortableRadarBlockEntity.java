package net.geforcemods.securitycraft.blockentities;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.PortableRadarBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.TeamUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.ArrayUtils;

public class PortableRadarBlockEntity extends CustomizableBlockEntity implements ITickingBlockEntity {
   private Option.IntOption searchRadiusOption = new Option.IntOption("searchRadius", 25, 1, 50, 1);
   private Option.IntOption searchDelayOption = new Option.IntOption("searchDelay", 4, 4, 10, 1);
   private Option.BooleanOption sendMessageOption = new Option.BooleanOption("sendMessage", true);
   private Option.BooleanOption repeatMessageOption = new Option.BooleanOption("repeatMessage", true);
   private Option.BooleanOption sendToTeamMembersOption = new Option.BooleanOption("sendToTeamMembers", true) {
      public Boolean get() {
         return (Boolean)ConfigHandler.SERVER.enableTeamOwnership.get() && (Boolean)super.get();
      }
   };
   private Option.DisabledOption disabled = new Option.DisabledOption(false);
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.RespectInvisibilityOption respectInvisibility = new Option.RespectInvisibilityOption();
   private Set<Owner> seenPlayers = new HashSet<>();
   private int ticksUntilNextSearch = this.getSearchDelay();

   public PortableRadarBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.PORTABLE_RADAR_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!(Boolean)this.disabled.get() && this.ticksUntilNextSearch-- <= 0) {
         this.ticksUntilNextSearch = this.getSearchDelay();
         AABB area = new AABB(pos).inflate(this.getSearchRadius());
         List<Player> closebyPlayers = level.getEntitiesOfClass(
            Player.class,
            area,
            e -> (!this.isOwnedBy(e) || !this.ignoresOwner())
               && (!this.isModuleEnabled(ModuleType.DENYLIST) && !this.isAllowed(e) || this.isDenied(e))
               && e.canBeSeenByAnyone()
               && !this.respectInvisibility.isConsideredInvisible(e)
         );
         if (this.isModuleEnabled(ModuleType.REDSTONE)) {
            PortableRadarBlock.togglePowerOutput(level, pos, !closebyPlayers.isEmpty());
         }

         if ((Boolean)this.sendMessageOption.get() && !closebyPlayers.isEmpty()) {
            List<Owner> closebyOwners = closebyPlayers.stream().map(Owner::new).toList();
            Component coords = Utils.getFormattedCoordinates(pos);
            Collection<ServerPlayer> messageReceivers;
            if ((Boolean)this.sendToTeamMembersOption.get()) {
               messageReceivers = TeamUtils.getOnlinePlayersFromOwner(level.getServer(), this.getOwner());
            } else {
               messageReceivers = PlayerUtils.getPlayerListFromOwner(this.getOwner());
            }

            for (Player closebyPlayer : closebyPlayers) {
               if (this.shouldSendMessage(closebyPlayer)) {
                  MutableComponent attackedName = closebyPlayer.getName().plainCopy().withStyle(ChatFormatting.ITALIC);
                  MutableComponent text;
                  if (this.hasCustomName()) {
                     text = Utils.localize(
                        "messages.securitycraft:portableRadar.withName",
                        attackedName,
                        this.getCustomName().plainCopy().withStyle(ChatFormatting.ITALIC),
                        coords
                     );
                  } else {
                     text = Utils.localize("messages.securitycraft:portableRadar.withoutName", attackedName, coords);
                  }

                  if (!messageReceivers.isEmpty()) {
                     messageReceivers.forEach(
                        player -> PlayerUtils.sendMessageToPlayer(
                           player, Utils.localize(((PortableRadarBlock)SCContent.PORTABLE_RADAR.get()).getDescriptionId()), text, ChatFormatting.BLUE
                        )
                     );
                  }
               }
            }

            this.seenPlayers.removeIf(owner -> !closebyOwners.contains(owner));
         }
      }
   }

   @Override
   public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
      super.onModuleRemoved(stack, module, toggled);
      if (module == ModuleType.REDSTONE) {
         PortableRadarBlock.togglePowerOutput(this.level, this.worldPosition, false);
      }
   }

   @Override
   public void readOptions(CompoundTag tag) {
      if (tag.contains("enabled")) {
         tag.putBoolean("disabled", !tag.getBoolean("enabled"));
      }

      for (Option<?> option : this.customOptions()) {
         option.load(tag);
      }
   }

   public boolean shouldSendMessage(Player player) {
      return this.seenPlayers.add(new Owner(player)) || (Boolean)this.repeatMessageOption.get();
   }

   public double getSearchRadius() {
      return ((Integer)this.searchRadiusOption.get()).intValue();
   }

   public int getSearchDelay() {
      return (Integer)this.searchDelayOption.get() * 20;
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.REDSTONE, ModuleType.ALLOWLIST, ModuleType.DENYLIST};
   }

   @Override
   public Option<?>[] customOptions() {
      Option<?>[] options = new Option[]{
         this.searchRadiusOption,
         this.searchDelayOption,
         this.sendMessageOption,
         this.repeatMessageOption,
         this.disabled,
         this.ignoreOwner,
         this.respectInvisibility
      };
      if ((Boolean)ConfigHandler.SERVER.enableTeamOwnership.get()) {
         options = (Option<?>[])ArrayUtils.insert(3, options, new Option[]{this.sendToTeamMembersOption});
      }

      return options;
   }
}
