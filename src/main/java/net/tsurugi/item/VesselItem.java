package net.tsurugi.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** The Tsurugi vessel. Two items share one block: the empty one and the one with a soul inside it. */
public class VesselItem extends BlockItem {
    private final boolean soul;
    private final boolean shinkai;

    public VesselItem(Block block, Properties props, boolean soul) {
        this(block, props, soul, false);
    }

    public VesselItem(Block block, Properties props, boolean soul, boolean shinkai) {
        super(block, props);
        this.soul = soul;
        this.shinkai = shinkai;
    }

    public boolean isShinkai() {
        return shinkai;
    }

    public boolean hasSoul() {
        return soul || shinkai;
    }

    @Override
    public String getDescriptionId() {
        String base = soul ? "item.tsurugi.tsurugi_vessel_soul" : "item.tsurugi.tsurugi_vessel";
        return shinkai ? base + "_shinkai" : base;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return soul;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        if (shinkai && !soul) {
            tips.add(Component.translatable("tooltip.tsurugi.vessel_shinkai.1").withStyle(ChatFormatting.GOLD));
            tips.add(Component.translatable("tooltip.tsurugi.vessel_shinkai.2").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (soul) {
            int stat = net.tsurugi.suit.Stat.statOf(net.tsurugi.suit.ItemData.get(stack, net.tsurugi.suit.Stat.KIND));
            tips.add(Component.translatable("gui.tsurugi.schematic.current",
                    Component.translatable("stat.tsurugi." + net.tsurugi.item.SchematicItem.NAMES[Math.min(3, stat)])).withStyle(ChatFormatting.GOLD));
            tips.add(Component.translatable("tooltip.tsurugi.vessel_soul.1").withStyle(ChatFormatting.AQUA));
            tips.add(Component.translatable("tooltip.tsurugi.vessel_soul.2").withStyle(ChatFormatting.GRAY));
            tips.add(Component.translatable("tooltip.tsurugi.vessel_soul.3").withStyle(ChatFormatting.GRAY));
        } else {
            tips.add(Component.translatable("tooltip.tsurugi.vessel.1").withStyle(ChatFormatting.GRAY));
            tips.add(Component.translatable("tooltip.tsurugi.vessel.2").withStyle(ChatFormatting.GRAY));
        }
    }
}
