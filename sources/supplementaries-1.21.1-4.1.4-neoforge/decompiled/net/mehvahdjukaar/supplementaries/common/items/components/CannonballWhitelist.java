package net.mehvahdjukaar.supplementaries.common.items.components;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;

public final class CannonballWhitelist {
   public static final CannonballWhitelist EMPTY = new CannonballWhitelist(Set.of());
   public static final Codec<CannonballWhitelist> CODEC = BuiltInRegistries.BLOCK
      .byNameCodec()
      .listOf()
      .xmap(l -> new CannonballWhitelist(Set.copyOf(l)), c -> List.copyOf(c.blocks));
   public static final StreamCodec<RegistryFriendlyByteBuf, CannonballWhitelist> STREAM_CODEC = ByteBufCodecs.registry(Registries.BLOCK)
      .apply(ByteBufCodecs.list())
      .map(l -> new CannonballWhitelist(Set.copyOf(l)), c -> List.copyOf(c.blocks));
   private final Set<Block> blocks;

   private CannonballWhitelist(Set<Block> blocks) {
      this.blocks = blocks;
   }

   public boolean contains(Block block) {
      return this.blocks.contains(block);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         CannonballWhitelist that = (CannonballWhitelist)obj;
         return Objects.equals(this.blocks, that.blocks);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.blocks);
   }

   @Override
   public String toString() {
      return "CannonballWhitelist[blocks=" + this.blocks + "]";
   }
}
