package dev.lopyluna.dndesires.register.helpers;

import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.HorizontalCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;

public class BlockTransgender {
   public static <B extends Block> NonNullUnaryOperator<BlockBuilder<B, CreateRegistrate>> block(Supplier<CTSpriteShiftEntry> ct) {
      return b -> (BlockBuilder)((BlockBuilder)((BlockBuilder)b.initialProperties(SharedProperties::stone)
               .blockstate((c, p) -> p.simpleBlock((Block)c.get()))
               .onRegister(CreateRegistrate.connectedTextures(() -> new EncasedCTBehaviour(ct.get()))))
            .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.makeCasing(block, ct.get()))))
         .item()
         .build();
   }

   public static <B extends Block> NonNullUnaryOperator<BlockBuilder<B, CreateRegistrate>> blockV2(
      Supplier<CTSpriteShiftEntry> ct, Supplier<CTSpriteShiftEntry> ct2
   ) {
      return b -> (BlockBuilder)((BlockBuilder)((BlockBuilder)b.initialProperties(SharedProperties::stone)
               .blockstate(
                  (c, p) -> p.simpleBlock(
                     (Block)c.get(), p.models().cubeColumn(c.getName(), ct.get().getOriginalResourceLocation(), ct2.get().getOriginalResourceLocation())
                  )
               )
               .onRegister(CreateRegistrate.connectedTextures(() -> new HorizontalCTBehaviour(ct.get(), ct2.get()))))
            .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.makeCasing(block, ct.get()))))
         .item()
         .build();
   }
}
