/**
 * This File has been authored by AllTheMods Staff, or a Community contributor for use in AllTheMods.
 * As all AllTheMods packs are licensed under All Rights Reserved, this file is not allowed to be used in any public packs not released by the AllTheMods Team, without explicit permission.
 */
// gametest: true

package startup_scripts.gametest

import com.blakebr0.extendedcrafting.tileentity.UltimateTableTileEntity
import com.leclowndu93150.thaumaturge.api.aspect.IAspect
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityPedestal
import com.leclowndu93150.thaumaturge.content.infusion.MatrixEnvironment
import com.mojang.authlib.GameProfile
import com.mojang.brigadier.StringReader
import me.jddev0.ep.block.entity.AssemblingMachineBlockEntity
import me.jddev0.ep.inventory.IEnergizedPowerItemStackHandler
import net.minecraft.commands.arguments.item.ItemParser
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.gametest.framework.GameTestAssertException
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.gametest.framework.GameTestListener
import net.minecraft.gametest.framework.GameTestSequence
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.CraftingMenu
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.common.util.FakePlayer

// Startup registry entries. Select these explicitly with /test run.
$StartupEvents.registry('test_function') { event ->
    Identifier fullStructure = Identifier.parse('allthemods:atm_star_test')
    Identifier tableStructure = Identifier.parse('minecraft:empty')
    Identifier assemblingStructure = Identifier.parse('allthemods:atm_star_assembling_test')
    Identifier infusionStructure = Identifier.parse('allthemods:atm_star_infusion_test')
    event.create('allthemods:atm_star_full_craft')
        .test { GameTestHelper helper -> new AtmStarCraftTest(helper).craftStar() }
        .instance { spec -> spec.structure(fullStructure).maxTicks(6000).manualOnly(true) }

    AtmStarCraftTest.tableOutputs().each { String output ->
        String name = 'allthemods:atm_star_craft_' + Identifier.parse(output).getPath()
        event.create(name)
            .test { GameTestHelper helper -> new AtmStarCraftTest(helper).craftTableItem(output) }
            .instance { spec -> spec.structure(tableStructure).maxTicks(200).manualOnly(true) }
    }

    [1, 2, 3, 4, 5].each { int fragment ->
        String name = "allthemods:atm_star_craft_fragment_${fragment}".toString()
        event.create(name)
            .test { GameTestHelper helper -> new AtmStarCraftTest(helper).craftFragment(fragment) }
            .instance { spec -> spec.structure(fragment == 4 ? infusionStructure : assemblingStructure).maxTicks(fragment == 4 ? 1600 : 450).manualOnly(true) }
    }
}

final class AtmStarCraftTest {
    private static final String LUNA = 'stellaris:heart_of_luna_trophy'
    private static final String SPIRITUS = 'neovitae:prismatic_spiritus_gem'
    private static final String DRAGON_SOUL = 'allthetweaks:dragon_soul'
    private static final String STAR = 'allthetweaks:atm_star'
    private static final String PATRICK = 'allthetweaks:patrick_star'
    private static final List<Integer> ASSEMBLED_FRAGMENTS = [1, 2, 3, 5]
    private static final List<String> FRAGMENT_5_INPUTS = [
        'allthetweaks:improbable_probability_device', 'allthetweaks:nexium_emitter',
        'allthetweaks:philosophers_fuel', 'allthetweaks:pulsating_black_hole'
    ]
    private static final List<String> ASPECTS = ['praecantatio', 'potentia', 'alienis', 'ordo', 'perditio', 'metallum']
    private static final List<String> FRAGMENT_4_ASPECTS = ['praecantatio', 'alienis', 'perditio']
    private static final List<String> PATRICK_GRID = [
        '    B    ', '   BCA   ', 'BBBGCABBB', 'ACGCGGGCA', ' AAGGGBA ',
        '  EDDDE  ', ' EFEDEFE ', 'BEDD DDEB', 'AAA   AAA'
    ]
    private static final Map<String, String> PATRICK_KEY = [
        A: 'minecraft:magenta_concrete', B: 'minecraft:pink_concrete', C: 'minecraft:pink_concrete_powder',
        D: 'minecraft:green_concrete', E: 'minecraft:green_concrete_powder', F: 'minecraft:lime_concrete',
        G: 'minecraft:magenta_concrete_powder', ' ': ''
    ]

    // Fixed ingredient fixtures exercise recipe matching, including component-sensitive inputs.
    private static final Map<String, List<String>> CRAFTING_GRIDS = [
        'allthetweaks:mini_exit': [
            'minecraft:dragon_egg', 'apothic_enchanting:infused_breath', 'minecraft:dragon_egg',
            'minecraft:end_crystal', 'apothic_enchanting:soul_touched_sculkshelf', 'minecraft:end_crystal',
            'minecraft:dragon_egg', 'minecraft:end_crystal', 'minecraft:dragon_egg',
        ],
        'allthetweaks:mini_nether': [
            'minecraft:obsidian', 'minecraft:wither_skeleton_skull', 'minecraft:obsidian',
            'minecraft:nether_star', 'apothic_enchanting:sightshelf_t2', 'minecraft:nether_star',
            'minecraft:obsidian', 'minecraft:warped_nylium', 'minecraft:obsidian',
        ],
        'allthetweaks:mini_end': [
            'apothic_enchanting:endshelf', 'minecraft:ender_eye', 'apothic_enchanting:endshelf',
            'minecraft:ender_eye', 'apothic_enchanting:draconic_endshelf', 'minecraft:ender_eye',
            'apothic_enchanting:endshelf', 'minecraft:ender_eye', 'apothic_enchanting:endshelf',
        ],
        'allthetweaks:dragon_soul': [
            'apothic_enchanting:infused_breath',
            'occultism:soul_gem',
            'occultism:spawn_egg/familiar_dragon',
            'productivetrees:socotra_dragon_sapling',
            'hostilenetworks:data_model[hostilenetworks:data_model="hostilenetworks:ender_dragon",hostilenetworks:data=1254]',
            'allthemodium:piglich_heart_block',
            'productivebees:spawn_egg_configurable_bee[minecraft:entity_data={"id":"productivebees:configurable_bee","type":"productivebees:atm/soul_lava"}]',
            'iceandfire:fire_dragon_heart',
            'witchery:soul_of_the_world',
        ],
        'allthetweaks:oblivion_shard': [
            'oritech:promethium_pickaxe',
            'forbidden_arcanus:eternal_stella',
            'evilcraft:piercing_vengeance_focus',
            'iceandfire:dragonsteel_fire_sword',
            'evilcraft:mace_of_destruction[cyclopscore:fluid_content={"id":"evilcraft:blood","amount":4000}]',
            'iceandfire:dragonsteel_lightning_block',
            'evilcraft:piercing_vengeance_focus',
            'twilightforest:snow_queen_trophy',
            'oritech:promethium_pickaxe',
        ],
        'allthetweaks:withers_compass': [
            'productivebees:configurable_comb[productivebees:bee_type="productivebees:withered"]',
            'enderio:powered_spawner',
            'witchery:demon_heart',
            'generatorgalore:netherstar_generator_64x',
            'arsmagicalegacy:affinity_essence[arsmagicalegacy:affinity="arsmagicalegacy:ender"]',
            'mysticalagriculture:witherproof_bricks',
            'minecraft:tipped_arrow[minecraft:potion_contents={"potion":"apothic_attributes:long_wither"}]',
            'thaumaturge:focus_3',
            'mysticalagradditions:nether_star_crux',
        ],
        'allthetweaks:improbable_probability_device': [
            'advanced_ae:shattered_singularity',
            'ae2:singularity',
            'advanced_ae:shattered_singularity',
            'ae2omnicells:quantum_omni_cell_component_256m',
            'thaumaturge:primordial_pearl',
            'ae2omnicells:quantum_omni_cell_component_256m',
            'ironfurnaces:million_furnace',
            'energizedpower:teleporter_processing_unit',
            'ironfurnaces:million_furnace',
        ],
        'allthetweaks:nexium_emitter': [
            'powah:player_transmitter_nitro',
            '',
            'ae2wtlib:wireless_universal_terminal[ae2wtlib:has_ex_pattern_access_terminal={},ae2wtlib:has_pattern_encoding_terminal={},ae2wtlib:has_crafting_terminal={},ae2wtlib:has_pattern_access_terminal={},ae2:stored_energy=6400000.0d]',
            '',
            'advanced_ae:quantum_multi_threader',
            'advanced_ae:flight_card',
            'aeinfinitybooster:infinity_card',
            'energizedpower:energized_crystal_matrix',
            'oritech:motor',
        ],
        'allthetweaks:philosophers_fuel': [
            'generatorgalore:ender_generator',
            'ironfurnaces:rainbow_coal',
            'energizedpower:advanced_alloy_block',
            'oritech:reactor_quad_rod',
            'mysticalagradditions:insanium_coal_block',
            'forbidden_arcanus:smelter_prism',
            'mysticalagriculture:awakened_supremium_ingot_block',
            'generatorgalore:magmatic_generator_64x',
            'evilcraft:dark_tank[cyclopscore:fluid_content={"id":"justdirethings:refined_t4_fluid_source","amount":16000}]',
        ],
        'allthetweaks:pulsating_black_hole': [
            'oritech:particle_accelerator',
            'ae2:quantum_ring',
            'oritech:enderic_railgun',
            'justdirethings:paradoxmachine',
            'sophisticatedbackpacks:netherite_backpack',
            'occultism:stable_wormhole',
            'rootsclassic:crystal_staff',
            'oritech:atomic_forge',
            'evilcraft:lightning_bomb',
        ],
        'allthetweaks:dimensional_seed': [
            'allthecompressed:netherrack_6x',
            'allthecompressed:dirt_6x',
            'allthecompressed:obsidian_5x',
            'allthetweaks:mini_exit',
            'allthetweaks:mini_nether',
            'allthetweaks:mini_end',
            'allthecompressed:end_stone_5x',
            'allthecompressed:emerald_block_4x',
            'allthecompressed:diamond_block_4x',
        ],
        'mysticalagradditions:creative_essence': [
            'mysticalagradditions:insanium_gemstone_block',
            'mysticalagradditions:insanium_block',
            'mysticalagradditions:insanium_gemstone_block',
            'mysticalagradditions:insanium_block',
            'mysticalagriculture:master_infusion_crystal',
            'mysticalagradditions:insanium_block',
            'mysticalagradditions:insanium_gemstone_block',
            'mysticalagradditions:insanium_block',
            'mysticalagradditions:insanium_gemstone_block',
        ],
    ]

    private final GameTestHelper helper
    private final ServerLevel level
    private final ItemParser itemParser
    private final Map<String, ItemStack> crafted = [:]
    private final List<BlockEntityPedestal> pedestals = []
    private final List<AbstractBlockEntityJar> jars = []
    private BlockEntityPedestal catalystPedestal
    private BlockEntityInfusionMatrix matrix
    private Player caster

    AtmStarCraftTest(GameTestHelper testHelper) {
        helper = testHelper
        level = testHelper.getLevel()
        itemParser = new ItemParser(level.registryAccess())
    }

    static List<String> tableOutputs() {
        return CRAFTING_GRIDS.keySet().toList() + [PATRICK]
    }

    void craftStar() {
        buildAltar(new BlockPos(10, 1, 10))
        GameTestSequence sequence = helper.startSequence()
        List<IEnergizedPowerItemStackHandler> machines = []
        ServerPlayer player = helper.makeMockServerPlayerInLevel()
        Runnable removePlayer = mockPlayerCleanup(player)
        queueTableIngredients(sequence, player, tableOutputs(), new BlockPos(2, 1, 2))

        sequence
            .thenExecute(step('Remove the crafting mock player', removePlayer))
            .thenExecute(step('Prepare the fragment crafts') {
                for (int i = 0; i < ASSEMBLED_FRAGMENTS.size(); i++) {
                    BlockPos machinePos = new BlockPos(2 + 2 * i, 1, 19)
                    machines.add(assembleFragment(ASSEMBLED_FRAGMENTS[i], machinePos, true))
                }
                stageFragment4(craftedStack(DRAGON_SOUL), craftedStack('allthetweaks:oblivion_shard'),
                    craftedStack('allthetweaks:withers_compass'))
            })
            .thenWaitUntil { awaitStability() }
            .thenExecute(step('Start Fragment 4 infusion') { startInfusion('Fragment 4') })
            .thenWaitUntil { awaitInfusion(shard(4)) }
            .thenWaitUntil {
                for (int i = 0; i < ASSEMBLED_FRAGMENTS.size(); i++) {
                    expectStack(machines[i].getStackInSlot(4), shard(ASSEMBLED_FRAGMENTS[i]), 'Assembling Machine output')
                }
            }
            .thenExecute(step('Start ATM Star infusion') {
                ItemStack fragment4 = catalystPedestal.getItem()
                stageInfusion(craftedStack(PATRICK), [
                    takeAssembled(machines[0]), takeAssembled(machines[1]), takeAssembled(machines[2]),
                    fragment4, takeAssembled(machines[3]),
                    craftedStack('allthetweaks:dimensional_seed'), craftedStack('mysticalagradditions:creative_essence')
                ], ASPECTS, 128)
                startInfusion('ATM Star')
            })
            .thenWaitUntil { awaitInfusion(STAR) }
            .thenSucceed()
    }

    void craftTableItem(String output) {
        GameTestSequence sequence = helper.startSequence()
        // The standalone tests can run together without logging in competing mock players.
        ServerPlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), 'test-mock-player'))
        queueTableIngredients(sequence, player, [output], BlockPos.ZERO)
        sequence.thenSucceed()
    }

    void craftFragment(int number) {
        if (number == 4) {
            buildAltar(new BlockPos(8, 1, 5))
            stageFragment4(stack(DRAGON_SOUL), stack('allthetweaks:oblivion_shard'), stack('allthetweaks:withers_compass'))
            helper.startSequence()
                .thenWaitUntil { awaitStability() }
                .thenExecute(step('Start Fragment 4 infusion') { startInfusion('Fragment 4') })
                .thenWaitUntil { awaitInfusion(shard(number)) }
                .thenSucceed()
            return
        }

        IEnergizedPowerItemStackHandler inventory = assembleFragment(number, BlockPos.ZERO, false)
        String output = shard(number)
        helper.startSequence()
            .thenWaitUntil { expectStack(inventory.getStackInSlot(4), output, 'Assembling Machine output') }
            .thenExecute(step("Take ${output}".toString()) {
                expectStack(takeAssembled(inventory), output, 'Taken Assembling Machine output')
            })
            .thenSucceed()
    }

    private Runnable mockPlayerCleanup(ServerPlayer player) {
        def players = level.getServer().getPlayerList()
        Runnable removePlayer = {
            if (players.getPlayer(player.getUUID()) == player) {
                players.remove(player)
            }
        }
        helper.testInfo.addListener([
            testStructureLoaded: { test -> },
            testPassed: { test, runner -> removePlayer.run() },
            testFailed: { test, runner -> removePlayer.run() },
            testAddedForRerun: { oldTest, newTest, runner -> }
        ] as GameTestListener)
        return removePlayer
    }

    private void queueTableIngredients(GameTestSequence sequence, ServerPlayer player, List<String> outputs,
                                       BlockPos craftingTable) {
        if (outputs.any { String output -> output != PATRICK }) {
            helper.setBlock(craftingTable, Blocks.CRAFTING_TABLE)
        }
        for (String output : outputs) {
            if (output == PATRICK) {
                BlockPos ultimateTable = outputs.size() == 1 ? craftingTable : craftingTable.east(2)
                queuePatrickCraft(sequence, player, ultimateTable)
            } else {
                CraftingMenu menu = new CraftingMenu(1, player.getInventory(),
                    ContainerLevelAccess.create(level, helper.absolutePos(craftingTable)))
                queueCraft(sequence, menu, player, output, CRAFTING_GRIDS[output])
            }
        }
    }

    private void queuePatrickCraft(GameTestSequence sequence, ServerPlayer player, BlockPos ultimateTable) {
        helper.setBlock(ultimateTable, block('extendedcrafting:ultimate_table'))
        UltimateTableTileEntity table = helper.getBlockEntity(ultimateTable, UltimateTableTileEntity)
        List<String> grid = []
        for (String row : PATRICK_GRID) {
            for (int column = 0; column < row.length(); column++) {
                grid.add(PATRICK_KEY[row.substring(column, column + 1)])
            }
        }
        queueCraft(sequence, table.createMenu(2, player.getInventory(), player), player, PATRICK, grid)
    }

    private void queueCraft(GameTestSequence sequence, AbstractContainerMenu menu, Player player,
                            String output, List<String> grid) {
        long queuedAt = 0
        sequence
            .thenExecute(step("Load crafting grid for ${output}".toString()) {
                queuedAt = helper.getTick()
                for (int i = 0; i < grid.size(); i++) {
                    if (!grid[i].isEmpty()) {
                        ItemStack intermediate = crafted.get(grid[i])
                        menu.getSlot(i + 1).set(intermediate != null ? intermediate : stack(grid[i]))
                    }
                }
                menu.slotsChanged(null)
            })
            .thenWaitUntil {
                // FastWorkbench batches slot updates at the end of a tick. Its interval can be up to 100 ticks.
                helper.assertTrue(helper.testInfo.hasFailed() || !menu.getSlot(0).getItem().isEmpty()
                    || helper.getTick() - queuedAt > 100,
                    "Waiting for crafting result: ${output}".toString())
            }
            .thenExecute(step("Take crafting result for ${output}".toString()) {
                try {
                    expectStack(menu.getSlot(0).getItem(), output, 'Crafting result slot')
                    menu.clicked(0, 0, ContainerInput.PICKUP, player)
                    ItemStack result = menu.getCarried()
                    expectStack(result, output, 'Taken crafting result')
                    crafted.put(output, result)
                    menu.setCarried(ItemStack.EMPTY)
                } finally {
                    menu.removed(player)
                }
            })
    }

    private Runnable step(String name, Runnable action) {
        return {
            // GameTestSequence can continue to later events in the same tick after recording an assertion.
            if (helper.testInfo.hasFailed()) {
                return
            }
            try {
                action.run()
            } catch (GameTestAssertException failure) {
                throw failure
            } catch (RuntimeException failure) {
                helper.fail("${name}: ${failure}".toString())
            }
        } as Runnable
    }

    private ItemStack craftedStack(String id) {
        ItemStack result = crafted.get(id)
        helper.assertTrue(result != null, "Missing crafted input ${id}".toString())
        return result
    }

    private IEnergizedPowerItemStackHandler assembleFragment(int number, BlockPos pos, boolean useCraftedInputs) {
        switch (number) {
            case 1:
                return assemble(pos, [stack('allthemodium:unobtainium_allthemodium_block', 28)])
            case 2:
                return assemble(pos, [stack('allthecompressed:nether_star_block_3x', 15)])
            case 3:
                return assemble(pos, [stack('allthemodium:unobtainium_vibranium_block', 2)])
            case 5:
                return assemble(pos, FRAGMENT_5_INPUTS.collect { String id -> useCraftedInputs ? craftedStack(id) : stack(id) })
            default:
                throw new IllegalArgumentException("No Assembling Machine recipe for Fragment ${number}".toString())
        }
    }

    private IEnergizedPowerItemStackHandler assemble(BlockPos pos, List<ItemStack> inputs) {
        helper.setBlock(pos, block('energizedpower:assembling_machine'))
        AssemblingMachineBlockEntity machine = helper.getBlockEntity(pos, AssemblingMachineBlockEntity)
        IEnergizedPowerItemStackHandler inventory = (IEnergizedPowerItemStackHandler) machine.getItemHandlerCapability(null)
        for (int i = 0; i < inputs.size(); i++) {
            inventory.setStackInSlot(i, inputs[i])
        }
        // A full machine buffer only covers part of this recipe. The battery supplies FE as it ticks.
        helper.setBlock(pos.above(), block('energizedpower:creative_battery_box'))
        return inventory
    }

    private ItemStack takeAssembled(IEnergizedPowerItemStackHandler inventory) {
        for (int i = 0; i < 4; i++) {
            helper.assertTrue(inventory.getStackInSlot(i).isEmpty(), 'Assembling Machine left an ingredient behind')
        }
        return inventory.extractItem(4, 1)
    }

    private void buildAltar(BlockPos center) {
        Block pedestal = block('thaumaturge:pedestal_arcane')
        Block pillar = block('thaumaturge:pillar_arcane')
        helper.setBlock(center, pedestal)
        catalystPedestal = helper.getBlockEntity(center, BlockEntityPedestal)
        for (int x : [-1, 1]) {
            for (int z : [-1, 1]) {
                helper.setBlock(center.offset(x, 0, z), pillar)
            }
        }
        List<BlockPos> componentPositions = [
            center.west(3), center.east(3), center.north(3), center.south(3),
            center.west(3).north(3), center.east(3).south(3), center.west(3).south(3)
        ]
        for (BlockPos pos : componentPositions) {
            helper.setBlock(pos, pedestal)
            pedestals.add(helper.getBlockEntity(pos, BlockEntityPedestal))
        }

        Block jar = block('thaumaturge:jar_normal')
        for (int x : [-5, 5]) {
            for (int z : [-1, 0, 1]) {
                BlockPos pos = center.offset(x, 0, z)
                helper.setBlock(pos, jar)
                jars.add(helper.getBlockEntity(pos, AbstractBlockEntityJar))
            }
        }

        // Mirror two pairs of each candle color to offset even the final infusion's maximum stability loss.
        DyeColor[] colors = DyeColor.values()
        for (int i = 0; i < colors.length; i++) {
            Block candle = block('thaumaturge:candle_' + colors[i].getName())
            int x = 5 + i.intdiv(4)
            int z = 2 + i % 4
            helper.setBlock(center.offset(x, 0, z), candle)
            helper.setBlock(center.offset(-x, 0, -z), candle)
            helper.setBlock(center.offset(x, 0, -z), candle)
            helper.setBlock(center.offset(-x, 0, z), candle)
        }

        BlockPos matrixOffset = center.above(2)
        helper.setBlock(matrixOffset, block('thaumaturge:infusion_matrix'))
        matrix = helper.getBlockEntity(matrixOffset, BlockEntityInfusionMatrix)
        BlockPos matrixPos = helper.absolutePos(matrixOffset)
        helper.assertTrue(MatrixEnvironment.validLocation(level, matrixPos), 'Invalid Thaumaturge altar fixture')
        helper.assertTrue(MatrixEnvironment.survey(level, matrixPos).stabilityReplenish() >= 1.6f,
            'Thaumaturge altar fixture has insufficient stability replenishment')
        caster = helper.makeMockPlayer(GameType.SURVIVAL)
        matrix.onRightClick(level, caster)
        helper.assertTrue(matrix.isActive(), 'Thaumaturge altar did not activate')
    }

    private void stageFragment4(ItemStack dragonSoul, ItemStack oblivionShard, ItemStack withersCompass) {
        stageInfusion(dragonSoul, [oblivionShard, withersCompass, stack(LUNA), stack(SPIRITUS)], FRAGMENT_4_ASPECTS, 64)
    }

    private void stageInfusion(ItemStack catalyst, List<ItemStack> components, List<String> aspects, int amount) {
        catalystPedestal.setItem(catalyst)
        for (int i = 0; i < pedestals.size(); i++) {
            pedestals[i].setItem(i < components.size() ? components[i] : ItemStack.EMPTY)
        }
        for (int i = 0; i < jars.size(); i++) {
            String name = ASPECTS[i]
            ResourceKey<IAspect> aspect = ResourceKey.create(IAspect.REGISTRY_KEY, Identifier.parse('thaumaturge:' + name))
            jars[i].setStorageContents(aspect, aspects.contains(name) ? amount : 0)
        }
    }

    private void awaitStability() {
        helper.assertTrue(matrix.stability() >= 20.0f, 'Waiting for a stable Thaumaturge altar')
    }

    private void startInfusion(String name) {
        helper.assertTrue(matrix.tryStartCraft(level, caster), "Thaumaturge rejected ${name}".toString())
    }

    private void awaitInfusion(String result) {
        helper.assertFalse(matrix.isCrafting(), "Waiting for infusion of ${result}".toString())
        expectStack(catalystPedestal.getItem(), result, 'Infusion catalyst pedestal')
        for (BlockEntityPedestal pedestal : pedestals) {
            helper.assertTrue(pedestal.getItem().isEmpty(), "Infusion of ${result} left a component behind".toString())
        }
        for (AbstractBlockEntityJar jar : jars) {
            helper.assertTrue(jar.amount() == 0, "Infusion of ${result} left essentia in a fixture jar".toString())
        }
    }

    private ItemStack stack(String spec, int count = 1) {
        return itemParser.parse(new StringReader(spec)).createItemStack(count)
    }

    private void expectStack(ItemStack actual, String id, String location) {
        helper.assertTrue(actual.getCount() == 1 && BuiltInRegistries.ITEM.getKey(actual.getItem()) == Identifier.parse(id),
            "${location}: expected 1 ${id}, found ${actual}".toString())
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id))
    }

    private static String shard(int number) {
        return "kubegroovy:atm_star_shard_${number}".toString()
    }
}
