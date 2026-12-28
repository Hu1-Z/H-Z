package dev.hz.undead;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** The prefix is a distinct serialized component, not a string search or
 * global name mutation. Client TAB rendering keeps a mod's chosen name. */
public final class TeamPresentation {
    private static final String KEY="hzundead.team.prefix";
    private TeamPresentation(){}
    public static Component withTag(Component base,String tag){
        if(tag==null||prefix(base)!=null)return base;
        return Component.empty().append(Component.translatable(KEY,tag).withStyle(ChatFormatting.AQUA)).append(base.copy());
    }
    private static Component prefix(Component base){
        if(base==null)return null;
        if(base.getContents() instanceof TranslatableContents t&&KEY.equals(t.getKey()))return base;
        if(!base.getSiblings().isEmpty()){
            Component first=base.getSiblings().getFirst();
            if(first.getContents() instanceof TranslatableContents t&&KEY.equals(t.getKey()))return first;
        }
        return null;
    }
    public static Component preserveTabTag(Component rendered,Component serverName){
        Component tag=prefix(serverName);
        if(tag==null||prefix(rendered)!=null)return rendered;
        return Component.empty().append(tag.copy()).append(rendered.copy());
    }
}
