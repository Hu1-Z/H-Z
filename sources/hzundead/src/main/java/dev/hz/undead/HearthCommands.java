package dev.hz.undead;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

final class HearthCommands {
    static void register(RegisterCommandsEvent event){
        var root=Commands.literal("hearth");
        root.then(Commands.literal("info").executes(c->{var p=c.getSource().getPlayerOrException();target(p).showInfo(p);return 1;}));
        root.then(Commands.literal("capture").executes(c->{var p=c.getSource().getPlayerOrException();Hearths.tell(p,"Для захвата нажмите ПКМ по Очагу.");return 0;}));
        root.then(Commands.literal("cancel").executes(c->{var p=c.getSource().getPlayerOrException();Hearths.cancel(p,"Захват отменён.");Raids.cancel(p,"Взлом отменён.");return 1;}));
        root.then(Commands.literal("trust").then(Commands.argument("player",EntityArgument.player()).executes(c->{
            var p=c.getSource().getPlayerOrException();var h=owned(p);var other=EntityArgument.getPlayer(c,"player");
            Hearths.tell(p,h.trust(other.getUUID())?"Игрок добавлен в доверенные.":"Не удалось добавить игрока.");return 1;
        })));
        root.then(Commands.literal("untrust").then(Commands.argument("player",EntityArgument.player()).executes(c->{
            var p=c.getSource().getPlayerOrException();var h=owned(p);var other=EntityArgument.getPlayer(c,"player");
            Hearths.tell(p,h.untrust(other.getUUID())?"Доступ отозван.":"Игрок не был доверенным.");return 1;
        })));
        event.getDispatcher().register(root);
    }
    private static HearthEntity target(ServerPlayer p)throws CommandSyntaxException{
        var hit=p.pick(5.0,1.0F,false);
        if(Hearths.overworld(p.serverLevel()) && hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK
            && p.serverLevel().getBlockEntity(block.getBlockPos()) instanceof HearthEntity h)return h;
        throw new SimpleCommandExceptionType(Component.literal("Посмотрите на Очаг с расстояния до 5 блоков.")).create();
    }
    private static HearthEntity owned(ServerPlayer p)throws CommandSyntaxException{
        HearthEntity h=target(p);if(!h.isOwner(p))throw new SimpleCommandExceptionType(Component.literal("Только владелец управляет доступом.")).create();return h;
    }
}

