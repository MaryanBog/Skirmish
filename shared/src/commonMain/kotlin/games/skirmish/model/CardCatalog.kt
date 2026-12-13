package games.skirmish.model

import skirmish.shared.generated.resources.*

object CardCatalog {

    val allCards: List<FighterCard> by lazy {
        humanCards +
                syntheticCards +
                arachnidCards +
                crystallidCards +
                thermidCards +
                amphibianCards +
                mycelidCards +
                symbiontCards +
                neutralCards
    }

    private val humanCards = listOf(
        FighterCard(
            "human_00",
            Res.string.card_human_00,
            Faction.HUMAN,
            43,
            false,
            portrait = Res.drawable.human_portrait_cutout_00
        ),
        FighterCard(
            "human_01",
            Res.string.card_human_01,
            Faction.HUMAN,
            53,
            true,
            portrait = Res.drawable.human_portrait_cutout_01
        ),
        FighterCard(
            "human_02",
            Res.string.card_human_02,
            Faction.HUMAN,
            50,
            false,
            portrait = Res.drawable.human_portrait_cutout_02
        ),
        FighterCard(
            "human_03",
            Res.string.card_human_03,
            Faction.HUMAN,
            65,
            true,
            portrait = Res.drawable.human_portrait_cutout_03
        ),
        FighterCard(
            "human_04",
            Res.string.card_human_04,
            Faction.HUMAN,
            72,
            false,
            portrait = Res.drawable.human_portrait_cutout_04
        ),
        FighterCard(
            "human_05",
            Res.string.card_human_05,
            Faction.HUMAN,
            93,
            true,
            portrait = Res.drawable.human_portrait_cutout_05
        ),
        FighterCard(
            "human_06",
            Res.string.card_human_06,
            Faction.HUMAN,
            51,
            false,
            portrait = Res.drawable.human_portrait_cutout_06
        ),
        FighterCard(
            "human_07",
            Res.string.card_human_07,
            Faction.HUMAN,
            69,
            true,
            portrait = Res.drawable.human_portrait_cutout_07
        ),
        FighterCard(
            "human_08",
            Res.string.card_human_08,
            Faction.HUMAN,
            111,
            false,
            portrait = Res.drawable.human_portrait_cutout_08
        ),
        FighterCard(
            "human_09",
            Res.string.card_human_09,
            Faction.HUMAN,
            152,
            true,
            portrait = Res.drawable.human_portrait_cutout_09
        ),
        FighterCard(
            "human_10",
            Res.string.card_human_10,
            Faction.HUMAN,
            84,
            false,
            portrait = Res.drawable.human_portrait_cutout_10
        ),
        FighterCard(
            "human_11",
            Res.string.card_human_11,
            Faction.HUMAN,
            178,
            true,
            portrait = Res.drawable.human_portrait_cutout_11
        ),
        FighterCard(
            "human_12",
            Res.string.card_human_12,
            Faction.HUMAN,
            85,
            false,
            portrait = Res.drawable.human_portrait_cutout_12
        ),
        FighterCard(
            "human_13",
            Res.string.card_human_13,
            Faction.HUMAN,
            112,
            true,
            portrait = Res.drawable.human_portrait_cutout_13
        ),
        FighterCard(
            "human_14",
            Res.string.card_human_14,
            Faction.HUMAN,
            75,
            false,
            portrait = Res.drawable.human_portrait_cutout_14
        ),
        FighterCard(
            "human_15",
            Res.string.card_human_15,
            Faction.HUMAN,
            98,
            true,
            portrait = Res.drawable.human_portrait_cutout_15
        )
    )

    private val syntheticCards = listOf(
        FighterCard(
            "synth_00",
            Res.string.card_synth_00,
            Faction.SYNTHETIC,
            57,
            false,
            portrait = Res.drawable.synthetic_cutout_00
        ),
        FighterCard(
            "synth_01",
            Res.string.card_synth_01,
            Faction.SYNTHETIC,
            74,
            true,
            portrait = Res.drawable.synthetic_cutout_01
        ),
        FighterCard(
            "synth_02",
            Res.string.card_synth_02,
            Faction.SYNTHETIC,
            96,
            false,
            portrait = Res.drawable.synthetic_cutout_02
        ),
        FighterCard(
            "synth_03",
            Res.string.card_synth_03,
            Faction.SYNTHETIC,
            134,
            true,
            portrait = Res.drawable.synthetic_cutout_03
        ),
        FighterCard(
            "synth_04",
            Res.string.card_synth_04,
            Faction.SYNTHETIC,
            71,
            false,
            portrait = Res.drawable.synthetic_cutout_04
        ),
        FighterCard(
            "synth_05",
            Res.string.card_synth_05,
            Faction.SYNTHETIC,
            96,
            true,
            portrait = Res.drawable.synthetic_cutout_05
        ),
        FighterCard(
            "synth_06",
            Res.string.card_synth_06,
            Faction.SYNTHETIC,
            79,
            false,
            portrait = Res.drawable.synthetic_cutout_06
        ),
        FighterCard(
            "synth_07",
            Res.string.card_synth_07,
            Faction.SYNTHETIC,
            104,
            true,
            portrait = Res.drawable.synthetic_cutout_07
        ),
        FighterCard(
            "synth_08",
            Res.string.card_synth_08,
            Faction.SYNTHETIC,
            66,
            false,
            portrait = Res.drawable.synthetic_cutout_08
        ),
        FighterCard(
            "synth_09",
            Res.string.card_synth_09,
            Faction.SYNTHETIC,
            87,
            true,
            portrait = Res.drawable.synthetic_cutout_09
        ),
        FighterCard(
            "synth_10",
            Res.string.card_synth_10,
            Faction.SYNTHETIC,
            119,
            false,
            portrait = Res.drawable.synthetic_cutout_10
        ),
        FighterCard(
            "synth_11",
            Res.string.card_synth_11,
            Faction.SYNTHETIC,
            154,
            true,
            portrait = Res.drawable.synthetic_cutout_11
        ),
        FighterCard(
            "synth_12",
            Res.string.card_synth_12,
            Faction.SYNTHETIC,
            138,
            false,
            portrait = Res.drawable.synthetic_cutout_12
        ),
        FighterCard(
            "synth_13",
            Res.string.card_synth_13,
            Faction.SYNTHETIC,
            181,
            true,
            portrait = Res.drawable.synthetic_cutout_13
        ),
        FighterCard(
            "synth_14",
            Res.string.card_synth_14,
            Faction.SYNTHETIC,
            99,
            false,
            portrait = Res.drawable.synthetic_cutout_14
        ),
        FighterCard(
            "synth_15",
            Res.string.card_synth_15,
            Faction.SYNTHETIC,
            131,
            true,
            portrait = Res.drawable.synthetic_cutout_15
        )
    )

    private val arachnidCards = listOf(
        FighterCard(
            "arach_00",
            Res.string.card_arach_00,
            Faction.ARACHNID,
            51,
            false,
            portrait = Res.drawable.arachnid_cutout_00
        ),
        FighterCard(
            "arach_01",
            Res.string.card_arach_01,
            Faction.ARACHNID,
            66,
            true,
            portrait = Res.drawable.arachnid_cutout_01
        ),
        FighterCard(
            "arach_02",
            Res.string.card_arach_02,
            Faction.ARACHNID,
            61,
            false,
            portrait = Res.drawable.arachnid_cutout_02
        ),
        FighterCard(
            "arach_03",
            Res.string.card_arach_03,
            Faction.ARACHNID,
            82,
            true,
            portrait = Res.drawable.arachnid_cutout_03
        ),
        FighterCard(
            "arach_04",
            Res.string.card_arach_04,
            Faction.ARACHNID,
            61,
            false,
            portrait = Res.drawable.arachnid_cutout_04
        ),
        FighterCard(
            "arach_05",
            Res.string.card_arach_05,
            Faction.ARACHNID,
            82,
            true,
            portrait = Res.drawable.arachnid_cutout_05
        ),
        FighterCard(
            "arach_06",
            Res.string.card_arach_06,
            Faction.ARACHNID,
            62,
            false,
            portrait = Res.drawable.arachnid_cutout_06
        ),
        FighterCard(
            "arach_07",
            Res.string.card_arach_07,
            Faction.ARACHNID,
            83,
            true,
            portrait = Res.drawable.arachnid_cutout_07
        ),
        FighterCard(
            "arach_08",
            Res.string.card_arach_08,
            Faction.ARACHNID,
            90,
            false,
            portrait = Res.drawable.arachnid_cutout_08
        ),
        FighterCard(
            "arach_09",
            Res.string.card_arach_09,
            Faction.ARACHNID,
            120,
            true,
            portrait = Res.drawable.arachnid_cutout_09
        ),
        FighterCard(
            "arach_10",
            Res.string.card_arach_10,
            Faction.ARACHNID,
            118,
            false,
            portrait = Res.drawable.arachnid_cutout_10
        ),
        FighterCard(
            "arach_11",
            Res.string.card_arach_11,
            Faction.ARACHNID,
            158,
            true,
            portrait = Res.drawable.arachnid_cutout_11
        ),
        FighterCard(
            "arach_12",
            Res.string.card_arach_12,
            Faction.ARACHNID,
            90,
            false,
            portrait = Res.drawable.arachnid_cutout_12
        ),
        FighterCard(
            "arach_13",
            Res.string.card_arach_13,
            Faction.ARACHNID,
            119,
            true,
            portrait = Res.drawable.arachnid_cutout_13
        ),
        FighterCard(
            "arach_14",
            Res.string.card_arach_14,
            Faction.ARACHNID,
            133,
            false,
            portrait = Res.drawable.arachnid_cutout_14
        ),
        FighterCard(
            "arach_15",
            Res.string.card_arach_15,
            Faction.ARACHNID,
            176,
            true,
            portrait = Res.drawable.arachnid_cutout_15
        )
    )

    private val crystallidCards = listOf(
        FighterCard(
            "cryst_00",
            Res.string.card_cryst_00,
            Faction.CRYSTALLID,
            53,
            false,
            portrait = Res.drawable.crystallid_cutout_00
        ),
        FighterCard(
            "cryst_01",
            Res.string.card_cryst_01,
            Faction.CRYSTALLID,
            69,
            true,
            portrait = Res.drawable.crystallid_cutout_01
        ),
        FighterCard(
            "cryst_02",
            Res.string.card_cryst_02,
            Faction.CRYSTALLID,
            102,
            false,
            portrait = Res.drawable.crystallid_cutout_02
        ),
        FighterCard(
            "cryst_03",
            Res.string.card_cryst_03,
            Faction.CRYSTALLID,
            140,
            true,
            portrait = Res.drawable.crystallid_cutout_03
        ),
        FighterCard(
            "cryst_04",
            Res.string.card_cryst_04,
            Faction.CRYSTALLID,
            73,
            false,
            portrait = Res.drawable.crystallid_cutout_04
        ),
        FighterCard(
            "cryst_05",
            Res.string.card_cryst_05,
            Faction.CRYSTALLID,
            97,
            true,
            portrait = Res.drawable.crystallid_cutout_05
        ),
        FighterCard(
            "cryst_06",
            Res.string.card_cryst_06,
            Faction.CRYSTALLID,
            59,
            false,
            portrait = Res.drawable.crystallid_cutout_06
        ),
        FighterCard(
            "cryst_07",
            Res.string.card_cryst_07,
            Faction.CRYSTALLID,
            81,
            true,
            portrait = Res.drawable.crystallid_cutout_07
        ),
        FighterCard(
            "cryst_08",
            Res.string.card_cryst_08,
            Faction.CRYSTALLID,
            80,
            false,
            portrait = Res.drawable.crystallid_cutout_08
        ),
        FighterCard(
            "cryst_09",
            Res.string.card_cryst_09,
            Faction.CRYSTALLID,
            108,
            true,
            portrait = Res.drawable.crystallid_cutout_09
        ),
        FighterCard(
            "cryst_10",
            Res.string.card_cryst_10,
            Faction.CRYSTALLID,
            89,
            false,
            portrait = Res.drawable.crystallid_cutout_10
        ),
        FighterCard(
            "cryst_11",
            Res.string.card_cryst_11,
            Faction.CRYSTALLID,
            120,
            true,
            portrait = Res.drawable.crystallid_cutout_11
        ),
        FighterCard(
            "cryst_12",
            Res.string.card_cryst_12,
            Faction.CRYSTALLID,
            61,
            false,
            portrait = Res.drawable.crystallid_cutout_12
        ),
        FighterCard(
            "cryst_13",
            Res.string.card_cryst_13,
            Faction.CRYSTALLID,
            81,
            true,
            portrait = Res.drawable.crystallid_cutout_13
        ),
        FighterCard(
            "cryst_14",
            Res.string.card_cryst_14,
            Faction.CRYSTALLID,
            126,
            false,
            portrait = Res.drawable.crystallid_cutout_14
        ),
        FighterCard(
            "cryst_15",
            Res.string.card_cryst_15,
            Faction.CRYSTALLID,
            167,
            true,
            portrait = Res.drawable.crystallid_cutout_15
        )
    )

    private val thermidCards = listOf(
        FighterCard(
            "therm_00",
            Res.string.card_therm_00,
            Faction.THERMID,
            42,
            false,
            portrait = Res.drawable.thermid_cutout_00
        ),
        FighterCard(
            "therm_01",
            Res.string.card_therm_01,
            Faction.THERMID,
            56,
            true,
            portrait = Res.drawable.thermid_cutout_01
        ),
        FighterCard(
            "therm_02",
            Res.string.card_therm_02,
            Faction.THERMID,
            95,
            false,
            portrait = Res.drawable.thermid_cutout_02
        ),
        FighterCard(
            "therm_03",
            Res.string.card_therm_03,
            Faction.THERMID,
            133,
            true,
            portrait = Res.drawable.thermid_cutout_03
        ),
        FighterCard(
            "therm_04",
            Res.string.card_therm_04,
            Faction.THERMID,
            60,
            false,
            portrait = Res.drawable.thermid_cutout_04
        ),
        FighterCard(
            "therm_05",
            Res.string.card_therm_05,
            Faction.THERMID,
            81,
            true,
            portrait = Res.drawable.thermid_cutout_05
        ),
        FighterCard(
            "therm_06",
            Res.string.card_therm_06,
            Faction.THERMID,
            50,
            false,
            portrait = Res.drawable.thermid_cutout_06
        ),
        FighterCard(
            "therm_07",
            Res.string.card_therm_07,
            Faction.THERMID,
            68,
            true,
            portrait = Res.drawable.thermid_cutout_07
        ),
        FighterCard(
            "therm_08",
            Res.string.card_therm_08,
            Faction.THERMID,
            88,
            false,
            portrait = Res.drawable.thermid_cutout_08
        ),
        FighterCard(
            "therm_09",
            Res.string.card_therm_09,
            Faction.THERMID,
            120,
            true,
            portrait = Res.drawable.thermid_cutout_09
        ),
        FighterCard(
            "therm_10",
            Res.string.card_therm_10,
            Faction.THERMID,
            78,
            false,
            portrait = Res.drawable.thermid_cutout_10
        ),
        FighterCard(
            "therm_11",
            Res.string.card_therm_11,
            Faction.THERMID,
            105,
            true,
            portrait = Res.drawable.thermid_cutout_11
        ),
        FighterCard(
            "therm_12",
            Res.string.card_therm_12,
            Faction.THERMID,
            60,
            false,
            portrait = Res.drawable.thermid_cutout_12
        ),
        FighterCard(
            "therm_13",
            Res.string.card_therm_13,
            Faction.THERMID,
            81,
            true,
            portrait = Res.drawable.thermid_cutout_13
        ),
        FighterCard(
            "therm_14",
            Res.string.card_therm_14,
            Faction.THERMID,
            123,
            false,
            portrait = Res.drawable.thermid_cutout_14
        ),
        FighterCard(
            "therm_15",
            Res.string.card_therm_15,
            Faction.THERMID,
            169,
            true,
            portrait = Res.drawable.thermid_cutout_15
        )
    )
    private val amphibianCards = listOf(
        FighterCard(
            "amph_00",
            Res.string.card_amph_00,
            Faction.AMPHIBIAN,
            45,
            false,
            portrait = Res.drawable.amphibian_cutout_00
        ),
        FighterCard(
            "amph_01",
            Res.string.card_amph_01,
            Faction.AMPHIBIAN,
            60,
            true,
            portrait = Res.drawable.amphibian_cutout_01
        ),
        FighterCard(
            "amph_02",
            Res.string.card_amph_02,
            Faction.AMPHIBIAN,
            84,
            false,
            portrait = Res.drawable.amphibian_cutout_02
        ),
        FighterCard(
            "amph_03",
            Res.string.card_amph_03,
            Faction.AMPHIBIAN,
            116,
            true,
            portrait = Res.drawable.amphibian_cutout_03
        ),
        FighterCard(
            "amph_04",
            Res.string.card_amph_04,
            Faction.AMPHIBIAN,
            58,
            false,
            portrait = Res.drawable.amphibian_cutout_04
        ),
        FighterCard(
            "amph_05",
            Res.string.card_amph_05,
            Faction.AMPHIBIAN,
            76,
            true,
            portrait = Res.drawable.amphibian_cutout_05
        ),
        FighterCard(
            "amph_06",
            Res.string.card_amph_06,
            Faction.AMPHIBIAN,
            49,
            false,
            portrait = Res.drawable.amphibian_cutout_06
        ),
        FighterCard(
            "amph_07",
            Res.string.card_amph_07,
            Faction.AMPHIBIAN,
            65,
            true,
            portrait = Res.drawable.amphibian_cutout_07
        ),
        FighterCard(
            "amph_08",
            Res.string.card_amph_08,
            Faction.AMPHIBIAN,
            62,
            false,
            portrait = Res.drawable.amphibian_cutout_08
        ),
        FighterCard(
            "amph_09",
            Res.string.card_amph_09,
            Faction.AMPHIBIAN,
            84,
            true,
            portrait = Res.drawable.amphibian_cutout_09
        ),
        FighterCard(
            "amph_10",
            Res.string.card_amph_10,
            Faction.AMPHIBIAN,
            76,
            false,
            portrait = Res.drawable.amphibian_cutout_10
        ),
        FighterCard(
            "amph_11",
            Res.string.card_amph_11,
            Faction.AMPHIBIAN,
            103,
            true,
            portrait = Res.drawable.amphibian_cutout_11
        ),
        FighterCard(
            "amph_12",
            Res.string.card_amph_12,
            Faction.AMPHIBIAN,
            60,
            false,
            portrait = Res.drawable.amphibian_cutout_12
        ),
        FighterCard(
            "amph_13",
            Res.string.card_amph_13,
            Faction.AMPHIBIAN,
            83,
            true,
            portrait = Res.drawable.amphibian_cutout_13
        ),
        FighterCard(
            "amph_14",
            Res.string.card_amph_14,
            Faction.AMPHIBIAN,
            93,
            false,
            portrait = Res.drawable.amphibian_cutout_14
        ),
        FighterCard(
            "amph_15",
            Res.string.card_amph_15,
            Faction.AMPHIBIAN,
            127,
            true,
            portrait = Res.drawable.amphibian_cutout_15
        )
    )
    private val mycelidCards = listOf(
        FighterCard(
            "mycel_00",
            Res.string.card_mycel_00,
            Faction.MYCELID,
            44,
            false,
            portrait = Res.drawable.mycelid_cutout_00
        ),
        FighterCard(
            "mycel_01",
            Res.string.card_mycel_01,
            Faction.MYCELID,
            60,
            true,
            portrait = Res.drawable.mycelid_cutout_01
        ),
        FighterCard(
            "mycel_02",
            Res.string.card_mycel_02,
            Faction.MYCELID,
            100,
            false,
            portrait = Res.drawable.mycelid_cutout_02
        ),
        FighterCard(
            "mycel_03",
            Res.string.card_mycel_03,
            Faction.MYCELID,
            139,
            true,
            portrait = Res.drawable.mycelid_cutout_03
        ),
        FighterCard(
            "mycel_04",
            Res.string.card_mycel_04,
            Faction.MYCELID,
            56,
            false,
            portrait = Res.drawable.mycelid_cutout_04
        ),
        FighterCard(
            "mycel_05",
            Res.string.card_mycel_05,
            Faction.MYCELID,
            76,
            true,
            portrait = Res.drawable.mycelid_cutout_05
        ),
        FighterCard(
            "mycel_06",
            Res.string.card_mycel_06,
            Faction.MYCELID,
            51,
            false,
            portrait = Res.drawable.mycelid_cutout_06
        ),
        FighterCard(
            "mycel_07",
            Res.string.card_mycel_07,
            Faction.MYCELID,
            69,
            true,
            portrait = Res.drawable.mycelid_cutout_07
        ),
        FighterCard(
            "mycel_08",
            Res.string.card_mycel_08,
            Faction.MYCELID,
            59,
            false,
            portrait = Res.drawable.mycelid_cutout_08
        ),
        FighterCard(
            "mycel_09",
            Res.string.card_mycel_09,
            Faction.MYCELID,
            81,
            true,
            portrait = Res.drawable.mycelid_cutout_09
        ),
        FighterCard(
            "mycel_10",
            Res.string.card_mycel_10,
            Faction.MYCELID,
            78,
            false,
            portrait = Res.drawable.mycelid_cutout_10
        ),
        FighterCard(
            "mycel_11",
            Res.string.card_mycel_11,
            Faction.MYCELID,
            105,
            true,
            portrait = Res.drawable.mycelid_cutout_11
        ),
        FighterCard(
            "mycel_12",
            Res.string.card_mycel_12,
            Faction.MYCELID,
            63,
            false,
            portrait = Res.drawable.mycelid_cutout_12
        ),
        FighterCard(
            "mycel_13",
            Res.string.card_mycel_13,
            Faction.MYCELID,
            86,
            true,
            portrait = Res.drawable.mycelid_cutout_13
        ),
        FighterCard(
            "mycel_14",
            Res.string.card_mycel_14,
            Faction.MYCELID,
            128,
            false,
            portrait = Res.drawable.mycelid_cutout_14
        ),
        FighterCard(
            "mycel_15",
            Res.string.card_mycel_15,
            Faction.MYCELID,
            177,
            true,
            portrait = Res.drawable.mycelid_cutout_15
        )
    )
    private val symbiontCards = listOf(
        FighterCard(
            "symb_00",
            Res.string.card_symb_00,
            Faction.SYMBIONT,
            45,
            false,
            portrait = Res.drawable.symbiont_cutout_00
        ),
        FighterCard(
            "symb_01",
            Res.string.card_symb_01,
            Faction.SYMBIONT,
            61,
            true,
            portrait = Res.drawable.symbiont_cutout_01
        ),
        FighterCard(
            "symb_02",
            Res.string.card_symb_02,
            Faction.SYMBIONT,
            90,
            false,
            portrait = Res.drawable.symbiont_cutout_02
        ),
        FighterCard(
            "symb_03",
            Res.string.card_symb_03,
            Faction.SYMBIONT,
            125,
            true,
            portrait = Res.drawable.symbiont_cutout_03
        ),
        FighterCard(
            "symb_04",
            Res.string.card_symb_04,
            Faction.SYMBIONT,
            58,
            false,
            portrait = Res.drawable.symbiont_cutout_04
        ),
        FighterCard(
            "symb_05",
            Res.string.card_symb_05,
            Faction.SYMBIONT,
            80,
            true,
            portrait = Res.drawable.symbiont_cutout_05
        ),
        FighterCard(
            "symb_06",
            Res.string.card_symb_06,
            Faction.SYMBIONT,
            63,
            false,
            portrait = Res.drawable.symbiont_cutout_06
        ),
        FighterCard(
            "symb_07",
            Res.string.card_symb_07,
            Faction.SYMBIONT,
            88,
            true,
            portrait = Res.drawable.symbiont_cutout_07
        ),
        FighterCard(
            "symb_08",
            Res.string.card_symb_08,
            Faction.SYMBIONT,
            52,
            false,
            portrait = Res.drawable.symbiont_cutout_08
        ),
        FighterCard(
            "symb_09",
            Res.string.card_symb_09,
            Faction.SYMBIONT,
            73,
            true,
            portrait = Res.drawable.symbiont_cutout_09
        ),
        FighterCard(
            "symb_10",
            Res.string.card_symb_10,
            Faction.SYMBIONT,
            75,
            false,
            portrait = Res.drawable.symbiont_cutout_10
        ),
        FighterCard(
            "symb_11",
            Res.string.card_symb_11,
            Faction.SYMBIONT,
            104,
            true,
            portrait = Res.drawable.symbiont_cutout_11
        ),
        FighterCard(
            "symb_12",
            Res.string.card_symb_12,
            Faction.SYMBIONT,
            63,
            false,
            portrait = Res.drawable.symbiont_cutout_12
        ),
        FighterCard(
            "symb_13",
            Res.string.card_symb_13,
            Faction.SYMBIONT,
            87,
            true,
            portrait = Res.drawable.symbiont_cutout_13
        ),
        FighterCard(
            "symb_14",
            Res.string.card_symb_14,
            Faction.SYMBIONT,
            132,
            false,
            portrait = Res.drawable.symbiont_cutout_14
        ),
        FighterCard(
            "symb_15",
            Res.string.card_symb_15,
            Faction.SYMBIONT,
            178,
            true,
            portrait = Res.drawable.symbiont_cutout_15
        )
    )
    private val neutralCards = listOf(
        FighterCard(
            "neut_00",
            Res.string.card_neut_00,
            Faction.NEUTRAL,
            148,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_00
        ),
        FighterCard(
            "neut_01",
            Res.string.card_neut_01,
            Faction.NEUTRAL,
            52,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_01
        ),
        FighterCard(
            "neut_02",
            Res.string.card_neut_02,
            Faction.NEUTRAL,
            136,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_02
        ),
        FighterCard(
            "neut_03",
            Res.string.card_neut_03,
            Faction.NEUTRAL,
            158,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_03
        ),
        FighterCard(
            "neut_04",
            Res.string.card_neut_04,
            Faction.NEUTRAL,
            97,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_04
        ),
        FighterCard(
            "neut_05",
            Res.string.card_neut_05,
            Faction.NEUTRAL,
            120,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_05
        ),
        FighterCard(
            "neut_06",
            Res.string.card_neut_06,
            Faction.NEUTRAL,
            96,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_06
        ),
        FighterCard(
            "neut_07",
            Res.string.card_neut_07,
            Faction.NEUTRAL,
            141,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_07
        ),
        FighterCard(
            "neut_08",
            Res.string.card_neut_08,
            Faction.NEUTRAL,
            52,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_08
        ),
        FighterCard(
            "neut_09",
            Res.string.card_neut_09,
            Faction.NEUTRAL,
            118,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_09
        ),
        FighterCard(
            "neut_10",
            Res.string.card_neut_10,
            Faction.NEUTRAL,
            155,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_10
        ),
        FighterCard(
            "neut_11",
            Res.string.card_neut_11,
            Faction.NEUTRAL,
            205,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_11
        ),
        FighterCard(
            "neut_12",
            Res.string.card_neut_12,
            Faction.NEUTRAL,
            130,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_12
        ),
        FighterCard(
            "neut_13",
            Res.string.card_neut_13,
            Faction.NEUTRAL,
            105,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_13
        ),
        FighterCard(
            "neut_14",
            Res.string.card_neut_14,
            Faction.NEUTRAL,
            122,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_14
        ),
        FighterCard(
            "neut_15",
            Res.string.card_neut_15,
            Faction.NEUTRAL,
            83,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_15
        ),
        FighterCard(
            "neut_16",
            Res.string.card_neut_16,
            Faction.NEUTRAL,
            178,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_16
        ),
        FighterCard(
            "neut_17",
            Res.string.card_neut_17,
            Faction.NEUTRAL,
            149,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_17
        ),
        FighterCard(
            "neut_18",
            Res.string.card_neut_18,
            Faction.NEUTRAL,
            134,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_18
        ),
        FighterCard(
            "neut_19",
            Res.string.card_neut_19,
            Faction.NEUTRAL,
            189,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_19
        ),
        FighterCard(
            "neut_20",
            Res.string.card_neut_20,
            Faction.NEUTRAL,
            133,
            false,
            portrait = Res.drawable.neutral_portrait_cutout_20
        ),
        FighterCard(
            "neut_21",
            Res.string.card_neut_21,
            Faction.NEUTRAL,
            622,
            false,
            isEpic = true,
            portrait = Res.drawable.neutral_portrait_cutout_21
        ),
        FighterCard(
            "neut_22",
            Res.string.card_neut_22,
            Faction.NEUTRAL,
            620,
            false,
            isEpic = true,
            portrait = Res.drawable.neutral_portrait_cutout_22
        )
    )
}