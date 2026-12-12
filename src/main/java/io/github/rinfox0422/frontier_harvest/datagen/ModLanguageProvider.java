package io.github.rinfox0422.frontier_harvest.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;

/**
 * Generates the language files of the mod. One instance is created per locale, so every key has to
 * be added once per language.
 *
 * <p>During development both {@code en_us} and {@code zh_cn} are generated so new content always has
 * a name. When the mod is content complete, the files can be moved to
 * {@code src/main/resources} and this provider removed if the wording should be hand maintained.</p>
 */
public class ModLanguageProvider extends LanguageProvider {
    private final String locale;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, FrontierHarvest.MODID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        boolean chinese = "zh_cn".equals(locale);

        add("itemGroup." + FrontierHarvest.MODID, chinese ? "机械动力：边疆丰收" : "Create: Frontier Harvest");

        add("block." + FrontierHarvest.MODID + ".canola_crop", chinese ? "油菜" : "Canola");
        add("block." + FrontierHarvest.MODID + ".wild_canola", chinese ? "野生油菜" : "Wild Canola");
        add("block." + FrontierHarvest.MODID + ".budding_grape", chinese ? "葡萄幼苗" : "Budding Grape");
        add("block." + FrontierHarvest.MODID + ".grape_crop", chinese ? "葡萄" : "Grape");
        add("block." + FrontierHarvest.MODID + ".grape_vine", chinese ? "葡萄藤" : "Grape Vine");

        add("item." + FrontierHarvest.MODID + ".canola_seeds", chinese ? "油菜种子" : "Canola Seeds");
        add("item." + FrontierHarvest.MODID + ".canola", chinese ? "油菜籽" : "Canola");
        add("item." + FrontierHarvest.MODID + ".canola_oil", chinese ? "菜籽油" : "Canola Oil");
        add("item." + FrontierHarvest.MODID + ".grape_seeds", chinese ? "葡萄种子" : "Grape Seeds");
        add("item." + FrontierHarvest.MODID + ".grape", chinese ? "葡萄" : "Grape");
    }
}
