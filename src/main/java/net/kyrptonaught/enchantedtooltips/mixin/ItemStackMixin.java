package net.kyrptonaught.enchantedtooltips.mixin;

import net.kyrptonaught.enchantedtooltips.*;
import net.minecraft.component.*;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.Comparator;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method="appendTooltip", at=@At("HEAD"), cancellable=true)
    private void ett$append(ComponentType<?> type, Item.TooltipContext ctx, Consumer<Text> out,
                            TooltipType flags, CallbackInfo ci) {
        boolean book = type == DataComponentTypes.STORED_ENCHANTMENTS;
        if (!book && type != DataComponentTypes.ENCHANTMENTS) return;
        var options = EnchantedToolTipMod.getConfig();
        if (options == null || !(book ? options.enableForBooks : options.enableForItems)) return;
        if (!(((ItemStack)(Object)this).get(type) instanceof ItemEnchantmentsComponent data)
                || data.isEmpty() || !((VisibilityAccessor)(Object)data).ett$visible()) return;
        boolean detailed = EnchantToolTipHelper.expanded();
        if (!detailed && !options.sortEnchantInfo) {
            data.appendTooltip(ctx, out, flags);
        } else {
            var entries = new ArrayList<>(data.getEnchantments());
            if (options.sortEnchantInfo)
                entries.sort(Comparator.comparing(e -> e.value().description().getString(), String.CASE_INSENSITIVE_ORDER));
            for (var entry : entries) {
                if (detailed) EnchantToolTipHelper.describe(out, entry, data.getLevel(entry), book);
                else out.accept(net.minecraft.enchantment.Enchantment.getName(entry, data.getLevel(entry)));
            }
        }
        if (!detailed) EnchantToolTipHelper.prompt(out);
        ci.cancel();
    }
}
