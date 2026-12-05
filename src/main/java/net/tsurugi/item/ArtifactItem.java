package net.tsurugi.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** One of Shinkai's five artifacts. Crafting material only. */
public class ArtifactItem extends Item {
    public ArtifactItem(Properties props) {
        super(props);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("tooltip.tsurugi.artifact").withStyle(ChatFormatting.GRAY));
    }
}
