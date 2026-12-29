package hz.performance.profile;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPointForge;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

@ConfigEntryPointForge("hz_performance")
public final class SodiumProfileOptions implements ConfigEntryPoint {
    @Override public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions()
            .addPage(builder.createOptionPage()
                .setName(Component.translatable("hz_performance.options.page"))
                .addOptionGroup(builder.createOptionGroup()
                    .setName(Component.translatable("hz_performance.options.group"))
                    .addOption(builder.createEnumOption(ResourceLocation.fromNamespaceAndPath("hz_performance","disable_all"),OptimizationSwitch.Choice.class)
                        .setName(Component.translatable("hz_performance.options.disable_all"))
                        .setTooltip(Component.translatable("hz_performance.options.disable_all.tooltip"))
                        .setElementNameProvider(value -> Component.translatable(value==OptimizationSwitch.Choice.YES?"hz_performance.options.disable_all.yes":"hz_performance.options.disable_all.no"))
                        .setBinding(OptimizationSwitch::set,OptimizationSwitch::get)
                        .setStorageHandler(OptimizationSwitch::save)
                        .setDefaultValue(OptimizationSwitch.Choice.NO)
                        .setEnabled(true)
                    )
                    .addOption(builder.createEnumOption(ResourceLocation.fromNamespaceAndPath("hz_performance","visual_profile"),VisualProfile.class)
                        .setName(Component.translatable("hz_performance.options.profile"))
                        .setTooltip(Component.translatable("hz_performance.options.profile.tooltip"))
                        .setElementNameProvider(value -> Component.translatable(key(value)))
                        .setBinding(ClientProfiles::set,ClientProfiles::get)
                        .setStorageHandler(ClientProfiles::save)
                        .setDefaultValue(VisualProfile.BALANCED)
                        .setEnabled(ClientProfiles.enabled())
                    )));
    }
    private static String key(VisualProfile value) {
        return "hz_performance.options.profile."+value.name().toLowerCase(Locale.ROOT);
    }
}
