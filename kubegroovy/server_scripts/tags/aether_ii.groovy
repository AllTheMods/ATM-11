/**
 * This File has been authored by AllTheMods Staff, or a Community contributor for use in AllTheMods.
 * As all AllTheMods packs are licensed under All Rights Reserved, this file is not allowed to be used in any public packs not released by the AllTheMods Team, without explicit permission.
 */

// requires aether_ii
package server_scripts.tags

$ServerEvents.tags("item", (allthemods) -> {
  allthemods.add("allthemods:planks_with_bookshelf", ["aether_ii:skyroot_planks", "aether_ii:greatroot_planks",
      "aether_ii:wisproot_planks"])
  allthemods.add("allthemods:planks_with_crafting_table", "#aether_ii:planks_crafting")
  allthemods.add("allthemods:planks_with_chest", "#aether_ii:planks_crafting")

  // Remove these two lines when Aether fixes their tag mistake https://github.com/The-Aether-Team/The-Aether-II/blob/26.1-develop/src/generated/resources/data/aether_ii/tags/item/arilum_lantern.json#L9
  allthemods.add("aether_ii:arilum_lantern", "aether_ii:pink_arilum_lantern")
  allthemods.remove("aether_ii:arilum_lantern", "aether_ii:pink_cloudwool")
})
