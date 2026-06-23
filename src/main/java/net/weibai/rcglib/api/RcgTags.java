package net.weibai.rcglib.api;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.weibai.rcglib.RcgLibMod;

import static net.weibai.rcglib.api.utils.TagUtils.createItemWrapper;

public class RcgTags {
    public static final TagKey<Item> screwdrivers = createItemWrapper(RcgLibMod.rl("tools/screwdrivers"));

}
