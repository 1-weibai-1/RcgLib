package net.weibai.rcglib.items;

import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.weibai.rcglib.RcgLibMod;


import java.util.function.UnaryOperator;

public class ItemRarity {
    /**普通*/
    public static Rarity common(){return Rarity.COMMON;}
    /**罕见*/
    public static Rarity uncommon(){return Rarity.UNCOMMON;}
    /**稀有*/
    public static Rarity rare(){return Rarity.RARE;}
    /**史诗*/
    public static Rarity epic(){return Rarity.EPIC;}
    /**高级*/
    public static Rarity advanced() {
        return ItemRarity.ADVANCED.getValue();
    }
    public static final EnumProxy<Rarity> ADVANCED = new EnumProxy<>(
            Rarity.class, -1, RcgLibMod.rl("advanced").toString(), (UnaryOperator<Style>) style -> style.withColor(0XEDA624)
    );


}
