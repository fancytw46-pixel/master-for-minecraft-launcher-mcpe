package com.example.data.catalog

import com.example.data.model.BuildBlockEntry
import com.example.data.model.EnchantmentEntry
import com.example.data.model.GameruleEntry
import com.example.data.model.ItemCategory
import com.example.data.model.ItemEntry
import com.example.data.model.MobCategory
import com.example.data.model.MobEntry
import com.example.data.model.PotionEffectEntry

object BedrockCatalog {

    val items: List<ItemEntry> = listOf(
        // Weapons
        ItemEntry("diamond_sword", "Diamond Sword", ItemCategory.WEAPONS, "diamond_sword", maxStack = 1),
        ItemEntry("netherite_sword", "Netherite Sword", ItemCategory.WEAPONS, "netherite_sword", maxStack = 1, minMinorVersion = 16),
        ItemEntry("mace", "Mace", ItemCategory.WEAPONS, "mace", maxStack = 1, minMinorVersion = 21),
        ItemEntry("trident", "Trident", ItemCategory.WEAPONS, "trident", maxStack = 1, minMinorVersion = 4),
        ItemEntry("bow", "Bow", ItemCategory.WEAPONS, "bow", maxStack = 1),
        ItemEntry("crossbow", "Crossbow", ItemCategory.WEAPONS, "crossbow", maxStack = 1, minMinorVersion = 10),
        ItemEntry("arrow", "Arrow", ItemCategory.WEAPONS, "arrow"),
        ItemEntry("shield", "Shield", ItemCategory.WEAPONS, "shield", maxStack = 1, minMinorVersion = 10),
        // Tools
        ItemEntry("diamond_pickaxe", "Diamond Pickaxe", ItemCategory.TOOLS, "diamond_pickaxe", maxStack = 1),
        ItemEntry("netherite_pickaxe", "Netherite Pickaxe", ItemCategory.TOOLS, "netherite_pickaxe", maxStack = 1, minMinorVersion = 16),
        ItemEntry("diamond_axe", "Diamond Axe", ItemCategory.TOOLS, "diamond_axe", maxStack = 1),
        ItemEntry("diamond_shovel", "Diamond Shovel", ItemCategory.TOOLS, "diamond_shovel", maxStack = 1),
        ItemEntry("elytra", "Elytra", ItemCategory.TOOLS, "elytra", maxStack = 1, minMinorVersion = 1),
        ItemEntry("firework_rocket", "Firework Rocket", ItemCategory.TOOLS, "fireworks", minMinorVersion = 2),
        ItemEntry("flint_and_steel", "Flint and Steel", ItemCategory.TOOLS, "flint_and_steel", maxStack = 1),
        ItemEntry("fishing_rod", "Fishing Rod", ItemCategory.TOOLS, "fishing_rod", maxStack = 1),
        // Armor
        ItemEntry("diamond_helmet", "Diamond Helmet", ItemCategory.ARMOR, "diamond_helmet", maxStack = 1),
        ItemEntry("diamond_chestplate", "Diamond Chestplate", ItemCategory.ARMOR, "diamond_chestplate", maxStack = 1),
        ItemEntry("diamond_leggings", "Diamond Leggings", ItemCategory.ARMOR, "diamond_leggings", maxStack = 1),
        ItemEntry("diamond_boots", "Diamond Boots", ItemCategory.ARMOR, "diamond_boots", maxStack = 1),
        ItemEntry("netherite_helmet", "Netherite Helmet", ItemCategory.ARMOR, "netherite_helmet", maxStack = 1, minMinorVersion = 16),
        ItemEntry("netherite_chestplate", "Netherite Chestplate", ItemCategory.ARMOR, "netherite_chestplate", maxStack = 1, minMinorVersion = 16),
        ItemEntry("netherite_leggings", "Netherite Leggings", ItemCategory.ARMOR, "netherite_leggings", maxStack = 1, minMinorVersion = 16),
        ItemEntry("netherite_boots", "Netherite Boots", ItemCategory.ARMOR, "netherite_boots", maxStack = 1, minMinorVersion = 16),
        ItemEntry("totem_of_undying", "Totem of Undying", ItemCategory.ARMOR, "totem", maxStack = 1, minMinorVersion = 1),
        // Food
        ItemEntry("enchanted_golden_apple", "Enchanted Golden Apple", ItemCategory.FOOD, "appleEnchanted", minMinorVersion = 0),
        ItemEntry("golden_apple", "Golden Apple", ItemCategory.FOOD, "golden_apple"),
        ItemEntry("golden_carrot", "Golden Carrot", ItemCategory.FOOD, "golden_carrot"),
        ItemEntry("cooked_beef", "Steak", ItemCategory.FOOD, "cooked_beef"),
        // Blocks
        ItemEntry("diamond_block", "Diamond Block", ItemCategory.BLOCKS, "diamond_block"),
        ItemEntry("emerald_block", "Emerald Block", ItemCategory.BLOCKS, "emerald_block"),
        ItemEntry("obsidian", "Obsidian", ItemCategory.BLOCKS, "obsidian"),
        ItemEntry("command_block", "Command Block", ItemCategory.BLOCKS, "command_block", minMinorVersion = 1),
        ItemEntry("barrier", "Barrier Block", ItemCategory.BLOCKS, "barrier", minMinorVersion = 6),
        ItemEntry("beacon", "Beacon", ItemCategory.BLOCKS, "beacon"),
        ItemEntry("tnt", "TNT", ItemCategory.BLOCKS, "tnt"),
        ItemEntry("torch", "Torch", ItemCategory.BLOCKS, "torch"),
        ItemEntry("anvil", "Anvil", ItemCategory.BLOCKS, "anvil"),
        // Misc
        ItemEntry("diamond", "Diamond", ItemCategory.MISC, "diamond"),
        ItemEntry("netherite_ingot", "Netherite Ingot", ItemCategory.MISC, "netherite_ingot", minMinorVersion = 16),
        ItemEntry("emerald", "Emerald", ItemCategory.MISC, "emerald"),
        ItemEntry("ender_pearl", "Ender Pearl", ItemCategory.MISC, "ender_pearl", maxStack = 16),
        ItemEntry("experience_bottle", "Bottle o' Enchanting", ItemCategory.MISC, "experience_bottle"),
        ItemEntry("name_tag", "Name Tag", ItemCategory.MISC, "name_tag"),
        ItemEntry("nether_star", "Nether Star", ItemCategory.MISC, "nether_star"),
    )

    val enchantments: List<EnchantmentEntry> = listOf(
        EnchantmentEntry("sharpness", "Sharpness", 5, "Sword / Axe"),
        EnchantmentEntry("smite", "Smite", 5, "Sword / Axe"),
        EnchantmentEntry("unbreaking", "Unbreaking", 3, "All Gear"),
        EnchantmentEntry("mending", "Mending", 1, "All Gear"),
        EnchantmentEntry("looting", "Looting", 3, "Sword"),
        EnchantmentEntry("fire_aspect", "Fire Aspect", 2, "Sword"),
        EnchantmentEntry("knockback", "Knockback", 2, "Sword"),
        EnchantmentEntry("efficiency", "Efficiency", 5, "Tools"),
        EnchantmentEntry("fortune", "Fortune", 3, "Tools"),
        EnchantmentEntry("silk_touch", "Silk Touch", 1, "Tools"),
        EnchantmentEntry("protection", "Protection", 4, "Armor"),
        EnchantmentEntry("feather_falling", "Feather Falling", 4, "Boots"),
        EnchantmentEntry("aqua_affinity", "Aqua Affinity", 1, "Helmet"),
        EnchantmentEntry("respiration", "Respiration", 3, "Helmet"),
        EnchantmentEntry("thorns", "Thorns", 3, "Armor"),
        EnchantmentEntry("power", "Power", 5, "Bow"),
        EnchantmentEntry("infinity", "Infinity", 1, "Bow"),
        EnchantmentEntry("flame", "Flame", 1, "Bow"),
        EnchantmentEntry("loyalty", "Loyalty", 3, "Trident"),
        EnchantmentEntry("riptide", "Riptide", 3, "Trident"),
    )

    val potionEffects: List<PotionEffectEntry> = listOf(
        PotionEffectEntry("speed", "Speed", maxAmplifier = 10),
        PotionEffectEntry("haste", "Haste", maxAmplifier = 10),
        PotionEffectEntry("strength", "Strength", maxAmplifier = 10),
        PotionEffectEntry("regeneration", "Regeneration", maxAmplifier = 10),
        PotionEffectEntry("resistance", "Resistance", maxAmplifier = 5),
        PotionEffectEntry("fire_resistance", "Fire Resistance", maxAmplifier = 1),
        PotionEffectEntry("water_breathing", "Water Breathing", maxAmplifier = 1),
        PotionEffectEntry("night_vision", "Night Vision", maxAmplifier = 1),
        PotionEffectEntry("invisibility", "Invisibility", maxAmplifier = 1),
        PotionEffectEntry("jump_boost", "Jump Boost", maxAmplifier = 10),
        PotionEffectEntry("health_boost", "Health Boost", maxAmplifier = 10),
        PotionEffectEntry("absorption", "Absorption", maxAmplifier = 10),
        PotionEffectEntry("slow_falling", "Slow Falling", maxAmplifier = 1),
        PotionEffectEntry("saturation", "Saturation", maxAmplifier = 5),
        PotionEffectEntry("village_hero", "Hero of the Village", maxAmplifier = 5),
        PotionEffectEntry("slowness", "Slowness", maxAmplifier = 5, isPositive = false),
        PotionEffectEntry("blindness", "Blindness", maxAmplifier = 1, isPositive = false),
        PotionEffectEntry("levitation", "Levitation", maxAmplifier = 5, isPositive = false),
    )

    val mobs: List<MobEntry> = listOf(
        // Friendly
        MobEntry("villager", "Villager", MobCategory.FRIENDLY),
        MobEntry("horse", "Horse", MobCategory.FRIENDLY),
        MobEntry("axolotl", "Axolotl", MobCategory.FRIENDLY, minMinorVersion = 17),
        MobEntry("allay", "Allay", MobCategory.FRIENDLY, minMinorVersion = 19),
        MobEntry("cow", "Cow", MobCategory.FRIENDLY),
        MobEntry("sheep", "Sheep", MobCategory.FRIENDLY),
        MobEntry("fox", "Fox", MobCategory.FRIENDLY, minMinorVersion = 13),
        // Neutral
        MobEntry("iron_golem", "Iron Golem", MobCategory.NEUTRAL),
        MobEntry("wolf", "Wolf", MobCategory.NEUTRAL),
        MobEntry("enderman", "Enderman", MobCategory.NEUTRAL),
        MobEntry("piglin", "Piglin", MobCategory.NEUTRAL, minMinorVersion = 16),
        MobEntry("bee", "Bee", MobCategory.NEUTRAL, minMinorVersion = 14),
        // Hostile
        MobEntry("zombie", "Zombie", MobCategory.HOSTILE),
        MobEntry("skeleton", "Skeleton", MobCategory.HOSTILE),
        MobEntry("creeper", "Creeper", MobCategory.HOSTILE),
        MobEntry("blaze", "Blaze", MobCategory.HOSTILE),
        MobEntry("pillager", "Pillager", MobCategory.HOSTILE, minMinorVersion = 10),
        MobEntry("breeze", "Breeze", MobCategory.HOSTILE, minMinorVersion = 21),
        // Boss
        MobEntry("wither", "Wither", MobCategory.BOSS),
        MobEntry("ender_dragon", "Ender Dragon", MobCategory.BOSS),
        MobEntry("warden", "Warden", MobCategory.BOSS, minMinorVersion = 19),
        MobEntry("elder_guardian", "Elder Guardian", MobCategory.BOSS),
    )

    val buildBlocks: List<BuildBlockEntry> = listOf(
        BuildBlockEntry("stone", "Stone", "stone", 0),
        BuildBlockEntry("cobblestone", "Cobblestone", "cobblestone", 0),
        BuildBlockEntry("oak_planks", "Oak Planks", "planks", 0),
        BuildBlockEntry("stone_bricks", "Stone Bricks", "stonebrick", 0),
        BuildBlockEntry("glass", "Glass", "glass", 0),
        BuildBlockEntry("obsidian", "Obsidian", "obsidian", 0),
        BuildBlockEntry("deepslate_bricks", "Deepslate Bricks", "stonebrick", 0),
        BuildBlockEntry("quartz_block", "Quartz Block", "quartz_block", 0),
        BuildBlockEntry("iron_block", "Iron Block", "iron_block", 0),
        BuildBlockEntry("diamond_block", "Diamond Block", "diamond_block", 0),
        BuildBlockEntry("sea_lantern", "Sea Lantern", "seaLantern", 0),
        BuildBlockEntry("air", "Air (Clear)", "air", 0),
    )

    val gamerules: List<GameruleEntry> = listOf(
        GameruleEntry("keepinventory", "Keep Inventory", true, "Keep items and XP after death"),
        GameruleEntry("mobgriefing", "Mob Griefing", true, "Allow creepers & mobs to alter blocks"),
        GameruleEntry("dodaylightcycle", "Daylight Cycle", true, "Advance sun and moon automatically"),
        GameruleEntry("doweathercycle", "Weather Cycle", true, "Change rain and storms naturally"),
        GameruleEntry("showcoordinates", "Show Coordinates", true, "Display XYZ position on screen"),
        GameruleEntry("pvp", "Player vs Player", true, "Allow damage between players"),
        GameruleEntry("dofiretick", "Fire Spread", false, "Allow fire to spread and burn blocks"),
        GameruleEntry("doimmediaterespawn", "Instant Respawn", false, "Skip death screen countdown"),
    )
}
