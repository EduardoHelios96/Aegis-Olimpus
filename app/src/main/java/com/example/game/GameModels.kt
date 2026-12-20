package com.example.game

import androidx.compose.ui.graphics.Color

enum class GenderBuild(val label: String) {
    CLASICO("Atlético"),
    AMAZONA("Ágil"),
    TITANICO("Robusto"),
}

enum class DeityPatron(
    val displayName: String,
    val icon: String,
    val bonusLabel: String,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val hpBonus: Int = 0,
    val mpBonus: Int = 0,
    val critBonus: Int = 0,
    val speedBonus: Float = 0f,
) {
    ATENEA("Atenea", "🦉", "+4 DEF · +20 HP", defBonus = 4, hpBonus = 20),
    ARES("Ares", "🔥", "+5 ATQ · +3% Crít", atkBonus = 5, critBonus = 3),
    ZEUS("Zeus", "⚡", "+25 MP · +3 ATQ", atkBonus = 3, mpBonus = 25),
    ARTEMISA("Artemisa", "🌙", "+10 Vel · +5% Crít", critBonus = 5, speedBonus = 10f),
    HADES("Hades", "💀", "+30 HP · +4% Crít", hpBonus = 30, critBonus = 4),
    APOLO("Apolo", "☀️", "+20 HP · +20 MP", hpBonus = 20, mpBonus = 20),
}

enum class HeroClass(
    val displayName: String,
    val roleLabel: String,
    val title: String,
    val description: String,
    val skill1Name: String,
    val skill1Icon: String,
    val skill2Name: String,
    val skill2Icon: String,
    val skill3Name: String,
    val skill3Icon: String,
    val skill4Name: String,
    val skill4Icon: String,
    val baseHp: Int,
    val baseMp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSpd: Float,
) {
    HOPLITA(
        "Hoplita", "Guardián", "Escudo de Esparta",
        "Bloquea daño, interrumpe casteos y contraataca con firmeza en solitario.",
        "Embate Solar", "🔥", "Égida Firme", "🛡️", "Vórtice de Ares", "🌀", "Corte Interruptor", "⚡",
        165, 60, 16, 11, 152f,
    ),
    ORACULO(
        "Oráculo", "Místico", "Voz de Delfos",
        "Se sana a sí mismo, purifica maldiciones y desata lanzas solares.",
        "Lanza Astral", "✨", "Luz de Apolo", "☀️", "Juicio de Zeus", "⚡", "Rezo Sagrado", "🕊️",
        125, 110, 18, 7, 148f,
    ),
    HIJO_ARES(
        "Hijo de Ares", "DPS Melee", "Furia de Esparta",
        "Cortes sangrantes, quemaduras ígneas y ejecución brutal.",
        "Tajo Ígneo", "⚔️", "Grito de Guerra", "📣", "Fisura Roja", "💥", "Rompe-Escudo", "💢",
        132, 60, 20, 7, 158f,
    ),
    CAZADOR(
        "Cazador", "DPS Distancia", "Sombra de Artemisa",
        "Salvas venenosas, críticos altos y trampas lunares a distancia.",
        "Salva Lunar", "🏹", "Velo Nocturno", "🌙", "Lluvia Plateada", "✦", "Flecha Sopor", "🎯",
        118, 72, 19, 5, 166f,
    ),
    ELEMENTALISTA(
        "Elementalista", "DPS Mágico", "Tormenta del Olimpo",
        "Maestro del rayo, escarcha y ceniza con combos en cadena.",
        "Orbe de Rayo", "⚡", "Manto Glacial", "❄️", "Tempestad", "🌩️", "Silencio Arcano", "🔮",
        102, 115, 21, 4, 148f,
    ),
}

enum class Rarity(val label: String, val colorHex: Long, val iLvlBase: Int) {
    COMMON("Común", 0xFFD9D2C5, 10),
    UNCOMMON("Poco común", 0xFF63D471, 22),
    RARE("Raro", 0xFF5DA9FF, 38),
    EPIC("Épico", 0xFFC27EFF, 56),
    MYTHIC("Mítico", 0xFFFFBE3B, 78);

    val color: Color get() = Color(colorHex)
}

enum class EquipSlot(val label: String, val icon: String) {
    HELM("Casco", "🪖"),
    SHOULDERS("Hombreras", "🦾"),
    ARMOR("Coraza", "🦺"),
    CAPE("Capa", "🧣"),
    WEAPON("Arma", "⚔️"),
    SHIELD("Escudo", "🛡️"),
    AMULET("Amuleto", "📿"),
}

enum class RegionId(
    val chapter: String,
    val title: String,
    val subtitle: String,
    val recommendedLv: Int,
    val faction: FactionId,
    val isInstance: Boolean = false,
) {
    ARCADIA("Cap. I", "Valle de Helos", "Praderas doradas, santuario central y granjas de olivo.", 1, FactionId.SPARTA),
    SIRENS("Cap. II", "Costa de las Sirenas", "Aguas turquesas, naufragios y cantos engañosos.", 3, FactionId.ATHENS),
    LERNA("Cap. III", "Pantano de Lerna", "Bruma esmeralda, charcas tóxicas e Hidra venenosa.", 5, FactionId.DELPHI),
    CRETE("Cap. IV", "Laberinto de Creta", "Corredores de piedra antigua y el Minotauro.", 7, FactionId.SPARTA, isInstance = true),
    OLYMPUS("Cap. V", "Monte Olimpo", "Pilares celestes y la ira del Eco de Tifón.", 9, FactionId.OLYMPUS_GUARD, isInstance = true),
    TARTARUS("Cap. VI", "Tártaro", "Abismo obsidiana, ríos de lava y sombras titánicas.", 11, FactionId.DELPHI, isInstance = true),
    ARENA("PvE", "Arena de Campeones", "Duelos por oleadas contra héroes IA por Emblemas.", 2, FactionId.OLYMPUS_GUARD, isInstance = true),
}

enum class TimeOfDay(val label: String, val tintAlpha: Float, val tintColor: Long) {
    DAWN("Alba", 0.13f, 0xFFFFA95E),
    NOON("Mediodía", 0.0f, 0xFF000000),
    DUSK("Ocaso", 0.22f, 0xFF7B3E2B),
    NIGHT("Noche", 0.42f, 0xFF091024),
    ECLIPSE("Eclipse", 0.50f, 0xFF280B1C),
}

enum class WeatherType(val label: String, val icon: String, val effectHint: String) {
    CLEAR("Despejado", "☀️", "Condiciones óptimas"),
    RAIN("Lluvia", "🌧️", "Cultivos x2 · Rayo +25%"),
    STORM("Tormenta", "⛈️", "Rayo +35% · Crít +6%"),
    MIST("Bruma", "🌫️", "Esquiva más amplia"),
    ASH("Ceniza", "🌋", "Fuego +25%"),
}

enum class StatusEffectType(val label: String, val icon: String, val colorHex: Long, val beneficial: Boolean) {
    BURN("Quemadura", "🔥", 0xFFFF7A1A, false),
    SHOCK("Choque", "⚡", 0xFF7FD4FF, false),
    POISON("Veneno", "☠️", 0xFF63D471, false),
    SLOW("Lento", "❄️", 0xFF9BD4FF, false),
    STUN("Aturdido", "💫", 0xFFFFE699, false),
    SHIELD("Égida", "🛡️", 0xFFFFD863, true),
    HASTE("Celeridad", "💨", 0xFF8EF086, true),
    REGEN("Regenerar", "💚", 0xFF7BE082, true),
}

data class ActiveStatus(
    val type: StatusEffectType,
    var remaining: Float,
    val power: Int = 0,
    var tickTimer: Float = 1.0f,
)

enum class MountType(
    val displayName: String,
    val icon: String,
    val speedMult: Float,
    val costObols: Int,
    val requiredRelics: Int,
    val description: String,
) {
    NONE("A pie", "🥾", 1.0f, 0, 0, "Sin montura."),
    WARHORSE("Corcel de Ares", "🐎", 1.48f, 45, 0, "Caballo de guerra acorazado (+48% vel)."),
    CHARIOT("Carro de Bronce", "🛞", 1.62f, 80, 1, "Carro espartano veloz (+62% vel)."),
    PEGASUS("Pegaso", "🪽", 1.82f, 140, 3, "Corcel alado celestial (+82% vel)."),
}

enum class FactionId(val displayName: String, val icon: String) {
    SPARTA("Esparta", "🛡️"),
    ATHENS("Atenas", "🦉"),
    DELPHI("Delfos", "🔮"),
    OLYMPUS_GUARD("Guardia del Olimpo", "⚡"),
}

enum class ProfessionType(val displayName: String, val icon: String) {
    MINING("Minería", "⛏️"),
    HERBALISM("Herboristería", "🌿"),
    FISHING("Pesca", "🎣"),
    COOKING("Cocina", "🍖"),
    BLACKSMITHING("Herrería", "⚒️"),
    ALCHEMY("Alquimia", "⚗️"),
    ENCHANTING("Encantamiento", "✨"),
}

enum class ModalType {
    NONE,
    CHARACTER,
    INVENTORY,
    SKILLS,
    CRAFTING,
    QUESTS,
    REGIONS,
    BESTIARY,
    LORE,
    ACHIEVEMENTS,
    SETTINGS,
    TARTARUS_BOONS,
    DIVINE_FAVOR,
    SANCTUARY,
}

enum class WeaponStyle {
    SWORD_SHIELD,
    SPEAR,
    DUAL_AXE,
    BOW,
    STAFF,
}

enum class DeployableKind {
    HEALING_BRAZIER,
    SPIKE_TRAP,
}

enum class PickupKind {
    COINS,
    POTION,
    MATERIAL,
    WEAPON,
    HELM,
    ARMOR,
    CHEST,
    FISH,
}

enum class BossTrophy(val enemyKind: EnemyKind, val icon: String) {
    BOAR_TUSK(EnemyKind.BOSS_BOAR, "🦷"),
    SCYLLA_SHELL(EnemyKind.BOSS_SCYLLA, "🐚"),
    HYDRA_FANG(EnemyKind.BOSS_HYDRA, "🐍"),
    MINOTAUR_HORN(EnemyKind.BOSS_MINOTAUR, "🐂"),
    CYCLOPS_EYE(EnemyKind.CYCLOPS, "👁️"),
    TYPHON_PLUME(EnemyKind.BOSS_TYPHON, "⚡"),
    CHRONOS_HOURGLASS(EnemyKind.BOSS_CHRONOS, "⌛"),
}

enum class OrientationMode(val label: String) {
    AUTO("Auto"),
    LANDSCAPE("Horizontal"),
    PORTRAIT("Vertical"),
}

enum class FrameRateCap(val fps: Int) {
    FPS_60(60),
    FPS_30(30),
}

enum class TextScaleMode(val factor: Float) {
    NORMAL(1.0f),
    LARGE(1.16f),
}

enum class ToolUnlock {
    HERMES_BOOTS,
    HEPHAESTUS_MACE,
}

enum class PuzzleKind {
    BRAZIER_ORDER,
    PRESSURE_PLATE,
    SOLAR_MIRROR,
}

enum class DynamicEventKind {
    AMBUSH,
    ALTAR_DANGER,
    WANDERING_BOSS,
}

enum class TartarusBoonId(val icon: String, val colorHex: Long) {
    ZEUS_CHAIN("⚡", 0xFF7FD4FF),
    ARES_FURY("🔥", 0xFFFF6B4A),
    ATHENA_AEGIS("🛡️", 0xFFFFE699),
    ARTEMIS_CRIT("🏹", 0xFF9CD1FF),
    HEPHAESTUS_BLAST("🔨", 0xFFFFAE42),
    APOLLO_REGEN("☀️", 0xFFFFF2B2),
    HERMES_SWIFT("💨", 0xFF8EF086),
    HADES_LEECH("💀", 0xFFC27EFF),
    POSEIDON_SURGE("🌊", 0xFF5DA9FF),
}

enum class TileType(val solid: Boolean, val water: Boolean = false, val toxic: Boolean = false) {
    GRASS(false),
    DIRT(false),
    SAND(false),
    MARBLE(false),
    STONE_FLOOR(false),
    WATER(true, water = true),
    SWAMP_WATER(false, water = true, toxic = true),
    LAVA(true, water = false),
    CLOUD(false),
    WALL(true),
}

enum class PropType {
    OLIVE_TREE,
    CYPRESS_TREE,
    PALM_TREE,
    COLUMN,
    RUIN_ARCH,
    BRAZIER,
    CAMPFIRE,
    STATUE,
    ANVIL,
    OBELISK,
    ROCK,
    HERMES_SHRINE,
    LORE_STELE,
    FALLEN_COLUMN,
    AMPHORA,
    BUSH,
    TEMPLE_SHRINE,
    COAST_ROCK,
    CRACKED_WALL,
    PUZZLE_BRAZIER,
    PRESSURE_PLATE,
    SOLAR_MIRROR,
    TARTARUS_PORTAL,
    SANCTUARY_HOUSE,
}

enum class HarvestKind(val label: String, val icon: String, val profession: ProfessionType, val matId: String) {
    ORE_BRONZE("Veta de Bronce", "⛏️", ProfessionType.MINING, "bronce"),
    ORE_OBSIDIAN("Veta de Obsidiana", "🪨", ProfessionType.MINING, "obsidiana"),
    HERB_SACRED("Hierba Sagrada", "🌿", ProfessionType.HERBALISM, "hierba"),
    HERB_LUNAR("Flor Lunar", "🌙", ProfessionType.HERBALISM, "lunar"),
}

data class HarvestNode(
    val id: String,
    val region: RegionId,
    val kind: HarvestKind,
    val x: Float,
    val y: Float,
    var respawnTimer: Float = 0f,
)

data class AmbientCritter(
    val id: String,
    val icon: String,
    val colorHex: Long,
    var x: Float,
    var y: Float,
    var homeX: Float,
    var homeY: Float,
    var angle: Float,
    val speed: Float,
    val bobSpeed: Float,
)

enum class EnemyArchetype {
    MELEE,
    LEAP_SATYR,
    RANGED_SKIRMISH,
    SWOOP_HARPY,
    SONIC_SIREN,
    PETRIFY_CONE,
    CHARGE_MINOTAUR,
    SEISMIC_CYCLOPS,
    HYDRA_POISON,
}

enum class EnemyKind(
    val displayName: String,
    val icon: String,
    val level: Int,
    val maxHp: Int,
    val atk: Int,
    val speed: Float,
    val xpReward: Int,
    val drachmaReward: Int,
    val obolReward: Int,
    val isBoss: Boolean = false,
    val isRaidBoss: Boolean = false,
    val isRanged: Boolean = false,
    val isCaster: Boolean = false,
    val radius: Float = 15f,
    val weakness: String = "",
    val loreNote: String = "",
    val title: String = "",
    val archetype: EnemyArchetype = EnemyArchetype.MELEE,
) {
    // Valle de Helos (Arcadia)
    BOAR("Jabalí Salvaje", "🐗", 1, 48, 8, 72f, 26, 12, 2, weakness = "Esquiva lateral", loreNote = "Bestia furiosa que protege las praderas de Helos.", archetype = EnemyArchetype.MELEE),
    SATYR("Sátiro del Olivar", "🐐", 1, 52, 9, 88f, 30, 14, 3, weakness = "Contraataque", loreNote = "Guerrero cabrío ágil que salta con su garrote desde los arbustos.", archetype = EnemyArchetype.LEAP_SATYR),
    SKELETON_HOPLITE("Hoplita Esqueleto", "💀", 2, 62, 10, 68f, 34, 16, 3, weakness = "Golpes contundentes", loreNote = "Resto maldito de antiguas falanges espartanas.", archetype = EnemyArchetype.MELEE),
    CENTAUR("Centauro Arquero", "🏹", 2, 68, 11, 84f, 38, 18, 4, isRanged = true, radius = 17f, weakness = "Acortar distancia", loreNote = "Mantiene la distancia y dispara flechas bronceadas en carrera.", archetype = EnemyArchetype.RANGED_SKIRMISH),
    BOSS_BOAR("Jabalí de Erimanto", "👑", 2, 270, 15, 82f, 165, 95, 20, isBoss = true, radius = 26f, weakness = "Esquiva sus embestidas", loreNote = "Guarda la primera reliquia en Helos.", title = "Bestia Sagrada de Arcadia", archetype = EnemyArchetype.CHARGE_MINOTAUR),

    // Costa de las Sirenas
    HARPY("Arpía Errante", "🦅", 2, 48, 9, 92f, 32, 15, 3, isRanged = true, weakness = "Proyectiles", loreNote = "Sobrevolando la costa, anuncia su picado con su sombra.", archetype = EnemyArchetype.SWOOP_HARPY),
    SIREN("Sirena de Coral", "🧜", 3, 66, 11, 74f, 40, 18, 4, isRanged = true, isCaster = true, weakness = "Interrumpir canto", loreNote = "Su onda sónica daña, ralentiza y empuja al héroe.", archetype = EnemyArchetype.SONIC_SIREN),
    TRITON("Tritón de Marea", "🔱", 3, 76, 12, 76f, 44, 20, 4, radius = 16f, weakness = "Rayo / Choque", loreNote = "Defensor escamado armado con un tridente de coral.", archetype = EnemyArchetype.MELEE),
    CRAB_GIANT("Cangrejo Titán", "🦀", 4, 86, 12, 62f, 46, 20, 4, radius = 17f, weakness = "Rayo / Choque", loreNote = "Caparazón salino endurecido por las mareas.", archetype = EnemyArchetype.MELEE),
    BOSS_SCYLLA("Eco de Escila", "🐙", 4, 340, 18, 74f, 225, 130, 28, isBoss = true, isRanged = true, isCaster = true, radius = 28f, weakness = "Interrumpe su torbellino", loreNote = "Terror de la Costa de las Sirenas.", title = "Devoradora del Estrecho", archetype = EnemyArchetype.SONIC_SIREN),

    // Pantano de Lerna
    WOLF("Lobo de Bruma", "🐺", 5, 74, 13, 98f, 48, 22, 5, weakness = "Escudo y combo", loreNote = "Caza en silencio entre las brumas de Lerna.", archetype = EnemyArchetype.LEAP_SATYR),
    MEDUSA("Gorgona Medusa", "🐍", 5, 84, 14, 72f, 56, 26, 6, isRanged = true, isCaster = true, radius = 17f, weakness = "Esquiva su mirada", loreNote = "Proyecta un cono petrificante frontal que frena a los incautos.", archetype = EnemyArchetype.PETRIFY_CONE),
    PYTHON("Pitón de Lerna", "🐍", 5, 72, 13, 86f, 50, 22, 5, radius = 16f, weakness = "Fuego", loreNote = "Serpiente colosal que acecha entre el lodo venenoso.", archetype = EnemyArchetype.MELEE),
    DRYAD("Dríade Venenosa", "🌿", 5, 78, 13, 74f, 52, 24, 5, isRanged = true, isCaster = true, weakness = "Fuego y embates", loreNote = "Conjura espinas tóxicas en el pantano.", archetype = EnemyArchetype.HYDRA_POISON),
    BOSS_HYDRA("Hidra de Lerna", "🐍", 6, 420, 20, 76f, 290, 160, 35, isBoss = true, isRanged = true, isCaster = true, radius = 29f, weakness = "Fuego contra su veneno", loreNote = "Bestia multifase que escupe triple veneno y charcos ácidos.", title = "Azote de las Nueve Fauces", archetype = EnemyArchetype.HYDRA_POISON),

    // Laberinto de Creta
    AUTOMATON("Autómata de Bronce", "🤖", 7, 114, 16, 62f, 68, 28, 7, radius = 18f, weakness = "Rayos y críticos", loreNote = "Guardián Talos forjado en los talleres de Creta.", archetype = EnemyArchetype.MELEE),
    DARK_HOPLITE("Hoplita Oscuro", "⚔️", 7, 108, 17, 74f, 70, 30, 7, radius = 16f, weakness = "Rompe-escudo", loreNote = "Soldado espectro que custodia los corredores de Dédalo.", archetype = EnemyArchetype.MELEE),
    CYCLOPS("Cíclope de Fragua", "👁️", 8, 145, 19, 58f, 84, 35, 8, radius = 21f, weakness = "Esquiva perfecta", loreNote = "Coloso de un solo ojo que desata golpes sísmicos circulares.", archetype = EnemyArchetype.SEISMIC_CYCLOPS),
    BOSS_MINOTAUR("Minotauro de Creta", "🐂", 8, 510, 24, 86f, 350, 200, 45, isBoss = true, isRaidBoss = true, radius = 30f, weakness = "Esquiva su carga ciega", loreNote = "Jefe de mazmorra en el corazón del laberinto.", title = "Asterión, Señor del Laberinto", archetype = EnemyArchetype.CHARGE_MINOTAUR),

    // Monte Olimpo
    CHIMERA("Quimera Alada", "🦁", 9, 152, 21, 88f, 92, 38, 9, isRanged = true, radius = 19f, weakness = "Hielo y esquiva", loreNote = "Bestia de león, cabra y serpiente que vuela sobre los pilares.", archetype = EnemyArchetype.SWOOP_HARPY),
    TITAN("Titán de Tormenta", "🌩️", 9, 172, 22, 76f, 98, 42, 10, isRanged = true, isCaster = true, radius = 19f, weakness = "Interrumpir rayo", loreNote = "Guerrero etéreo que canaliza relámpagos.", archetype = EnemyArchetype.SEISMIC_CYCLOPS),
    BOSS_TYPHON("Eco de Tifón", "⚡", 10, 640, 28, 82f, 460, 280, 60, isBoss = true, isRaidBoss = true, isRanged = true, isCaster = true, radius = 32f, weakness = "Égida e interrupciones", loreNote = "Sombra primordial sobre el Monte Olimpo.", title = "Padre de las Tormentas", archetype = EnemyArchetype.SEISMIC_CYCLOPS),

    // Tártaro
    CERBERUS("Cancerbero", "🐺", 11, 205, 26, 94f, 124, 52, 13, radius = 20f, weakness = "Esquiva su embestida", loreNote = "Sabueso tricéfalo de Hades que guarda los ríos de lava.", archetype = EnemyArchetype.LEAP_SATYR),
    SHADE("Sombra del Tártaro", "💀", 11, 192, 25, 90f, 118, 48, 12, isCaster = true, radius = 18f, weakness = "Luz Solar / Oráculo", loreNote = "Eco de antiguos héroes caídos al abismo.", archetype = EnemyArchetype.PETRIFY_CONE),
    BOSS_CHRONOS("Sombra de Cronos", "⌛", 12, 800, 32, 78f, 620, 380, 90, isBoss = true, isRaidBoss = true, isRanged = true, isCaster = true, radius = 33f, weakness = "Esquiva perfecta y pociones", loreNote = "Señor del abismo en el Tártaro.", title = "Titán del Tiempo Quebrado", archetype = EnemyArchetype.HYDRA_POISON),

    // Arena
    CHAMPION_AI("Campeón Rival", "🥷", 4, 180, 16, 100f, 95, 40, 15, isBoss = true, isRanged = false, radius = 18f, weakness = "Esquiva perfecta", loreNote = "Duelista legendario de la Arena de Campeones.", title = "Leyenda de la Arena", archetype = EnemyArchetype.LEAP_SATYR),
}

data class HeroAppearance(
    val skinColorHex: Long = 0xFFE6BE98,
    val tunicColorHex: Long = 0xFFF7F3E8,
    val capeColorHex: Long = 0xFF1F4E7E,
    val hairColorHex: Long = 0xFF3A2416,
    val eyeColorHex: Long = 0xFF1A140C,
    val build: GenderBuild = GenderBuild.CLASICO,
    val deity: DeityPatron = DeityPatron.ATENEA,
)

data class ItemDef(
    val id: String,
    val name: String,
    val slot: EquipSlot,
    val rarity: Rarity,
    val icon: String,
    val visualColorHex: Long = 0xFFD9AC4E,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val hpBonus: Int = 0,
    val mpBonus: Int = 0,
    val critBonus: Int = 0,
    val setTag: String? = null,
    val sellDrachmas: Int = 18,
    val disenchantDust: Int = 1,
    val description: String = "",
    val isWhiteTunic: Boolean = false,
    val trimColorHex: Long = 0xFFD9AC4E,
)

data class OwnedItem(
    val instanceId: String,
    val defId: String,
    val iLvl: Int = 10,
    val affixName: String = "",
    val affixAtk: Int = 0,
    val affixHp: Int = 0,
    val affixCrit: Int = 0,
    val enchantName: String = "",
    val enchantAtk: Int = 0,
    val enchantDef: Int = 0,
    val durability: Int = 100,
    val maxDurability: Int = 100,
    val soulbound: Boolean = false,
)

data class SetBonusDef(
    val tag: String,
    val displayName: String,
    val reqPieces: Int,
    val bonusText: String,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val hpBonus: Int = 0,
    val critBonus: Int = 0,
)

data class MaterialDef(val id: String, val name: String, val icon: String)

data class RecipeDef(
    val id: String,
    val name: String,
    val icon: String,
    val profession: ProfessionType,
    val description: String,
    val drachmaCost: Int,
    val ingredients: Map<String, Int>,
    val outputItemId: String? = null,
    val outputPotions: Int = 0,
    val outputTorches: Int = 0,
    val outputBraziers: Int = 0,
    val outputTraps: Int = 0,
    val outputBuffDurationSec: Float = 0f,
    val outputEnchant: Boolean = false,
    val outputMount: MountType? = null,
    val factionReq: FactionId? = null,
    val repReq: Int = 0,
)

data class SkillNodeDef(
    val id: String,
    val branch: String,
    val branchColorHex: Long,
    val tier: Int,
    val name: String,
    val icon: String,
    val description: String,
    val maxRank: Int,
    val requiresId: String? = null,
)

data class LoreChapterDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val requiredRelicCount: Int,
)

data class AchievementDef(
    val id: String,
    val title: String,
    val icon: String,
    val description: String,
    val emblemReward: Int,
)

data class WorldProp(val type: PropType, val x: Float, val y: Float, val solidRadius: Float = 16f)

data class WorldPortal(
    val id: String,
    val targetRegion: RegionId,
    val x: Float,
    val y: Float,
    val targetSpawnX: Float,
    val targetSpawnY: Float,
    val label: String,
)

data class WorldNpc(
    val id: String,
    val name: String,
    val role: String,
    val x: Float,
    val y: Float,
    val tunicHex: Long,
    val hairHex: Long,
    val faction: FactionId,
    val greeting: String,
    val isGuard: Boolean = false,
    val patrolDx: Float = 0f,
    val patrolDy: Float = 0f,
    val hasQuestMarker: Boolean = false,
)

data class CropPlot(
    val id: String,
    val region: RegionId,
    val x: Float,
    val y: Float,
    val stage: Int = 0,
    val progress: Float = 0f,
)

data class TreasureChest(
    val id: String,
    val region: RegionId,
    val x: Float,
    val y: Float,
    val opened: Boolean = false,
    val drachmas: Int = 40,
    val obols: Int = 8,
    val itemId: String? = null,
    val matId: String? = null,
    val matCount: Int = 2,
)

data class PlacedTorch(val id: String, val region: RegionId, val x: Float, val y: Float)

data class DeployedGadget(
    val id: String,
    val kind: DeployableKind,
    val region: RegionId,
    val x: Float,
    val y: Float,
    var life: Float,
    val maxLife: Float,
    var tickTimer: Float = 0.8f,
    var charges: Int = 3,
    val radius: Float = 84f,
    var cooldown: Float = 0f,
)

data class CinematicBanner(
    val title: String,
    val subtitle: String,
    val isBoss: Boolean = false,
    val alpha: Float = 1f,
)

data class FishingMinigameState(
    val active: Boolean = false,
    val cursor: Float = 0.1f,
    val cursorDir: Float = 1f,
    val zoneCenter: Float = 0.55f,
    val zoneWidth: Float = 0.24f,
    val progress: Float = 0.35f,
    val tension: Float = 0.2f,
    val isMythic: Boolean = false,
    val timeLeft: Float = 10f,
)

data class DialogueChoice(
    val id: String,
    val label: String,
    val hintTag: String = "",
)

data class AcidPuddle(
    val x: Float,
    val y: Float,
    val radius: Float,
    var life: Float,
    val maxLife: Float = 5.0f,
    var tickTimer: Float = 0.5f,
)

data class GroundCrack(
    val x: Float,
    val y: Float,
    val radius: Float,
    var life: Float,
    val maxLife: Float = 2.4f,
    val seed: Int = 1,
)

data class PuzzleElement(
    val id: String,
    val region: RegionId,
    val kind: PuzzleKind,
    val x: Float,
    val y: Float,
    val orderIndex: Int = 1,
    val targetAngle: Int = 0,
    var angleStep: Int = 0,
    var active: Boolean = false,
    var solved: Boolean = false,
)

data class CrackedWall(
    val id: String,
    val region: RegionId,
    val x: Float,
    val y: Float,
    var broken: Boolean = false,
)

data class DynamicEventState(
    val kind: DynamicEventKind,
    val region: RegionId,
    val x: Float,
    val y: Float,
    val remainingSec: Float = 65f,
)

data class EnemyEntity(
    val id: String,
    val kind: EnemyKind,
    var x: Float,
    var y: Float,
    var homeX: Float,
    var homeY: Float,
    var hp: Int,
    val maxHp: Int,
    var hitFlash: Float = 0f,
    var attackCooldown: Float = 1.2f,
    var telegraphTimer: Float = 0f,
    var telegraphDuration: Float = 0.65f,
    var telegraphShape: String = "CIRCLE",
    var telegraphAngle: Float = 0f,
    var telegraphRange: Float = 72f,
    var chargeVx: Float = 0f,
    var chargeVy: Float = 0f,
    var chargeTimer: Float = 0f,
    var facingLeft: Boolean = false,
    var castLabel: String = "",
    var interruptible: Boolean = false,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var bossPhase: Int = 1,
    var dead: Boolean = false,
    var animPhase: Float = 0f,
    var stagger: Float = 0f,
    val maxStagger: Float = 100f,
    var staggeredTimer: Float = 0f,
    val isElite: Boolean = false,
    val isWanderingBoss: Boolean = false,
    var wetTimer: Float = 0f,
    val statuses: MutableList<ActiveStatus> = mutableListOf(),
)

data class Projectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var damage: Int,
    var fromPlayer: Boolean,
    var colorHex: Long,
    var radius: Float = 6f,
    var life: Float = 1.6f,
    var isCrit: Boolean = false,
    val applyStatus: StatusEffectType? = null,
    val ownerId: String = "player",
    var reflected: Boolean = false,
)

data class SlashArc(
    val x: Float,
    val y: Float,
    val angle: Float,
    val radius: Float,
    val sweep: Float,
    val colorHex: Long,
    var life: Float = 0.2f,
    val maxLife: Float = 0.2f,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val colorHex: Long,
    var size: Float,
    var life: Float,
    val maxLife: Float,
)

data class FloatingText(
    var x: Float,
    var y: Float,
    val text: String,
    val colorHex: Long,
    var life: Float = 0.95f,
    val maxLife: Float = 0.95f,
    val scale: Float = 1f,
)

data class PickupEntity(
    val id: String,
    var x: Float,
    var y: Float,
    val icon: String,
    val label: String,
    val drachmas: Int = 0,
    val obols: Int = 0,
    val matId: String? = null,
    val matCount: Int = 0,
    var bobPhase: Float = 0f,
    val rarity: Rarity = Rarity.COMMON,
    val kind: PickupKind = PickupKind.MATERIAL,
)

data class DialogueState(
    val speaker: String,
    val role: String,
    val faction: FactionId,
    val text: String,
    val npcId: String = "",
    val tunicHex: Long = 0xFFF7F3E8,
    val hairHex: Long = 0xFF422618,
    val choices: List<DialogueChoice> = emptyList(),
    val canHeal: Boolean = true,
    val canBindHearth: Boolean = false,
    val canBuyPotion: Boolean = true,
    val canRepair: Boolean = true,
    val canAdvanceQuest: Boolean = false,
    val canEnterArena: Boolean = false,
)

data class RegionTransition(val title: String, val subtitle: String, val alpha: Float)
data class ToastMessage(val id: Long, val text: String)

data class SavedCrop(val id: String, val region: RegionId, val stage: Int, val progress: Float)
data class SavedTorch(val id: String, val region: RegionId, val x: Float, val y: Float)

data class SaveSnapshot(
    val saveVersion: Int = 6,
    val heroName: String = "Perseo",
    val heroClass: HeroClass = HeroClass.HOPLITA,
    val appearance: HeroAppearance = HeroAppearance(),
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNext: Int = 80,
    val hp: Int = 165,
    val mp: Int = 60,
    val statPoints: Int = 0,
    val skillPoints: Int = 1,
    val strBonus: Int = 0,
    val vitBonus: Int = 0,
    val agiBonus: Int = 0,
    val wisBonus: Int = 0,
    val drachmas: Int = 45,
    val obols: Int = 10,
    val emblems: Int = 0,
    val potions: Int = 3,
    val torches: Int = 5,
    val currentRegion: RegionId = RegionId.ARCADIA,
    val hearthRegion: RegionId = RegionId.ARCADIA,
    val playerX: Float = 500f,
    val playerY: Float = 450f,
    val ownedItems: List<OwnedItem> = emptyList(),
    val equipped: Map<String, String> = emptyMap(),
    val materials: Map<String, Int> = emptyMap(),
    val skillRanks: Map<String, Int> = emptyMap(),
    val professionLevels: Map<String, Int> = emptyMap(),
    val factionRep: Map<String, Int> = emptyMap(),
    val relicsFound: Set<String> = emptySet(),
    val unlockedMounts: Set<String> = emptySet(),
    val activeMount: MountType = MountType.NONE,
    val achievements: Set<String> = emptySet(),
    val loreSteleRead: Set<String> = emptySet(),
    val openedChests: Set<String> = emptySet(),
    val brokenAmphoras: Set<String> = emptySet(),
    val questProgress: Map<String, QuestProgress> = emptyMap(),
    val bestiaryKills: Map<String, Int> = emptyMap(),
    val exploredChunks: Map<String, Set<Int>> = emptyMap(),
    val questStep: Int = 0,
    val arenaWave: Int = 0,
    val crops: List<SavedCrop> = emptyList(),
    val placedTorches: List<SavedTorch> = emptyList(),
    val muted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val orientationMode: OrientationMode = OrientationMode.AUTO,
    val fullscreenEnabled: Boolean = false,
    val autoPickup: Boolean = true,
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.85f,
    val language: GameLanguage = GameLanguage.ES,
    val languageSetExplicitly: Boolean = false,
    val fpsCap: FrameRateCap = FrameRateCap.FPS_60,
    val textScale: TextScaleMode = TextScaleMode.NORMAL,
    val shakeIntensity: Float = 1.0f,
    val colorblindMode: Boolean = false,
    val unlockedTools: Set<String> = emptySet(),
    val solvedPuzzles: Set<String> = emptySet(),
    val brokenWalls: Set<String> = emptySet(),
    val divineAthenaAres: Int = 0,
    val divineZeusPoseidon: Int = 0,
    val ngPlusLevel: Int = 0,
    val tartarusBestChamber: Int = 0,
    val braziers: Int = 2,
    val traps: Int = 2,
    val sanctuaryLevel: Int = 1,
    val sanctuaryGardenLevel: Int = 1,
    val sanctuaryAnvilLevel: Int = 1,
    val trophiesUnlocked: Set<String> = emptySet(),
    val visitedRegions: Set<String> = emptySet(),
    val awakenedBosses: Set<String> = emptySet(),
)

data class TargetHudInfo(
    val id: String,
    val name: String,
    val icon: String,
    val level: Int,
    val hp: Int,
    val maxHp: Int,
    val isBoss: Boolean,
    val castLabel: String,
    val castProgress: Float,
    val interruptible: Boolean,
    val statuses: List<StatusEffectType>,
    val stagger: Float = 0f,
    val maxStagger: Float = 100f,
    val staggered: Boolean = false,
)

data class HudState(
    val hasSave: Boolean = false,
    val showCreator: Boolean = true,
    val heroName: String = "Perseo",
    val heroClass: HeroClass = HeroClass.HOPLITA,
    val appearance: HeroAppearance = HeroAppearance(),
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNext: Int = 80,
    val hp: Int = 155,
    val maxHp: Int = 155,
    val mp: Int = 55,
    val maxMp: Int = 55,
    val atk: Int = 14,
    val def: Int = 10,
    val critPct: Int = 10,
    val speed: Int = 148,
    val avgItemLevel: Int = 10,
    val statPoints: Int = 0,
    val skillPoints: Int = 1,
    val strBonus: Int = 0,
    val vitBonus: Int = 0,
    val agiBonus: Int = 0,
    val wisBonus: Int = 0,
    val drachmas: Int = 45,
    val obols: Int = 10,
    val emblems: Int = 0,
    val potions: Int = 3,
    val torches: Int = 5,
    val currentRegion: RegionId = RegionId.ARCADIA,
    val hearthRegion: RegionId = RegionId.ARCADIA,
    val hearthCd: Float = 0f,
    val timeOfDay: TimeOfDay = TimeOfDay.NOON,
    val weather: WeatherType = WeatherType.CLEAR,
    val questText: String = "",
    val relicsFound: Set<RegionId> = emptySet(),
    val unlockedMounts: Set<MountType> = emptySet(),
    val activeMount: MountType = MountType.NONE,
    val target: TargetHudInfo? = null,
    val playerStatuses: List<StatusEffectType> = emptyList(),
    val gcdRemaining: Float = 0f,
    val skill1Cd: Float = 0f,
    val skill2Cd: Float = 0f,
    val skill3Cd: Float = 0f,
    val skill4Cd: Float = 0f,
    val dashCd: Float = 0f,
    val parryCd: Float = 0f,
    val parryActive: Boolean = false,
    val interactPrompt: String? = null,
    val bossName: String? = null,
    val bossTitle: String = "",
    val bossPhase: Int = 1,
    val bossHp: Int = 0,
    val bossMaxHp: Int = 1,
    val bossStagger: Float = 0f,
    val bossMaxStagger: Float = 100f,
    val bossStaggered: Boolean = false,
    val bossCastLabel: String = "",
    val bossCastProgress: Float = 0f,
    val questProgress: Map<String, QuestProgress> = emptyMap(),
    val availableQuestsCount: Int = 0,
    val isTouchMode: Boolean = true,
    val gamepadConnected: Boolean = false,
    val activeModal: ModalType = ModalType.NONE,
    val dialogue: DialogueState? = null,
    val transition: RegionTransition? = null,
    val toasts: List<ToastMessage> = emptyList(),
    val ownedItems: List<OwnedItem> = emptyList(),
    val equipped: Map<EquipSlot, String> = emptyMap(),
    val activeSetBonuses: List<String> = emptyList(),
    val materials: Map<String, Int> = emptyMap(),
    val skillRanks: Map<String, Int> = emptyMap(),
    val professionLevels: Map<ProfessionType, Int> = emptyMap(),
    val factionRep: Map<FactionId, Int> = emptyMap(),
    val achievements: Set<String> = emptySet(),
    val loreSteleRead: Set<String> = emptySet(),
    val bestiaryKills: Map<EnemyKind, Int> = emptyMap(),
    val questStep: Int = 0,
    val arenaWave: Int = 0,
    val muted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val orientationMode: OrientationMode = OrientationMode.AUTO,
    val fullscreenEnabled: Boolean = false,
    val autoPickup: Boolean = true,
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.85f,
    val language: GameLanguage = GameLanguage.ES,
    val fpsCap: FrameRateCap = FrameRateCap.FPS_60,
    val textScale: TextScaleMode = TextScaleMode.NORMAL,
    val shakeIntensity: Float = 1.0f,
    val colorblindMode: Boolean = false,
    val unlockedTools: Set<ToolUnlock> = emptySet(),
    val divineAthenaAres: Int = 0,
    val divineZeusPoseidon: Int = 0,
    val ngPlusLevel: Int = 0,
    val canStartNgPlus: Boolean = false,
    val tartarusActive: Boolean = false,
    val tartarusChamber: Int = 0,
    val tartarusBestChamber: Int = 0,
    val tartarusBoonChoices: List<TartarusBoonId> = emptyList(),
    val tartarusActiveBoons: Set<TartarusBoonId> = emptySet(),
    val dynamicEvent: DynamicEventState? = null,
    val guaranteedCrit: Boolean = false,
    val shieldActive: Boolean = false,
    val comboCount: Int = 0,
    val slowMoActive: Boolean = false,
    val exportedJson: String = "",
    val fury: Float = 0f,
    val maxFury: Float = 100f,
    val weaponStyle: WeaponStyle = WeaponStyle.SWORD_SHIELD,
    val braziers: Int = 2,
    val traps: Int = 2,
    val mealBuffSec: Float = 0f,
    val sanctuaryLevel: Int = 1,
    val sanctuaryGardenLevel: Int = 1,
    val sanctuaryAnvilLevel: Int = 1,
    val trophiesUnlocked: Set<BossTrophy> = emptySet(),
    val cinematicBanner: CinematicBanner? = null,
    val fishing: FishingMinigameState? = null,
)
