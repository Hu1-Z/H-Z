package snownee.kiwi.customization.block.behavior;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class BlockBehaviorRegistry {
   private static final BlockBehaviorRegistry INSTANCE = new BlockBehaviorRegistry();
   private Block context;
   private final Map<Block, UseHandler> useHandlers = Maps.newIdentityHashMap();

   public static BlockBehaviorRegistry getInstance() {
      return INSTANCE;
   }

   private BlockBehaviorRegistry() {
   }

   public void addUseHandler(UseHandler handler) {
      Objects.requireNonNull(this.context, "Context not set");
      this.useHandlers.put(this.context, handler);
   }

   public void setContext(@Nullable Block block) {
      this.context = block;
   }

   public InteractionResult onUseBlock(Player entity, Level level, InteractionHand hand, BlockHitResult hitVec) {
      BlockState blockState = level.getBlockState(hitVec.getBlockPos());
      return this.useHandlers.containsKey(blockState.getBlock())
         ? this.useHandlers.get(blockState.getBlock()).use(blockState, entity, level, hand, hitVec)
         : InteractionResult.PASS;
   }
}
