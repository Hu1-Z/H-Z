package com.railwayteam.railways.content.smokestack.block.variable;

import net.minecraft.world.level.block.state.properties.EnumProperty;

public sealed interface VariableStack permits VariableSmokeStackBlock, SmokeStackExtenderBlock {
   EnumProperty<VariableStackPart> partProperty();

   VariableStackPart defaultPart();
}
