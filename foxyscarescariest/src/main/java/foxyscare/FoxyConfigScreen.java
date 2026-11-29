package foxyscare;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

public class FoxyConfigScreen implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("Foxy Jumpscare"))
                    .setSavingRunnable(FoxyConfig::save);

            ConfigEntryBuilder eb = builder.entryBuilder();
            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));

            general.addEntry(eb.startBooleanToggle(Text.literal("Enabled"), FoxyConfig.enabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(v -> FoxyConfig.enabled = v)
                    .build());

            general.addEntry(eb.startLongSlider(
                            Text.literal("Chance: 1 in N per second"),
                            FoxyConfig.oneInChance, 1L, 1_000_000L)
                    .setDefaultValue(100_000L)
                    .setTooltip(Text.literal("Each second there is a 1/N chance of a scare."))
                    .setSaveConsumer(v -> FoxyConfig.oneInChance = Math.max(1, v))
                    .build());

            return builder.build();
        };
    }
}
