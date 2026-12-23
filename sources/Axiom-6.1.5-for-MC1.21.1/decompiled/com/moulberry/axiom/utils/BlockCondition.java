package com.moulberry.axiom.utils;

import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.editor.BlockList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_2248;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_6885;
import org.jetbrains.annotations.Nullable;

public interface BlockCondition {
   boolean matches(class_2680 var1);

   @Nullable
   static BlockCondition fromMinecraftOrCustomTag(BlockList.MinecraftOrCustomTagSet tagSet) {
      if (tagSet == null) {
         return null;
      } else if (tagSet.minecraft() != null) {
         return tagSet.customSet() != null
            ? new BlockCondition.AnyCondition(
               List.of(new BlockCondition.MatchesTag(tagSet.minecraft()), new BlockCondition.MatchesCustomTag(tagSet.customSet()))
            )
            : new BlockCondition.MatchesTag(tagSet.minecraft());
      } else {
         return tagSet.customSet() != null ? new BlockCondition.MatchesCustomTag(tagSet.customSet()) : null;
      }
   }

   @Nullable
   static BlockCondition fromCustomBlock(CustomBlock customBlock) {
      return fromCustomBlocks(List.of(customBlock));
   }

   @Nullable
   static BlockCondition fromCustomBlocks(Collection<CustomBlock> customBlocks) {
      Set<class_2248> blocks = new HashSet<>();
      Set<class_2680> blockStates = new HashSet<>();

      for (CustomBlock fromBlock : customBlocks) {
         if (fromBlock instanceof class_2248 block) {
            blocks.add(block);
         } else {
            for (CustomBlockState possibleCustomState : fromBlock.axiom$getPossibleCustomStates()) {
               blockStates.add(possibleCustomState.getVanillaState());
            }
         }
      }

      if (!blockStates.isEmpty()) {
         for (class_2248 block : blocks) {
            blockStates.addAll(block.method_9595().method_11662());
         }

         return blockStates.size() == 1 ? new BlockCondition.SpecificState(blockStates.iterator().next()) : new BlockCondition.StateSet(blockStates);
      } else if (blocks.isEmpty()) {
         return null;
      } else {
         return blocks.size() == 1 ? new BlockCondition.AnyState(blocks.iterator().next()) : new BlockCondition.BlockSet(blocks);
      }
   }

   record AnyCondition(List<BlockCondition> conditions) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         for (BlockCondition condition : this.conditions) {
            if (condition.matches(blockState)) {
               return true;
            }
         }

         return false;
      }
   }

   record AnyState(class_2248 block) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         return blockState.method_26204() == this.block;
      }
   }

   record BlockSet(Set<class_2248> set) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         return this.set.contains(blockState.method_26204());
      }
   }

   record MatchesCustomTag(Set<class_2960> customTag) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         return this.customTag.contains(blockState.method_26204().method_40142().method_40237().method_29177());
      }
   }

   record MatchesTag(class_6885<class_2248> tag) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         return this.tag.method_40241(blockState.method_41520());
      }
   }

   record SpecificState(class_2680 blockState) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         return blockState == this.blockState;
      }
   }

   record StateSet(Set<class_2680> set) implements BlockCondition {
      @Override
      public boolean matches(class_2680 blockState) {
         return this.set.contains(blockState);
      }
   }
}
