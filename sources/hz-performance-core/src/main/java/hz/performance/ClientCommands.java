package hz.performance;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import hz.performance.animation.SquadPrecompute;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid="hz_performance",value=Dist.CLIENT)
public final class ClientCommands {
    @SubscribeEvent public static void register(RegisterClientCommandsEvent event){
        event.getDispatcher().register(Commands.literal("hzperf")
            .then(Commands.literal("on").executes(c->change(c.getSource(),true)))
            .then(Commands.literal("off").executes(c->change(c.getSource(),false)))
            .then(Commands.literal("status").executes(c->status(c.getSource())))
            .executes(c->status(c.getSource())));
    }
    private static int change(CommandSourceStack source,boolean enabled){
        RuntimeSwitch.set(enabled);
        if(!enabled)SquadPrecompute.stopPending();
        return status(source);
    }
    private static int status(CommandSourceStack source){
        source.sendSuccess(()->Component.literal("H-Z Performance: "+(RuntimeSwitch.enabled()?"ON":"OFF")+" (client; startup feature flags preserved)"),false);
        return 1;
    }
}
