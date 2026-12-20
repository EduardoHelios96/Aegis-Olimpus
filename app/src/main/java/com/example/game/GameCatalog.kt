package com.example.game

import kotlin.random.Random

object GameCatalog {
    const val TILE_SIZE = 36f
    const val MAP_COLS = 36
    const val MAP_ROWS = 28

    val SKIN_SWATCHES = listOf(0xFFF1CFB3, 0xFFE6BE98, 0xFFD19E72, 0xFFA77149, 0xFF70462B)
    val TUNIC_SWATCHES = listOf(0xFFF7F3E8, 0xFFECE6D8, 0xFF9E2B25, 0xFF285C9E, 0xFF2E6F4E, 0xFF6B3E8E)
    val CAPE_SWATCHES = listOf(0xFF1F4E7E, 0xFFC99B3B, 0xFF7E1F1F, 0xFF1E5D47, 0xFF5A2D73, 0xFFF4EFE4)
    val HAIR_SWATCHES = listOf(0xFF261A12, 0xFF5A3821, 0xFFB6833E, 0xFFD8C6A3, 0xFF8C3120, 0xFF3E4C5E)
    val EYE_SWATCHES = listOf(0xFF1A140C, 0xFF2C6EB5, 0xFF2F855A, 0xFF8C3A20, 0xFF8B5CF6, 0xFFD9AC4E)

    val MATERIALS: List<MaterialDef> = listOf(
        MaterialDef("bronce", "Bronce", "🥉"),
        MaterialDef("obsidiana", "Obsidiana", "🪨"),
        MaterialDef("olivo", "Olivo", "🌿"),
        MaterialDef("cuero", "Cuero", "🧶"),
        MaterialDef("hierba", "Hierba Sagrada", "🍃"),
        MaterialDef("pluma", "Pluma de Arpía", "🪶"),
        MaterialDef("lunar", "Flor Lunar", "🌙"),
        MaterialDef("escama", "Escama de Hidra", "🐍"),
        MaterialDef("igneo", "Núcleo Ígneo", "🔥"),
        MaterialDef("icor", "Icor Dorado", "✨"),
        MaterialDef("polvo", "Polvo Arcano", "🔮"),
        MaterialDef("pez", "Pez Dorado", "🐟"),
        MaterialDef("anguila", "Anguila del Egeo", "🐍"),
        MaterialDef("carpa_mitica", "Carpa de Tritón", "🐠"),
    )

    val MATERIAL_MAP: Map<String, MaterialDef> = MATERIALS.associateBy { it.id }

    val SET_BONUSES: List<SetBonusDef> = listOf(
        SetBonusDef("esparta", "Guardia de Esparta", 2, "+8 DEF · +35 HP", defBonus = 8, hpBonus = 35),
        SetBonusDef("lunar", "Caza Lunar", 2, "+8 ATQ · +6% Crít", atkBonus = 8, critBonus = 6),
        SetBonusDef("olimpo", "Legado del Olimpo", 2, "+15 ATQ · +10 DEF · +60 HP", atkBonus = 15, defBonus = 10, hpBonus = 60, critBonus = 6),
    )

    val ITEMS: List<ItemDef> = listOf(
        // Helmets
        ItemDef("h_casco_cuero", "Diadema de Viajero", EquipSlot.HELM, Rarity.COMMON, "🪖", 0xFF7A5633, defBonus = 2, hpBonus = 8, sellDrachmas = 12, description = "Protección ligera para la frente."),
        ItemDef("h_yelmo_esparta", "Yelmo Corintio", EquipSlot.HELM, Rarity.RARE, "🪖", 0xFFC99B3B, defBonus = 6, hpBonus = 25, setTag = "esparta", sellDrachmas = 38, description = "Cresta carmesí de los leones de Esparta."),
        ItemDef("h_corona_lunar", "Tiara de Artemisa", EquipSlot.HELM, Rarity.EPIC, "👑", 0xFF9AD0FF, atkBonus = 6, mpBonus = 25, critBonus = 6, setTag = "lunar", sellDrachmas = 62, description = "Brilla bajo la bruma de Lerna."),
        ItemDef("h_corona_olimpo", "Diadema Celestial", EquipSlot.HELM, Rarity.MYTHIC, "👑", 0xFFFFD863, atkBonus = 12, defBonus = 10, hpBonus = 50, critBonus = 6, setTag = "olimpo", sellDrachmas = 120, description = "Forjada con luz del Monte Olimpo."),

        // Shoulders
        ItemDef("sh_hombrera_bronce", "Guardahombros de Bronce", EquipSlot.SHOULDERS, Rarity.UNCOMMON, "🦾", 0xFFB07D3A, defBonus = 3, hpBonus = 14, sellDrachmas = 22, description = "Remaches firmes de Helos."),
        ItemDef("sh_hombrera_esparta", "Espalderas de Ares", EquipSlot.SHOULDERS, Rarity.RARE, "🦾", 0xFFB83B32, atkBonus = 5, defBonus = 5, setTag = "esparta", sellDrachmas = 42, description = "Impulsa cada embestida."),
        ItemDef("sh_hombrera_olimpo", "Hombreras del Trueno", EquipSlot.SHOULDERS, Rarity.MYTHIC, "⚡", 0xFF5DA9FF, atkBonus = 10, defBonus = 9, hpBonus = 40, setTag = "olimpo", sellDrachmas = 115, description = "Chisporrotean durante la tormenta."),

        // Capes
        ItemDef("c_capa_lino", "Manto de Helos", EquipSlot.CAPE, Rarity.COMMON, "🧣", 0xFF9E2B25, hpBonus = 10, sellDrachmas = 10, description = "Tejido tradicional mediterráneo."),
        ItemDef("c_capa_sirena", "Capa de Marea", EquipSlot.CAPE, Rarity.UNCOMMON, "🧣", 0xFF1F6E8C, defBonus = 3, mpBonus = 18, sellDrachmas = 26, description = "Repele la brisa marina."),
        ItemDef("c_capa_lunar", "Velo de la Cazadora", EquipSlot.CAPE, Rarity.EPIC, "🧣", 0xFF4B3D78, atkBonus = 7, critBonus = 7, mpBonus = 20, setTag = "lunar", sellDrachmas = 68, description = "Silencia cada paso en el pantano."),
        ItemDef("c_capa_cronos", "Manto de Cronos", EquipSlot.CAPE, Rarity.MYTHIC, "🧣", 0xFFD9AC4E, atkBonus = 11, defBonus = 8, hpBonus = 45, mpBonus = 30, setTag = "olimpo", sellDrachmas = 140, description = "Resiste el eco del Tártaro."),

        // Armor — Túnicas Blancas Clásicas y Corazas
        ItemDef("a_quiton_blanco", "Quitón Blanco de Helos", EquipSlot.ARMOR, Rarity.COMMON, "🤍", 0xFFF7F3E8, defBonus = 3, hpBonus = 18, sellDrachmas = 14, description = "Túnica clásica de lino blanco con cenefa dorada.", isWhiteTunic = true, trimColorHex = 0xFFD9AC4E),
        ItemDef("a_tunica_delfos", "Túnica Blanca de Delfos", EquipSlot.ARMOR, Rarity.RARE, "🧥", 0xFFFCFAF4, defBonus = 7, hpBonus = 36, mpBonus = 20, setTag = "esparta", sellDrachmas = 46, description = "Lino blanco puro con ribete azul del Egeo y oro.", isWhiteTunic = true, trimColorHex = 0xFF2869A8),
        ItemDef("a_toga_oraculo", "Toga del Oráculo", EquipSlot.ARMOR, Rarity.EPIC, "✨", 0xFFFFFFFF, defBonus = 10, hpBonus = 46, mpBonus = 32, critBonus = 5, setTag = "lunar", sellDrachmas = 78, description = "Velo marfil sagrado con greca azul y plata.", isWhiteTunic = true, trimColorHex = 0xFF4A90D9),
        ItemDef("a_atenea_blanca", "Armadura Blanca y Oro de Atenea", EquipSlot.ARMOR, Rarity.MYTHIC, "👑", 0xFFFFFDF7, defBonus = 19, hpBonus = 100, mpBonus = 30, critBonus = 5, setTag = "olimpo", sellDrachmas = 175, description = "Túnica y peto divinos de mármol blanco y oro puro.", isWhiteTunic = true, trimColorHex = 0xFFF5C962),
        ItemDef("a_tunica_lino", "Túnica de Lino", EquipSlot.ARMOR, Rarity.COMMON, "👕", 0xFFEFE7D6, defBonus = 2, hpBonus = 12, sellDrachmas = 12, description = "Cómoda para largas travesías.", isWhiteTunic = true, trimColorHex = 0xFF9E7B42),
        ItemDef("a_coraza_bronce", "Coraza Hoplita", EquipSlot.ARMOR, Rarity.RARE, "🦺", 0xFFC49238, defBonus = 8, hpBonus = 38, setTag = "esparta", sellDrachmas = 46, description = "Protege el pecho ante embestidas."),
        ItemDef("a_manto_cazador", "Cota de Escamas", EquipSlot.ARMOR, Rarity.EPIC, "🧥", 0xFF2D6E59, defBonus = 11, hpBonus = 48, mpBonus = 24, critBonus = 5, setTag = "lunar", sellDrachmas = 75, description = "Templada con escamas de Hidra."),
        ItemDef("a_armadura_titan", "Coraza Solar", EquipSlot.ARMOR, Rarity.MYTHIC, "👑", 0xFFF5C962, defBonus = 18, hpBonus = 95, mpBonus = 25, setTag = "olimpo", sellDrachmas = 155, description = "Armadura legendaria de los dioses."),

        // Weapons
        ItemDef("w_xifos", "Xifos de Bronce", EquipSlot.WEAPON, Rarity.COMMON, "⚔️", 0xFFD9E2EC, atkBonus = 6, sellDrachmas = 14, description = "Espada corta clásica de Helos."),
        ItemDef("w_baculo", "Báculo Astral", EquipSlot.WEAPON, Rarity.COMMON, "🪄", 0xFF7FD4FF, atkBonus = 7, mpBonus = 18, sellDrachmas = 14, description = "Canaliza destellos del santuario."),
        ItemDef("w_arco", "Arco de Tejo", EquipSlot.WEAPON, Rarity.COMMON, "🏹", 0xFFC49250, atkBonus = 7, critBonus = 5, sellDrachmas = 14, description = "Tensado con fibra de ciprés."),
        ItemDef("w_hoja_mares", "Sable de Coral", EquipSlot.WEAPON, Rarity.UNCOMMON, "🗡️", 0xFF4FB3D9, atkBonus = 11, critBonus = 4, sellDrachmas = 28, description = "Rescatado de un naufragio."),
        ItemDef("w_lanza_arcadia", "Lanza de Arcadia", EquipSlot.WEAPON, Rarity.RARE, "🗡️", 0xFFE5C15D, atkBonus = 15, critBonus = 7, sellDrachmas = 48, description = "Equilibrada para cazar bestias."),
        ItemDef("w_filo_lunar", "Hoja de Artemisa", EquipSlot.WEAPON, Rarity.EPIC, "🌙", 0xFF9CD1FF, atkBonus = 24, critBonus = 11, mpBonus = 18, setTag = "lunar", sellDrachmas = 82, description = "Brilla bajo la bruma plateada."),
        ItemDef("w_martillo_hefesto", "Mazo de la Fragua", EquipSlot.WEAPON, Rarity.EPIC, "🔨", 0xFFFF7A1A, atkBonus = 30, hpBonus = 25, sellDrachmas = 94, description = "Templado en lava del cráter."),
        ItemDef("w_rayo_olimpo", "Égida Relámpago", EquipSlot.WEAPON, Rarity.MYTHIC, "⚡", 0xFFFFE699, atkBonus = 42, critBonus = 15, mpBonus = 30, setTag = "olimpo", sellDrachmas = 185, description = "Arma mítica tocada por Zeus."),

        // Shields
        ItemDef("s_escudo_madera", "Escudo de Olivo", EquipSlot.SHIELD, Rarity.COMMON, "🛡️", 0xFF8C6239, defBonus = 3, hpBonus = 10, sellDrachmas = 10, description = "Liviano y fiable."),
        ItemDef("s_aspis_bronce", "Aspis de Bronce", EquipSlot.SHIELD, Rarity.RARE, "🛡️", 0xFFC99B3B, defBonus = 8, hpBonus = 28, setTag = "esparta", sellDrachmas = 42, description = "Grabado con el emblema espartano."),
        ItemDef("s_egida_dorada", "Égida Dorada", EquipSlot.SHIELD, Rarity.MYTHIC, "⚜️", 0xFFFFD863, defBonus = 16, hpBonus = 65, critBonus = 6, setTag = "olimpo", sellDrachmas = 165, description = "Refleja la cólera de los titanes."),

        // Amulets
        ItemDef("m_ojo_helos", "Talismán de Helos", EquipSlot.AMULET, Rarity.COMMON, "📿", 0xFFF5C962, hpBonus = 12, mpBonus = 10, sellDrachmas = 10, description = "Bendición sencilla de Casandra."),
        ItemDef("m_pluma_viento", "Colgante de Arpía", EquipSlot.AMULET, Rarity.RARE, "🪶", 0xFF9CD1FF, atkBonus = 6, critBonus = 8, sellDrachmas = 38, description = "Afila cada golpe."),
        ItemDef("m_nucleo_fuego", "Amuleto del Tártaro", EquipSlot.AMULET, Rarity.EPIC, "🔥", 0xFFFF6E2E, atkBonus = 12, hpBonus = 35, mpBonus = 20, sellDrachmas = 72, description = "Late con calor volcánico."),
        ItemDef("m_sello_olimpo", "Sello del Olimpo", EquipSlot.AMULET, Rarity.MYTHIC, "☀️", 0xFFFFE699, atkBonus = 16, defBonus = 9, hpBonus = 50, mpBonus = 35, critBonus = 10, setTag = "olimpo", sellDrachmas = 175, description = "Favor eterno de los dioses."),
    )

    val ITEM_MAP: Map<String, ItemDef> = ITEMS.associateBy { it.id }

    private val AFFIXES = listOf(
        Triple("del León", 3, 12),
        Triple("de la Tormenta", 4, 0),
        Triple("del Titán", 2, 24),
        Triple("del Céfiro", 2, 8),
        Triple("de la Aurora", 3, 16),
    )

    fun rollOwnedItem(defId: String, allowAffix: Boolean = true): OwnedItem {
        val def = ITEM_MAP[defId] ?: ITEMS.first()
        val affix = if (allowAffix && def.rarity != Rarity.COMMON && Random.nextInt(100) < 70) {
            AFFIXES.random()
        } else {
            null
        }
        val iLvl = def.rarity.iLvlBase + Random.nextInt(0, 7)
        return OwnedItem(
            instanceId = java.util.UUID.randomUUID().toString(),
            defId = def.id,
            iLvl = iLvl,
            affixName = affix?.first ?: "",
            affixAtk = affix?.second ?: 0,
            affixHp = affix?.third ?: 0,
            affixCrit = if (affix?.first == "del Céfiro") 4 else 0,
            durability = 100,
            maxDurability = 100,
            soulbound = def.rarity == Rarity.EPIC || def.rarity == Rarity.MYTHIC,
        )
    }

    val RECIPES: List<RecipeDef> = listOf(
        RecipeDef("r_pocion", "Poción de Ambrosía x2", "🧪", ProfessionType.ALCHEMY, "Restaura 55% HP y 35% MP.", 10, mapOf("hierba" to 2), outputPotions = 2),
        RecipeDef("r_pescado", "Banquete de Pez Dorado", "🍖", ProfessionType.COOKING, "Crea 2 pociones cálidas de viaje.", 8, mapOf("pez" to 1, "hierba" to 1), outputPotions = 2),
        RecipeDef("r_guiso_anguila", "Guiso de Anguila", "🍲", ProfessionType.COOKING, "Buff de Celeridad y Regeneración 60s.", 14, mapOf("anguila" to 1, "hierba" to 1), outputBuffDurationSec = 60f),
        RecipeDef("r_festin_triton", "Festín Mítico de Tritón", "🍽️", ProfessionType.COOKING, "Gran buff divino (ATQ/DEF/Regen) 90s.", 26, mapOf("carpa_mitica" to 1, "olivo" to 1), outputBuffDurationSec = 90f),
        RecipeDef("r_antorcha", "Antorchas de Olivo x3", "🔥", ProfessionType.BLACKSMITHING, "Ilumina la noche y los templos.", 5, mapOf("olivo" to 2), outputTorches = 3),
        RecipeDef("r_brasero_cur", "Brasero Curativo x2", "🪔", ProfessionType.ALCHEMY, "Despliega un aura de sanación lenta.", 16, mapOf("bronce" to 2, "hierba" to 2), outputBraziers = 2),
        RecipeDef("r_trampa_est", "Trampa de Estacas x2", "🪤", ProfessionType.BLACKSMITHING, "Daña, ralentiza y aturde enemigos.", 16, mapOf("bronce" to 2, "olivo" to 2), outputTraps = 2),
        RecipeDef("r_encanto", "Runa de Ares (Encantar Arma)", "✨", ProfessionType.ENCHANTING, "Añade +5 ATQ y +3 DEF al arma equipada.", 35, mapOf("polvo" to 2, "lunar" to 1), outputEnchant = true),
        RecipeDef("r_yelmo_esparta", "Yelmo Corintio", "🪖", ProfessionType.BLACKSMITHING, "Set de Esparta · +6 DEF · +25 HP", 42, mapOf("bronce" to 3, "cuero" to 2), outputItemId = "h_yelmo_esparta"),
        RecipeDef("r_hombrera_esparta", "Espalderas de Ares", "🦾", ProfessionType.BLACKSMITHING, "Set de Esparta · +5 ATQ · +5 DEF", 45, mapOf("bronce" to 4, "cuero" to 1), outputItemId = "sh_hombrera_esparta"),
        RecipeDef("r_lanza_arcadia", "Lanza de Arcadia", "🗡️", ProfessionType.BLACKSMITHING, "Raro · +15 ATQ · +7% Crít", 38, mapOf("bronce" to 3, "olivo" to 2), outputItemId = "w_lanza_arcadia"),
        RecipeDef("r_coraza_bronce", "Coraza Hoplita", "🦺", ProfessionType.BLACKSMITHING, "Set de Esparta · +8 DEF · +38 HP", 50, mapOf("bronce" to 4, "cuero" to 3), outputItemId = "a_coraza_bronce", factionReq = FactionId.SPARTA, repReq = 25),
        RecipeDef("r_filo_lunar", "Hoja de Artemisa", "🌙", ProfessionType.ALCHEMY, "Set Lunar · +24 ATQ · +11% Crít", 80, mapOf("lunar" to 3, "bronce" to 3, "pluma" to 2), outputItemId = "w_filo_lunar"),
        RecipeDef("r_manto_cazador", "Cota de Escamas", "🧥", ProfessionType.BLACKSMITHING, "Set Lunar · +11 DEF · +48 HP", 85, mapOf("escama" to 2, "cuero" to 3, "lunar" to 1), outputItemId = "a_manto_cazador"),
        RecipeDef("r_martillo_hefesto", "Mazo de la Fragua", "🔨", ProfessionType.BLACKSMITHING, "Épico · +30 ATQ · +25 HP", 105, mapOf("igneo" to 3, "obsidiana" to 3, "bronce" to 4), outputItemId = "w_martillo_hefesto"),
        RecipeDef("r_rayo_olimpo", "Égida Relámpago", "⚡", ProfessionType.ENCHANTING, "Set del Olimpo · +42 ATQ · +15% Crít", 180, mapOf("icor" to 2, "igneo" to 2, "obsidiana" to 2, "polvo" to 2), outputItemId = "w_rayo_olimpo", factionReq = FactionId.OLYMPUS_GUARD, repReq = 40),
        RecipeDef("r_egida_dorada", "Égida Dorada", "⚜️", ProfessionType.BLACKSMITHING, "Set del Olimpo · +16 DEF · +65 HP", 170, mapOf("icor" to 2, "obsidiana" to 3, "igneo" to 1), outputItemId = "s_egida_dorada"),
        RecipeDef("r_armadura_titan", "Coraza Solar", "👑", ProfessionType.BLACKSMITHING, "Set del Olimpo · +18 DEF · +95 HP", 190, mapOf("icor" to 3, "igneo" to 2, "escama" to 2), outputItemId = "a_armadura_titan"),
        RecipeDef("r_tunica_delfos", "Túnica Blanca de Delfos", "✦", ProfessionType.ALCHEMY, "Blanca y azul · +7 DEF · +36 HP · +20 MP", 36, mapOf("olivo" to 2, "hierba" to 2, "bronce" to 1), outputItemId = "a_tunica_delfos"),
        RecipeDef("r_toga_oraculo", "Toga del Oráculo", "✨", ProfessionType.ENCHANTING, "Blanca sagrada · +10 DEF · +46 HP · +32 MP", 72, mapOf("lunar" to 2, "polvo" to 2, "hierba" to 2), outputItemId = "a_toga_oraculo"),
        RecipeDef("r_atenea_blanca", "Armadura Blanca y Oro de Atenea", "👑", ProfessionType.BLACKSMITHING, "Mítica blanca y oro · +19 DEF · +100 HP", 175, mapOf("icor" to 2, "lunar" to 2, "bronce" to 4), outputItemId = "a_atenea_blanca"),
    )

    val SKILL_TREE: List<SkillNodeDef> = listOf(
        // Ares
        SkillNodeDef("ares_1", "Fuerza de Ares", 0xFFE05252, 1, "Filo Certero", "⚔️", "+4 ATQ base por rango.", 3),
        SkillNodeDef("ares_2", "Fuerza de Ares", 0xFFE05252, 2, "Furia del Combo", "🔥", "+4% probabilidad de crítico por rango.", 3, "ares_1"),
        SkillNodeDef("ares_3", "Fuerza de Ares", 0xFFE05252, 3, "Ira Espartana", "💥", "+15% daño de habilidades por rango.", 2, "ares_2"),
        // Atenea
        SkillNodeDef("atenea_1", "Égida de Atenea", 0xFF63C16C, 1, "Corazón Firme", "❤️", "+26 Vida máxima por rango.", 3),
        SkillNodeDef("atenea_2", "Égida de Atenea", 0xFF63C16C, 2, "Muro de Bronce", "🛡️", "+4 DEF base por rango.", 3, "atenea_1"),
        SkillNodeDef("atenea_3", "Égida de Atenea", 0xFF63C16C, 3, "Reflejo Sagrado", "✨", "Esquiva Perfecta cura +16 HP por rango.", 2, "atenea_2"),
        // Zeus
        SkillNodeDef("zeus_1", "Rayo de Zeus", 0xFF5DA9FF, 1, "Pozo Astral", "💧", "+20 Maná máximo por rango.", 3),
        SkillNodeDef("zeus_2", "Rayo de Zeus", 0xFF5DA9FF, 2, "Paso del Céfiro", "💨", "+9 velocidad de movimiento por rango.", 3, "zeus_1"),
        SkillNodeDef("zeus_3", "Rayo de Zeus", 0xFF5DA9FF, 3, "Eco Celestial", "⚡", "-12% enfriamiento y GCD por rango.", 2, "zeus_2"),
    )

    val LORE_CHAPTERS: List<LoreChapterDef> = listOf(
        LoreChapterDef("lore_1", "I. La Fractura de la Égida", "Valle de Helos", "Cuando la Sombra de Cronos agitó el Tártaro, la Égida se quebró en seis reliquias. Casandra y la guardia de Esparta buscan un campeón para reunirlas.", 0),
        LoreChapterDef("lore_2", "II. El Canto de las Mareas", "Costa de las Sirenas", "Vencido el Jabalí de Erimanto, los barcos de Atenas volvieron a navegar hacia la Costa de las Sirenas, donde Escila vigila las aguas turquesas.", 1),
        LoreChapterDef("lore_3", "III. Veneno en Lerna", "Pantano de Lerna", "Bajo la bruma esmeralda del pantano, la Hidra renace entre ruinas de Delfos. Solo el fuego y la templanza pueden purificar su nido.", 2),
        LoreChapterDef("lore_4", "IV. Ecos del Laberinto", "Laberinto de Creta", "Los corredores de Creta guardan autómatas antiguos y el rugido del Minotauro. Tu temple y tu acero son la única esperanza de abrir la puerta al Olimpo.", 3),
        LoreChapterDef("lore_5", "V. El Trono del Trueno", "Monte Olimpo", "Sobre mármoles flotantes y tormentas eternas, el Eco de Tifón reta a Zeus. Al vencerlo, se abre la grieta final hacia el Tártaro.", 4),
        LoreChapterDef("lore_6", "VI. El Fin del Tiempo", "Tártaro", "En el corazón obsidiana del mundo aguarda la Sombra de Cronos. Quien restaure las seis reliquias será grabado por siempre en el códice del Olimpo.", 6),
    )

    val ACHIEVEMENTS: List<AchievementDef> = listOf(
        AchievementDef("ach_first_blood", "Primera Sangre", "⚔️", "Derrota a tu primer enemigo.", 2),
        AchievementDef("ach_first_relic", "Guardián de la Égida", "✨", "Reclama tu primera Reliquia.", 5),
        AchievementDef("ach_explorer", "Cartógrafo Heleno", "🗺️", "Explora y abre 3 cofres.", 4),
        AchievementDef("ach_interrupt", "Mente de Atenea", "✋", "Interrumpe un casteo enemigo.", 4),
        AchievementDef("ach_crafter", "Maestro de la Fragua", "⚒️", "Forja o encanta un objeto.", 3),
        AchievementDef("ach_mount", "Jinete Mitológico", "🐎", "Desbloquea tu primera montura.", 5),
        AchievementDef("ach_arena", "Campeón de la Arena", "🏆", "Supera la oleada 1 de la Arena.", 6),
        AchievementDef("ach_legend", "Salvador del Olimpo", "👑", "Reúne las 6 Reliquias.", 20),
    )

    fun repTierLabel(rep: Int): String = when {
        rep >= 100 -> "Exaltado"
        rep >= 60 -> "Venerado"
        rep >= 25 -> "Honrado"
        else -> "Neutral"
    }

    fun questTextFor(step: Int, relicsFound: Set<RegionId>): String = when {
        step == 0 -> "Habla con Casandra en Helos"
        RegionId.ARCADIA !in relicsFound -> "Vence al Jabalí de Erimanto en Helos"
        RegionId.SIRENS !in relicsFound -> "Viaja a la Costa de las Sirenas y vence a Escila"
        RegionId.LERNA !in relicsFound -> "Purifica a la Hidra en el Pantano de Lerna"
        RegionId.CRETE !in relicsFound -> "Conquista al Minotauro en el Laberinto de Creta"
        RegionId.OLYMPUS !in relicsFound -> "Derrota al Eco de Tifón en el Monte Olimpo"
        RegionId.TARTARUS !in relicsFound -> "Sella a la Sombra de Cronos en el Tártaro"
        else -> "¡Olimpo restaurado! Conquista la Arena de Campeones"
    }
}
