/**
 * This File has been authored by AllTheMods Staff, or a Community contributor for use in AllTheMods.
 * As all AllTheMods packs are licensed under All Rights Reserved, this file is not allowed to be used in any public packs not released by the AllTheMods Team, without explicit permission.
 */

// requires ae2omnicells
package client_scripts.recipe_viewer

$RecipeViewerEvents.removeEntries("item") { event ->
  def sizes = ["1k", "4k", "16k", "64k", "256k", "1m", "4m", "16m", "64m", "256m"]
  def cellPrefixes = ["quantum", "complex", "portable", "portable_quantum", "portable_complex"]
  def itemIds = []

  for (String prefix : cellPrefixes) {
    for (String size : sizes) {
      itemIds.add("ae2omnicells:${prefix}_omni_cell_${size}".toString())
    }
  }

  event.remove(itemIds)
}
