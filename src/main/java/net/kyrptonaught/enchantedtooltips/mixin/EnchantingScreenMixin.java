package net.kyrptonaught.enchantedtooltips.mixin;

import net.kyrptonaught.enchantedtooltips.EnchantToolTipHelper;
import net.kyrptonaught.enchantedtooltips.EnchantedToolTipMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.EnchantmentScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantingScreenMixin extends HandledScreen<EnchantmentScreenHandler> {
    public EnchantingScreenMixin(EnchantmentScreenHandler container_1, PlayerInventory playerInventory_1, Text text_1) {
        super(container_1, playerInventory_1, text_1);
    }

    @org.spongepowered.asm.mixin.injection.ModifyArgs(method="render", at=@At(value="INVOKE",
            target="Lnet/minecraft/client/gui/DrawContext;drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;II)V"))
    private void ett$offer(org.spongepowered.asm.mixin.injection.invoke.arg.Args args) {
        if (!EnchantedToolTipMod.getConfig().enableForEnchantTable || client.world == null) return;
        int x = args.get(2), y = args.get(3);
        for (int i = 0; i < handler.enchantmentId.length; i++) {
            int level = handler.enchantmentLevel[i];
            if (handler.enchantmentPower[i] <= 0 || level < 0 || handler.enchantmentId[i] < 0
                    || !isPointWithinBounds(60, 14 + 19*i, 108, 17, x, y)) continue;
            var entry = client.world.getRegistryManager().get(net.minecraft.registry.RegistryKeys.ENCHANTMENT)
                    .getEntry(handler.enchantmentId[i]);
            if (entry.isEmpty()) return;
            List<Text> lines = new ArrayList<Text>(args.<List<Text>>get(1));
            if (EnchantToolTipHelper.expanded())
                EnchantToolTipHelper.describe(lines::add, entry.get(), level, true);
            else EnchantToolTipHelper.prompt(lines::add);
            args.set(1, lines);
            return;
        }
    }
}
