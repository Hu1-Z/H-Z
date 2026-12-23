package com.github.talrey.createdeco.api;

import com.github.talrey.createdeco.BlockStateGenerator;
import com.github.talrey.createdeco.blocks.FacadeBlock;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import java.util.Locale;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.SoundType;

public class Facades {
   public static BlockBuilder<FacadeBlock, ?> build(CreateRegistrate reg, String metal) {
      String regName = metal.toLowerCase(Locale.ROOT).replaceAll(" ", "_") + "_facade";
      return ((BlockBuilder)reg.block(regName, FacadeBlock::new)
            .properties(
               props -> props.strength(5.0F, 6.0F)
                  .requiresCorrectToolForDrops()
                  .sound(SoundType.NETHERITE_BLOCK)
                  .noOcclusion()
                  .isViewBlocking((a, b, c) -> false)
                  .isSuffocating((a, b, c) -> false)
            )
            .addLayer(() -> RenderType::translucent)
            .item()
            .build())
         .tag(new TagKey[]{BlockTags.MINEABLE_WITH_PICKAXE})
         .blockstate((ctx, prov) -> BlockStateGenerator.facade(reg, metal, ctx, prov))
         .lang(metal + " Facade");
   }
}
