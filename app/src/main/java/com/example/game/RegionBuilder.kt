package com.example.game

object RegionBuilder {

    class RegionMapData(
        val id: RegionId,
        val tiles: Array<Array<TileType>>,
        val props: List<WorldProp>,
        val portals: List<WorldPortal>,
        val npcs: List<WorldNpc>,
        val crops: List<CropPlot>,
        val chests: List<TreasureChest>,
        val nodes: List<HarvestNode>,
        val critters: List<AmbientCritter>,
        val spawnX: Float,
        val spawnY: Float,
        val relicX: Float,
        val relicY: Float,
        val puzzles: List<PuzzleElement> = emptyList(),
        val crackedWalls: List<CrackedWall> = emptyList(),
        val initialEnemies: () -> List<EnemyEntity>,
    )

    private fun px(col: Int, row: Int): Pair<Float, Float> =
        (col + 0.5f) * GameCatalog.TILE_SIZE to (row + 0.5f) * GameCatalog.TILE_SIZE

    private fun makeBlank(base: TileType): Array<Array<TileType>> {
        val grid = Array(GameCatalog.MAP_ROWS) { Array(GameCatalog.MAP_COLS) { base } }
        for (x in 0 until GameCatalog.MAP_COLS) {
            grid[0][x] = TileType.WALL
            grid[GameCatalog.MAP_ROWS - 1][x] = TileType.WALL
        }
        for (y in 0 until GameCatalog.MAP_ROWS) {
            grid[y][0] = TileType.WALL
            grid[y][GameCatalog.MAP_COLS - 1] = TileType.WALL
        }
        return grid
    }

    private fun fillRect(g: Array<Array<TileType>>, c1: Int, r1: Int, c2: Int, r2: Int, t: TileType) {
        for (r in r1.coerceAtLeast(1)..r2.coerceAtMost(GameCatalog.MAP_ROWS - 2)) {
            for (c in c1.coerceAtLeast(1)..c2.coerceAtMost(GameCatalog.MAP_COLS - 2)) {
                g[r][c] = t
            }
        }
    }

    private fun makeEnemy(id: String, kind: EnemyKind, pos: Pair<Float, Float>) = EnemyEntity(
        id = id,
        kind = kind,
        x = pos.first,
        y = pos.second,
        homeX = pos.first,
        homeY = pos.second,
        hp = kind.maxHp,
        maxHp = kind.maxHp,
        animPhase = (id.hashCode() and 0xFF) * 0.05f,
    )

    private fun critter(id: String, icon: String, colorHex: Long, pos: Pair<Float, Float>, speed: Float = 24f) =
        AmbientCritter(id, icon, colorHex, pos.first, pos.second, pos.first, pos.second, (id.hashCode() % 6).toFloat(), speed, 4f)

    fun build(id: RegionId): RegionMapData = when (id) {
        RegionId.ARCADIA -> buildArcadia()
        RegionId.SIRENS -> buildSirens()
        RegionId.LERNA -> buildLerna()
        RegionId.CRETE -> buildCrete()
        RegionId.OLYMPUS -> buildOlympus()
        RegionId.TARTARUS -> buildTartarus()
        RegionId.ARENA -> buildArena()
    }

    private fun buildArcadia(): RegionMapData {
        val g = makeBlank(TileType.GRASS)
        fillRect(g, 11, 10, 20, 16, TileType.MARBLE)
        fillRect(g, 2, 12, 33, 14, TileType.DIRT)
        fillRect(g, 15, 2, 17, 25, TileType.DIRT)
        fillRect(g, 4, 18, 10, 23, TileType.WATER)
        fillRect(g, 24, 3, 32, 9, TileType.DIRT)
        fillRect(g, 5, 7, 9, 10, TileType.DIRT)

        val (sx, sy) = px(15, 13)
        val (rx, ry) = px(28, 4)

        return RegionMapData(
            id = RegionId.ARCADIA,
            tiles = g,
            props = listOf(
                WorldProp(PropType.COLUMN, px(11, 10).first, px(11, 10).second, 13f),
                WorldProp(PropType.COLUMN, px(20, 10).first, px(20, 10).second, 13f),
                WorldProp(PropType.COLUMN, px(11, 16).first, px(11, 16).second, 13f),
                WorldProp(PropType.COLUMN, px(20, 16).first, px(20, 16).second, 13f),
                WorldProp(PropType.CAMPFIRE, px(15, 12).first, px(15, 12).second, 12f),
                WorldProp(PropType.HERMES_SHRINE, px(13, 15).first, px(13, 15).second, 13f),
                WorldProp(PropType.ANVIL, px(19, 12).first, px(19, 12).second, 14f),
                WorldProp(PropType.STATUE, px(16, 9).first, px(16, 9).second, 16f),
                WorldProp(PropType.LORE_STELE, px(11, 13).first, px(11, 13).second, 12f),
                WorldProp(PropType.BRAZIER, px(24, 9).first, px(24, 9).second, 10f),
                WorldProp(PropType.BRAZIER, px(31, 9).first, px(31, 9).second, 10f),
                WorldProp(PropType.OLIVE_TREE, px(3, 4).first, px(3, 4).second, 15f),
                WorldProp(PropType.OLIVE_TREE, px(8, 3).first, px(8, 3).second, 15f),
                WorldProp(PropType.OLIVE_TREE, px(21, 4).first, px(21, 4).second, 15f),
                WorldProp(PropType.OLIVE_TREE, px(13, 21).first, px(13, 21).second, 15f),
                WorldProp(PropType.OLIVE_TREE, px(22, 20).first, px(22, 20).second, 15f),
                WorldProp(PropType.CYPRESS_TREE, px(29, 22).first, px(29, 22).second, 12f),
                WorldProp(PropType.CYPRESS_TREE, px(4, 15).first, px(4, 15).second, 12f),
                WorldProp(PropType.FALLEN_COLUMN, px(22, 8).first, px(22, 8).second, 11f),
                WorldProp(PropType.FALLEN_COLUMN, px(12, 19).first, px(12, 19).second, 11f),
                WorldProp(PropType.AMPHORA, px(12, 11).first, px(12, 11).second, 7f),
                WorldProp(PropType.AMPHORA, px(18, 11).first, px(18, 11).second, 7f),
                WorldProp(PropType.AMPHORA, px(21, 14).first, px(21, 14).second, 7f),
                WorldProp(PropType.AMPHORA, px(10, 14).first, px(10, 14).second, 7f),
                WorldProp(PropType.BUSH, px(9, 15).first, px(9, 15).second, 0f),
                WorldProp(PropType.BUSH, px(6, 5).first, px(6, 5).second, 0f),
                WorldProp(PropType.TEMPLE_SHRINE, px(28, 3).first, px(28, 3).second, 18f),
                WorldProp(PropType.SANCTUARY_HOUSE, px(7, 10).first, px(7, 10).second, 18f),
                WorldProp(PropType.ROCK, px(22, 11).first, px(22, 11).second, 14f),
                WorldProp(PropType.TARTARUS_PORTAL, px(6, 16).first, px(6, 16).second, 14f),
            ),
            portals = listOf(
                WorldPortal("p_arc_sir", RegionId.SIRENS, px(33, 13).first, px(33, 13).second, px(3, 13).first, px(3, 13).second, "Costa de las Sirenas"),
                WorldPortal("p_arc_ler", RegionId.LERNA, px(16, 2).first, px(16, 2).second, px(16, 24).first, px(16, 24).second, "Pantano de Lerna"),
                WorldPortal("p_arc_arn", RegionId.ARENA, px(16, 25).first, px(16, 25).second, px(18, 20).first, px(18, 20).second, "Arena de Campeones"),
            ),
            npcs = listOf(
                WorldNpc("casandra", "Casandra", "Oráculo de Helos", px(13, 11).first, px(13, 11).second, 0xFFF7F3E8, 0xFF422618, FactionId.SPARTA, "La Égida se ha roto en seis reliquias. Vence al Jabalí de Erimanto al noreste, vincula tu Piedra de Hogar aquí y reclama el Olimpo por tu cuenta.", hasQuestMarker = true),
                WorldNpc("doron", "Dorón", "Herrero de Esparta", px(19, 14).first, px(19, 14).second, 0xFF6B3E26, 0xFF261A12, FactionId.SPARTA, "Reparo tu equipo, vendo pociones y forjo túnicas blancas y piezas de Esparta si traes materiales."),
                WorldNpc("guardia_h1", "Centinela Telón", "Guardia de Helos", px(16, 17).first, px(16, 17).second, 0xFF9E2B25, 0xFF2B2016, FactionId.SPARTA, "Vigilo el cruce de caminos. Los sátiros y centauros se han vuelto audaces cerca del olivar.", isGuard = true, patrolDx = 68f, patrolDy = 0f),
            ),
            crops = listOf(
                CropPlot("c_a1", RegionId.ARCADIA, px(6, 8).first, px(6, 8).second, 3, 1f),
                CropPlot("c_a2", RegionId.ARCADIA, px(7, 8).first, px(7, 8).second, 2, 0.55f),
                CropPlot("c_a3", RegionId.ARCADIA, px(8, 8).first, px(8, 8).second, 0, 0f),
                CropPlot("c_a4", RegionId.ARCADIA, px(6, 9).first, px(6, 9).second, 1, 0.2f),
                CropPlot("c_a5", RegionId.ARCADIA, px(7, 9).first, px(7, 9).second, 3, 1f),
            ),
            chests = listOf(
                TreasureChest("ch_arc_1", RegionId.ARCADIA, px(4, 5).first, px(4, 5).second, drachmas = 50, obols = 12, itemId = "sh_hombrera_bronce", matId = "bronce", matCount = 3),
                TreasureChest("ch_arc_2", RegionId.ARCADIA, px(27, 21).first, px(27, 21).second, drachmas = 65, obols = 15, itemId = "s_aspis_bronce", matId = "cuero", matCount = 2),
            ),
            nodes = listOf(
                HarvestNode("n_a1", RegionId.ARCADIA, HarvestKind.ORE_BRONZE, px(23, 18).first, px(23, 18).second),
                HarvestNode("n_a2", RegionId.ARCADIA, HarvestKind.ORE_BRONZE, px(29, 15).first, px(29, 15).second),
                HarvestNode("n_a3", RegionId.ARCADIA, HarvestKind.HERB_SACRED, px(9, 5).first, px(9, 5).second),
                HarvestNode("n_a4", RegionId.ARCADIA, HarvestKind.HERB_SACRED, px(12, 23).first, px(12, 23).second),
            ),
            critters = listOf(
                critter("cr_a1", "🦋", 0xFFFFE699, px(14, 14)),
                critter("cr_a2", "🦋", 0xFF7FD4FF, px(10, 9)),
                critter("cr_a3", "🕊️", 0xFFF5EEDC, px(20, 7), 38f),
            ),
            spawnX = sx,
            spawnY = sy,
            relicX = rx,
            relicY = ry,
            puzzles = listOf(
                PuzzleElement("pz_arc_b1", RegionId.ARCADIA, PuzzleKind.BRAZIER_ORDER, px(25, 19).first, px(25, 19).second, orderIndex = 1),
                PuzzleElement("pz_arc_b2", RegionId.ARCADIA, PuzzleKind.BRAZIER_ORDER, px(27, 17).first, px(27, 17).second, orderIndex = 2),
                PuzzleElement("pz_arc_b3", RegionId.ARCADIA, PuzzleKind.BRAZIER_ORDER, px(29, 19).first, px(29, 19).second, orderIndex = 3),
            ),
            crackedWalls = listOf(
                CrackedWall("cw_arc_1", RegionId.ARCADIA, px(22, 6).first, px(22, 6).second),
            ),
            initialEnemies = {
                listOf(
                    makeEnemy("e_a_sa1", EnemyKind.SATYR, px(22, 14)),
                    makeEnemy("e_a_sk1", EnemyKind.SKELETON_HOPLITE, px(26, 17)),
                    makeEnemy("e_a_ce1", EnemyKind.CENTAUR, px(29, 12)),
                    makeEnemy("e_a_sa2", EnemyKind.SATYR, px(10, 4)),
                    makeEnemy("e_a_b1", EnemyKind.BOAR, px(15, 22)),
                    makeEnemy("e_a_boss", EnemyKind.BOSS_BOAR, px(28, 6)),
                )
            },
        )
    }

    private fun buildSirens(): RegionMapData {
        val g = makeBlank(TileType.SAND)
        fillRect(g, 10, 17, 33, 25, TileType.WATER)
        fillRect(g, 2, 19, 8, 24, TileType.WATER)
        fillRect(g, 3, 12, 28, 14, TileType.MARBLE)
        fillRect(g, 22, 4, 31, 10, TileType.MARBLE)
        fillRect(g, 5, 3, 15, 7, TileType.GRASS)

        val (sx, sy) = px(3, 13)
        val (rx, ry) = px(27, 4)

        return RegionMapData(
            id = RegionId.SIRENS,
            tiles = g,
            props = listOf(
                WorldProp(PropType.HERMES_SHRINE, px(6, 12).first, px(6, 12).second, 13f),
                WorldProp(PropType.LORE_STELE, px(14, 12).first, px(14, 12).second, 12f),
                WorldProp(PropType.PALM_TREE, px(7, 4).first, px(7, 4).second, 13f),
                WorldProp(PropType.PALM_TREE, px(12, 5).first, px(12, 5).second, 13f),
                WorldProp(PropType.PALM_TREE, px(18, 11).first, px(18, 11).second, 13f),
                WorldProp(PropType.COLUMN, px(22, 5).first, px(22, 5).second, 13f),
                WorldProp(PropType.COLUMN, px(30, 5).first, px(30, 5).second, 13f),
                WorldProp(PropType.BRAZIER, px(23, 10).first, px(23, 10).second, 10f),
                WorldProp(PropType.BRAZIER, px(29, 10).first, px(29, 10).second, 10f),
                WorldProp(PropType.COAST_ROCK, px(9, 16).first, px(9, 16).second, 12f),
                WorldProp(PropType.COAST_ROCK, px(25, 16).first, px(25, 16).second, 12f),
                WorldProp(PropType.FALLEN_COLUMN, px(15, 15).first, px(15, 15).second, 11f),
                WorldProp(PropType.AMPHORA, px(24, 9).first, px(24, 9).second, 7f),
                WorldProp(PropType.AMPHORA, px(16, 13).first, px(16, 13).second, 7f),
                WorldProp(PropType.TEMPLE_SHRINE, px(27, 3).first, px(27, 3).second, 18f),
                WorldProp(PropType.ROCK, px(17, 7).first, px(17, 7).second, 14f),
            ),
            portals = listOf(
                WorldPortal("p_sir_arc", RegionId.ARCADIA, px(2, 13).first, px(2, 13).second, px(31, 13).first, px(31, 13).second, "Valle de Helos"),
                WorldPortal("p_sir_cre", RegionId.CRETE, px(32, 13).first, px(32, 13).second, px(3, 13).first, px(3, 13).second, "Laberinto de Creta"),
            ),
            npcs = listOf(
                WorldNpc("odiseo_e", "Capitán Nicias", "Flota de Atenas", px(7, 13).first, px(7, 13).second, 0xFF285C9E, 0xFF4F3824, FactionId.ATHENS, "Interrumpe el canto de las Sirenas con tu golpe interruptor (4) antes de que te ralenticen y empujen.", hasQuestMarker = true),
            ),
            crops = emptyList(),
            chests = listOf(
                TreasureChest("ch_sir_1", RegionId.SIRENS, px(10, 4).first, px(10, 4).second, drachmas = 75, obols = 18, itemId = "w_hoja_mares", matId = "pluma", matCount = 3),
                TreasureChest("ch_sir_2", RegionId.SIRENS, px(30, 15).first, px(30, 15).second, drachmas = 80, obols = 20, itemId = "c_capa_sirena", matId = "polvo", matCount = 2),
            ),
            nodes = listOf(
                HarvestNode("n_s1", RegionId.SIRENS, HarvestKind.ORE_BRONZE, px(16, 4).first, px(16, 4).second),
                HarvestNode("n_s2", RegionId.SIRENS, HarvestKind.HERB_LUNAR, px(19, 15).first, px(19, 15).second),
            ),
            critters = listOf(
                critter("cr_s1", "🕊️", 0xFFFFFFFF, px(14, 15), 42f),
                critter("cr_s2", "🦀", 0xFFE0614A, px(12, 16), 16f),
            ),
            spawnX = sx,
            spawnY = sy,
            relicX = rx,
            relicY = ry,
            puzzles = listOf(
                PuzzleElement("pz_sir_m1", RegionId.SIRENS, PuzzleKind.SOLAR_MIRROR, px(21, 10).first, px(21, 10).second, orderIndex = 1, targetAngle = 0, angleStep = 2),
                PuzzleElement("pz_sir_m2", RegionId.SIRENS, PuzzleKind.SOLAR_MIRROR, px(24, 12).first, px(24, 12).second, orderIndex = 2, targetAngle = 3, angleStep = 1),
            ),
            initialEnemies = {
                listOf(
                    makeEnemy("e_s_c1", EnemyKind.CRAB_GIANT, px(13, 14)),
                    makeEnemy("e_s_t1", EnemyKind.TRITON, px(20, 13)),
                    makeEnemy("e_s_h1", EnemyKind.HARPY, px(14, 9)),
                    makeEnemy("e_s_s1", EnemyKind.SIREN, px(22, 15)),
                    makeEnemy("e_s_s2", EnemyKind.SIREN, px(18, 9)),
                    makeEnemy("e_s_boss", EnemyKind.BOSS_SCYLLA, px(27, 7)),
                )
            },
        )
    }

    private fun buildLerna(): RegionMapData {
        val g = makeBlank(TileType.GRASS)
        fillRect(g, 4, 4, 11, 9, TileType.SWAMP_WATER)
        fillRect(g, 22, 17, 31, 23, TileType.SWAMP_WATER)
        fillRect(g, 13, 12, 22, 17, TileType.MARBLE)
        fillRect(g, 15, 2, 18, 25, TileType.DIRT)
        fillRect(g, 11, 3, 23, 9, TileType.STONE_FLOOR)

        val (sx, sy) = px(16, 24)
        val (rx, ry) = px(17, 3)

        return RegionMapData(
            id = RegionId.LERNA,
            tiles = g,
            props = listOf(
                WorldProp(PropType.HERMES_SHRINE, px(14, 15).first, px(14, 15).second, 13f),
                WorldProp(PropType.RUIN_ARCH, px(16, 10).first, px(16, 10).second, 12f),
                WorldProp(PropType.LORE_STELE, px(21, 14).first, px(21, 14).second, 12f),
                WorldProp(PropType.BRAZIER, px(12, 9).first, px(12, 9).second, 10f),
                WorldProp(PropType.BRAZIER, px(22, 9).first, px(22, 9).second, 10f),
                WorldProp(PropType.CYPRESS_TREE, px(5, 16).first, px(5, 16).second, 13f),
                WorldProp(PropType.CYPRESS_TREE, px(8, 21).first, px(8, 21).second, 13f),
                WorldProp(PropType.CYPRESS_TREE, px(28, 7).first, px(28, 7).second, 13f),
                WorldProp(PropType.CYPRESS_TREE, px(31, 12).first, px(31, 12).second, 13f),
                WorldProp(PropType.FALLEN_COLUMN, px(13, 18).first, px(13, 18).second, 11f),
                WorldProp(PropType.BUSH, px(19, 19).first, px(19, 19).second, 0f),
                WorldProp(PropType.BUSH, px(6, 12).first, px(6, 12).second, 0f),
                WorldProp(PropType.AMPHORA, px(14, 13).first, px(14, 13).second, 7f),
                WorldProp(PropType.AMPHORA, px(19, 13).first, px(19, 13).second, 7f),
                WorldProp(PropType.OBELISK, px(7, 13).first, px(7, 13).second, 14f),
            ),
            portals = listOf(
                WorldPortal("p_ler_arc", RegionId.ARCADIA, px(16, 25).first, px(16, 25).second, px(16, 4).first, px(16, 4).second, "Valle de Helos"),
                WorldPortal("p_ler_oly", RegionId.OLYMPUS, px(33, 13).first, px(33, 13).second, px(4, 13).first, px(4, 13).second, "Monte Olimpo"),
            ),
            npcs = listOf(
                WorldNpc("lira", "Lira", "Alquimista de Delfos", px(15, 13).first, px(15, 13).second, 0xFF285C4E, 0xFF2B2B38, FactionId.DELPHI, "El agua tóxica envenena a los incautos. Esquiva la mirada de las Medusas y vence a la Hidra en el norte.", hasQuestMarker = true),
            ),
            crops = listOf(
                CropPlot("c_l1", RegionId.LERNA, px(11, 18).first, px(11, 18).second, 3, 1f),
                CropPlot("c_l2", RegionId.LERNA, px(12, 18).first, px(12, 18).second, 1, 0.3f),
            ),
            chests = listOf(
                TreasureChest("ch_ler_1", RegionId.LERNA, px(4, 21).first, px(4, 21).second, drachmas = 90, obols = 24, itemId = "h_corona_lunar", matId = "escama", matCount = 2),
                TreasureChest("ch_ler_2", RegionId.LERNA, px(29, 4).first, px(29, 4).second, drachmas = 95, obols = 24, itemId = "c_capa_lunar", matId = "lunar", matCount = 3),
            ),
            nodes = listOf(
                HarvestNode("n_l1", RegionId.LERNA, HarvestKind.HERB_LUNAR, px(8, 11).first, px(8, 11).second),
                HarvestNode("n_l2", RegionId.LERNA, HarvestKind.HERB_LUNAR, px(25, 13).first, px(25, 13).second),
                HarvestNode("n_l3", RegionId.LERNA, HarvestKind.ORE_OBSIDIAN, px(29, 15).first, px(29, 15).second),
            ),
            critters = listOf(
                critter("cr_l1", "✨", 0xFF8EF086, px(10, 14), 18f),
                critter("cr_l2", "✨", 0xFF8EF086, px(24, 10), 18f),
            ),
            spawnX = sx,
            spawnY = sy,
            relicX = rx,
            relicY = ry,
            puzzles = listOf(
                PuzzleElement("pz_ler_p1", RegionId.LERNA, PuzzleKind.PRESSURE_PLATE, px(12, 14).first, px(12, 14).second, orderIndex = 1),
                PuzzleElement("pz_ler_p2", RegionId.LERNA, PuzzleKind.PRESSURE_PLATE, px(20, 14).first, px(20, 14).second, orderIndex = 2),
            ),
            crackedWalls = listOf(
                CrackedWall("cw_ler_1", RegionId.LERNA, px(24, 8).first, px(24, 8).second),
            ),
            initialEnemies = {
                listOf(
                    makeEnemy("e_l_m1", EnemyKind.MEDUSA, px(10, 16)),
                    makeEnemy("e_l_p1", EnemyKind.PYTHON, px(25, 11)),
                    makeEnemy("e_l_d1", EnemyKind.DRYAD, px(8, 18)),
                    makeEnemy("e_l_m2", EnemyKind.MEDUSA, px(26, 6)),
                    makeEnemy("e_l_boss", EnemyKind.BOSS_HYDRA, px(17, 6)),
                )
            },
        )
    }

    private fun buildCrete(): RegionMapData {
        val g = makeBlank(TileType.STONE_FLOOR)
        // Labyrinth walls with wide playable corridors
        fillRect(g, 8, 4, 9, 18, TileType.WALL)
        fillRect(g, 15, 9, 16, 23, TileType.WALL)
        fillRect(g, 22, 4, 23, 18, TileType.WALL)
        fillRect(g, 2, 12, 33, 14, TileType.DIRT)
        fillRect(g, 24, 3, 33, 11, TileType.MARBLE)

        val (sx, sy) = px(3, 13)
        val (rx, ry) = px(30, 4)

        return RegionMapData(
            id = RegionId.CRETE,
            tiles = g,
            props = listOf(
                WorldProp(PropType.HERMES_SHRINE, px(5, 11).first, px(5, 11).second, 13f),
                WorldProp(PropType.ANVIL, px(6, 15).first, px(6, 15).second, 14f),
                WorldProp(PropType.LORE_STELE, px(12, 8).first, px(12, 8).second, 12f),
                WorldProp(PropType.BRAZIER, px(12, 11).first, px(12, 11).second, 10f),
                WorldProp(PropType.BRAZIER, px(19, 11).first, px(19, 11).second, 10f),
                WorldProp(PropType.BRAZIER, px(26, 10).first, px(26, 10).second, 10f),
                WorldProp(PropType.COLUMN, px(25, 5).first, px(25, 5).second, 13f),
                WorldProp(PropType.COLUMN, px(31, 9).first, px(31, 9).second, 13f),
                WorldProp(PropType.FALLEN_COLUMN, px(11, 16).first, px(11, 16).second, 11f),
                WorldProp(PropType.AMPHORA, px(6, 12).first, px(6, 12).second, 7f),
                WorldProp(PropType.AMPHORA, px(13, 14).first, px(13, 14).second, 7f),
                WorldProp(PropType.TEMPLE_SHRINE, px(30, 3).first, px(30, 3).second, 18f),
            ),
            portals = listOf(
                WorldPortal("p_cre_sir", RegionId.SIRENS, px(2, 13).first, px(2, 13).second, px(30, 13).first, px(30, 13).second, "Costa de las Sirenas"),
                WorldPortal("p_cre_tar", RegionId.TARTARUS, px(32, 22).first, px(32, 22).second, px(4, 13).first, px(4, 13).second, "Tártaro"),
            ),
            npcs = listOf(
                WorldNpc("ariadna", "Ariadna", "Guía de Creta", px(5, 14).first, px(5, 14).second, 0xFFF7F3E8, 0xFF2B1C12, FactionId.SPARTA, "En esta mazmorra aguarda el Minotauro. Cuando trace una línea roja, esquiva hacia un lado para que se aturda.", hasQuestMarker = true),
            ),
            crops = emptyList(),
            chests = listOf(
                TreasureChest("ch_cre_1", RegionId.CRETE, px(12, 22).first, px(12, 22).second, drachmas = 120, obols = 30, itemId = "w_martillo_hefesto", matId = "obsidiana", matCount = 3),
                TreasureChest("ch_cre_2", RegionId.CRETE, px(28, 19).first, px(28, 19).second, drachmas = 130, obols = 32, itemId = "h_yelmo_esparta", matId = "igneo", matCount = 2),
            ),
            nodes = listOf(
                HarvestNode("n_c1", RegionId.CRETE, HarvestKind.ORE_OBSIDIAN, px(12, 6).first, px(12, 6).second),
                HarvestNode("n_c2", RegionId.CRETE, HarvestKind.ORE_BRONZE, px(19, 18).first, px(19, 18).second),
            ),
            critters = listOf(
                critter("cr_c1", "🔥", 0xFFFF9A52, px(19, 12), 14f),
            ),
            spawnX = sx,
            spawnY = sy,
            relicX = rx,
            relicY = ry,
            puzzles = listOf(
                PuzzleElement("pz_cre_p1", RegionId.CRETE, PuzzleKind.PRESSURE_PLATE, px(11, 13).first, px(11, 13).second, orderIndex = 1),
                PuzzleElement("pz_cre_p2", RegionId.CRETE, PuzzleKind.PRESSURE_PLATE, px(18, 13).first, px(18, 13).second, orderIndex = 2),
            ),
            crackedWalls = listOf(
                CrackedWall("cw_cre_1", RegionId.CRETE, px(15, 16).first, px(15, 16).second),
            ),
            initialEnemies = {
                listOf(
                    makeEnemy("e_c_a1", EnemyKind.AUTOMATON, px(12, 13)),
                    makeEnemy("e_c_c1", EnemyKind.CYCLOPS, px(19, 13)),
                    makeEnemy("e_c_a2", EnemyKind.AUTOMATON, px(19, 6)),
                    makeEnemy("e_c_d1", EnemyKind.DARK_HOPLITE, px(26, 17)),
                    makeEnemy("e_c_boss", EnemyKind.BOSS_MINOTAUR, px(29, 7)),
                )
            },
        )
    }

    private fun buildOlympus(): RegionMapData {
        val g = makeBlank(TileType.CLOUD)
        fillRect(g, 6, 3, 28, 24, TileType.MARBLE)
        fillRect(g, 2, 12, 8, 15, TileType.MARBLE)
        fillRect(g, 8, 18, 12, 22, TileType.WATER)
        fillRect(g, 22, 18, 26, 22, TileType.WATER)

        val (sx, sy) = px(4, 13)
        val (rx, ry) = px(17, 4)

        return RegionMapData(
            id = RegionId.OLYMPUS,
            tiles = g,
            props = listOf(
                WorldProp(PropType.HERMES_SHRINE, px(10, 14).first, px(10, 14).second, 13f),
                WorldProp(PropType.COLUMN, px(10, 5).first, px(10, 5).second, 13f),
                WorldProp(PropType.COLUMN, px(24, 5).first, px(24, 5).second, 13f),
                WorldProp(PropType.COLUMN, px(10, 12).first, px(10, 12).second, 13f),
                WorldProp(PropType.COLUMN, px(24, 12).first, px(24, 12).second, 13f),
                WorldProp(PropType.BRAZIER, px(13, 10).first, px(13, 10).second, 10f),
                WorldProp(PropType.BRAZIER, px(21, 10).first, px(21, 10).second, 10f),
                WorldProp(PropType.STATUE, px(17, 15).first, px(17, 15).second, 15f),
                WorldProp(PropType.LORE_STELE, px(14, 16).first, px(14, 16).second, 12f),
                WorldProp(PropType.OBELISK, px(12, 4).first, px(12, 4).second, 14f),
                WorldProp(PropType.OBELISK, px(22, 4).first, px(22, 4).second, 14f),
            ),
            portals = listOf(
                WorldPortal("p_oly_ler", RegionId.LERNA, px(3, 13).first, px(3, 13).second, px(31, 13).first, px(31, 13).second, "Pantano de Lerna"),
                WorldPortal("p_oly_tar", RegionId.TARTARUS, px(27, 13).first, px(27, 13).second, px(4, 13).first, px(4, 13).second, "Tártaro"),
            ),
            npcs = listOf(
                WorldNpc("atenea_eco", "Eco de Atenea", "Guardia del Olimpo", px(17, 19).first, px(17, 19).second, 0xFFD9C07E, 0xFF3E4C5E, FactionId.OLYMPUS_GUARD, "La lluvia potencia los rayos. Interrumpe al Eco de Tifón y reclama el poder celestial.", hasQuestMarker = true),
            ),
            crops = emptyList(),
            chests = listOf(
                TreasureChest("ch_oly_1", RegionId.OLYMPUS, px(26, 8).first, px(26, 8).second, drachmas = 180, obols = 40, itemId = "h_corona_olimpo", matId = "icor", matCount = 2),
            ),
            nodes = listOf(
                HarvestNode("n_o1", RegionId.OLYMPUS, HarvestKind.HERB_LUNAR, px(8, 7).first, px(8, 7).second),
                HarvestNode("n_o2", RegionId.OLYMPUS, HarvestKind.ORE_OBSIDIAN, px(26, 16).first, px(26, 16).second),
            ),
            critters = listOf(
                critter("cr_o1", "🕊️", 0xFFFFE699, px(17, 11), 36f),
                critter("cr_o2", "✨", 0xFF7FD4FF, px(12, 9), 24f),
            ),
            spawnX = sx,
            spawnY = sy,
            relicX = rx,
            relicY = ry,
            initialEnemies = {
                listOf(
                    makeEnemy("e_o_ch1", EnemyKind.CHIMERA, px(12, 13)),
                    makeEnemy("e_o_t1", EnemyKind.TITAN, px(22, 13)),
                    makeEnemy("e_o_ch2", EnemyKind.CHIMERA, px(17, 11)),
                    makeEnemy("e_o_boss", EnemyKind.BOSS_TYPHON, px(17, 6)),
                )
            },
        )
    }

    private fun buildTartarus(): RegionMapData {
        val g = makeBlank(TileType.STONE_FLOOR)
        fillRect(g, 4, 4, 12, 8, TileType.LAVA)
        fillRect(g, 23, 18, 32, 24, TileType.LAVA)
        fillRect(g, 13, 19, 19, 24, TileType.LAVA)
        fillRect(g, 20, 3, 32, 12, TileType.MARBLE)
        fillRect(g, 2, 12, 31, 15, TileType.DIRT)

        val (sx, sy) = px(4, 13)
        val (rx, ry) = px(29, 4)

        return RegionMapData(
            id = RegionId.TARTARUS,
            tiles = g,
            props = listOf(
                WorldProp(PropType.HERMES_SHRINE, px(8, 12).first, px(8, 12).second, 13f),
                WorldProp(PropType.ANVIL, px(9, 15).first, px(9, 15).second, 14f),
                WorldProp(PropType.LORE_STELE, px(15, 11).first, px(15, 11).second, 12f),
                WorldProp(PropType.BRAZIER, px(19, 4).first, px(19, 4).second, 10f),
                WorldProp(PropType.BRAZIER, px(19, 11).first, px(19, 11).second, 10f),
                WorldProp(PropType.BRAZIER, px(31, 11).first, px(31, 11).second, 10f),
                WorldProp(PropType.OBELISK, px(22, 15).first, px(22, 15).second, 14f),
            ),
            portals = listOf(
                WorldPortal("p_tar_oly", RegionId.OLYMPUS, px(2, 13).first, px(2, 13).second, px(25, 13).first, px(25, 13).second, "Monte Olimpo"),
                WorldPortal("p_tar_cre", RegionId.CRETE, px(16, 2).first, px(16, 2).second, px(30, 20).first, px(30, 20).second, "Laberinto de Creta"),
            ),
            npcs = listOf(
                WorldNpc("caronte", "Caronte", "Barquero del Abismo", px(7, 14).first, px(7, 14).second, 0xFF2B2438, 0xFF8C8FA6, FactionId.DELPHI, "Has descendido al encuentro final. La Sombra de Cronos es un Jefe de Banda implacable.", hasQuestMarker = true),
            ),
            crops = emptyList(),
            chests = listOf(
                TreasureChest("ch_tar_1", RegionId.TARTARUS, px(5, 22).first, px(5, 22).second, drachmas = 240, obols = 55, itemId = "m_sello_olimpo", matId = "icor", matCount = 3),
            ),
            nodes = listOf(
                HarvestNode("n_t1", RegionId.TARTARUS, HarvestKind.ORE_OBSIDIAN, px(11, 17).first, px(11, 17).second),
                HarvestNode("n_t2", RegionId.TARTARUS, HarvestKind.ORE_OBSIDIAN, px(27, 15).first, px(27, 15).second),
            ),
            critters = listOf(
                critter("cr_t1", "🔥", 0xFFFF6E1A, px(16, 13), 22f),
                critter("cr_t2", "🔥", 0xFFFFAE42, px(24, 9), 26f),
            ),
            spawnX = sx,
            spawnY = sy,
            relicX = rx,
            relicY = ry,
            initialEnemies = {
                listOf(
                    makeEnemy("e_t_ce1", EnemyKind.CERBERUS, px(13, 13)),
                    makeEnemy("e_t_s1", EnemyKind.SHADE, px(19, 15)),
                    makeEnemy("e_t_c1", EnemyKind.CYCLOPS, px(12, 20)),
                    makeEnemy("e_t_boss", EnemyKind.BOSS_CHRONOS, px(26, 7)),
                )
            },
        )
    }

    private fun buildArena(): RegionMapData {
        val g = makeBlank(TileType.STONE_FLOOR)
        fillRect(g, 9, 6, 27, 22, TileType.MARBLE)
        fillRect(g, 11, 8, 25, 20, TileType.SAND)

        val (sx, sy) = px(18, 19)
        return RegionMapData(
            id = RegionId.ARENA,
            tiles = g,
            props = listOf(
                WorldProp(PropType.COLUMN, px(9, 6).first, px(9, 6).second, 13f),
                WorldProp(PropType.COLUMN, px(27, 6).first, px(27, 6).second, 13f),
                WorldProp(PropType.COLUMN, px(9, 22).first, px(9, 22).second, 13f),
                WorldProp(PropType.COLUMN, px(27, 22).first, px(27, 22).second, 13f),
                WorldProp(PropType.BRAZIER, px(14, 6).first, px(14, 6).second, 10f),
                WorldProp(PropType.BRAZIER, px(22, 6).first, px(22, 6).second, 10f),
            ),
            portals = listOf(
                WorldPortal("p_arn_arc", RegionId.ARCADIA, px(18, 22).first, px(18, 22).second, px(16, 23).first, px(16, 23).second, "Volver a Helos"),
            ),
            npcs = listOf(
                WorldNpc("heraldo", "Heraldo Milón", "Maestro de la Arena", px(13, 20).first, px(13, 20).second, 0xFFD9AC4E, 0xFF3A2416, FactionId.OLYMPUS_GUARD, "Enfrenta oleadas de Campeones IA para ganar Emblemas del Olimpo.", canEnterArenaText()),
            ),
            crops = emptyList(),
            chests = emptyList(),
            nodes = emptyList(),
            critters = emptyList(),
            spawnX = sx,
            spawnY = sy,
            relicX = -999f,
            relicY = -999f,
            initialEnemies = {
                listOf(makeEnemy("e_arena_1", EnemyKind.CHAMPION_AI, px(18, 10)))
            },
        )
    }

    private fun canEnterArenaText(): Boolean = true
}
