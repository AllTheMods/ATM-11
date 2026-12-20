/**
 * This File has been authored by AllTheMods Staff, or a Community contributor for use in AllTheMods.
 * As all AllTheMods packs are licensed under All Rights Reserved, this file is not allowed to be used in any public packs not released by the AllTheMods Team, without explicit permission.
 */

package server_scripts.progression

$ServerEvents.recipes { allthemods ->
  def energizing = { result, inputs, long energy, id ->
    allthemods.recipes.powahEnergizing(result, inputs, energy)
    .id("allthemods:energizing/${id}")
  }

  if ($Platform.isLoaded("powah") && $Platform.isLoaded("allthecompressed")) {
    // Vibranium - ATM Alloy
    energizing(
      "allthemodium:vibranium_allthemodium_alloy_ingot",
      [
        "#c:ingots/allthemodium",
        "allthemodium:piglich_heart",
        "allthecompressed:nitro_crystal_block_1x",
        "allthemodium:piglich_heart",
        "#c:ingots/vibranium"
      ],
      1_000_000_000L,
      "vibranium_allthemodium_alloy_ingot"
    )
    long blockEnergy = 9_000_000_000L
    energizing(
      "allthemodium:vibranium_allthemodium_block",
      [
        "#c:storage_blocks/allthemodium",
        "allthemodium:piglich_heart_block",
        "allthecompressed:nitro_crystal_block_2x",
        "allthemodium:piglich_heart_block",
        "#c:storage_blocks/vibranium"
      ],
      blockEnergy,
      "vibranium_allthemodium_block"
    )
    long compressedEnergy = blockEnergy
    for (def i = 3; i < 10; i++) {
      compressedEnergy *= 3
      energizing(
        "allthecompressed:vibranium_allthemodium_block_${i - 2}x",
        [
          "allthecompressed:allthemodium_block_${i - 2}x",
          "allthecompressed:piglich_heart_block_${i - 2}x",
          "allthecompressed:nitro_crystal_block_${i}x",
          "allthecompressed:piglich_heart_block_${i - 2}x",
          "allthecompressed:vibranium_block_${i - 2}x"
        ],
        compressedEnergy,
        "vibranium_allthemodium_block_${i - 2}x"
      )
    }
  }

  // The other two alloy pairs use Thaumaturge infusion and Energized Power assembly.
  // Their recipes live under data/allthemods/recipe/atm_star.
}
