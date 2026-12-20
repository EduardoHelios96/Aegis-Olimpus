package com.example.game

enum class QuestKind { MAIN, SIDE }

enum class QuestGoalType {
    TALK_NPC,
    KILL_REGION_ANY,
    KILL_KIND,
    CLAIM_RELIC,
    BREAK_AMPHORAS,
    OPEN_CHEST,
    HARVEST_NODE,
    READ_STELE,
}

data class QuestDef(
    val id: String,
    val title: String,
    val region: RegionId,
    val kind: QuestKind,
    val giverNpcId: String,
    val goalType: QuestGoalType,
    val targetCount: Int,
    val targetEnemyKind: EnemyKind? = null,
    val description: String,
    val rewardXp: Int,
    val rewardDrachmas: Int,
    val rewardObols: Int,
    val rewardRep: Int,
    val rewardItemId: String? = null,
    val prereqQuestId: String? = null,
)

data class QuestProgress(
    val questId: String,
    val progress: Int = 0,
    val completed: Boolean = false,
    val turnedIn: Boolean = false,
)

object QuestCatalog {
    val ALL: List<QuestDef> = listOf(
        // === MAIN CHAIN (1 per biome, auto-tracked by progress & region!) ===
        QuestDef(
            id = "m_helos_talk", title = "El Llamado de la Égida", region = RegionId.ARCADIA,
            kind = QuestKind.MAIN, giverNpcId = "casandra", goalType = QuestGoalType.TALK_NPC, targetCount = 1,
            description = "Habla con Casandra en el santuario de Helos para iniciar tu odisea.",
            rewardXp = 35, rewardDrachmas = 30, rewardObols = 8, rewardRep = 15,
        ),
        QuestDef(
            id = "m_helos_relic", title = "El Jabalí de Erimanto", region = RegionId.ARCADIA,
            kind = QuestKind.MAIN, giverNpcId = "casandra", goalType = QuestGoalType.CLAIM_RELIC, targetCount = 1,
            description = "Derrota al Jabalí de Erimanto y reclama la reliquia de Helos.",
            rewardXp = 110, rewardDrachmas = 80, rewardObols = 20, rewardRep = 25,
            rewardItemId = "a_tunica_delfos", prereqQuestId = "m_helos_talk",
        ),
        QuestDef(
            id = "m_sirens_relic", title = "Canto de las Mareas", region = RegionId.SIRENS,
            kind = QuestKind.MAIN, giverNpcId = "odiseo_e", goalType = QuestGoalType.CLAIM_RELIC, targetCount = 1,
            description = "Vence al Eco de Escila y reclama la reliquia de la Costa de las Sirenas.",
            rewardXp = 160, rewardDrachmas = 110, rewardObols = 25, rewardRep = 30,
            rewardItemId = "w_lanza_arcadia",
        ),
        QuestDef(
            id = "m_lerna_relic", title = "Veneno en la Ciénaga", region = RegionId.LERNA,
            kind = QuestKind.MAIN, giverNpcId = "lira", goalType = QuestGoalType.CLAIM_RELIC, targetCount = 1,
            description = "Derrota a la Hidra de Lerna y purifica la reliquia del pantano.",
            rewardXp = 220, rewardDrachmas = 140, rewardObols = 32, rewardRep = 35,
            rewardItemId = "a_toga_oraculo",
        ),
        QuestDef(
            id = "m_crete_relic", title = "Corazón del Laberinto", region = RegionId.CRETE,
            kind = QuestKind.MAIN, giverNpcId = "ariadna", goalType = QuestGoalType.CLAIM_RELIC, targetCount = 1,
            description = "Supera al Minotauro de Creta y obtén la reliquia del laberinto.",
            rewardXp = 290, rewardDrachmas = 180, rewardObols = 40, rewardRep = 40,
            rewardItemId = "w_filo_lunar",
        ),
        QuestDef(
            id = "m_olympus_relic", title = "Trono del Trueno", region = RegionId.OLYMPUS,
            kind = QuestKind.MAIN, giverNpcId = "atenea_eco", goalType = QuestGoalType.CLAIM_RELIC, targetCount = 1,
            description = "Interrumpe al Eco de Tifón y reclama la reliquia celestial del Olimpo.",
            rewardXp = 360, rewardDrachmas = 240, rewardObols = 50, rewardRep = 45,
            rewardItemId = "a_atenea_blanca",
        ),
        QuestDef(
            id = "m_tartarus_relic", title = "El Fin del Tiempo", region = RegionId.TARTARUS,
            kind = QuestKind.MAIN, giverNpcId = "caronte", goalType = QuestGoalType.CLAIM_RELIC, targetCount = 1,
            description = "Sella a la Sombra de Cronos en el abismo del Tártaro.",
            rewardXp = 500, rewardDrachmas = 350, rewardObols = 80, rewardRep = 60,
            rewardItemId = "w_rayo_olimpo",
        ),

        // === SIDE QUESTS (2–3 per biome!) ===
        // Helos
        QuestDef(
            id = "s_helos_satyrs", title = "Sátiros del Olivar", region = RegionId.ARCADIA,
            kind = QuestKind.SIDE, giverNpcId = "guardia_h1", goalType = QuestGoalType.KILL_KIND, targetCount = 2,
            targetEnemyKind = EnemyKind.SATYR,
            description = "Expulsa a los Sátiros que hostigan los caminos de Helos.",
            rewardXp = 60, rewardDrachmas = 45, rewardObols = 10, rewardRep = 15,
        ),
        QuestDef(
            id = "s_helos_amphoras", title = "Reliquias de Barro", region = RegionId.ARCADIA,
            kind = QuestKind.SIDE, giverNpcId = "doron", goalType = QuestGoalType.BREAK_AMPHORAS, targetCount = 2,
            description = "Rompe ánforas antiguas en Helos para recuperar bronce y hierbas.",
            rewardXp = 45, rewardDrachmas = 35, rewardObols = 8, rewardRep = 10,
        ),
        QuestDef(
            id = "s_helos_chest", title = "Botín del Valle", region = RegionId.ARCADIA,
            kind = QuestKind.SIDE, giverNpcId = "doron", goalType = QuestGoalType.OPEN_CHEST, targetCount = 1,
            description = "Abre un cofre oculto en el Valle de Helos.",
            rewardXp = 50, rewardDrachmas = 40, rewardObols = 10, rewardRep = 10,
        ),

        // Costa de las Sirenas
        QuestDef(
            id = "s_sirens_tritons", title = "Guardias del Coral", region = RegionId.SIRENS,
            kind = QuestKind.SIDE, giverNpcId = "odiseo_e", goalType = QuestGoalType.KILL_REGION_ANY, targetCount = 3,
            description = "Derrota a 3 criaturas costeras (Sirenas, Arpías o Tritones).",
            rewardXp = 100, rewardDrachmas = 75, rewardObols = 18, rewardRep = 20,
        ),
        QuestDef(
            id = "s_sirens_stele", title = "Crónicas del Egeo", region = RegionId.SIRENS,
            kind = QuestKind.SIDE, giverNpcId = "odiseo_e", goalType = QuestGoalType.READ_STELE, targetCount = 1,
            description = "Lee la estela de lore en la calzada de mármol de la costa.",
            rewardXp = 70, rewardDrachmas = 50, rewardObols = 12, rewardRep = 15,
        ),

        // Pantano de Lerna
        QuestDef(
            id = "s_lerna_medusas", title = "Mirada de Piedra", region = RegionId.LERNA,
            kind = QuestKind.SIDE, giverNpcId = "lira", goalType = QuestGoalType.KILL_KIND, targetCount = 2,
            targetEnemyKind = EnemyKind.MEDUSA,
            description = "Abate a 2 Gorgonas/Medusas en las ciénagas de Lerna.",
            rewardXp = 140, rewardDrachmas = 95, rewardObols = 22, rewardRep = 20,
        ),
        QuestDef(
            id = "s_lerna_harvest", title = "Esencia Lunar", region = RegionId.LERNA,
            kind = QuestKind.SIDE, giverNpcId = "lira", goalType = QuestGoalType.HARVEST_NODE, targetCount = 2,
            description = "Recolecta vetas o Flores Lunares en el Pantano de Lerna.",
            rewardXp = 90, rewardDrachmas = 65, rewardObols = 15, rewardRep = 15,
        ),

        // Laberinto de Creta
        QuestDef(
            id = "s_crete_talos", title = "Bronce de Talos", region = RegionId.CRETE,
            kind = QuestKind.SIDE, giverNpcId = "ariadna", goalType = QuestGoalType.KILL_KIND, targetCount = 2,
            targetEnemyKind = EnemyKind.AUTOMATON,
            description = "Destruye 2 Autómatas de Talos en el laberinto.",
            rewardXp = 175, rewardDrachmas = 125, rewardObols = 26, rewardRep = 25,
        ),
        QuestDef(
            id = "s_crete_stele", title = "Secretos de Dédalo", region = RegionId.CRETE,
            kind = QuestKind.SIDE, giverNpcId = "ariadna", goalType = QuestGoalType.READ_STELE, targetCount = 1,
            description = "Inspecciona la estela grabada en el corazón de Creta.",
            rewardXp = 110, rewardDrachmas = 80, rewardObols = 16, rewardRep = 18,
        ),

        // Monte Olimpo
        QuestDef(
            id = "s_olympus_chimeras", title = "Furia Alada", region = RegionId.OLYMPUS,
            kind = QuestKind.SIDE, giverNpcId = "atenea_eco", goalType = QuestGoalType.KILL_REGION_ANY, targetCount = 3,
            description = "Purifica a 3 bestias celestiales en el Monte Olimpo.",
            rewardXp = 220, rewardDrachmas = 155, rewardObols = 32, rewardRep = 28,
        ),
        QuestDef(
            id = "s_olympus_stele", title = "Pacto del Trueno", region = RegionId.OLYMPUS,
            kind = QuestKind.SIDE, giverNpcId = "atenea_eco", goalType = QuestGoalType.READ_STELE, targetCount = 1,
            description = "Lee la estela de Atenea en la plaza del Olimpo.",
            rewardXp = 140, rewardDrachmas = 100, rewardObols = 20, rewardRep = 20,
        ),

        // Tártaro
        QuestDef(
            id = "s_tartarus_hounds", title = "Sabuesos del Abismo", region = RegionId.TARTARUS,
            kind = QuestKind.SIDE, giverNpcId = "caronte", goalType = QuestGoalType.KILL_REGION_ANY, targetCount = 3,
            description = "Derrota a 3 guardianes (Cancerbero, Sombras o Cíclopes) en el Tártaro.",
            rewardXp = 280, rewardDrachmas = 195, rewardObols = 40, rewardRep = 35,
        ),
        QuestDef(
            id = "s_tartarus_stele", title = "Ecos de Cronos", region = RegionId.TARTARUS,
            kind = QuestKind.SIDE, giverNpcId = "caronte", goalType = QuestGoalType.READ_STELE, targetCount = 1,
            description = "Lee la estela del abismo junto al río de lava.",
            rewardXp = 170, rewardDrachmas = 120, rewardObols = 24, rewardRep = 22,
        ),
    )

    val MAP: Map<String, QuestDef> = ALL.associateBy { it.id }

    fun activeTrackerText(
        currentRegion: RegionId,
        relicsFound: Set<RegionId>,
        questProgress: Map<String, QuestProgress>,
        isTouchMode: Boolean,
        lang: GameLanguage = GameLanguage.ES,
    ): String {
        val useTag = GameI18n.t(lang, "btn_use")
        val interactHint = if (isTouchMode) "[$useTag]" else useTag
        // 1. Prioritize an active MAIN quest in the current region
        val regionMain = ALL.firstOrNull {
            it.kind == QuestKind.MAIN && it.region == currentRegion &&
                (questProgress[it.id]?.turnedIn != true) &&
                (it.region !in relicsFound || it.goalType != QuestGoalType.CLAIM_RELIC)
        }
        if (regionMain != null) {
            if (regionMain.id == "m_helos_talk" && currentRegion == RegionId.ARCADIA) {
                return GameI18n.t(lang, "toast_talk_casandra", interactHint)
            }
            val p = questProgress[regionMain.id]
            val qTitle = GameI18n.questTitle(lang, regionMain)
            val rTitle = GameI18n.regionTitle(lang, regionMain.region)
            return if (p?.completed == true) {
                GameI18n.t(lang, "quest_turn_in", qTitle, interactHint)
            } else {
                "$qTitle: $rTitle"
            }
        }
        // 2. Otherwise show any active SIDE quest in the current region
        val regionSide = ALL.firstOrNull {
            it.kind == QuestKind.SIDE && it.region == currentRegion &&
                questProgress[it.id] != null && questProgress[it.id]?.turnedIn != true
        }
        if (regionSide != null) {
            val p = questProgress[regionSide.id]!!
            val qTitle = GameI18n.questTitle(lang, regionSide)
            return if (p.completed) {
                GameI18n.t(lang, "quest_turn_in", qTitle, interactHint)
            } else {
                "$qTitle (${p.progress}/${regionSide.targetCount})"
            }
        }
        // 3. Otherwise guide to the next unclaimed relic region
        val nextRegion = listOf(
            RegionId.ARCADIA, RegionId.SIRENS, RegionId.LERNA,
            RegionId.CRETE, RegionId.OLYMPUS, RegionId.TARTARUS,
        ).firstOrNull { it !in relicsFound }
        return if (nextRegion != null) {
            val rTitle = GameI18n.regionTitle(lang, nextRegion)
            if (nextRegion == currentRegion) {
                GameI18n.t(lang, "quest_claim_relic", rTitle)
            } else {
                GameI18n.t(lang, "toast_quest_next", rTitle)
            }
        } else {
            GameI18n.t(lang, "toast_quest_done_all")
        }
    }
}
