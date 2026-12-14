package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PlayerColors

enum class Language(val code: String, val nativeLabel: String) {
    AR("ar", "العربية"),
    FR("fr", "Français"),
    EN("en", "English")
}

enum class GameId(
    val id: String,
    val arenaTheme: String,
    val durationSec: Int,
    val accentHex: Long
) {
    CHAOS_FOOTBALL("chaos_football", "Stade 5 Juillet", 60, 0xFF00B85C),
    STICKMAN_CHAOS("stickman_chaos", "Casbah Rooftops", 45, 0xFFFF2E55),
    DZ_CRAZY_RACE("dz_crazy_race", "Oran Corniche", 50, 0xFFFFB703),
    TANK_BATTLE_DZ("tank_battle_dz", "Constantine Bridges", 50, 0xFF0096C7),
    MAHJAB_WARS("mahjab_wars", "Algerian Kitchen", 40, 0xFFFB5607),
    CHICKEN_CHAOS("chicken_chaos", "Kabylie Farm", 40, 0xFFFFD166),
    PUSH_ALL("push_all", "Maqam Echahid Sky", 45, 0xFF7B2CBF),
    ZOMBIE_SURVIVAL("zombie_survival", "Bab El Oued Night", 45, 0xFF2EC4B6),
    CHAABI_DANCE_BATTLE("chaabi_dance", "Algiers Festival", 40, 0xFFE63946),
    COOKING_BATTLE_DZ("cooking_battle", "Chef Casbah", 45, 0xFFF77F00)
}

enum class ShopCategory {
    OUTFIT,
    HAT,
    GLASSES,
    DANCE,
    CHARACTER
}

data class CharacterDef(
    val id: String,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val city: String,
    val skinColor: Color,
    val hairColor: Color,
    val hairStyle: Int, // 0..6
    val defaultOutfitId: String,
    val defaultHatId: String,
    val defaultGlassesId: String,
    val unlockPrice: Int = 0 // 0 = unlocked by default
) {
    fun localizedName(lang: Language): String = when (lang) {
        Language.AR -> nameAr
        Language.FR -> nameFr
        Language.EN -> nameEn
    }
}

data class ShopItem(
    val id: String,
    val category: ShopCategory,
    val nameAr: String,
    val nameFr: String,
    val nameEn: String,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color = Color.White,
    val styleCode: Int = 0
) {
    fun localizedName(lang: Language): String = when (lang) {
        Language.AR -> nameAr
        Language.FR -> nameFr
        Language.EN -> nameEn
    }
}

data class SoundMemeDef(
    val id: String,
    val phraseDarija: String,
    val phraseLatin: String,
    val meaningEn: String,
    val pitchHz: Float,
    val patternType: Int,
    val accentColor: Color
)

data class PlayerSetup(
    val index: Int,
    val name: String,
    val isHuman: Boolean,
    val characterId: String,
    val outfitId: String,
    val hatId: String,
    val glassesId: String,
    val danceId: String,
    val footballTeam: Int = if (index % 2 == 0) 0 else 1 // 0 = Blaugrana, 1 = Blancos
) {
    val color: Color get() = PlayerColors[index.coerceIn(0, 3)]
}

enum class FootballTeam(val title: String, val shortCode: String) {
    BLAUGRANA("FC Blaugrana", "FCB"),
    BLANCOS("Real Blancos", "RMA")
}

data class PlayerMatchScore(
    val playerIndex: Int,
    val score: Int,
    val rank: Int,
    val coinsEarned: Int
)

data class DailyChallenge(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val titleEn: String,
    val targetGameId: GameId?,
    val targetCount: Int,
    val rewardCoins: Int
)

data class TournamentState(
    val roundIndex: Int = 0,
    val totalRounds: Int = 3,
    val games: List<GameId> = emptyList(),
    val cumulativePoints: List<Int> = listOf(0, 0, 0, 0),
    val isFinished: Boolean = false
)

object ChaosCatalog {
    val characters: List<CharacterDef> = listOf(
        CharacterDef("khadra_fan", "محب الخضرة", "Fan El Khadra", "El Khadra Fan", "Algiers", Color(0xFFF1C27D), Color(0xFF1F1B18), 1, "outfit_dz_jersey", "hat_chachia", "glass_none", 0),
        CharacterDef("casbah_kid", "ولد القصبة", "Gars de la Casbah", "Casbah Kid", "Casbah", Color(0xFFE0AC69), Color(0xFF2B2118), 2, "outfit_street_hoodie", "hat_cap_dz", "glass_red_shades", 0),
        CharacterDef("oran_cool", "وهراني ستيل", "Oranais Cool", "Oran Cool", "Oran", Color(0xFFF3C68F), Color(0xFF3E2723), 3, "outfit_blouza", "hat_none", "glass_gold_visor", 0),
        CharacterDef("sahara_nomad", "فارس الصحراء", "Nomade Sahara", "Sahara Nomad", "Tamanrasset", Color(0xFFC68642), Color(0xFF1A1412), 0, "outfit_burnous", "hat_turban", "glass_none", 0),
        CharacterDef("foot_dz", "هداف الجزائر", "Buteur DZ", "DZ Striker", "Sétif", Color(0xFFE5B887), Color(0xFF212121), 1, "outfit_sport_pro", "hat_none", "glass_none", 0),
        CharacterDef("cafe_owner", "مول القهوة", "Garçon de Café", "Café Boss", "Annaba", Color(0xFFD99B66), Color(0xFF4E342E), 4, "outfit_cafe_apron", "hat_fez", "glass_classic", 0),
        CharacterDef("mahajeb_chef", "شيف المحاجب", "Chef Mhadjeb", "Mahajeb Boss", "Blida", Color(0xFFF0C08B), Color(0xFF2E1E16), 5, "outfit_chef", "hat_chef", "glass_none", 0),
        CharacterDef("kabyle_hero", "بطل القبائل", "Héros Kabyle", "Kabyle Hero", "Tizi Ouzou", Color(0xFFF5CBA7), Color(0xFF33221A), 2, "outfit_kabyle", "hat_headband", "glass_none", 0),
        CharacterDef("trap_mc", "راب كينغ", "Trap King MC", "DZ Trap MC", "Algiers", Color(0xFFD69A64), Color(0xFF121212), 6, "outfit_trap_jacket", "hat_beanie", "glass_red_shades", 120),
        CharacterDef("constantine_run", "نجم الجسور", "Coureur Cirta", "Bridge Runner", "Constantine", Color(0xFFE4B480), Color(0xFF261C16), 1, "outfit_kachabia", "hat_none", "glass_none", 120),
        CharacterDef("rai_star", "نجم الراي", "Star du Raï", "Raï Superstar", "Sidi Bel Abbès", Color(0xFFF1C27D), Color(0xFF1C1C1C), 3, "outfit_karakou", "hat_none", "glass_star", 150),
        CharacterDef("chaabi_maestro", "مايسترو الشعبي", "Maestro Chaabi", "Chaabi Maestro", "Algiers", Color(0xFFE0AC69), Color(0xFF5D4037), 4, "outfit_burnous", "hat_chachia", "glass_classic", 150),
        CharacterDef("skater_bab", "سكيت باب الواد", "Skater Bab El Oued", "Street Skater", "Bab El Oued", Color(0xFFF3C68F), Color(0xFF3E2723), 6, "outfit_street_hoodie", "hat_cap_dz", "glass_gold_visor", 160),
        CharacterDef("mama_couscous", "لالة الكسكس", "Lalla Couscous", "Grandma Chef", "Tlemcen", Color(0xFFF0C08B), Color(0xFF4A3728), 5, "outfit_karakou", "hat_scarf", "glass_classic", 160),
        CharacterDef("tea_master", "معلم أتاي", "Maître du Thé", "Mint Tea Pro", "Ghardaïa", Color(0xFFC68642), Color(0xFF1A1412), 0, "outfit_kachabia", "hat_turban", "glass_none", 180),
        CharacterDef("goalie_hero", "حارس المرمى", "Gardien DZ", "Super Goalie", "Béjaïa", Color(0xFFE5B887), Color(0xFF212121), 1, "outfit_sport_pro", "hat_cap_dz", "glass_none", 180),
        CharacterDef("zellige_art", "فنان الزليج", "Artisan Zellige", "Zellige Artist", "Tlemcen", Color(0xFFD99B66), Color(0xFF2B2118), 2, "outfit_blouza", "hat_fez", "glass_none", 200),
        CharacterDef("bejaia_pirate", "بحار بجاية", "Marin Béjaïa", "Sea Captain", "Béjaïa", Color(0xFFE0AC69), Color(0xFF1F1B18), 3, "outfit_street_hoodie", "hat_headband", "glass_gold_visor", 220),
        CharacterDef("fennec_mascot", "ثعلب الصحراء", "Fennec DZ", "Desert Fennec", "Sahara", Color(0xFFF4A261), Color(0xFFE76F51), 6, "outfit_dz_jersey", "hat_crown", "glass_red_shades", 260),
        CharacterDef("atlas_lion", "أسد الأطلس", "Lion Atlas", "Atlas Lion", "Batna", Color(0xFFE9C46A), Color(0xFF9E4710), 4, "outfit_burnous", "hat_crown", "glass_star", 300),
        CharacterDef("casbah_cat", "قط القصبة", "Chat Casbah", "Casbah Cat", "Casbah", Color(0xFFE2E8F0), Color(0xFF475569), 2, "outfit_trap_jacket", "hat_beanie", "glass_gold_visor", 280),
        CharacterDef("djurdjura_eagle", "نسر جرجرة", "Aigle Djurdjura", "Mountain Eagle", "Bouira", Color(0xFFD4A373), Color(0xFF283618), 1, "outfit_kabyle", "hat_headband", "glass_red_shades", 320)
    )

    val shopItems: List<ShopItem> = listOf(
        // OUTFITS
        ShopItem("outfit_dz_jersey", ShopCategory.OUTFIT, "قميص الخضر", "Maillot El Khadra", "DZ National Jersey", 0, Color(0xFF007A3D), Color(0xFFFFFFFF), 0),
        ShopItem("outfit_street_hoodie", ShopCategory.OUTFIT, "هودي الشارع", "Hoodie Street DZ", "Street Hoodie", 0, Color(0xFF1E293B), Color(0xFFD21034), 1),
        ShopItem("outfit_sport_pro", ShopCategory.OUTFIT, "طقم رياضي", "Survêtement Pro", "Pro Tracksuit", 0, Color(0xFF0096C7), Color(0xFFFFB703), 2),
        ShopItem("outfit_burnous", ShopCategory.OUTFIT, "البرنوس الجزائري", "Burnous Royal", "Algerian Burnous", 100, Color(0xFFF8F4EC), Color(0xFFD4AF37), 3),
        ShopItem("outfit_kachabia", ShopCategory.OUTFIT, "القشابية", "Kachabia Tradition", "Warm Kachabia", 110, Color(0xFF8D6E63), Color(0xFFEFEBE9), 4),
        ShopItem("outfit_karakou", ShopCategory.OUTFIT, "الكاراكو العاصمي", "Karakou Algérois", "Royal Karakou", 150, Color(0xFF6A0572), Color(0xFFFFD166), 5),
        ShopItem("outfit_kabyle", ShopCategory.OUTFIT, "الجبة القبائلية", "Robe Kabyle", "Kabyle Heritage", 140, Color(0xFFE63946), Color(0xFFFFBE0B), 6),
        ShopItem("outfit_blouza", ShopCategory.OUTFIT, "البلوزة الوهرانية", "Blouza Oranaise", "Oran Blouza", 140, Color(0xFF2EC4B6), Color(0xFFFFD166), 7),
        ShopItem("outfit_trap_jacket", ShopCategory.OUTFIT, "جاكيت الراب", "Veste Trap DZ", "Trap King Jacket", 180, Color(0xFF111827), Color(0xFF00E676), 8),
        ShopItem("outfit_cafe_apron", ShopCategory.OUTFIT, "مئزر القهوجي", "Tablier Café", "Café Boss Apron", 80, Color(0xFF3E2723), Color(0xFFFFFFFF), 9),
        ShopItem("outfit_chef", ShopCategory.OUTFIT, "بدلة الشيف", "Tenue Chef DZ", "Master Chef Coat", 90, Color(0xFFFFFFFF), Color(0xFF007A3D), 10),

        // HATS
        ShopItem("hat_none", ShopCategory.HAT, "بدون قبعة", "Sans Chapeau", "No Hat", 0, Color.Transparent, Color.Transparent, 0),
        ShopItem("hat_chachia", ShopCategory.HAT, "الشاشية الحمراء", "Chachia DZ", "Red Chachia", 0, Color(0xFFD21034), Color(0xFF111111), 1),
        ShopItem("hat_cap_dz", ShopCategory.HAT, "كاسكيت الخضر", "Casquette DZ", "Street Cap", 0, Color(0xFF007A3D), Color(0xFFFFFFFF), 2),
        ShopItem("hat_turban", ShopCategory.HAT, "الشاش الصحراوي", "Tagelmust Sahara", "Desert Turban", 90, Color(0xFF1D3557), Color(0xFF457B9D), 3),
        ShopItem("hat_fez", ShopCategory.HAT, "طربوش تقليدي", "Tarbouche", "Classic Fez", 100, Color(0xFFB71C1C), Color(0xFFFFD700), 4),
        ShopItem("hat_beanie", ShopCategory.HAT, "قبعة راب", "Bonnet Street", "Street Beanie", 80, Color(0xFF263238), Color(0xFFFFB703), 5),
        ShopItem("hat_chef", ShopCategory.HAT, "قبعة الطبخ", "Toque de Chef", "Chef Hat", 70, Color(0xFFFFFFFF), Color(0xFFE2E8F0), 6),
        ShopItem("hat_headband", ShopCategory.HAT, "عصابة رياضية", "Bandeau Sport", "Ninja Headband", 75, Color(0xFFD21034), Color(0xFF007A3D), 7),
        ShopItem("hat_scarf", ShopCategory.HAT, "منديل تقليدي", "Foulard Tradition", "Heritage Scarf", 90, Color(0xFF0096C7), Color(0xFFFFD166), 8),
        ShopItem("hat_crown", ShopCategory.HAT, "تاج البطل", "Couronne d'Or", "Champion Crown", 250, Color(0xFFFFB703), Color(0xFFD21034), 9),

        // GLASSES
        ShopItem("glass_none", ShopCategory.GLASSES, "بدون نظارات", "Sans Lunettes", "No Glasses", 0, Color.Transparent, Color.Transparent, 0),
        ShopItem("glass_red_shades", ShopCategory.GLASSES, "نظارات حمراء", "Lunettes Rouges", "Red Shades", 0, Color(0xFFD21034), Color(0xFF111827), 1),
        ShopItem("glass_classic", ShopCategory.GLASSES, "نظارات كلاسيك", "Lunettes Classiques", "Classic Frames", 60, Color(0xFF1F2937), Color(0xFF93C5FD), 2),
        ShopItem("glass_gold_visor", ShopCategory.GLASSES, "نظارات تراب الذهبية", "Visière Trap Or", "Gold Trap Visor", 130, Color(0xFFFFB703), Color(0xFF111827), 3),
        ShopItem("glass_star", ShopCategory.GLASSES, "نظارات النجم", "Lunettes Star", "Superstar Shades", 160, Color(0xFFEC4899), Color(0xFFFDE047), 4),

        // DANCES
        ShopItem("dance_chaabi", ShopCategory.DANCE, "رقصة الشعبي", "Danse Chaabi", "Chaabi Groove", 0, Color(0xFF007A3D), Color(0xFFFFB703), 0),
        ShopItem("dance_rai", ShopCategory.DANCE, "دوران الراي", "Spin Raï", "Raï Spin", 90, Color(0xFFD21034), Color(0xFFFFFFFF), 1),
        ShopItem("dance_trap", ShopCategory.DANCE, "قفزة التراب", "Bounce Trap DZ", "Trap Bounce", 120, Color(0xFF7B2CBF), Color(0xFF00E676), 2),
        ShopItem("dance_kabyle", ShopCategory.DANCE, "رقصة القبائل", "Danse Kabyle", "Kabyle Step", 110, Color(0xFFFB5607), Color(0xFFFFD166), 3)
    )

    val soundMemes: List<SoundMemeDef> = listOf(
        SoundMemeDef("meme_wach", "واش راك دير؟", "Wach rak dir?", "What are you doing?", 520f, 0, Color(0xFF00B85C)),
        SoundMemeDef("meme_khouya", "يا خويا!", "Ya khouya!", "Oh brother!", 440f, 1, Color(0xFFFFB703)),
        SoundMemeDef("meme_ghaleb", "الله غالب!", "Allah ghaleb!", "Can't help it!", 330f, 2, Color(0xFFD21034)),
        SoundMemeDef("meme_latif", "يا لطيف!", "Ya latif!", "Oh my goodness!", 620f, 3, Color(0xFF7B2CBF)),
        SoundMemeDef("meme_saha", "صحا!", "Saha!", "Nice / Cheers!", 587f, 4, Color(0xFF00C853)),
        SoundMemeDef("meme_chkoun", "شكون هذا؟", "Chkoun hada?", "Who is this guy?", 494f, 0, Color(0xFF0096C7)),
        SoundMemeDef("meme_khasser", "راك خاسر!", "Rak khasser!", "You're losing!", 294f, 2, Color(0xFFFF1744)),
        SoundMemeDef("meme_makanch", "ماكانش منها!", "Makanch menha!", "No way!", 659f, 3, Color(0xFFFB5607)),
        SoundMemeDef("meme_rbeht", "راني ربحت!", "Rani rbeht!", "I won!", 784f, 4, Color(0xFFFFAB00)),
        SoundMemeDef("meme_noud", "أيا نوض!", "Aya noud!", "Come on, get up!", 554f, 1, Color(0xFF2979FF)),
        SoundMemeDef("meme_hreb", "هرب يا بطل!", "Hreb ya batal!", "Run, champion!", 698f, 3, Color(0xFF2EC4B6)),
        SoundMemeDef("meme_drabtou", "ياو ضربتو!", "Yaw drabtou!", "Boom, got him!", 392f, 1, Color(0xFFE63946))
    )

    val dailyChallenges: List<DailyChallenge> = listOf(
        DailyChallenge("dc_football", "سجّل الفوز في كرة القدم", "Gagne un match Chaos Football", "Win a Chaos Football match", GameId.CHAOS_FOOTBALL, 1, 150),
        DailyChallenge("dc_mahjab", "اجمع المحاجب في حرب المحاجب", "Joue à Mahjab Wars", "Play Mahjab Wars", GameId.MAHJAB_WARS, 1, 120),
        DailyChallenge("dc_play3", "العب 3 مباريات جماعية", "Joue 3 mini-jeux aujourd'hui", "Play 3 party mini-games", null, 3, 200)
    )
}
