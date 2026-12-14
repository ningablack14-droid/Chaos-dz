package com.example.i18n

import com.example.model.GameId
import com.example.model.Language

object AppStrings {
    fun appTitle() = "CHAOS DZ"

    fun slogan(lang: Language) = when (lang) {
        Language.AR -> "جنون اللعب، بنكهة جزائرية!"
        Language.FR -> "La folie du jeu, à la sauce algérienne !"
        Language.EN -> "Party madness, Algerian flavor!"
    }

    fun playNow(lang: Language) = when (lang) {
        Language.AR -> "العب الآن"
        Language.FR -> "JOUER"
        Language.EN -> "PLAY NOW"
    }

    fun quickGame(lang: Language) = when (lang) {
        Language.AR -> "لعب سريع"
        Language.FR -> "PARTIE RAPIDE"
        Language.EN -> "QUICK GAME"
    }

    fun tournament(lang: Language) = when (lang) {
        Language.AR -> "البطولة"
        Language.FR -> "TOURNOI"
        Language.EN -> "TOURNAMENT"
    }

    fun allGames(lang: Language) = when (lang) {
        Language.AR -> "كل الألعاب (10)"
        Language.FR -> "TOUS LES JEUX (10)"
        Language.EN -> "ALL GAMES (10)"
    }

    fun characters(lang: Language) = when (lang) {
        Language.AR -> "الشخصيات"
        Language.FR -> "PERSONNAGES"
        Language.EN -> "CHARACTERS"
    }

    fun shop(lang: Language) = when (lang) {
        Language.AR -> "المتجر الجزائري"
        Language.FR -> "BOUTIQUE DZ"
        Language.EN -> "ALGERIAN SHOP"
    }

    fun soundMemes(lang: Language) = when (lang) {
        Language.AR -> "ميمز وأصوات"
        Language.FR -> "SONS & MÈMES"
        Language.EN -> "SOUND MEMES"
    }

    fun settings(lang: Language) = when (lang) {
        Language.AR -> "الإعدادات"
        Language.FR -> "PARAMÈTRES"
        Language.EN -> "SETTINGS"
    }

    fun back(lang: Language) = when (lang) {
        Language.AR -> "رجوع"
        Language.FR -> "Retour"
        Language.EN -> "Back"
    }

    fun playersCount(lang: Language) = when (lang) {
        Language.AR -> "عدد اللاعبين على الهاتف"
        Language.FR -> "Joueurs sur un téléphone"
        Language.EN -> "Players on One Phone"
    }

    fun humanPlayers(lang: Language, count: Int) = when (lang) {
        Language.AR -> "$count لاعب"
        Language.FR -> "$count Joueur(s)"
        Language.EN -> "$count Player(s)"
    }

    fun startMatch(lang: Language) = when (lang) {
        Language.AR -> "ابدأ التحدي!"
        Language.FR -> "LANCER LA PARTIE !"
        Language.EN -> "START CHAOS!"
    }

    fun botLabel(lang: Language) = when (lang) {
        Language.AR -> "روبوت ذكي"
        Language.FR -> "Bot IA"
        Language.EN -> "AI Bot"
    }

    fun humanLabel(lang: Language) = when (lang) {
        Language.AR -> "لاعب حقيقي"
        Language.FR -> "Humain"
        Language.EN -> "Human"
    }

    fun chooseTeam(lang: Language) = when (lang) {
        Language.AR -> "اختر الفريق (برشلونة / ريال)"
        Language.FR -> "Choisir l'équipe (FCB / RMA)"
        Language.EN -> "Choose Team (Blaugrana / Blancos)"
    }

    fun rematch(lang: Language) = when (lang) {
        Language.AR -> "إعادة المباراة"
        Language.FR -> "Rejouer"
        Language.EN -> "Rematch"
    }

    fun nextRound(lang: Language) = when (lang) {
        Language.AR -> "الجولة التالية"
        Language.FR -> "Manche Suivante"
        Language.EN -> "Next Round"
    }

    fun backHome(lang: Language) = when (lang) {
        Language.AR -> "القائمة الرئيسية"
        Language.FR -> "Menu Principal"
        Language.EN -> "Main Menu"
    }

    fun winnerBanner(lang: Language) = when (lang) {
        Language.AR -> "الفائز باللقب!"
        Language.FR -> "VAINQUEUR !"
        Language.EN -> "CHAMPION!"
    }

    fun coinsEarnedLabel(lang: Language, coins: Int) = when (lang) {
        Language.AR -> "+$coins دينار جزائري"
        Language.FR -> "+$coins Pièces DZ"
        Language.EN -> "+$coins DZ Coins"
    }

    fun languageLabel(lang: Language) = when (lang) {
        Language.AR -> "اللغة"
        Language.FR -> "Langue"
        Language.EN -> "Language"
    }

    fun musicLabel(lang: Language) = when (lang) {
        Language.AR -> "الموسيقى الحماسية"
        Language.FR -> "Musique d'ambiance"
        Language.EN -> "Party Music"
    }

    fun sfxLabel(lang: Language) = when (lang) {
        Language.AR -> "المؤثرات الصوتية"
        Language.FR -> "Effets sonores"
        Language.EN -> "Sound Effects"
    }

    fun dailyChallengesTitle(lang: Language) = when (lang) {
        Language.AR -> "التحديات اليومية"
        Language.FR -> "Défis du jour"
        Language.EN -> "Daily Challenges"
    }

    fun equipped(lang: Language) = when (lang) {
        Language.AR -> "مُجهّز"
        Language.FR -> "Équipé"
        Language.EN -> "Equipped"
    }

    fun equip(lang: Language) = when (lang) {
        Language.AR -> "تجهيز"
        Language.FR -> "Équiper"
        Language.EN -> "Equip"
    }

    fun buy(lang: Language, price: Int) = when (lang) {
        Language.AR -> "شراء ($price)"
        Language.FR -> "Acheter ($price)"
        Language.EN -> "Buy ($price)"
    }

    fun notEnoughCoins(lang: Language) = when (lang) {
        Language.AR -> "لا توجد عملات كافية! اربح مباريات لجمعها."
        Language.FR -> "Pas assez de pièces ! Joue pour en gagner."
        Language.EN -> "Not enough DZ coins! Win matches to earn more."
    }

    fun gameTitle(id: GameId, lang: Language): String = when (id) {
        GameId.CHAOS_FOOTBALL -> when (lang) {
            Language.AR -> "كرة القدم المجنونة ⚽"
            Language.FR -> "Chaos Football ⚽"
            Language.EN -> "Chaos Football ⚽"
        }
        GameId.STICKMAN_CHAOS -> when (lang) {
            Language.AR -> "معركة الشخصيات 🥊"
            Language.FR -> "Stickman Chaos 🥊"
            Language.EN -> "Stickman Chaos 🥊"
        }
        GameId.DZ_CRAZY_RACE -> when (lang) {
            Language.AR -> "سباق الشوارع الجزائرية 🏎️"
            Language.FR -> "DZ Crazy Race 🏎️"
            Language.EN -> "DZ Crazy Race 🏎️"
        }
        GameId.TANK_BATTLE_DZ -> when (lang) {
            Language.AR -> "معركة الدبابات 🚜"
            Language.FR -> "Tank Battle DZ 🚜"
            Language.EN -> "Tank Battle DZ 🚜"
        }
        GameId.MAHJAB_WARS -> when (lang) {
            Language.AR -> "حرب المحاجب 🥙"
            Language.FR -> "Guerre du Mhadjeb 🥙"
            Language.EN -> "Mahjab Wars 🥙"
        }
        GameId.CHICKEN_CHAOS -> when (lang) {
            Language.AR -> "فوضى الدجاج 🐔"
            Language.FR -> "Chicken Chaos 🐔"
            Language.EN -> "Chicken Chaos 🐔"
        }
        GameId.PUSH_ALL -> when (lang) {
            Language.AR -> "ادفع الجميع 💪"
            Language.FR -> "Pousse Tout le Monde 💪"
            Language.EN -> "Push All 💪"
        }
        GameId.ZOMBIE_SURVIVAL -> when (lang) {
            Language.AR -> "النجاة من الزومبي 🧟"
            Language.FR -> "Survie Zombie 🧟"
            Language.EN -> "Zombie Survival 🧟"
        }
        GameId.CHAABI_DANCE_BATTLE -> when (lang) {
            Language.AR -> "معركة الرقص الشعبي 💃"
            Language.FR -> "Battle Danse Chaabi 💃"
            Language.EN -> "Chaabi Dance Battle 💃"
        }
        GameId.COOKING_BATTLE_DZ -> when (lang) {
            Language.AR -> "تحدي الطبخ الجزائري 🍲"
            Language.FR -> "Défi Cuisine DZ 🍲"
            Language.EN -> "Cooking Battle DZ 🍲"
        }
    }

    fun gameDesc(id: GameId, lang: Language): String = when (id) {
        GameId.CHAOS_FOOTBALL -> when (lang) {
            Language.AR -> "2 ضد 2! برشلونة ضد ريال مدريد في ملعب جزائري مع حارس مرمى وركلات صاروخية!"
            Language.FR -> "2 vs 2 ! Blaugrana vs Blancos dans un stade algérien avec gardien et tirs !"
            Language.EN -> "2v2 arcade football! Blaugrana vs Blancos in an Algerian stadium with keeper!"
        }
        GameId.STICKMAN_CHAOS -> when (lang) {
            Language.AR -> "تقاتل فوق أسطح القصبة! ادفع منافسيك خارج الحلبة وابقَ صامداً."
            Language.FR -> "Bagarre sur les toits de la Casbah ! Éjecte tes rivaux hors de l'arène."
            Language.EN -> "Brawl on Casbah rooftops! Shove rivals off the ledge to stay last standing."
        }
        GameId.DZ_CRAZY_RACE -> when (lang) {
            Language.AR -> "سباق سيارات في كورنيش وهران! استعمل التوربو وتجنب العوائق."
            Language.FR -> "Course folle sur la corniche d'Oran ! Utilise le turbo et évite les cônes."
            Language.EN -> "Oran coastal street racing! Hit boost strips, dodge cones, finish 3 laps!"
        }
        GameId.TANK_BATTLE_DZ -> when (lang) {
            Language.AR -> "دبابات ملونة في ساحة قسنطينة! أطلق القذائف المرتدة وحطّم الصناديق."
            Language.FR -> "Chars colorés à Constantine ! Tire des obus rebondissants et marque des points."
            Language.EN -> "Colorful arena tanks! Ricochet shells off Casbah walls and score hits."
        }
        GameId.MAHJAB_WARS -> when (lang) {
            Language.AR -> "اجمع المحاجب والكسكس والبوراك والشخشوخة وتجنب الفلفل الحار!"
            Language.FR -> "Attrape Mhadjeb, Couscous et Bourek tout en évitant les piments brûlants !"
            Language.EN -> "Grab Mahajeb, Couscous & Bourek while dodging flying hot chili pans!"
        }
        GameId.CHICKEN_CHAOS -> when (lang) {
            Language.AR -> "دجاجات سريعة في مزرعة جزائرية! اجمع البيض الذهبي وتفادَ بالات القش."
            Language.FR -> "Poulets fous à la ferme ! Ramasse les œufs d'or et esquive les bottes de foin."
            Language.EN -> "Frenetic farm chickens! Collect golden eggs and dodge rolling hay bales."
        }
        GameId.PUSH_ALL -> when (lang) {
            Language.AR -> "منصة طائرة فوق مقام الشهيد! اشحن الضربة وادفع الجميع للسقوط!"
            Language.FR -> "Plateforme flottante au Makam ! Charge ton dash et pousse tout le monde !"
            Language.EN -> "Floating sky platform! Charge your shove and knock everyone off!"
        }
        GameId.ZOMBIE_SURVIVAL -> when (lang) {
            Language.AR -> "حي باب الواد ليلاً! اهرب من الزومبي الكرتوني واجمع الفوانيس والعملات."
            Language.FR -> "Bab El Oued la nuit ! Esquive les zombies rigolos et ramasse les lanternes."
            Language.EN -> "Bab El Oued night! Dodge goofy cartoon zombies, stun them & grab lanterns!"
        }
        GameId.CHAABI_DANCE_BATTLE -> when (lang) {
            Language.AR -> "اضغط الأسهم على إيقاع الشعبي والراي والقبائلي لتحقيق أعلى كومبو!"
            Language.FR -> "Suis le rythme Chaabi & Raï avec tes flèches pour un max de combos !"
            Language.EN -> "Hit directional beats to the Chaabi & Raï groove for mega dance combos!"
        }
        GameId.COOKING_BATTLE_DZ -> when (lang) {
            Language.AR -> "حضّر المحاجب والكسكس والشخشوخة والبوراك بالترتيب الصحيح وبأقصى سرعة!"
            Language.FR -> "Prépare Mhadjeb, Couscous et Chakhchoukha dans le bon ordre à toute vitesse !"
            Language.EN -> "Assemble Mahajeb, Couscous & Bourek ingredients in exact order fast!"
        }
    }

    fun gameControlsHint(id: GameId, lang: Language): String = when (id) {
        GameId.CHAOS_FOOTBALL -> when (lang) {
            Language.AR -> "التحكم: حرّك + زر الضرب للتسديد"
            Language.FR -> "Contrôle : Bouger + Bouton pour tirer"
            Language.EN -> "Move + Action button to kick & dash"
        }
        GameId.STICKMAN_CHAOS, GameId.PUSH_ALL -> when (lang) {
            Language.AR -> "التحكم: حرّك + زر الدفع القوي"
            Language.FR -> "Contrôle : Bouger + Bouton pour pousser"
            Language.EN -> "Move + Action button to shove rivals"
        }
        GameId.DZ_CRAZY_RACE -> when (lang) {
            Language.AR -> "التحكم: وجّه السيارة + زر التوربو"
            Language.FR -> "Contrôle : Diriger + Bouton Turbo"
            Language.EN -> "Steer direction + Action for Turbo"
        }
        GameId.TANK_BATTLE_DZ -> when (lang) {
            Language.AR -> "التحكم: حرّك الدبابة + زر الإطلاق"
            Language.FR -> "Contrôle : Diriger + Bouton Tirer"
            Language.EN -> "Move tank + Action button to fire"
        }
        GameId.MAHJAB_WARS, GameId.CHICKEN_CHAOS, GameId.ZOMBIE_SURVIVAL -> when (lang) {
            Language.AR -> "التحكم: حرّك + زر الانطلاق السريع"
            Language.FR -> "Contrôle : Bouger + Bouton Dash"
            Language.EN -> "Move + Action button for speed dash"
        }
        GameId.CHAABI_DANCE_BATTLE -> when (lang) {
            Language.AR -> "التحكم: اضغط السهم أو الزر المطابق للإيقاع!"
            Language.FR -> "Contrôle : Appuie sur la flèche ou le bouton en rythme !"
            Language.EN -> "Tap matching direction or Action on the beat!"
        }
        GameId.COOKING_BATTLE_DZ -> when (lang) {
            Language.AR -> "التحكم: اضغط الاتجاه المطابق للمكوّن المطلوب!"
            Language.FR -> "Contrôle : Appuie sur la direction de l'ingrédient !"
            Language.EN -> "Tap direction/Action matching next ingredient!"
        }
    }
}
