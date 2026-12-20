/**
 * This File has been authored by AllTheMods Staff, or a Community contributor for use in AllTheMods.
 * As all AllTheMods packs are licensed under All Rights Reserved, this file is not allowed to be used in any public packs not released by the AllTheMods Team, without explicit permission.
 */

package server_scripts.progression

$ServerEvents.recipes((allthemods) -> {
  // Dragon Soul
  if (
    $Platform.isLoaded("apothic_enchanting") &&
    $Platform.isLoaded("occultism") &&
    $Platform.isLoaded("productivetrees") &&
    $Platform.isLoaded("hostilenetworks") &&
    $Platform.isLoaded("iceandfire") &&
    $Platform.isLoaded("justdirethings") &&
    $Platform.isLoaded("productivebees") &&
    $Platform.isLoaded("witchery")
  ) {
    allthemods
    .shaped("allthetweaks:dragon_soul", ["CDA", "SNI", "BGE"], [
        C: "apothic_enchanting:infused_breath",
        D: "occultism:soul_gem",
        A: $Ingredient.of("justdirethings:creaturecatcher[justdirethings:entitytype=\"occultism:dragon_familiar\"]").or(
          "occultism:spawn_egg/familiar_dragon"
        ),
        S: "productivetrees:socotra_dragon_sapling",
        N: [
          "hostilenetworks:data_model[hostilenetworks:data_model=\"hostilenetworks:ender_dragon\",hostilenetworks:data=1255]",
          "hostilenetworks:data_model[hostilenetworks:data_model=\"hostilenetworks:ender_dragon\",hostilenetworks:data=1254]"
        ],
        I: "allthemodium:piglich_heart_block",
        B: "productivebees:spawn_egg_configurable_bee[entity_data={id:\"productivebees:configurable_bee\",type:\"productivebees:atm/soul_lava\"}]",
        G: "iceandfire:fire_dragon_heart",
        E: "witchery:soul_of_the_world"
    ])
    .id("allthemods:allthetweaks/dragon_soul")
  }

  if (
    $Platform.isLoaded("advanced_ae") &&
    $Platform.isLoaded("ae2") &&
    $Platform.isLoaded("ae2omnicells") &&
    $Platform.isLoaded("energizedpower") &&
    $Platform.isLoaded("ironfurnaces") &&
    $Platform.isLoaded("thaumaturge")
  ) {
    // Improbable Probability Device
    allthemods
    .shaped("allthetweaks:improbable_probability_device", ["ABA", "CGC", "FDF"], [
        A: "advanced_ae:shattered_singularity",
        B: "ae2:singularity",
        C: "ae2omnicells:quantum_omni_cell_component_256m",
        D: "energizedpower:teleporter_processing_unit",
        F: "ironfurnaces:million_furnace",
        G: "thaumaturge:primordial_pearl"
    ])
    .id("allthemods:allthetweaks/improbable_probability_device")
  }

  if ($Platform.isLoaded("allthecompressed")) {
    // Dimensional Seed Recipe
    allthemods
    .shaped("allthetweaks:dimensional_seed", ["ABC", "DEF", "GHI"], [
        A: "allthecompressed:netherrack_6x",
        B: "allthecompressed:dirt_6x",
        C: "allthecompressed:obsidian_5x",
        D: "allthetweaks:mini_exit",
        E: "allthetweaks:mini_nether",
        F: "allthetweaks:mini_end",
        G: "allthecompressed:end_stone_5x",
        H: "allthecompressed:emerald_block_4x",
        I: "allthecompressed:diamond_block_4x"
    ])
    .id("allthemods:allthetweaks/dimensional_seed")
  }

  if (
    $Platform.isLoaded("productivebees") &&
    $Platform.isLoaded("enderio") &&
    $Platform.isLoaded("witchery") &&
    $Platform.isLoaded("generatorgalore") &&
    $Platform.isLoaded("thaumaturge") &&
    $Platform.isLoaded("mysticalagriculture") &&
    $Platform.isLoaded("mysticalagradditions") &&
    $Platform.isLoaded("apothic_attributes") &&
    $Platform.isLoaded("arsmagicalegacy")
  ) {
    // Withers Compass
    allthemods
    .shaped("allthetweaks:withers_compass", ["ABC", "DEF", "GHI"], [
        A: "productivebees:configurable_comb[productivebees:bee_type=\"productivebees:withered\"]",
        B: "enderio:powered_spawner",
        C: "witchery:demon_heart",
        D: "generatorgalore:netherstar_generator_64x",
        E: "arsmagicalegacy:affinity_essence[arsmagicalegacy:affinity=\"arsmagicalegacy:ender\"]",
        F: "mysticalagriculture:witherproof_bricks",
        G: "minecraft:tipped_arrow[potion_contents={potion:\"apothic_attributes:long_wither\"}]",
        H: "thaumaturge:focus_3",
        I: "mysticalagradditions:nether_star_crux"
    ])
    .id("allthemods:allthetweaks/withers_compass")
  }

  if (
    $Platform.isLoaded("generatorgalore") &&
    $Platform.isLoaded("ironfurnaces") &&
    $Platform.isLoaded("energizedpower") &&
    $Platform.isLoaded("oritech") &&
    $Platform.isLoaded("mysticalagradditions") &&
    $Platform.isLoaded("forbidden_arcanus") &&
    $Platform.isLoaded("mysticalagriculture") &&
    $Platform.isLoaded("evilcraft") &&
    $Platform.isLoaded("justdirethings")
  ) {
    // Philosopher's Fuel
    allthemods
    .shaped("allthetweaks:philosophers_fuel", ["ABC", "DEF", "GHI"], [
        A: "generatorgalore:ender_generator",
        B: "ironfurnaces:rainbow_coal",
        C: "energizedpower:advanced_alloy_block",
        D: "oritech:reactor_quad_rod",
        E: "mysticalagradditions:insanium_coal_block",
        F: "forbidden_arcanus:smelter_prism",
        G: "mysticalagriculture:awakened_supremium_ingot_block",
        H: "generatorgalore:magmatic_generator_64x",
        I: "evilcraft:dark_tank[cyclopscore:fluid_content={amount:16000,id:\"justdirethings:refined_t4_fluid_source\"}]"
    ])
    .id("allthemods:allthetweaks/philosophers_fuel")
  }

  if (
    $Platform.isLoaded("powah") &&
    $Platform.isLoaded("ae2wtlib") &&
    $Platform.isLoaded("oritech") &&
    $Platform.isLoaded("energizedpower") &&
    $Platform.isLoaded("advanced_ae") &&
    $Platform.isLoaded("aeinfinitybooster")
  ) {
    // Nexium Emitter
    allthemods
    .shaped("allthetweaks:nexium_emitter", ["A B", " CF", "GED"], [
        A: "powah:player_transmitter_nitro",
        B: "ae2wtlib:wireless_universal_terminal[ae2wtlib:has_ex_pattern_access_terminal={},ae2wtlib:has_pattern_encoding_terminal={},ae2wtlib:has_crafting_terminal={},ae2wtlib:has_pattern_access_terminal={},ae2:stored_energy=6400000.0d]",
        F: "advanced_ae:flight_card",
        D: "oritech:motor",
        E: "energizedpower:energized_crystal_matrix",
        C: "advanced_ae:quantum_multi_threader",
        G: "aeinfinitybooster:infinity_card"
    ])
    .id("allthemods:allthetweaks/nexium_emitter")
  }

  if (
    $Platform.isLoaded("forbidden_arcanus") &&
    $Platform.isLoaded("evilcraft") &&
    $Platform.isLoaded("oritech") &&
    $Platform.isLoaded("iceandfire") &&
    $Platform.isLoaded("twilightforest")
  ) {
    // Oblivion Shard
    allthemods
    .shaped("allthetweaks:oblivion_shard", ["DAB", "ECF", "BGD"], [
        A: "forbidden_arcanus:eternal_stella",
        C: "evilcraft:mace_of_destruction[cyclopscore:fluid_content={amount:4000,id:\"evilcraft:blood\"}]",
        B: "evilcraft:piercing_vengeance_focus",
        D: "oritech:promethium_pickaxe",
        E: "iceandfire:dragonsteel_fire_sword",
        G: "twilightforest:snow_queen_trophy",
        F: "iceandfire:dragonsteel_lightning_block"
    ])
    .id("allthemods:allthetweaks/oblivion_shard")
  }

  if (
    $Platform.isLoaded("oritech") &&
    $Platform.isLoaded("ae2") &&
    $Platform.isLoaded("justdirethings") &&
    $Platform.isLoaded("sophisticatedbackpacks") &&
    $Platform.isLoaded("occultism") &&
    $Platform.isLoaded("rootsclassic") &&
    $Platform.isLoaded("evilcraft")
  ) {
    // Pulsating Black Hole
    allthemods
    .shaped("allthetweaks:pulsating_black_hole", ["ABC", "DEF", "GHI"], [
        A: "oritech:particle_accelerator",
        B: "ae2:quantum_ring",
        C: "oritech:enderic_railgun",
        D: "justdirethings:paradoxmachine",
        E: "sophisticatedbackpacks:netherite_backpack",
        F: "occultism:stable_wormhole",
        G: "rootsclassic:crystal_staff",
        H: "oritech:atomic_forge",
        I: "evilcraft:lightning_bomb"
    ])
    .id("allthemods:pressure/allthetweaks/pulsating_black_hole")
  }

  if ($Platform.isLoaded("mysticalagradditions")) {
    // Creative Essence
    allthemods
    .shaped("mysticalagradditions:creative_essence", ["CAC", "ABA", "CAC"], [
        A: "mysticalagradditions:insanium_block",
        C: "mysticalagradditions:insanium_gemstone_block",
        B: "mysticalagriculture:master_infusion_crystal"
    ])
    .id("allthemods:allthetweaks/creative_essence")
  }
})
