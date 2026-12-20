/**
 * This File has been authored by AllTheMods Staff, or a Community contributor for use in AllTheMods.
 * As all AllTheMods packs are licensed under All Rights Reserved, this file is not allowed to be used in any public packs not released by the AllTheMods Team, without explicit permission.
 */

// requires ae2omnicells
package server_scripts.recipes.ae2omnicells

$ServerEvents.recipes { allthemods ->
  def sizes = ["1k", "4k", "16k", "64k", "256k", "1m", "4m", "16m", "64m", "256m"]
  def recipeIds = []

  for (String family : ["quantum", "complex"]) {
    for (String size : sizes) {
      String cell = "${family}_omni_cell_${size}"
      recipeIds.add("ae2omnicells:cells/shaped/" + cell)
      recipeIds.add("ae2omnicells:cells/shapeless/" + cell)
      recipeIds.add("ae2omnicells:cells/shapeless/portable_" + cell)
    }
  }

  for (String size : sizes) {
    recipeIds.add("ae2omnicells:cells/shapeless/portable_omni_cell_" + size)
  }

  allthemods.remove(recipeIds)
}
