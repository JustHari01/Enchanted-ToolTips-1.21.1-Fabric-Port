package net.kyrptonaught.enchantedtooltips;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.kyrptonaught.enchantedtooltips.config.ConfigOptions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.config.Registry;

import java.util.HashMap;
import java.util.List;

public class EnchantToolTipHelper {
    private static final HashMap<String, String> modCache = new HashMap<>();

    static {
        modCache.put("biom4st3rmoenchantments", "Mo' Enchantments");
    }

    public static boolean expanded() {
        return EnchantedToolTipMod.getConfig().alwaysShowEnchantInfo ||
                (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().currentScreen != null
                && net.minecraft.client.gui.screen.Screen.hasShiftDown());
    }

    public static void prompt(java.util.function.Consumer<Text> out) {
        if (EnchantedToolTipMod.getConfig().displayPressForInfo)
            out.accept(Text.literal(I18n.translate("enchantedtooltip.presssneak")
                    .replace("KEY", I18n.translate("enchantedtooltip.KEY"))));
    }

    public static void describe(java.util.function.Consumer<Text> list,
            net.minecraft.registry.entry.RegistryEntry<Enchantment> entry, int level, boolean isBook) {
            ConfigOptions options = EnchantedToolTipMod.getConfig();
            Enchantment enchant = entry.value();
            var key = entry.getKey();
            if (key.isEmpty()) {
                list.accept(Enchantment.getName(entry, level));
                if (options.displayMissingEnchant) list.accept(Text.translatable("enchantedtooltip.enchant.removed"));
                return;
            }
            Identifier enchantID = key.get().getValue();
            String descKey = enchantID.toTranslationKey("enchantment") + ".desc";
            MutableText lvl = Text.translatable("enchantment.level." + level);
            MutableText name = enchant.description().copy();
            MutableText title = name.formatted(entry.isIn(net.minecraft.registry.tag.EnchantmentTags.CURSE)
                    ? Formatting.RED : Formatting.DARK_GREEN);
            if (options.combineLvlMaxLvl) {
                Text maxLvl = Text.translatable("enchantment.level." + enchant.getMaxLevel());
                lvl.append(Text.literal("/")).append(maxLvl);
            }
            if (level > 1 || !options.hideLvlI)
                name.append(" ").append(lvl);
            list.accept(title);
            //desc
            if (options.displayDescription && (I18n.hasTranslation(descKey) || EnchantedToolTipMod.getCustomEnchantsNames().containsKey(descKey) || options.displayMissingEnchant)) {
                list.accept(Text.literal(" ").append(getEnchantDesc(descKey)).formatted(Formatting.WHITE));
            }
            //Level
            if (options.displayMaxLvl && !options.combineLvlMaxLvl) {
                Text maxLvl = Text.translatable("enchantment.level." + enchant.getMaxLevel());
                list.accept(Text.translatable("enchantedtooltip.enchant.maxLevel").append(maxLvl).formatted(Formatting.WHITE));
            }
            //applies to
            if (options.displayAppliesTo && (!options.appliesToBookOnly || isBook)) {
                var items = enchant.definition().supportedItems();
                String target = items.getTagKey().map(t -> t.id().getPath().replace("enchantable/", "")
                        .replace('_', ' ')).orElseGet(() -> items.stream().limit(4)
                        .map(item -> item.value().getName().getString()).collect(java.util.stream.Collectors.joining(", "))
                        + (items.size() > 4 ? "..." : ""));
                list.accept(Text.translatable("enchantedtooltip.enchant.applicableTo")
                        .append(Text.literal(StringUtils.capitalize(target))).formatted(Formatting.WHITE));
            }
            //from
            if (options.displayModFrom) {
                String mod = getFromMod(enchantID.getNamespace());
                list.accept(Text.translatable("enchantedtooltip.enchant.from").formatted(Formatting.WHITE).append(Text.literal(mod).formatted(Formatting.BLUE)));
            }
    }

    private static String getFromMod(String id) {
        if (!modCache.containsKey(id)) {
            modCache.put(id, StringUtils.capitalize(FabricLoader.getInstance().getModContainer(id).map(ModContainer::getMetadata).map(ModMetadata::getName).orElse(id)));
        }
        return modCache.get(id);
    }

    private static Text getEnchantDesc(String enchantId) {
        if (EnchantedToolTipMod.getCustomEnchantsNames().containsKey(enchantId) && !EnchantedToolTipMod.getCustomEnchantsNames().get(enchantId).equals(""))
            return Text.literal(EnchantedToolTipMod.getCustomEnchantsNames().get(enchantId));
        return Text.translatable(enchantId);
    }
}
