package noppes.npcs.items;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleCompanion;
import noppes.npcs.roles.RoleFollower;

public class ItemSoulstoneFilled extends Item {
   public ItemSoulstoneFilled() {
      super(new Properties().stacksTo(1));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag tooltipFlag) {
      if (!stack.has(ItemDataComponents.SOULSTONE_DATA)) {
         list.add(Component.literal(ChatFormatting.RED + "Error"));
      } else {
         CompoundTag compound = ((CustomData)stack.get(ItemDataComponents.SOULSTONE_DATA)).getUnsafe();
         if (compound != null && compound.contains("Entity", 10)) {
            Component name = Component.translatable(compound.getString("Name"));
            if (compound.contains("DisplayName")) {
               name = Component.translatable(compound.getString("DisplayName")).append(" (").append(name).append(")");
            }

            list.add(Component.literal(ChatFormatting.BLUE + "").append(name));
            if (compound.contains("ExtraText")) {
               MutableComponent text = Component.literal("");
               String[] split = compound.getString("ExtraText").split(",");

               for (String s : split) {
                  text.append(Component.translatable(s));
               }

               list.add(text);
            }
         } else {
            list.add(Component.literal(ChatFormatting.RED + "Error"));
         }
      }
   }

   public InteractionResult useOn(UseOnContext context) {
      if (context.getLevel().isClientSide) {
         return InteractionResult.SUCCESS;
      }

      ItemStack stack = context.getItemInHand();
      if (Spawn(context.getPlayer(), stack, context.getLevel(), context.getClickedPos()) == null) {
         return InteractionResult.FAIL;
      }

      if (!context.getPlayer().getAbilities().instabuild) {
         stack.split(1);
      }

      return InteractionResult.SUCCESS;
   }

   public static Entity Spawn(Player player, ItemStack stack, Level level, BlockPos pos) {
      if (level.isClientSide) {
         return null;
      }

      if (stack.has(ItemDataComponents.SOULSTONE_DATA) && ((CustomData)stack.get(ItemDataComponents.SOULSTONE_DATA)).getUnsafe().contains("Entity", 10)) {
         CompoundTag compound = ((CustomData)stack.get(ItemDataComponents.SOULSTONE_DATA)).getUnsafe().getCompound("Entity");
         Entity entity = (Entity)EntityType.create(compound, level).orElse(null);
         if (entity == null) {
            return null;
         }

         entity.setPos(pos.getX() + 0.5, pos.getY() + 1 + 0.2F, pos.getZ() + 0.5);
         if (entity instanceof EntityNPCInterface npc) {
            npc.ais.setStartPos(pos);
            npc.setHealth(npc.getMaxHealth());
            npc.setPos(pos.getX() + 0.5F, npc.getStartYPos(), pos.getZ() + 0.5F);
            if (npc.role.getType() == 6 && player != null) {
               PlayerData data = PlayerData.get(player);
               if (data.hasCompanion()) {
                  return null;
               }

               ((RoleCompanion)npc.role).setOwner(player);
               data.setCompanion(npc);
            }

            if (npc.role.getType() == 2 && player != null) {
               ((RoleFollower)npc.role).setOwner(player);
            }
         }

         if (!level.addFreshEntity(entity)) {
            player.sendSystemMessage(Component.translatable("error.failedToSpawn"));
            return null;
         } else {
            return entity;
         }
      } else {
         return null;
      }
   }
}
