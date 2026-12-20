package com.example.game

import java.util.Locale

enum class GameLanguage(val code: String, val label: String) {
    ES("es", "Español"),
    EN("en", "English");

    companion object {
        fun detectSystem(): GameLanguage {
            val lang = runCatching { Locale.getDefault().language.lowercase() }.getOrDefault("es")
            return if (lang.startsWith("en")) EN else ES
        }
    }
}

/**
 * Centralized real-time ES/EN localization module.
 * Zero external servers, zero reload required, safe fallback.
 */
object GameI18n {

    private val ES_MAP: Map<String, String> = mapOf(
        // Branding / Creator
        "app_title" to "ÉGIDA DEL OLIMPO",
        "app_subtitle" to "ARPG Pixel-Art en Solitario · 100% Offline",
        "hero_name_label" to "NOMBRE DEL HÉROE",
        "class_section" to "CLASE Y ESTILO DE COMBATE",
        "deity_section" to "DEIDAD PATRONA",
        "build_section" to "PORTE",
        "swatch_skin" to "PIEL",
        "swatch_tunic" to "TÚNICA",
        "swatch_cape" to "CAPA",
        "swatch_hair" to "CABELLO",
        "swatch_eye" to "OJOS",
        "continue_as" to "Continuar como %s (Nv.%d)",
        "create_new_legend" to "Crear Nueva Leyenda",
        "start_odyssey" to "⚔️ Comenzar Odisea",
        "backdrop_desc" to "Paisaje del Olimpo",

        // Top HUD & Navigation
        "nav_char" to "PJ",
        "nav_inv" to "Equipo",
        "nav_skills" to "Talentos",
        "nav_craft" to "Forja",
        "nav_map" to "Mapa",
        "nav_more" to "Más",
        "menu_quests" to "📜 Misiones (%d)",
        "menu_bestiary" to "📖 Bestiario",
        "menu_lore" to "📚 Lore y Crónicas",
        "menu_ach" to "🏆 Logros y Arena",
        "menu_favor" to "⚖️ Favor Divino",
        "menu_tartarus" to "🌀 Descenso al Tártaro",
        "menu_sanctuary" to "Santuario de Helos",
        "menu_settings" to "⚙️ Ajustes / Idioma",
        "lv_short" to "Nv.%d",
        "phase_1" to "FASE I",
        "phase_2" to "FASE II",
        "staggered_badge" to "ATURDIDO",

        // Touch / Gamepad Buttons
        "btn_tgt" to "OBJ",
        "btn_use" to "USO",
        "btn_dge" to "ESQ",
        "btn_par" to "PAR",
        "btn_int" to "INT",
        "crit_ready" to "CRÍT!",
        "parry_flash" to "¡PARRY!",
        "stagger_break" to "¡POSTURA ROTA!",
        "combo_ignition" to "¡IGNICIÓN!",
        "combo_chain" to "¡CADENA!",
        "perfect_dodge" to "¡ESQUIVA PERFECTA! +CRÍT",
        "critical_hit" to "¡CRÍTICO!",
        "interrupted" to "¡INTERRUMPIDO!",
        "stunned" to "¡ATURDIDO!",
        "slowed" to "¡RALENTIZADO!",
        "petrified" to "¡PETRIFICADO!",
        "crack" to "¡CRAC!",
        "sown" to "Sembrado",

        // Dialogue
        "dlg_accept_quest" to "Aceptar Misión",
        "dlg_arena_wave" to "⚔️ Oleada Arena",
        "dlg_heal" to "Sanar",
        "dlg_hearth" to "🏠 Hogar",
        "dlg_potion" to "Poción 25",
        "dlg_close" to "Cerrar",

        // Modal Titles
        "modal_char" to "Personaje y Monturas",
        "modal_inv" to "Equipo y Bolsa",
        "modal_skills" to "Talentos y Maestría",
        "modal_craft" to "Profesiones y Forja",
        "modal_quests" to "Misiones y Encargos",
        "modal_regions" to "Mapa Mundial",
        "modal_bestiary" to "Bestiario / Códice",
        "modal_lore" to "Crónicas de la Égida",
        "modal_ach" to "Logros y Arena",
        "modal_settings" to "Ajustes, Idioma y Accesibilidad",
        "modal_boons" to "Bendiciones del Tártaro",
        "modal_favor" to "Favor y Rivalidad Divina",
        "modal_sanctuary" to "Santuario Personal de Helos",

        // Character & Inventory
        "avg_ilvl" to "iLvl promedio: %d · ATQ %d · DEF %d",
        "stats_line" to "CRÍT %d%% · VEL %d · HP %d · MP %d",
        "assign_stats" to "ASIGNAR ATRIBUTOS (+%d pts)",
        "stat_str" to "Fuerza",
        "stat_vit" to "Vida",
        "stat_agi" to "Agil.",
        "stat_wis" to "Sabid.",
        "tools_section" to "HERRAMIENTAS Y RELIQUIAS DE ATAJO",
        "tool_boots" to "Botas de Hermes",
        "tool_boots_desc" to "Aumenta la velocidad y abre atajos sobre grietas/corrientes.",
        "tool_mace" to "Maza de Hefesto",
        "tool_mace_desc" to "Rompe muros agrietados secretos en templos y laberintos.",
        "tool_unlocked" to "Desbloqueado",
        "tool_locked" to "Bloqueado",
        "mounts_section" to "MONTURAS (%d Óbolos disponibles)",
        "cost_obols_relics" to "Coste: %d Óbolos · Reliquias: %d",
        "mount_mounted" to "Montado",
        "mount_ride" to "Montar",
        "mount_get" to "Obtener",
        "factions_section" to "REPUTACIÓN CON FACCIONES",
        "repair_all" to "Reparar (15 Dr.)",
        "equipped_section" to "EQUIPADO (7 ranuras reflejadas en tu sprite)",
        "slot_empty" to "%s vacío",
        "bag_section" to "MOCHILA (%d)",
        "soulbound" to "Ligado",
        "equipped_check" to "✓ Equipado",
        "btn_equip" to "Equipar",
        "btn_sell" to "Vender (%d)",
        "basic_gear" to "Equipo básico",

        // Skills / Crafting / Regions
        "skill_points_lbl" to "Puntos: %d PTS",
        "btn_respec" to "Reiniciar (40 Dr.)",
        "btn_upgrade" to "Subir",
        "btn_max" to "MAX",
        "requires_rep" to "Requiere %d rep. con %s",
        "btn_forge" to "Forjar",
        "instance_tag" to "[Instancia]",
        "relic_status" to "Reliquia: %s",
        "relic_pending" to "Pendiente",
        "btn_here" to "Aquí",
        "btn_travel" to "Viajar",
        "ng_plus_banner" to "Ascensión del Olimpo (NG+%d)",
        "ng_plus_btn" to "Iniciar Nuevo Juego+ (NG+%d)",
        "ng_plus_desc" to "Reinicia campaña conservando equipo, logros, herramientas y talentos con enemigos escalados e iLvl superior.",
        "ng_plus_locked" to "Vence a Cronos o reúne las 6 reliquias para desbloquear NG+.",
        "tartarus_enter_btn" to "🌀 Entrar al Descenso al Tártaro (Mejor: Sala %d)",
        "tartarus_exit_btn" to "Salir al Valle de Helos",
        "tartarus_chamber" to "Cámara %d · Oleada Tártaro",
        "tartarus_choose_boon" to "Elige 1 bendición temporal para tu descenso:",

        // Quests / Bestiary / Lore / Achievements
        "main_quests" to "Misiones Principales",
        "side_quests" to "Misiones Secundarias",
        "q_done" to "Completada",
        "q_ready" to "Lista",
        "q_reward" to "Recompensa: %d XP · %d Dr. · %d Óbolos",
        "q_reward_item" to " · Objeto",
        "q_turn_in" to "Entregar y Cobrar",
        "q_follow" to "Seguir Misión",
        "q_collect" to "Cobrar Recompensa",
        "q_accept_side" to "Aceptar Encargo",
        "bestiary_unknown" to "Derrota a esta criatura para revelar su códice.",
        "bestiary_weakness" to "Debilidad: %s",
        "lore_requires" to "Requiere %d reliquias.",
        "ach_summary" to "Oleada Arena: %d · Emblemas: %d · Estelas leídas: %d · NG+: %d",
        "boss_tag" to "[JEFE]",
        "raid_tag" to "[COLOSO]",
        "elite_tag" to "[ÉLITE]",

        // Divine Favor
        "favor_intro" to "Tus ofrendas inclinan la balanza entre dioses rivales. Cada bando desbloquea pasivas únicas.",
        "favor_athena_ares" to "Atenea (DEF/Parry) ↔ Ares (ATQ/Crít)",
        "favor_zeus_poseidon" to "Zeus (Rayo/MP) ↔ Poseidón (Marea/Regen)",
        "favor_offer_athena" to "Ofrenda Atenea (30 Dr.)",
        "favor_offer_ares" to "Ofrenda Ares (30 Dr.)",
        "favor_offer_zeus" to "Ofrenda Zeus (30 Dr.)",
        "favor_offer_poseidon" to "Ofrenda Poseidón (30 Dr.)",
        "favor_passive_none" to "Equilibrio neutral (ofrece ≥25 en un bando para activar pasiva).",
        "favor_passive_athena" to "Activa: Égida de Sabiduría (+10% DEF y ventana de Parry ampliada).",
        "favor_passive_ares" to "Activa: Furia de Guerra (+12% ATQ y +15% daño de Postura).",
        "favor_passive_zeus" to "Activa: Tormenta Celeste (+25% daño de cadena eléctrica y +15 MP).",
        "favor_passive_poseidon" to "Activa: Marea Vital (+30% regeneración y daño en agua/lluvia).",

        // Settings & Accessibility
        "settings_mode" to "Modo: 100% Solitario · App Nativa Offline (v6)",
        "settings_save" to "Guardar Partida Local (v6)",
        "settings_lang" to "IDIOMA / LANGUAGE",
        "settings_orient" to "ORIENTACIÓN DE PANTALLA",
        "orient_auto" to "Auto",
        "orient_land" to "Horizontal (Rec.)",
        "orient_port" to "Vertical",
        "fullscreen_on" to "Pantalla Completa: ON",
        "fullscreen_off" to "Pantalla Completa: OFF",
        "autopickup_on" to "Auto-recogida: ON",
        "autopickup_off" to "Auto-recogida: OFF",
        "settings_access" to "ACCESIBILIDAD Y RENDIMIENTO",
        "fps_60" to "60 FPS",
        "fps_30" to "30 FPS (Ahorro)",
        "text_normal" to "Texto: Normal",
        "text_large" to "Texto: Grande",
        "shake_label" to "Sacudida de cámara: %d%%",
        "cb_on" to "Daltonismo (formas): ON",
        "cb_off" to "Daltonismo (formas): OFF",
        "gamepad_connected" to "🎮 Mando detectado (Stick, A=Atq, B=Esq, X=Parry, Y/LB/RB=Hab)",
        "gamepad_none" to "🎮 Sin mando Bluetooth (puedes conectar Xbox / 8BitDo / Backbone)",
        "music_vol" to "Música / Lira Griega: %d%%",
        "sfx_vol" to "Efectos de Sonido (SFX): %d%%",
        "audio_on" to "🔊 Audio ON",
        "audio_off" to "🔇 Silenciado",
        "haptics_on" to "📳 Vibración ON",
        "haptics_off" to "📴 Vibración OFF",
        "export_json" to "Exportar JSON de Partida",
        "import_hint" to "Pegar JSON para importar",
        "import_json" to "Importar JSON",
        "reopen_creator" to "Cambiar / Crear Nuevo Héroe",
        "delete_save" to "Borrar Partida Guardada",

        // Interact prompts
        "prompt_relic" to "Reclamar Reliquia",
        "prompt_talk" to "Hablar: %s",
        "prompt_travel" to "Viajar: %s",
        "prompt_shrine" to "Altar de Hermes (Hogar)",
        "prompt_stele" to "Leer Estela",
        "prompt_chest" to "Abrir Cofre",
        "prompt_sow" to "Sembrar",
        "prompt_harvest" to "Cosechar",
        "prompt_anvil" to "Abrir Forja",
        "prompt_fish" to "Pescar",
        "prompt_brazier" to "Encender Brasero (%d)",
        "prompt_mirror" to "Girar Espejo Solar",
        "prompt_wall_ok" to "Romper Muro Agrietado",
        "prompt_wall_lock" to "Requiere Maza de Hefesto",
        "prompt_tartarus" to "Descenso al Tártaro",
        "prompt_sanctuary" to "Entrar al Santuario",
        "compass_boss" to "Jefe",
        "compass_relic" to "Reliquia",
        "quest_turn_in" to "✓ %s — Entrega %s",
        "quest_claim_relic" to "Reclama la reliquia de %s",
        "btn_ult" to "FURIA",
        "fury_ready" to "¡FURIA LISTA!",
        "fury_used" to "⚡ %s",
        "meal_buff_lbl" to "🍖 Buff %ds",
        "fish_title" to "🎣 Pesca del Egeo",
        "fish_mythic" to "✨ ¡Pez Mítico!",
        "fish_hint" to "Toca en la zona dorada",
        "fish_pull" to "TIRAR",
        "fish_cancel" to "Soltar",
        "fish_caught" to "¡Capturado: %s! (+%d Dr.)",
        "fish_escaped" to "El pez se escapó...",
        "brazier_placed" to "Brasero curativo colocado",
        "trap_placed" to "Trampa de estacas armada",
        "trap_triggered" to "¡TRAMPA!",
        "no_braziers" to "Sin braseros curativos. ¡Forja más!",
        "no_traps" to "Sin trampas de estacas. ¡Forja más!",
        "brazier_heal_txt" to "+%d HP (Brasero)",
        "banner_region_sub" to "Territorio Descubierto",
        "banner_boss_sub" to "Jefe Mitológico Despertado",
        "sanctuary_lv" to "Nivel de Santuario: %d/3",
        "sanctuary_garden_lv" to "Huerto Sagrado: %d/3",
        "sanctuary_anvil_lv" to "Yunque Rúnico: %d/2",
        "sanctuary_upgrade" to "Mejorar (%d Dr.)",
        "sanctuary_max" to "MÁXIMO",
        "sanctuary_trophies" to "Trofeos de Jefes (%d/%d)",
        "sanctuary_patron" to "Estatua Principal: %s",
        "sanctuary_desc" to "Tu refugio en el Valle de Helos. Las mejoras desbloquean parcelas de hierbas, bonificación de ATQ (+%d%%) y trofeos.",
        "sanctuary_upgraded" to "✦ ¡Santuario mejorado!",
        "dlg_skip_hint" to "Toca para mostrar todo",
        "dlg_choice_honor" to "Jurar honor a tu causa",
        "dlg_choice_wisdom" to "Pedir consejo táctico",
        "dlg_choice_gift" to "Ofrecer 15 Dr. por bendición",
        "dlg_hint_casandra" to "Pista: Esquiva lateral al Jabalí y usa Parry ante los proyectiles.",
        "dlg_hint_doron" to "Pista: Un yunque rúnico mejorado en tu Santuario aumenta tu ATQ.",
        "dlg_hint_default" to "Pista: Combina Quemadura con charcos ácidos y Rayo con lluvia.",
        "dlg_honor_resp" to "+10 Rep. de facción",
        "dlg_blessed_resp" to "+1 Poción y bendición de Celeridad",
        "harvest_pop" to "+2 %s",
        "chest_loot" to "Cofre: +%d Dr. · +%d Óbolos%s",
        "quest_reward_toast" to "✓ %s: +%d XP · +%d Dr. · +%d Óbolos%s",
        "crop_harvest_pop" to "+2 Hierba · +12 Dr.",
        "rank_up_toast" to "%s → Rango %d",
        "prof_up_toast" to "%s Nv.%d",
        "aegis_heal_pop" to "ÉGIDA +%d",
        "pickup_drachmas" to "+%d Dr.",
        "pickup_herb" to "+1 Hierba",
        "pickup_mat" to "+%d %s",
        "cast_charge_boss" to "Carga del Laberinto",
        "cast_charge" to "Embestida",
        "cast_petrify" to "Mirada Petrificante",
        "cast_sonic" to "Canto Hipnótico",
        "cast_seismic" to "Golpe Sísmico",
        "cast_poison" to "Aliento Tóxico",
        "cast_swoop" to "Picado",
        "cast_shot" to "Disparo",
        "cast_attack" to "Ataque",

        // Dynamic Events
        "event_ambush" to "¡Emboscada cercana!",
        "event_altar" to "¡Altar en peligro!",
        "event_lion" to "¡León de Nemea avistado!",
        "event_cleared" to "¡Evento completado! Botín épico otorgado.",

        // Puzzles
        "puzzle_wrong_order" to "Orden incorrecto... los braseros se apagan.",
        "puzzle_brazier_lit" to "Brasero %d encendido",
        "puzzle_solved" to "¡Cámara secreta abierta! Cofre épico revelado.",
        "puzzle_mirror_turn" to "Espejo orientado (%d/4)",
        "puzzle_plate_on" to "Placa activada",

        // Toasts
        "toast_welcome_new" to "¡Que los dioses guíen tu leyenda, %s!",
        "toast_welcome_back" to "Bienvenido de nuevo, %s",
        "toast_saved" to "Partida guardada (v7)",
        "toast_exported" to "JSON exportado",
        "toast_invalid_json" to "JSON inválido o corrupto",
        "toast_imported" to "Partida importada: %s (Nv.%d)",
        "toast_no_drachmas" to "Faltan Dracmas (%d)",
        "toast_fall" to "Has caído... Resucitaste en %s",
        "toast_wall_broken" to "¡Muro destruido! Tesoro secreto revelado.",
        "toast_tool_unlocked" to "✦ Herramienta desbloqueada: %s",
        "toast_boon_pick" to "Bendición activa: %s",
        "toast_tartarus_start" to "🌀 Descenso al Tártaro — Cámara %d",
        "toast_tartarus_clear" to "Cámara %d despejada: elige una bendición",
        "toast_ng_plus" to "✦ ¡Ascensión del Olimpo NG+%d iniciada!",
        "toast_favor_up" to "Favor divino: %s (+20)",
        "toast_relic_claimed" to "¡Reliquia de %s reclamada! +30 Óbolos · +2 Emblemas",
        "toast_lang_changed" to "Idioma cambiado a Español",
        "toast_shrine_bless" to "Santuario de Hermes: Hogar vinculado y bendición activa",
        "toast_quest_ready" to "¡Misión lista para entregar: %s!",
        "toast_quest_accept" to "Misión aceptada: %s",
        "toast_no_torches" to "Sin antorchas. ¡Forja más!",
        "toast_hearth_cd" to "Piedra de Hogar en recarga (%ds)",
        "toast_hearth_go" to "Regresando a %s",
        "toast_dismount" to "Desmontaste",
        "toast_mount_none" to "Desbloquea una montura en el panel Personaje",
        "toast_mounted" to "Montaste: %s",
        "toast_arena_wave" to "¡Oleada %d de la Arena!",
        "toast_arena_win" to "¡Campeón vencido! +2 Emblemas del Olimpo",
        "toast_boss_win" to "¡%s derrotado! Recoge la Reliquia.",
        "toast_level_up" to "¡Nivel %d! +2 Atributos · +1 Talento",
        "toast_repaired" to "Todo tu equipo ha sido reparado",
        "toast_respec" to "Talentos reiniciados (+%d puntos)",
        "toast_respec_cost" to "Reiniciar talentos cuesta 40 Dracmas",
        "toast_equipped" to "Equipado: %s",
        "toast_unequip_sell" to "Desequipa el objeto antes de venderlo",
        "toast_sold" to "Vendido por +%d Dracmas",
        "toast_disenchanted" to "Desencantado: +%d Polvo Arcano",
        "toast_crafted" to "Forjado: %s",
        "toast_need_mats" to "Faltan dracmas o materiales",
        "toast_need_rep" to "Requiere %d rep. con %s",
        "toast_need_relics" to "Requiere %d reliquias",
        "toast_need_obols" to "Necesitas %d Óbolos",
        "toast_mount_unlocked" to "¡Montura desbloqueada: %s!",
        "toast_stele" to "Estela descubierta: +35 XP · +15 Rep.",
        "toast_hearth_bound" to "Piedra de Hogar vinculada a %s",
        "toast_buy_potion" to "+1 Poción",
        "toast_ach" to "🏆 Logro: %s (+%d Emb.)",
        "toast_growing" to "Creciendo... %d%%",
        "toast_missing_mace" to "Necesitas la Maza de Hefesto (cofre o boss de Creta).",
        "toast_parry_cd" to "Égida recuperándose",
        "toast_new_quest" to "Nueva misión: %s",
        "toast_quest_next" to "Viaja a %s (Reliquia)",
        "toast_quest_claim" to "Reclama la reliquia de %s",
        "toast_quest_done_all" to "¡Olimpo restaurado! Prueba Tártaro o NG+",
        "toast_talk_casandra" to "Habla con Casandra en Helos %s",
        "toast_turn_in_hint" to "✓ %s — Entrega %s",
        "crack_fx" to "¡CRAC!",
        "crop_growing" to "Creciendo... %d%%",
        "crop_planted" to "Sembrado",
        "dlg_choice_lore" to "Jurar honor a tu causa",
        "dlg_choice_supply" to "Ofrecer 15 Dr. por bendición",
        "dlg_choice_tactic" to "Pedir consejo táctico",
        "fish_caught_pop" to "🎣 %s (+%d Dr.)",
        "level_up_pop" to "✦ ¡NIVEL %d!",
        "petrified_pop" to "PETRIFICADO",
        "slowed_pop" to "RALENTIZADO",
        "stunned_pop" to "¡ATURDIDO!",
        "toast_achievement" to "🏆 Logro: %s (+%d Emb.)",
        "toast_bought_potion" to "+1 Poción",
        "toast_brazier_placed" to "Brasero curativo colocado",
        "toast_choice_hint" to "Pista táctica de %s: usa Parry y sinergias elementales.",
        "toast_choice_rep" to "+10 Rep. de facción",
        "toast_fish_miss" to "El pez se escapó...",
        "toast_fish_ok" to "¡Capturado: %s! (+%d Dr.)",
        "toast_fury_ready" to "⚡ ¡%s!",
        "toast_json_exported" to "Guardado JSON exportado",
        "toast_json_invalid" to "JSON inválido",
        "toast_meal_buff" to "🍽️ Festín activo (%ds)",
        "toast_missing_mats" to "Faltan dracmas o materiales",
        "toast_mount_on" to "Montura: %s",
        "toast_no_braziers" to "Sin braseros curativos. ¡Forja más!",
        "toast_no_traps" to "Sin trampas de estacas. ¡Forja más!",
        "toast_quest_accepted" to "Nueva misión: %s",
        "toast_respec_done" to "Talentos reiniciados (+%d pts)",
        "toast_returning" to "Regresando a %s...",
        "toast_sanctuary_up" to "✦ ¡Santuario mejorado!",
        "toast_shrine_bound" to "Santuario vinculado como hogar",
        "toast_stele_found" to "Estela descubierta: +35 XP · +15 Rep.",
        "toast_trap_placed" to "Trampa de estacas armada",
        "toast_trophy_unlocked" to "🏆 Trofeo desbloqueado: %s",
        "toast_unequip_first" to "Desequipa el objeto primero",
        "toast_unlock_mount_hint" to "Desbloquea una montura en el taller o reputación",
        "abbr_atk" to "ATQ",
        "abbr_def" to "DEF",
        "abbr_crit" to "CRÍT",
        "stat_str_short" to "FUE",
        "stat_vit_short" to "VIT",
        "stat_agi_short" to "AGI",
        "stat_wis_short" to "SAB",
        "durability_lbl" to "Durabilidad",
        "scroll_more_hint" to "Desliza para ver más",
        "preview_live_lbl" to "Vista en vivo",
    )

    private val EN_MAP: Map<String, String> = mapOf(
        // Branding / Creator
        "app_title" to "AEGIS OF OLYMPUS",
        "app_subtitle" to "Solo Pixel-Art ARPG · 100% Offline",
        "hero_name_label" to "HERO NAME",
        "class_section" to "CLASS & COMBAT STYLE",
        "deity_section" to "PATRON DEITY",
        "build_section" to "BUILD",
        "swatch_skin" to "SKIN",
        "swatch_tunic" to "TUNIC",
        "swatch_cape" to "CAPE",
        "swatch_hair" to "HAIR",
        "swatch_eye" to "EYES",
        "continue_as" to "Continue as %s (Lv.%d)",
        "create_new_legend" to "Create New Legend",
        "start_odyssey" to "⚔️ Begin Odyssey",
        "backdrop_desc" to "Olympus backdrop",

        // Top HUD & Navigation
        "nav_char" to "Hero",
        "nav_inv" to "Gear",
        "nav_skills" to "Talents",
        "nav_craft" to "Forge",
        "nav_map" to "Map",
        "nav_more" to "More",
        "menu_quests" to "📜 Quests (%d)",
        "menu_bestiary" to "📖 Bestiary",
        "menu_lore" to "📚 Lore & Chronicles",
        "menu_ach" to "🏆 Achievements & Arena",
        "menu_favor" to "⚖️ Divine Favor",
        "menu_tartarus" to "🌀 Descent to Tartarus",
        "menu_sanctuary" to "Helos Sanctuary",
        "menu_settings" to "⚙️ Settings / Language",
        "lv_short" to "Lv.%d",
        "phase_1" to "PHASE I",
        "phase_2" to "PHASE II",
        "staggered_badge" to "STAGGERED",

        // Touch / Gamepad Buttons
        "btn_tgt" to "TGT",
        "btn_use" to "USE",
        "btn_dge" to "DGE",
        "btn_par" to "PRY",
        "btn_int" to "KCK",
        "crit_ready" to "CRIT!",
        "parry_flash" to "PARRY!",
        "stagger_break" to "STAGGER BREAK!",
        "combo_ignition" to "IGNITION!",
        "combo_chain" to "CHAIN!",
        "perfect_dodge" to "PERFECT DODGE! +CRIT",
        "critical_hit" to "CRITICAL!",
        "interrupted" to "INTERRUPTED!",
        "stunned" to "STUNNED!",
        "slowed" to "SLOWED!",
        "petrified" to "PETRIFIED!",
        "crack" to "CRACK!",
        "sown" to "Planted",

        // Dialogue
        "dlg_accept_quest" to "Accept Quest",
        "dlg_arena_wave" to "⚔️ Arena Wave",
        "dlg_heal" to "Heal",
        "dlg_hearth" to "🏠 Hearth",
        "dlg_potion" to "Potion 25",
        "dlg_close" to "Close",

        // Modal Titles
        "modal_char" to "Hero & Mounts",
        "modal_inv" to "Gear & Bag",
        "modal_skills" to "Talents & Mastery",
        "modal_craft" to "Professions & Forge",
        "modal_quests" to "Quests & Bounties",
        "modal_regions" to "World Map",
        "modal_bestiary" to "Bestiary / Codex",
        "modal_lore" to "Chronicles of the Aegis",
        "modal_ach" to "Achievements & Arena",
        "modal_settings" to "Settings, Language & Access.",
        "modal_boons" to "Tartarus Boons",
        "modal_favor" to "Divine Favor & Rivalry",

        // Character & Inventory
        "avg_ilvl" to "Avg iLvl: %d · ATK %d · DEF %d",
        "stats_line" to "CRIT %d%% · SPD %d · HP %d · MP %d",
        "assign_stats" to "ASSIGN ATTRIBUTES (+%d pts)",
        "stat_str" to "Strength",
        "stat_vit" to "Vitality",
        "stat_agi" to "Agility",
        "stat_wis" to "Wisdom",
        "tools_section" to "SHORTCUT TOOLS & RELICS",
        "tool_boots" to "Boots of Hermes",
        "tool_boots_desc" to "Boosts speed and unlocks shortcuts over rifts/currents.",
        "tool_mace" to "Mace of Hephaestus",
        "tool_mace_desc" to "Smashes cracked secret walls in temples and labyrinths.",
        "tool_unlocked" to "Unlocked",
        "tool_locked" to "Locked",
        "mounts_section" to "MOUNTS (%d Obols available)",
        "cost_obols_relics" to "Cost: %d Obols · Relics: %d",
        "mount_mounted" to "Mounted",
        "mount_ride" to "Mount",
        "mount_get" to "Unlock",
        "factions_section" to "FACTION REPUTATION",
        "repair_all" to "Repair (15 Dr.)",
        "equipped_section" to "EQUIPPED (7 slots shown on your sprite)",
        "slot_empty" to "Empty %s",
        "bag_section" to "BAG (%d)",
        "soulbound" to "Soulbound",
        "equipped_check" to "✓ Equipped",
        "btn_equip" to "Equip",
        "btn_sell" to "Sell (%d)",
        "basic_gear" to "Basic gear",

        // Skills / Crafting / Regions
        "skill_points_lbl" to "Points: %d PTS",
        "btn_respec" to "Reset (40 Dr.)",
        "btn_upgrade" to "Upgrade",
        "btn_max" to "MAX",
        "requires_rep" to "Requires %d rep. with %s",
        "btn_forge" to "Forge",
        "instance_tag" to "[Instance]",
        "relic_status" to "Relic: %s",
        "relic_pending" to "Pending",
        "btn_here" to "Here",
        "btn_travel" to "Travel",
        "ng_plus_banner" to "Ascension of Olympus (NG+%d)",
        "ng_plus_btn" to "Start New Game+ (NG+%d)",
        "ng_plus_desc" to "Restart campaign keeping gear, achievements, tools, and talents with scaled foes and higher iLvl.",
        "ng_plus_locked" to "Defeat Chronos or collect all 6 relics to unlock NG+.",
        "tartarus_enter_btn" to "🌀 Enter Tartarus Descent (Best: Room %d)",
        "tartarus_exit_btn" to "Return to Helos Valley",
        "tartarus_chamber" to "Chamber %d · Tartarus Wave",
        "tartarus_choose_boon" to "Choose 1 temporary boon for your run:",

        // Quests / Bestiary / Lore / Achievements
        "main_quests" to "Main Quests",
        "side_quests" to "Side Quests",
        "q_done" to "Completed",
        "q_ready" to "Ready",
        "q_reward" to "Reward: %d XP · %d Dr. · %d Obols",
        "q_reward_item" to " · Item",
        "q_turn_in" to "Turn In & Claim",
        "q_follow" to "Track Quest",
        "q_collect" to "Claim Reward",
        "q_accept_side" to "Accept Bounty",
        "bestiary_unknown" to "Defeat this creature to reveal its codex.",
        "bestiary_weakness" to "Weakness: %s",
        "lore_requires" to "Requires %d relics.",
        "ach_summary" to "Arena Wave: %d · Emblems: %d · Steles read: %d · NG+: %d",
        "boss_tag" to "[BOSS]",
        "raid_tag" to "[COLOSSUS]",
        "elite_tag" to "[ELITE]",

        // Divine Favor
        "favor_intro" to "Your offerings tip the scales between rival gods. Each side unlocks unique passive blessings.",
        "favor_athena_ares" to "Athena (DEF/Parry) ↔ Ares (ATK/Crit)",
        "favor_zeus_poseidon" to "Zeus (Bolt/MP) ↔ Poseidon (Tide/Regen)",
        "favor_offer_athena" to "Athena Offering (30 Dr.)",
        "favor_offer_ares" to "Ares Offering (30 Dr.)",
        "favor_offer_zeus" to "Zeus Offering (30 Dr.)",
        "favor_offer_poseidon" to "Poseidon Offering (30 Dr.)",
        "favor_passive_none" to "Neutral balance (reach ≥25 on a side to activate passive).",
        "favor_passive_athena" to "Active: Aegis of Wisdom (+10% DEF & wider Parry window).",
        "favor_passive_ares" to "Active: Fury of War (+12% ATK & +15% Stagger damage).",
        "favor_passive_zeus" to "Active: Celestial Storm (+25% chain lightning & +15 MP).",
        "favor_passive_poseidon" to "Active: Vital Tide (+30% regen & bonus damage in water/rain).",

        // Settings & Accessibility
        "settings_mode" to "Mode: 100% Solo · Native Offline App (v6)",
        "settings_save" to "Save Local Game (v6)",
        "settings_lang" to "LANGUAGE / IDIOMA",
        "settings_orient" to "SCREEN ORIENTATION",
        "orient_auto" to "Auto",
        "orient_land" to "Landscape (Rec.)",
        "orient_port" to "Portrait",
        "fullscreen_on" to "Fullscreen: ON",
        "fullscreen_off" to "Fullscreen: OFF",
        "autopickup_on" to "Auto-pickup: ON",
        "autopickup_off" to "Auto-pickup: OFF",
        "settings_access" to "ACCESSIBILITY & PERFORMANCE",
        "fps_60" to "60 FPS",
        "fps_30" to "30 FPS (Battery)",
        "text_normal" to "Text: Normal",
        "text_large" to "Text: Large",
        "shake_label" to "Screen shake: %d%%",
        "cb_on" to "Colorblind shapes: ON",
        "cb_off" to "Colorblind shapes: OFF",
        "gamepad_connected" to "🎮 Controller detected (Stick, A=Atk, B=Dge, X=Parry, Y/LB/RB=Skill)",
        "gamepad_none" to "🎮 No Bluetooth gamepad (supports Xbox / 8BitDo / Backbone)",
        "music_vol" to "Music / Greek Lyre: %d%%",
        "sfx_vol" to "Sound Effects (SFX): %d%%",
        "audio_on" to "🔊 Audio ON",
        "audio_off" to "🔇 Muted",
        "haptics_on" to "📳 Haptics ON",
        "haptics_off" to "📴 Haptics OFF",
        "export_json" to "Export Save JSON",
        "import_hint" to "Paste JSON to import",
        "import_json" to "Import JSON",
        "reopen_creator" to "Switch / Create New Hero",
        "delete_save" to "Delete Saved Game",

        // Interact prompts
        "prompt_relic" to "Claim Relic",
        "prompt_talk" to "Talk: %s",
        "prompt_travel" to "Travel: %s",
        "prompt_shrine" to "Hermes Shrine (Hearth)",
        "prompt_stele" to "Read Stele",
        "prompt_chest" to "Open Chest",
        "prompt_sow" to "Plant",
        "prompt_harvest" to "Harvest",
        "prompt_anvil" to "Open Forge",
        "prompt_fish" to "Fish",
        "prompt_brazier" to "Light Brazier (%d)",
        "prompt_mirror" to "Rotate Solar Mirror",
        "prompt_wall_ok" to "Smash Cracked Wall",
        "prompt_wall_lock" to "Requires Hephaestus Mace",
        "prompt_tartarus" to "Descent to Tartarus",
        "prompt_sanctuary" to "Enter Sanctuary",
        "compass_boss" to "Boss",
        "compass_relic" to "Relic",
        "quest_turn_in" to "✓ %s — Turn in %s",
        "quest_claim_relic" to "Claim the %s relic",
        "btn_ult" to "FURY",
        "fury_ready" to "FURY READY!",
        "fury_used" to "⚡ %s",
        "meal_buff_lbl" to "🍖 Buff %ds",
        "fish_title" to "🎣 Aegean Fishing",
        "fish_mythic" to "✨ Mythic Catch!",
        "fish_hint" to "Tap inside the golden zone",
        "fish_pull" to "REEL",
        "fish_cancel" to "Release",
        "fish_caught" to "Caught: %s! (+%d Dr.)",
        "fish_escaped" to "The fish slipped away...",
        "brazier_placed" to "Healing brazier placed",
        "trap_placed" to "Spike trap armed",
        "trap_triggered" to "TRAPPED!",
        "no_braziers" to "No healing braziers. Forge more!",
        "no_traps" to "No spike traps. Forge more!",
        "brazier_heal_txt" to "+%d HP (Brazier)",
        "banner_region_sub" to "Region Discovered",
        "banner_boss_sub" to "Mythic Boss Awakened",
        "sanctuary_lv" to "Sanctuary Level: %d/3",
        "sanctuary_garden_lv" to "Sacred Garden: %d/3",
        "sanctuary_anvil_lv" to "Runic Anvil: %d/2",
        "sanctuary_upgrade" to "Upgrade (%d Dr.)",
        "sanctuary_max" to "MAXED",
        "sanctuary_trophies" to "Boss Trophies (%d/%d)",
        "sanctuary_patron" to "Main Statue: %s",
        "sanctuary_desc" to "Your refuge in Helos Valley. Upgrades expand herb plots, grant +%d%% ATK, and display trophies.",
        "sanctuary_upgraded" to "✦ Sanctuary upgraded!",
        "dlg_skip_hint" to "Tap to reveal all",
        "dlg_choice_honor" to "Pledge honor to your cause",
        "dlg_choice_wisdom" to "Ask for tactical advice",
        "dlg_choice_gift" to "Offer 15 Dr. for blessing",
        "dlg_hint_casandra" to "Tip: Sidestep the Boar's charge and Parry incoming projectiles.",
        "dlg_hint_doron" to "Tip: An upgraded Runic Anvil in your Sanctuary boosts ATK.",
        "dlg_hint_default" to "Tip: Combine Burn on acid puddles and Shock during rain.",
        "dlg_honor_resp" to "+10 Faction Rep.",
        "dlg_blessed_resp" to "+1 Potion & Haste blessing",
        "harvest_pop" to "+2 %s",
        "chest_loot" to "Chest: +%d Dr. · +%d Obols%s",
        "quest_reward_toast" to "✓ %s: +%d XP · +%d Dr. · +%d Obols%s",
        "crop_harvest_pop" to "+2 Herb · +12 Dr.",
        "rank_up_toast" to "%s → Rank %d",
        "prof_up_toast" to "%s Lv.%d",
        "aegis_heal_pop" to "AEGIS +%d",
        "pickup_drachmas" to "+%d Dr.",
        "pickup_herb" to "+1 Herb",
        "pickup_mat" to "+%d %s",
        "cast_charge_boss" to "Labyrinth Charge",
        "cast_charge" to "Charge",
        "cast_petrify" to "Petrifying Gaze",
        "cast_sonic" to "Hypnotic Song",
        "cast_seismic" to "Seismic Slam",
        "cast_poison" to "Toxic Breath",
        "cast_swoop" to "Dive Swoop",
        "cast_shot" to "Shot",
        "cast_attack" to "Strike",

        // Dynamic Events
        "event_ambush" to "Ambush nearby!",
        "event_altar" to "Altar in danger!",
        "event_lion" to "Nemean Lion sighted!",
        "event_cleared" to "Event cleared! Epic loot awarded.",

        // Puzzles
        "puzzle_wrong_order" to "Wrong order... the braziers go dark.",
        "puzzle_brazier_lit" to "Brazier %d lit",
        "puzzle_solved" to "Secret chamber opened! Epic chest revealed.",
        "puzzle_mirror_turn" to "Mirror aligned (%d/4)",
        "puzzle_plate_on" to "Pressure plate activated",

        // Toasts
        "toast_welcome_new" to "May the gods guide your legend, %s!",
        "toast_welcome_back" to "Welcome back, %s",
        "toast_saved" to "Game saved (v7)",
        "toast_exported" to "JSON exported",
        "toast_invalid_json" to "Invalid or corrupted JSON",
        "toast_imported" to "Save imported: %s (Lv.%d)",
        "toast_no_drachmas" to "Not enough Drachmas (%d)",
        "toast_fall" to "You fell... Revived at %s",
        "toast_wall_broken" to "Wall smashed! Secret treasure revealed.",
        "toast_tool_unlocked" to "✦ Tool unlocked: %s",
        "toast_boon_pick" to "Active boon: %s",
        "toast_tartarus_start" to "🌀 Descent to Tartarus — Chamber %d",
        "toast_tartarus_clear" to "Chamber %d cleared: pick a boon",
        "toast_ng_plus" to "✦ Olympus Ascension NG+%d begun!",
        "toast_favor_up" to "Divine favor: %s (+20)",
        "toast_relic_claimed" to "%s Relic claimed! +30 Obols · +2 Emblems",
        "toast_lang_changed" to "Language set to English",
        "toast_shrine_bless" to "Hermes Shrine: Hearth bound & blessing active",
        "toast_quest_ready" to "Quest ready to turn in: %s!",
        "toast_quest_accept" to "Quest accepted: %s",
        "toast_no_torches" to "Out of torches. Forge more!",
        "toast_hearth_cd" to "Hearthstone recharging (%ds)",
        "toast_hearth_go" to "Returning to %s",
        "toast_dismount" to "Dismounted",
        "toast_mount_none" to "Unlock a mount in the Hero panel",
        "toast_mounted" to "Mounted: %s",
        "toast_arena_wave" to "Arena Wave %d!",
        "toast_arena_win" to "Champion defeated! +2 Olympus Emblems",
        "toast_boss_win" to "%s defeated! Claim the Relic.",
        "toast_level_up" to "Level %d! +2 Stats · +1 Talent",
        "toast_repaired" to "All gear repaired",
        "toast_respec" to "Talents reset (+%d points)",
        "toast_respec_cost" to "Resetting talents costs 40 Drachmas",
        "toast_equipped" to "Equipped: %s",
        "toast_unequip_sell" to "Unequip item before selling",
        "toast_sold" to "Sold for +%d Drachmas",
        "toast_disenchanted" to "Disenchanted: +%d Arcane Dust",
        "toast_crafted" to "Forged: %s",
        "toast_need_mats" to "Not enough drachmas or materials",
        "toast_need_rep" to "Requires %d rep. with %s",
        "toast_need_relics" to "Requires %d relics",
        "toast_need_obols" to "Need %d Obols",
        "toast_mount_unlocked" to "Mount unlocked: %s!",
        "toast_stele" to "Stele discovered: +35 XP · +15 Rep.",
        "toast_hearth_bound" to "Hearthstone bound to %s",
        "toast_buy_potion" to "+1 Potion",
        "toast_ach" to "🏆 Achievement: %s (+%d Emb.)",
        "toast_growing" to "Growing... %d%%",
        "toast_missing_mace" to "Need Hephaestus Mace (Crete chest or boss).",
        "toast_parry_cd" to "Aegis recovering",
        "toast_new_quest" to "New quest: %s",
        "toast_quest_next" to "Travel to %s (Relic)",
        "toast_quest_claim" to "Claim the relic in %s",
        "toast_quest_done_all" to "Olympus restored! Try Tartarus or NG+",
        "toast_talk_casandra" to "Speak with Casandra in Helos %s",
        "toast_turn_in_hint" to "✓ %s — Turn in %s",
        "modal_sanctuary" to "Personal Sanctuary of Helos",
        "crack_fx" to "CRACK!",
        "crop_growing" to "Growing... %d%%",
        "crop_planted" to "Planted",
        "dlg_choice_lore" to "Pledge honor to your cause",
        "dlg_choice_supply" to "Offer 15 Dr. for blessing",
        "dlg_choice_tactic" to "Ask for tactical advice",
        "fish_caught_pop" to "🎣 %s (+%d Dr.)",
        "level_up_pop" to "✦ LEVEL %d!",
        "petrified_pop" to "PETRIFIED",
        "slowed_pop" to "SLOWED",
        "stunned_pop" to "STUNNED!",
        "toast_achievement" to "🏆 Achievement: %s (+%d Emb.)",
        "toast_bought_potion" to "+1 Potion",
        "toast_brazier_placed" to "Healing brazier placed",
        "toast_choice_hint" to "Tactical tip for %s: use Parry and elemental reactions.",
        "toast_choice_rep" to "+10 Faction rep.",
        "toast_fish_miss" to "The fish slipped away...",
        "toast_fish_ok" to "Caught: %s! (+%d Dr.)",
        "toast_fury_ready" to "⚡ %s!",
        "toast_json_exported" to "JSON save exported",
        "toast_json_invalid" to "Invalid JSON",
        "toast_meal_buff" to "🍽️ Feast buff active (%ds)",
        "toast_missing_mats" to "Missing drachmas or materials",
        "toast_mount_on" to "Mount: %s",
        "toast_no_braziers" to "No healing braziers. Forge more!",
        "toast_no_traps" to "No spike traps. Forge more!",
        "toast_quest_accepted" to "New quest: %s",
        "toast_respec_done" to "Talents reset (+%d pts)",
        "toast_returning" to "Returning to %s...",
        "toast_sanctuary_up" to "✦ Sanctuary upgraded!",
        "toast_shrine_bound" to "Sanctuary bound as hearth",
        "toast_stele_found" to "Stele discovered: +35 XP · +15 Rep.",
        "toast_trap_placed" to "Spike trap armed",
        "toast_trophy_unlocked" to "🏆 Trophy unlocked: %s",
        "toast_unequip_first" to "Unequip this item first",
        "toast_unlock_mount_hint" to "Unlock a mount via crafting or reputation",
        "abbr_atk" to "ATK",
        "abbr_def" to "DEF",
        "abbr_crit" to "CRIT",
        "stat_str_short" to "STR",
        "stat_vit_short" to "VIT",
        "stat_agi_short" to "AGI",
        "stat_wis_short" to "WIS",
        "durability_lbl" to "Durability",
        "scroll_more_hint" to "Scroll for more",
        "preview_live_lbl" to "Live preview",
    )

    private val missingKeysLogged = mutableSetOf<String>()

    fun missingKeyCount(): Int = missingKeysLogged.size

    fun t(lang: GameLanguage, key: String, vararg args: Any): String {
        val primary = if (lang == GameLanguage.EN) EN_MAP[key] else ES_MAP[key]
        if (primary == null) {
            val tag = "${lang.code}:$key"
            if (missingKeysLogged.add(tag)) {
                runCatching { android.util.Log.w("GameI18n", "Missing i18n key: $tag") }
            }
        }
        val template = primary
            ?: ES_MAP[key]
            ?: EN_MAP[key]
            ?: key
        return if (args.isEmpty()) template else runCatching { String.format(Locale.US, template, *args) }.getOrDefault(template)
    }

    fun rarityShape(r: Rarity): String = when (r) {
        Rarity.COMMON -> "●"
        Rarity.UNCOMMON -> "◆"
        Rarity.RARE -> "▲"
        Rarity.EPIC -> "★"
        Rarity.MYTHIC -> "✦"
    }

    fun rarityLabel(lang: GameLanguage, r: Rarity, colorblind: Boolean): String {
        val name = if (lang == GameLanguage.EN) when (r) {
            Rarity.COMMON -> "Common"
            Rarity.UNCOMMON -> "Uncommon"
            Rarity.RARE -> "Rare"
            Rarity.EPIC -> "Epic"
            Rarity.MYTHIC -> "Mythic"
        } else r.label
        return if (colorblind) "${rarityShape(r)} $name" else name
    }

    fun regionTitle(lang: GameLanguage, r: RegionId): String = if (lang == GameLanguage.ES) r.title else when (r) {
        RegionId.ARCADIA -> "Helos Valley"
        RegionId.SIRENS -> "Siren Coast"
        RegionId.LERNA -> "Lerna Marsh"
        RegionId.CRETE -> "Crete Labyrinth"
        RegionId.OLYMPUS -> "Mount Olympus"
        RegionId.TARTARUS -> "Tartarus"
        RegionId.ARENA -> "Champions Arena"
    }

    fun regionSubtitle(lang: GameLanguage, r: RegionId): String = if (lang == GameLanguage.ES) r.subtitle else when (r) {
        RegionId.ARCADIA -> "Golden meadows, central shrine and olive farms."
        RegionId.SIRENS -> "Turquoise shores, shipwrecks and haunting songs."
        RegionId.LERNA -> "Emerald mist, toxic pools and the venomous Hydra."
        RegionId.CRETE -> "Ancient stone corridors and the Minotaur."
        RegionId.OLYMPUS -> "Celestial pillars and the wrath of Typhon's Echo."
        RegionId.TARTARUS -> "Obsidian abyss, lava rivers and titanic shades."
        RegionId.ARENA -> "Wave duels against AI champions for Emblems."
    }

    fun heroClassName(lang: GameLanguage, c: HeroClass): String = if (lang == GameLanguage.ES) c.displayName else when (c) {
        HeroClass.HOPLITA -> "Hoplite"
        HeroClass.ORACULO -> "Oracle"
        HeroClass.HIJO_ARES -> "Son of Ares"
        HeroClass.CAZADOR -> "Hunter"
        HeroClass.ELEMENTALISTA -> "Elementalist"
    }

    fun heroClassRole(lang: GameLanguage, c: HeroClass): String = if (lang == GameLanguage.ES) c.roleLabel else when (c) {
        HeroClass.HOPLITA -> "Guardian"
        HeroClass.ORACULO -> "Mystic"
        HeroClass.HIJO_ARES -> "Melee DPS"
        HeroClass.CAZADOR -> "Ranged DPS"
        HeroClass.ELEMENTALISTA -> "Magic DPS"
    }

    fun heroClassTitle(lang: GameLanguage, c: HeroClass): String = if (lang == GameLanguage.ES) c.title else when (c) {
        HeroClass.HOPLITA -> "Shield of Sparta"
        HeroClass.ORACULO -> "Voice of Delphi"
        HeroClass.HIJO_ARES -> "Fury of Sparta"
        HeroClass.CAZADOR -> "Shadow of Artemis"
        HeroClass.ELEMENTALISTA -> "Storm of Olympus"
    }

    fun heroClassDesc(lang: GameLanguage, c: HeroClass): String = if (lang == GameLanguage.ES) c.description else when (c) {
        HeroClass.HOPLITA -> "Parries damage, interrupts casts and counters firmly solo."
        HeroClass.ORACULO -> "Heals itself, purifies curses and hurls solar lances."
        HeroClass.HIJO_ARES -> "Bleeds, fiery burns and brutal executions."
        HeroClass.CAZADOR -> "Poison volleys, high crits and lunar ranged traps."
        HeroClass.ELEMENTALISTA -> "Master of lightning, frost and ash with chain combos."
    }

    fun deityName(lang: GameLanguage, d: DeityPatron): String = if (lang == GameLanguage.ES) d.displayName else when (d) {
        DeityPatron.ATENEA -> "Athena"
        DeityPatron.ARES -> "Ares"
        DeityPatron.ZEUS -> "Zeus"
        DeityPatron.ARTEMISA -> "Artemis"
        DeityPatron.HADES -> "Hades"
        DeityPatron.APOLO -> "Apollo"
    }

    fun deityBonus(lang: GameLanguage, d: DeityPatron): String = if (lang == GameLanguage.ES) d.bonusLabel else when (d) {
        DeityPatron.ATENEA -> "+4 DEF · +20 HP"
        DeityPatron.ARES -> "+5 ATK · +3% Crit"
        DeityPatron.ZEUS -> "+25 MP · +3 ATK"
        DeityPatron.ARTEMISA -> "+10 Spd · +5% Crit"
        DeityPatron.HADES -> "+30 HP · +4% Crit"
        DeityPatron.APOLO -> "+20 HP · +20 MP"
    }

    fun buildLabel(lang: GameLanguage, b: GenderBuild): String = if (lang == GameLanguage.ES) b.label else when (b) {
        GenderBuild.CLASICO -> "Athletic"
        GenderBuild.AMAZONA -> "Agile"
        GenderBuild.TITANICO -> "Sturdy"
    }

    fun timeOfDayLabel(lang: GameLanguage, t: TimeOfDay): String = if (lang == GameLanguage.ES) t.label else when (t) {
        TimeOfDay.DAWN -> "Dawn"
        TimeOfDay.NOON -> "Noon"
        TimeOfDay.DUSK -> "Dusk"
        TimeOfDay.NIGHT -> "Night"
        TimeOfDay.ECLIPSE -> "Eclipse"
    }

    fun weatherLabel(lang: GameLanguage, w: WeatherType): String = if (lang == GameLanguage.ES) w.label else when (w) {
        WeatherType.CLEAR -> "Clear"
        WeatherType.RAIN -> "Rain"
        WeatherType.STORM -> "Storm"
        WeatherType.MIST -> "Mist"
        WeatherType.ASH -> "Ash"
    }

    fun slotLabel(lang: GameLanguage, s: EquipSlot): String = if (lang == GameLanguage.ES) s.label else when (s) {
        EquipSlot.HELM -> "Helm"
        EquipSlot.SHOULDERS -> "Shoulders"
        EquipSlot.ARMOR -> "Armor"
        EquipSlot.CAPE -> "Cape"
        EquipSlot.WEAPON -> "Weapon"
        EquipSlot.SHIELD -> "Shield"
        EquipSlot.AMULET -> "Amulet"
    }

    fun mountName(lang: GameLanguage, m: MountType): String = if (lang == GameLanguage.ES) m.displayName else when (m) {
        MountType.NONE -> "On foot"
        MountType.WARHORSE -> "Ares Warhorse"
        MountType.CHARIOT -> "Bronze Chariot"
        MountType.PEGASUS -> "Pegasus"
    }

    fun mountDesc(lang: GameLanguage, m: MountType): String = if (lang == GameLanguage.ES) m.description else when (m) {
        MountType.NONE -> "No mount."
        MountType.WARHORSE -> "Armored warhorse (+48% spd)."
        MountType.CHARIOT -> "Fast Spartan chariot (+62% spd)."
        MountType.PEGASUS -> "Celestial winged steed (+82% spd)."
    }

    fun factionName(lang: GameLanguage, f: FactionId): String = if (lang == GameLanguage.ES) f.displayName else when (f) {
        FactionId.SPARTA -> "Sparta"
        FactionId.ATHENS -> "Athens"
        FactionId.DELPHI -> "Delphi"
        FactionId.OLYMPUS_GUARD -> "Olympus Guard"
    }

    fun repTier(lang: GameLanguage, rep: Int): String = if (lang == GameLanguage.ES) GameCatalog.repTierLabel(rep) else when {
        rep >= 100 -> "Exalted"
        rep >= 60 -> "Revered"
        rep >= 25 -> "Honored"
        else -> "Neutral"
    }

    fun professionName(lang: GameLanguage, p: ProfessionType): String = if (lang == GameLanguage.ES) p.displayName else when (p) {
        ProfessionType.MINING -> "Mining"
        ProfessionType.HERBALISM -> "Herbalism"
        ProfessionType.FISHING -> "Fishing"
        ProfessionType.COOKING -> "Cooking"
        ProfessionType.BLACKSMITHING -> "Blacksmithing"
        ProfessionType.ALCHEMY -> "Alchemy"
        ProfessionType.ENCHANTING -> "Enchanting"
    }

    fun enemyName(lang: GameLanguage, e: EnemyKind): String = if (lang == GameLanguage.ES) e.displayName else when (e) {
        EnemyKind.BOAR -> "Wild Boar"
        EnemyKind.SATYR -> "Olive Satyr"
        EnemyKind.SKELETON_HOPLITE -> "Skeleton Hoplite"
        EnemyKind.CENTAUR -> "Centaur Archer"
        EnemyKind.BOSS_BOAR -> "Erymanthian Boar"
        EnemyKind.HARPY -> "Wandering Harpy"
        EnemyKind.SIREN -> "Coral Siren"
        EnemyKind.TRITON -> "Tide Triton"
        EnemyKind.CRAB_GIANT -> "Titan Crab"
        EnemyKind.BOSS_SCYLLA -> "Echo of Scylla"
        EnemyKind.WOLF -> "Mist Wolf"
        EnemyKind.MEDUSA -> "Gorgon Medusa"
        EnemyKind.PYTHON -> "Lerna Python"
        EnemyKind.DRYAD -> "Venom Dryad"
        EnemyKind.BOSS_HYDRA -> "Hydra of Lerna"
        EnemyKind.AUTOMATON -> "Bronze Automaton"
        EnemyKind.DARK_HOPLITE -> "Dark Hoplite"
        EnemyKind.CYCLOPS -> "Forge Cyclops"
        EnemyKind.BOSS_MINOTAUR -> "Minotaur of Crete"
        EnemyKind.CHIMERA -> "Winged Chimera"
        EnemyKind.TITAN -> "Storm Titan"
        EnemyKind.BOSS_TYPHON -> "Echo of Typhon"
        EnemyKind.CERBERUS -> "Cerberus"
        EnemyKind.SHADE -> "Tartarus Shade"
        EnemyKind.BOSS_CHRONOS -> "Shadow of Chronos"
        EnemyKind.CHAMPION_AI -> "Rival Champion"
    }

    fun enemyWeakness(lang: GameLanguage, e: EnemyKind): String = if (lang == GameLanguage.ES) e.weakness else when (e) {
        EnemyKind.BOAR -> "Side dodge"
        EnemyKind.SATYR -> "Parry / counter"
        EnemyKind.SKELETON_HOPLITE -> "Heavy strikes"
        EnemyKind.CENTAUR -> "Parry arrows"
        EnemyKind.BOSS_BOAR -> "Dodge & stagger"
        EnemyKind.HARPY -> "Projectiles"
        EnemyKind.SIREN -> "Interrupt song"
        EnemyKind.TRITON -> "Lightning chain"
        EnemyKind.CRAB_GIANT -> "Lightning chain"
        EnemyKind.BOSS_SCYLLA -> "Interrupt whirlpool"
        EnemyKind.WOLF -> "Shield & combo"
        EnemyKind.MEDUSA -> "Parry gaze"
        EnemyKind.PYTHON -> "Fire blast"
        EnemyKind.DRYAD -> "Fire on poison"
        EnemyKind.BOSS_HYDRA -> "Fire vs. poison"
        EnemyKind.AUTOMATON -> "Lightning & crits"
        EnemyKind.DARK_HOPLITE -> "Stagger break"
        EnemyKind.CYCLOPS -> "Perfect dodge"
        EnemyKind.BOSS_MINOTAUR -> "Wall crash stun"
        EnemyKind.CHIMERA -> "Frost & dodge"
        EnemyKind.TITAN -> "Interrupt storm"
        EnemyKind.BOSS_TYPHON -> "Aegis & parry"
        EnemyKind.CERBERUS -> "Dodge leaps"
        EnemyKind.SHADE -> "Solar light"
        EnemyKind.BOSS_CHRONOS -> "Parry & potions"
        EnemyKind.CHAMPION_AI -> "Perfect dodge"
    }

    fun enemyLore(lang: GameLanguage, e: EnemyKind): String = if (lang == GameLanguage.ES) e.loreNote else when (e) {
        EnemyKind.BOAR -> "Fierce beast guarding the meadows of Helos."
        EnemyKind.SATYR -> "Agile goat-warrior leaping from the olive groves."
        EnemyKind.SKELETON_HOPLITE -> "Cursed remains of ancient Spartan phalanxes."
        EnemyKind.CENTAUR -> "Kites while firing bronze arrows — reflect them with Parry!"
        EnemyKind.BOSS_BOAR -> "Guards the first relic in Helos."
        EnemyKind.HARPY -> "Circles the coast and telegraphs dives with its shadow."
        EnemyKind.SIREN -> "Sonic wave slows and pushes the hero back."
        EnemyKind.TRITON -> "Scaled defender wielding a coral trident."
        EnemyKind.CRAB_GIANT -> "Salt-hardened shell weak to chain lightning."
        EnemyKind.BOSS_SCYLLA -> "Terror of the Siren Coast."
        EnemyKind.WOLF -> "Hunts silently through the Lerna mist."
        EnemyKind.MEDUSA -> "Fires a petrifying cone — time a Parry to reflect!"
        EnemyKind.PYTHON -> "Colossal serpent lurking in toxic mud."
        EnemyKind.DRYAD -> "Conjures toxic spores across the swamp."
        EnemyKind.BOSS_HYDRA -> "Multi-phase beast spitting poison pools. Ignite them with Fire!"
        EnemyKind.AUTOMATON -> "Talos guardian forged in the workshops of Crete."
        EnemyKind.DARK_HOPLITE -> "Spectral soldier patrolling Daedalus' corridors."
        EnemyKind.CYCLOPS -> "One-eyed colossus unleashing seismic slams."
        EnemyKind.BOSS_MINOTAUR -> "Labyrinth boss. Bait its charge into a wall to stun it!"
        EnemyKind.CHIMERA -> "Lion, goat and serpent soaring above marble pillars."
        EnemyKind.TITAN -> "Ethereal warrior channeling celestial lightning."
        EnemyKind.BOSS_TYPHON -> "Primordial storm shadow over Mount Olympus."
        EnemyKind.CERBERUS -> "Three-headed hound guarding the lava rivers."
        EnemyKind.SHADE -> "Echo of ancient heroes lost to the abyss."
        EnemyKind.BOSS_CHRONOS -> "Lord of the Tartarus abyss."
        EnemyKind.CHAMPION_AI -> "Legendary duelist of the Champions Arena."
    }

    fun itemName(lang: GameLanguage, def: ItemDef): String = if (lang == GameLanguage.ES) def.name else when (def.id) {
        "h_casco_cuero" -> "Traveler Diadem"
        "h_yelmo_esparta" -> "Corinthian Helm"
        "h_corona_lunar" -> "Artemis Tiara"
        "h_corona_olimpo" -> "Celestial Diadem"
        "sh_hombrera_bronce" -> "Bronze Pauldrons"
        "sh_hombrera_esparta" -> "Ares Shoulderguards"
        "sh_hombrera_olimpo" -> "Thunder Pauldrons"
        "c_capa_lino" -> "Helos Mantle"
        "c_capa_sirena" -> "Tide Cape"
        "c_capa_lunar" -> "Huntress Veil"
        "c_capa_cronos" -> "Chronos Mantle"
        "a_quiton_blanco" -> "White Chiton of Helos"
        "a_tunica_delfos" -> "Delphi White Tunic"
        "a_toga_oraculo" -> "Oracle Ivory Toga"
        "a_atenea_blanca" -> "Athena White & Gold Armor"
        "a_tunica_lino" -> "Linen Tunic"
        "a_coraza_bronce" -> "Hoplite Cuirass"
        "a_manto_cazador" -> "Hydra Scale Mail"
        "a_armadura_titan" -> "Solar Cuirass"
        "w_xifos" -> "Bronze Xiphos"
        "w_baculo" -> "Astral Staff"
        "w_arco" -> "Yew Bow"
        "w_hoja_mares" -> "Coral Saber"
        "w_lanza_arcadia" -> "Arcadia Spear"
        "w_filo_lunar" -> "Artemis Blade"
        "w_martillo_hefesto" -> "Forge Mace"
        "w_rayo_olimpo" -> "Aegis Thunderbolt"
        "s_escudo_madera" -> "Olive Shield"
        "s_aspis_bronce" -> "Bronze Aspis"
        "s_egida_dorada" -> "Golden Aegis"
        "m_ojo_helos" -> "Helos Talisman"
        "m_pluma_viento" -> "Harpy Pendant"
        "m_nucleo_fuego" -> "Tartarus Amulet"
        "m_sello_olimpo" -> "Seal of Olympus"
        else -> def.name
    }

    fun materialName(lang: GameLanguage, id: String): String {
        val es = GameCatalog.MATERIAL_MAP[id]?.name ?: id
        if (lang == GameLanguage.ES) return es
        return when (id) {
            "bronce" -> "Bronze"
            "obsidiana" -> "Obsidian"
            "olivo" -> "Olive Wood"
            "cuero" -> "Leather"
            "hierba" -> "Sacred Herb"
            "pluma" -> "Harpy Feather"
            "lunar" -> "Lunar Flower"
            "escama" -> "Hydra Scale"
            "igneo" -> "Ignis Core"
            "icor" -> "Golden Ichor"
            "polvo" -> "Arcane Dust"
            "pez" -> "Golden Fish"
            "anguila" -> "Aegean Eel"
            "carpa_mitica" -> "Triton Carp"
            else -> es
        }
    }

    fun skillNodeName(lang: GameLanguage, node: SkillNodeDef): String = if (lang == GameLanguage.ES) node.name else when (node.id) {
        "ares_1" -> "Keen Edge"
        "ares_2" -> "Combo Fury"
        "ares_3" -> "Spartan Wrath"
        "atenea_1" -> "Firm Heart"
        "atenea_2" -> "Bronze Wall"
        "atenea_3" -> "Sacred Reflex"
        "zeus_1" -> "Astral Well"
        "zeus_2" -> "Zephyr Step"
        "zeus_3" -> "Celestial Echo"
        else -> node.name
    }

    fun skillNodeBranch(lang: GameLanguage, branch: String): String = if (lang == GameLanguage.ES) branch else when {
        branch.contains("Ares") -> "Might of Ares"
        branch.contains("Atenea") -> "Aegis of Athena"
        else -> "Bolt of Zeus"
    }

    fun skillNodeDesc(lang: GameLanguage, node: SkillNodeDef): String = if (lang == GameLanguage.ES) node.description else when (node.id) {
        "ares_1" -> "+4 base ATK per rank."
        "ares_2" -> "+4% crit chance per rank."
        "ares_3" -> "+15% skill damage per rank."
        "atenea_1" -> "+26 max HP per rank."
        "atenea_2" -> "+4 base DEF per rank."
        "atenea_3" -> "Perfect Dodge heals +16 HP per rank."
        "zeus_1" -> "+20 max MP per rank."
        "zeus_2" -> "+9 move speed per rank."
        "zeus_3" -> "-12% cooldown & GCD per rank."
        else -> node.description
    }

    fun recipeName(lang: GameLanguage, r: RecipeDef): String = if (lang == GameLanguage.ES) r.name else when (r.id) {
        "r_pocion" -> "Ambrosia Potion x2"
        "r_pescado" -> "Golden Fish Feast"
        "r_guiso_anguila" -> "Aegean Eel Stew"
        "r_festin_triton" -> "Mythic Triton Feast"
        "r_antorcha" -> "Olive Torches x3"
        "r_brasero_cur" -> "Healing Brazier x2"
        "r_trampa_est" -> "Spike Trap x2"
        "r_encanto" -> "Ares Rune (Enchant Weapon)"
        else -> r.outputItemId?.let { GameCatalog.ITEM_MAP[it] }?.let { itemName(lang, it) } ?: r.name
    }

    fun recipeDesc(lang: GameLanguage, r: RecipeDef): String = if (lang == GameLanguage.ES) r.description else when (r.id) {
        "r_pocion" -> "Restores 55% HP and 35% MP."
        "r_pescado" -> "Crafts 2 warm travel potions."
        "r_guiso_anguila" -> "Haste & Regen buff for 60s."
        "r_festin_triton" -> "Great divine buff (ATK/DEF/Regen) 90s."
        "r_antorcha" -> "Lights nights and temples."
        "r_brasero_cur" -> "Deploys a slow healing aura."
        "r_trampa_est" -> "Damages, slows, and staggers foes."
        "r_encanto" -> "Adds +5 ATK & +3 DEF to equipped weapon."
        else -> r.description.replace("ATQ", "ATK").replace("Crít", "Crit").replace("Blanca y azul", "White & blue").replace("Blanca sagrada", "Sacred white").replace("Mítica blanca y oro", "Mythic white & gold").replace("Épico", "Epic").replace("Raro", "Rare")
    }

    fun questTitle(lang: GameLanguage, q: QuestDef): String = if (lang == GameLanguage.ES) q.title else when (q.id) {
        "m_helos_talk" -> "Call of the Aegis"
        "m_helos_relic" -> "The Erymanthian Boar"
        "m_sirens_relic" -> "Song of the Tides"
        "m_lerna_relic" -> "Venom in the Marsh"
        "m_crete_relic" -> "Heart of the Labyrinth"
        "m_olympus_relic" -> "Throne of Thunder"
        "m_tartarus_relic" -> "End of Time"
        "s_helos_satyrs" -> "Olive Grove Satyrs"
        "s_helos_amphoras" -> "Clay Relics"
        "s_helos_chest" -> "Valley Spoils"
        "s_sirens_tritons" -> "Coral Guardians"
        "s_sirens_stele" -> "Aegean Chronicles"
        "s_lerna_medusas" -> "Gaze of Stone"
        "s_lerna_harvest" -> "Lunar Essence"
        "s_crete_talos" -> "Bronze of Talos"
        "s_crete_stele" -> "Secrets of Daedalus"
        "s_olympus_chimeras" -> "Winged Fury"
        "s_olympus_stele" -> "Pact of Thunder"
        "s_tartarus_hounds" -> "Abyssal Hounds"
        "s_tartarus_stele" -> "Echoes of Chronos"
        else -> q.title
    }

    fun questDesc(lang: GameLanguage, q: QuestDef): String = if (lang == GameLanguage.ES) q.description else when (q.id) {
        "m_helos_talk" -> "Speak with Casandra at the Helos shrine to begin your odyssey."
        "m_helos_relic" -> "Defeat the Erymanthian Boar and claim Helos' relic."
        "m_sirens_relic" -> "Overcome Scylla's Echo and claim the Siren Coast relic."
        "m_lerna_relic" -> "Defeat the Hydra of Lerna and purify the marsh relic."
        "m_crete_relic" -> "Conquer the Minotaur of Crete and take the labyrinth relic."
        "m_olympus_relic" -> "Interrupt Typhon's Echo and claim the sky relic."
        "m_tartarus_relic" -> "Seal the Shadow of Chronos in the Tartarus abyss."
        "s_helos_satyrs" -> "Drive back the satyrs troubling the roads of Helos."
        "s_helos_amphoras" -> "Break ancient amphoras in Helos for bronze and herbs."
        "s_helos_chest" -> "Open a hidden chest in Helos Valley."
        "s_sirens_tritons" -> "Defeat 3 coastal foes (Sirens, Harpies, or Tritons)."
        "s_sirens_stele" -> "Read the lore stele along the coastal marble road."
        "s_lerna_medusas" -> "Slay 2 Gorgons/Medusas in the marshes of Lerna."
        "s_lerna_harvest" -> "Harvest ore veins or Lunar Flowers in Lerna Marsh."
        "s_crete_talos" -> "Destroy 2 Bronze Automatons inside the labyrinth."
        "s_crete_stele" -> "Inspect the engraved stele in Crete."
        "s_olympus_chimeras" -> "Purify 3 celestial beasts on Mount Olympus."
        "s_olympus_stele" -> "Read Athena's stele in the Olympus plaza."
        "s_tartarus_hounds" -> "Defeat 3 guardians in Tartarus."
        "s_tartarus_stele" -> "Read the abyss stele by the lava river."
        else -> q.description
    }

    fun harvestLabel(lang: GameLanguage, k: HarvestKind): String = if (lang == GameLanguage.ES) k.label else when (k) {
        HarvestKind.ORE_BRONZE -> "Bronze Vein"
        HarvestKind.ORE_OBSIDIAN -> "Obsidian Vein"
        HarvestKind.HERB_SACRED -> "Sacred Herb"
        HarvestKind.HERB_LUNAR -> "Lunar Flower"
    }

    fun npcRole(lang: GameLanguage, npc: WorldNpc): String = if (lang == GameLanguage.ES) npc.role else when (npc.id) {
        "casandra" -> "Oracle of Helos"
        "doron" -> "Spartan Blacksmith"
        "guardia_h1" -> "Helos Guard"
        "odiseo_e" -> "Athenian Fleet"
        "lira" -> "Delphi Seer"
        "ariadna" -> "Guide of Crete"
        "atenea_eco" -> "Olympus Aspect"
        "caronte" -> "Abyss Ferryman"
        "heraldo" -> "Arena Master"
        else -> npc.role
    }

    fun npcGreeting(lang: GameLanguage, npc: WorldNpc): String = if (lang == GameLanguage.ES) npc.greeting else when (npc.id) {
        "casandra" -> "The Aegis shattered into six relics. Defeat the Erymanthian Boar to the northeast, bind your Hearthstone, and reclaim Olympus solo."
        "doron" -> "I repair gear, sell potions, and forge white tunics and Spartan steel if you bring materials."
        "guardia_h1" -> "I watch the crossroads. Satyrs and centaurs have grown bold near the olive grove."
        "odiseo_e" -> "Interrupt the Sirens' song with your Kick (4/KCK) before they slow and push you back."
        "lira" -> "Beware the emerald mist of Lerna. Fire ignites the Hydra's toxic puddles!"
        "ariadna" -> "Lure the Minotaur into walls to stun him, and claim Hephaestus' Mace."
        "atenea_eco" -> "Parry lightning bolts and break Typhon's posture to restore the throne of thunder."
        "caronte" -> "Only courage crosses the obsidian abyss. Face Chronos or descend further in Tartarus."
        else -> npc.greeting
    }

    fun trophyName(lang: GameLanguage, t: BossTrophy): String = if (lang == GameLanguage.ES) when (t) {
        BossTrophy.BOAR_TUSK -> "Colmillo de Jabalí"
        BossTrophy.SCYLLA_SHELL -> "Concha de Escila"
        BossTrophy.HYDRA_FANG -> "Colmillo de Hidra"
        BossTrophy.MINOTAUR_HORN -> "Cuernos de Minotauro"
        BossTrophy.CYCLOPS_EYE -> "Ojo de Cíclope"
        BossTrophy.TYPHON_PLUME -> "Pluma de Tifón"
        BossTrophy.CHRONOS_HOURGLASS -> "Reloj de Cronos"
    } else when (t) {
        BossTrophy.BOAR_TUSK -> "Boar Tusk"
        BossTrophy.SCYLLA_SHELL -> "Scylla Shell"
        BossTrophy.HYDRA_FANG -> "Hydra Fang"
        BossTrophy.MINOTAUR_HORN -> "Minotaur Horns"
        BossTrophy.CYCLOPS_EYE -> "Cyclops Eye"
        BossTrophy.TYPHON_PLUME -> "Typhon Plume"
        BossTrophy.CHRONOS_HOURGLASS -> "Chronos Hourglass"
    }

    fun weaponStyleName(lang: GameLanguage, s: WeaponStyle): String = if (lang == GameLanguage.ES) when (s) {
        WeaponStyle.SWORD_SHIELD -> "Espada y Escudo"
        WeaponStyle.SPEAR -> "Lanza Larga"
        WeaponStyle.DUAL_AXE -> "Hacha Pesada"
        WeaponStyle.BOW -> "Arco Largo"
        WeaponStyle.STAFF -> "Báculo Arcano"
    } else when (s) {
        WeaponStyle.SWORD_SHIELD -> "Sword & Shield"
        WeaponStyle.SPEAR -> "Long Spear"
        WeaponStyle.DUAL_AXE -> "Heavy Axe"
        WeaponStyle.BOW -> "Longbow"
        WeaponStyle.STAFF -> "Arcane Staff"
    }

    fun deityUltName(lang: GameLanguage, d: DeityPatron): String = if (lang == GameLanguage.ES) when (d) {
        DeityPatron.ZEUS -> "Lluvia de Rayos"
        DeityPatron.ATENEA -> "Égida Solar"
        DeityPatron.APOLO -> "Égida Solar"
        DeityPatron.ARES -> "Torbellino de Ares"
        DeityPatron.ARTEMISA -> "Salva Lunar"
        DeityPatron.HADES -> "Vórtice del Abismo"
    } else when (d) {
        DeityPatron.ZEUS -> "Rain of Bolts"
        DeityPatron.ATENEA -> "Solar Aegis"
        DeityPatron.APOLO -> "Solar Aegis"
        DeityPatron.ARES -> "Whirlwind of Ares"
        DeityPatron.ARTEMISA -> "Silver Barrage"
        DeityPatron.HADES -> "Abyssal Drain"
    }

    fun castLabel(lang: GameLanguage, raw: String): String = if (lang == GameLanguage.ES) raw else when (raw) {
        "Carga del Laberinto" -> "Labyrinth Charge"
        "Embestida" -> "Charge"
        "Mirada Petrificante" -> "Petrifying Gaze"
        "Canto Hipnótico" -> "Hypnotic Song"
        "Golpe Sísmico" -> "Seismic Slam"
        "Aliento Tóxico" -> "Toxic Breath"
        "Picado" -> "Dive Swoop"
        "Disparo" -> "Shot"
        "Ataque" -> "Strike"
        else -> raw
    }

    fun achievementTitle(lang: GameLanguage, a: AchievementDef): String = if (lang == GameLanguage.ES) a.title else when (a.id) {
        "ach_first_blood" -> "First Blood"
        "ach_first_relic" -> "Aegis Guardian"
        "ach_explorer" -> "Hellenic Cartographer"
        "ach_interrupt" -> "Mind of Athena"
        "ach_crafter" -> "Master of the Forge"
        "ach_mount" -> "Mythic Rider"
        "ach_arena" -> "Arena Champion"
        "ach_legend" -> "Savior of Olympus"
        else -> a.title
    }

    fun achievementDesc(lang: GameLanguage, a: AchievementDef): String = if (lang == GameLanguage.ES) a.description else when (a.id) {
        "ach_first_blood" -> "Defeat your first enemy."
        "ach_first_relic" -> "Claim your first Relic."
        "ach_explorer" -> "Explore and open 3 chests."
        "ach_interrupt" -> "Interrupt an enemy cast."
        "ach_crafter" -> "Forge or enchant an item."
        "ach_mount" -> "Unlock your first mount."
        "ach_arena" -> "Clear Arena wave 1."
        "ach_legend" -> "Gather all 6 Relics."
        else -> a.description
    }

    fun loreTitle(lang: GameLanguage, ch: LoreChapterDef): String = if (lang == GameLanguage.ES) ch.title else when (ch.id) {
        "lore_1" -> "I. Shattering of the Aegis"
        "lore_2" -> "II. Song of the Tides"
        "lore_3" -> "III. Venom in Lerna"
        "lore_4" -> "IV. Echoes of the Labyrinth"
        "lore_5" -> "V. Throne of Thunder"
        "lore_6" -> "VI. End of Time"
        else -> ch.title
    }

    fun loreBody(lang: GameLanguage, ch: LoreChapterDef): String = if (lang == GameLanguage.ES) ch.body else when (ch.id) {
        "lore_1" -> "When the Shadow of Chronos shook Tartarus, the Aegis shattered into six relics. Casandra and Sparta seek a lone champion to reclaim them."
        "lore_2" -> "With the Erymanthian Boar fallen, Athens' ships returned to the Siren Coast, where Scylla watches the turquoise tides."
        "lore_3" -> "Beneath the emerald mist, the Hydra rises amid Delphi's ruins. Only fire and resolve can cleanse its nest."
        "lore_4" -> "Crete's stone halls conceal bronze automatons and the roar of the Minotaur. Steel and courage unlock Olympus."
        "lore_5" -> "Atop floating marble and eternal storms, Typhon's Echo defies Zeus. Defeating it tears open the abyss to Tartarus."
        "lore_6" -> "In the obsidian heart waits the Shadow of Chronos. Restoring all six relics etches your name in Olympus forever."
        else -> ch.body
    }

    fun boonName(lang: GameLanguage, id: TartarusBoonId): String = if (lang == GameLanguage.ES) when (id) {
        TartarusBoonId.ZEUS_CHAIN -> "Rayo Encadenado"
        TartarusBoonId.ARES_FURY -> "Sangre de Ares"
        TartarusBoonId.ATHENA_AEGIS -> "Manto de Atenea"
        TartarusBoonId.ARTEMIS_CRIT -> "Ojo de Artemisa"
        TartarusBoonId.HEPHAESTUS_BLAST -> "Forja Sísmica"
        TartarusBoonId.APOLLO_REGEN -> "Luz de Apolo"
        TartarusBoonId.HERMES_SWIFT -> "Viento de Hermes"
        TartarusBoonId.HADES_LEECH -> "Sifón de Hades"
        TartarusBoonId.POSEIDON_SURGE -> "Furia de Marea"
    } else when (id) {
        TartarusBoonId.ZEUS_CHAIN -> "Chain Lightning"
        TartarusBoonId.ARES_FURY -> "Blood of Ares"
        TartarusBoonId.ATHENA_AEGIS -> "Athena's Mantle"
        TartarusBoonId.ARTEMIS_CRIT -> "Eye of Artemis"
        TartarusBoonId.HEPHAESTUS_BLAST -> "Seismic Forge"
        TartarusBoonId.APOLLO_REGEN -> "Apollo's Light"
        TartarusBoonId.HERMES_SWIFT -> "Hermes' Wind"
        TartarusBoonId.HADES_LEECH -> "Hades Siphon"
        TartarusBoonId.POSEIDON_SURGE -> "Tidal Surge"
    }

    fun boonDesc(lang: GameLanguage, id: TartarusBoonId): String = if (lang == GameLanguage.ES) when (id) {
        TartarusBoonId.ZEUS_CHAIN -> "Tus ataques disparan chispas eléctricas (+25% daño)."
        TartarusBoonId.ARES_FURY -> "+22% daño total en este descenso."
        TartarusBoonId.ATHENA_AEGIS -> "+25% DEF y postura más fuerte al hacer Parry."
        TartarusBoonId.ARTEMIS_CRIT -> "+15% probabilidad de crítico."
        TartarusBoonId.HEPHAESTUS_BLAST -> "Rompes la postura enemiga un 45% más rápido."
        TartarusBoonId.APOLLO_REGEN -> "Regenera HP continuamente en combate."
        TartarusBoonId.HERMES_SWIFT -> "+20% velocidad y enfriamientos más cortos."
        TartarusBoonId.HADES_LEECH -> "Cada golpe recupera 8% del daño en HP."
        TartarusBoonId.POSEIDON_SURGE -> "Cura +40 HP al limpiar cada cámara y +20% MP."
    } else when (id) {
        TartarusBoonId.ZEUS_CHAIN -> "Attacks spark chain lightning (+25% dmg)."
        TartarusBoonId.ARES_FURY -> "+22% total damage during this descent."
        TartarusBoonId.ATHENA_AEGIS -> "+25% DEF and stronger Parry stagger."
        TartarusBoonId.ARTEMIS_CRIT -> "+15% critical hit chance."
        TartarusBoonId.HEPHAESTUS_BLAST -> "Break enemy stagger 45% faster."
        TartarusBoonId.APOLLO_REGEN -> "Continuously regenerates HP in combat."
        TartarusBoonId.HERMES_SWIFT -> "+20% speed and shorter cooldowns."
        TartarusBoonId.HADES_LEECH -> "Each strike restores 8% of damage as HP."
        TartarusBoonId.POSEIDON_SURGE -> "Heal +40 HP per room clear & +20% MP."
    }
}
