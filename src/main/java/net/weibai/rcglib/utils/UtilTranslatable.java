package net.weibai.rcglib.utils;

public class UtilTranslatable {
    public static String setTooltips(String modid, String key) {
        return "tooltips." + modid + "." + key;
    }
    public static String setKeyMapping(String modid, String key) {
        return "key." + modid + "." + key;
    }
    public static String setCategory(String modid, String key) {
        return "category." + modid + "." + key;
    }
    public static String setCreativeModeTabs(String modid, String key) {
        return "item_group." + modid + "." + key;
    }
    public static String setRecipeContainer(String modid, String key) {
        return "recipe_container." + modid + "." + key;
    }
    public static String setContainer(String modid, String key) {
        return "container." + modid + "." + key;
    }
    public static String setSounds(String modid, String key) {
        return "sound." + modid + "." + key;
    }
}
