package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import java.util.Iterator;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SchematicRequirements {
   public static void register() {
      Iterator<Reference<Block>> holders = BuiltInRegistries.BLOCK.holders().iterator();

      while (holders.hasNext()) {
         Holder<Block> holder = (Holder<Block>)holders.next();
         Block block = (Block)holder.value();
         ResourceLocation key = ((ResourceKey)holder.unwrapKey().orElseThrow()).location();
         if (key.getNamespace().equals("supplementaries") && block.asItem() == Items.AIR) {
            SchematicRequirementRegistries.BLOCKS.register(block, SchematicRequirements::fromDrops);
         }
      }
   }

   private static ItemRequirement fromDrops(BlockState state, @Nullable BlockEntity be) {
      MinecraftServer server = PlatHelper.getCurrentServer();
      if (server == null) {
         return ItemRequirement.INVALID;
      }

      ServerLevel level = server.overworld();
      BlockPos pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
      Builder params = new Builder(level)
         .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
         .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
         .withOptionalParameter(LootContextParams.BLOCK_ENTITY, be);
      List<ItemStack> drops = state.getDrops(params);
      return drops.isEmpty() ? ItemRequirement.INVALID : new ItemRequirement(ItemUseType.CONSUME, drops);
   }
}
