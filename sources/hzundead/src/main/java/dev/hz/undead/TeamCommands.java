package dev.hz.undead;

import java.util.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

final class TeamCommands {
    private static final String ROOT="/hzteam";
    private TeamCommands(){}
    private static TeamData data(ServerPlayer p){return TeamData.get(p.serverLevel().getServer());}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static String arg(CommandContext<CommandSourceStack> c,String key){return StringArgumentType.getString(c,key);}
    private static Component title(TeamBook.Info t){return TeamPresentation.withTag(Component.literal(t.name()),t.tag());}
    private static void send(ServerPlayer p,Component text){p.sendSystemMessage(Component.empty().append(Component.literal("[HZTeam] ").withStyle(ChatFormatting.AQUA)).append(text));}
    private static void send(ServerPlayer p,String text){send(p,Component.literal(text));}
    private static MutableComponent action(String label,String cmd,ChatFormatting color){
        return Component.literal(label).withStyle(s->s.withColor(color).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,cmd)));
    }
    private static String error(TeamBook.Result r){
        return switch(r){
            case OK -> "";
            case ALREADY_MEMBER -> "Вы уже состоите в команде.";
            case NOT_MEMBER -> "Вы не состоите в команде.";
            case NOT_LEADER -> "Это действие доступно только лидеру команды.";
            case INVALID_TAG -> "Тег: 2–"+TeamConfig.tagLength()+" латинских букв или цифр.";
            case TAG_TAKEN -> "Этот тег уже занят.";
            case INVALID_NAME -> "Название: 1–"+TeamBook.MAX_NAME+" символов, буквы, цифры, пробел, _ или -.";
            case LIMIT -> "Достигнут лимит команд, участников или приглашений.";
            case ALREADY_INVITED -> "У игрока уже есть действующее приглашение.";
            case NO_INVITE -> "Нет действующего приглашения от этой команды.";
            case TARGET_MEMBER -> "Игрок уже состоит в команде.";
            case NO_PLAYER -> "Участник не найден. Укажите его игровой логин или UUID.";
            case SELF -> "Нельзя применить это действие к себе.";
            case TRANSFER_FIRST -> "Сначала передайте лидерство или распустите команду.";
        };
    }
    private static int failed(ServerPlayer p,TeamBook.Result r){send(p,Component.literal(error(r)).withStyle(ChatFormatting.RED));return 0;}
    private static void notifyMembers(ServerPlayer p,TeamBook.Info t,String message){
        if(t==null)return;MinecraftServer server=p.serverLevel().getServer();
        for(var m:t.members()){
            ServerPlayer target=server.getPlayerList().getPlayer(m.id());if(target!=null)send(target,message);
        }
    }
    private static List<UUID> ids(TeamBook.Info t){return t==null?List.of():t.members().stream().map(TeamBook.Member::id).toList();}
    private static void refresh(ServerPlayer p,Collection<UUID> ids){HZTeams.refresh(p.serverLevel().getServer(),ids);}
    private static int commit(ServerPlayer p,TeamData d,TeamBook.Result r,String message,Collection<UUID> refresh){
        if(r!=TeamBook.Result.OK)return failed(p,r);
        d.setDirty();refresh(p,refresh);send(p,message);return 1;
    }
    private static void inviteNotice(ServerPlayer p,TeamBook.Info t){
        send(p,Component.empty().append(Component.literal("Приглашение в ")).append(title(t)).append(Component.literal(" "))
            .append(action("[Принять]",ROOT+" accept "+t.id(),ChatFormatting.GREEN)).append(Component.literal(" "))
            .append(action("[Отклонить]",ROOT+" decline "+t.id(),ChatFormatting.RED)));
    }
    static void showPending(ServerPlayer p,TeamData d){for(var t:d.book.pending(p.getUUID(),now(p)))inviteNotice(p,t);}
    private static int info(ServerPlayer p,TeamData d){
        var t=d.book.info(p.getUUID());
        if(t==null){send(p,"Вы не состоите в команде. /hzteam create <тег> <название> | /hzteam invitations");return 1;}
        send(p,Component.empty().append(title(t)).append(Component.literal(" | "+t.members().size()+" участников")));
        MinecraftServer server=p.serverLevel().getServer();
        for(var m:t.members()){
            ServerPlayer online=server.getPlayerList().getPlayer(m.id());
            Component name=online==null?Component.literal(m.account()):online.getDisplayName();
            send(p,Component.empty().append(Component.literal(m.id().equals(t.leader())?"★ ":"• ").withStyle(ChatFormatting.YELLOW))
                .append(name).append(Component.literal(online==null?" (не в сети)":" (в сети)").withStyle(ChatFormatting.GRAY)));
        }
        return 1;
    }
    private static int help(ServerPlayer p){
        send(p,"Команды HZTeam:");
        for(String line:List.of(
            "create <тег> <название> — создать команду",
            "invite <игрок> — пригласить",
            "invitations — входящие приглашения",
            "accept <тег> / decline <тег> — ответить",
            "info — состав и лидер",
            "tag <тег> / rename <название> — изменить",
            "kick <логин> / transfer <логин> — исключить или передать лидерство",
            "leave — выйти",
            "disband confirm — распустить команду"))send(p,ROOT+" "+line);
        return 1;
    }
    private static final SuggestionProvider<CommandSourceStack> INVITES=(c,b)->{
        if(c.getSource().getEntity() instanceof ServerPlayer p){
            String q=b.getRemainingLowerCase();
            for(var t:data(p).book.pending(p.getUUID(),now(p)))if(t.tag().toLowerCase(Locale.ROOT).startsWith(q))b.suggest(t.tag());
        }
        return b.buildFuture();
    };
    private static final SuggestionProvider<CommandSourceStack> MEMBERS=(c,b)->{
        if(c.getSource().getEntity() instanceof ServerPlayer p){
            var t=data(p).book.info(p.getUUID());String q=b.getRemainingLowerCase();
            if(t!=null)for(var m:t.members())if(!m.id().equals(p.getUUID())&&m.account().toLowerCase(Locale.ROOT).startsWith(q))b.suggest(m.account());
        }
        return b.buildFuture();
    };
    static void register(RegisterCommandsEvent event){
        var root=Commands.literal("hzteam").requires(s->s.getEntity() instanceof ServerPlayer)
            .executes(c->{var p=c.getSource().getPlayerOrException();return info(p,data(p));});
        root.then(Commands.literal("help").executes(c->help(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("info").executes(c->{var p=c.getSource().getPlayerOrException();return info(p,data(p));}));
        root.then(Commands.literal("create").then(Commands.argument("tag",StringArgumentType.word()).then(
            Commands.argument("name",StringArgumentType.greedyString()).executes(c->{
                var p=c.getSource().getPlayerOrException();var d=data(p);
                var r=d.book.create(p.getUUID(),p.getGameProfile().getName(),arg(c,"tag"),arg(c,"name"),TeamConfig.tagLength());
                return commit(p,d,r,"Команда создана.",List.of(p.getUUID()));
            }))));
        root.then(Commands.literal("invite").then(Commands.argument("player",EntityArgument.player()).executes(c->{
            var p=c.getSource().getPlayerOrException();var other=EntityArgument.getPlayer(c,"player");var d=data(p);
            var r=d.book.invite(p.getUUID(),other.getUUID(),now(p),TeamConfig.memberLimit());
            if(r!=TeamBook.Result.OK)return failed(p,r);
            inviteNotice(other,d.book.info(p.getUUID()));send(p,"Приглашение отправлено: "+other.getGameProfile().getName()+" (действует 5 минут).");return 1;
        })));
        root.then(Commands.literal("invitations").executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);var pending=d.book.pending(p.getUUID(),now(p));
            if(pending.isEmpty())send(p,"Нет входящих приглашений.");else for(var t:pending)inviteNotice(p,t);return 1;
        }));
        root.then(Commands.literal("accept").then(Commands.argument("tag",StringArgumentType.word()).suggests(INVITES).executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);
            var r=d.book.accept(p.getUUID(),p.getGameProfile().getName(),arg(c,"tag"),now(p),TeamConfig.memberLimit());
            if(r!=TeamBook.Result.OK)return failed(p,r);
            d.setDirty();refresh(p,List.of(p.getUUID()));
            notifyMembers(p,d.book.info(p.getUUID()),p.getGameProfile().getName()+" вступил в команду.");return 1;
        })));
        root.then(Commands.literal("decline").then(Commands.argument("tag",StringArgumentType.word()).suggests(INVITES).executes(c->{
            var p=c.getSource().getPlayerOrException();var r=data(p).book.decline(p.getUUID(),arg(c,"tag"),now(p));
            if(r!=TeamBook.Result.OK)return failed(p,r);send(p,"Приглашение отклонено.");return 1;
        })));
        root.then(Commands.literal("tag").then(Commands.argument("tag",StringArgumentType.word()).executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);var r=d.book.retag(p.getUUID(),arg(c,"tag"),TeamConfig.tagLength());
            if(r!=TeamBook.Result.OK)return failed(p,r);
            var t=d.book.info(p.getUUID());d.setDirty();refresh(p,ids(t));notifyMembers(p,t,"Новый тег: "+t.tag());return 1;
        })));
        root.then(Commands.literal("rename").then(Commands.argument("name",StringArgumentType.greedyString()).executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);var r=d.book.rename(p.getUUID(),arg(c,"name"));
            if(r!=TeamBook.Result.OK)return failed(p,r);
            d.setDirty();notifyMembers(p,d.book.info(p.getUUID()),"Название команды изменено.");return 1;
        })));
        root.then(Commands.literal("kick").then(Commands.argument("player",StringArgumentType.word()).suggests(MEMBERS).executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);UUID id=d.book.memberNamed(p.getUUID(),arg(c,"player"));
            var r=d.book.kick(p.getUUID(),id);if(r!=TeamBook.Result.OK)return failed(p,r);
            d.setDirty();refresh(p,List.of(id));ServerPlayer other=p.serverLevel().getServer().getPlayerList().getPlayer(id);
            if(other!=null)send(other,"Вас исключили из команды.");
            notifyMembers(p,d.book.info(p.getUUID()),"Участник исключён: "+arg(c,"player"));return 1;
        })));
        root.then(Commands.literal("transfer").then(Commands.argument("player",StringArgumentType.word()).suggests(MEMBERS).executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);
            UUID id=d.book.memberNamed(p.getUUID(),arg(c,"player"));var r=d.book.transfer(p.getUUID(),id);
            if(r!=TeamBook.Result.OK)return failed(p,r);d.setDirty();
            notifyMembers(p,d.book.info(p.getUUID()),"Лидерство передано: "+arg(c,"player"));return 1;
        })));
        root.then(Commands.literal("leave").executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);var old=d.book.info(p.getUUID());var r=d.book.leave(p.getUUID());
            if(r!=TeamBook.Result.OK)return failed(p,r);
            d.setDirty();refresh(p,List.of(p.getUUID()));send(p,"Вы покинули команду.");
            if(old!=null)for(var m:old.members())if(!m.id().equals(p.getUUID())){
                ServerPlayer target=p.serverLevel().getServer().getPlayerList().getPlayer(m.id());
                if(target!=null)send(target,p.getGameProfile().getName()+" покинул команду.");
            }
            return 1;
        }));
        root.then(Commands.literal("disband").executes(c->{
            var p=c.getSource().getPlayerOrException();send(p,"Для подтверждения: /hzteam disband confirm");return 1;
        }).then(Commands.literal("confirm").executes(c->{
            var p=c.getSource().getPlayerOrException();var d=data(p);var old=d.book.info(p.getUUID());var r=d.book.disband(p.getUUID());
            if(r!=TeamBook.Result.OK)return failed(p,r);
            d.setDirty();refresh(p,ids(old));notifyMembers(p,old,"Команда распущена.");return 1;
        })));
        event.getDispatcher().register(root);
    }
}
