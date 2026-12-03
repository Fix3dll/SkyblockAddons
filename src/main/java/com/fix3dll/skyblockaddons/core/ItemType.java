package com.fix3dll.skyblockaddons.core;


import lombok.Getter;

/**
 * Skyblock item type definitions
 * <p>
 * Item types are displayed in the item's lore beside the rarity.
 */
@Getter
public enum ItemType {

    // Tools and Weapons
    AXE("AXE"),
    BOW("BOW"),
    DRILL("DRILL"),
    FISHING_ROD("FISHING ROD"),
    GAUNTLET("GAUNTLET"),
    HOE("HOE"),
    LONGSWORD("LONGSWORD"),
    SHEARS("SHEARS"),
    SHOVEL("SHOVEL"),
    SWORD("SWORD"),
    PICKAXE("PICKAXE"),
    WAND("WAND"),
    VACUUM("VACUUM"),
    FARMING_TOOL("FARMING TOOL"),
    CHISEL("CHISEL"),
    FISHING_NET("FISHING NET"),
    LASSO("LASSO"),
    WATERING_CAN("WATERING CAN"),

    // Armor
    HELMET("HELMET"),
    CHESTPLATE("CHESTPLATE"),
    LEGGINGS("LEGGINGS"),
    BOOTS("BOOTS"),
    BRACELET("BRACELET"),
    NECKLACE("NECKLACE"),
    CLOAK("CLOAK"),
    BELT("BELT"),
    GLOVES("GLOVES"),
    CARNIVAL_MASK("CARNIVAL MASK"),

    // Other
    ACCESSORY("ACCESSORY"),
    COSMETIC("COSMETIC"),
    DEPLOYABLE("DEPLOYABLE"),
    DUNGEON_ITEM("DUNGEON ITEM"),
    HATCESSORY("HATCESSORY"),
    POWER_STONE("POWER STONE"),
    COMBAT_SHARD("COMBAT SHARD"),
    FOREST_SHARD("FOREST SHARD"),
    WATER_SHARD("WATER SHARD"),
    SACK("SACK"),
    ABILITY_SCROLL("ABILITY SCROLL"),
    ARROW_POISON("ARROW POISON"),
    ARROW("ARROW"),
    BAIT("BAIT"),
    BLOCK("BLOCK"),
    BOOSTER("BOOSTER"),
    CAPSULE("CAPSULE"),
    DWARVEN_METAL("DWARVEN METAL"),
    DYE("DYE"),
    GARDEN_CHIP("GARDEN CHIP"),
    GEMSTONE("GEMSTONE"),
    MUTATION("MUTATION"),
    ORE("ORE"),
    PET_ITEM("PET ITEM"),
    PORTAL("PORTAL"),
    REFORGE_STONE("REFORGE STONE"),
    ROD_PART("ROD PART"),
    SALT("SALT"),
    TRAP("TRAP"),
    TRAVEL_SCROLL("TRAVEL SCROLL"),
    TROPHY("TROPHY"),
    /** Used when the item has only a rarity and no item type */
    OTHER("");

    /** The name of this item type as shown in the item's lore */
    private final String loreName;

    ItemType(String loreName) {
        this.loreName = loreName;
    }

}