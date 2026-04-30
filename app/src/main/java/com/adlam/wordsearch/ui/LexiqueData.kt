package com.adlam.wordsearch.ui

object LexiqueData {
    private val translations = mapOf(
        // Animals
        "𞤐𞤢𞤴" to "Vache",
        "𞤄𞤫𞤤𞤤𞤵" to "Chien",
        "𞤆𞤵𞤅𞤅𞤵" to "Chat",
        "𞤔𞤢𞤺𞤵" to "Léopard",
        "𞤑𞤵𞤤𞤤𞤵" to "Poule",
        "𞤄𞤢𞤦𞤦𞤵" to "Âne",
        "𞤘𞤮𞤤𞤣𞤭" to "Taureau",
        "𞤐𞤺𞤫𞤤" to "Veau",
        "𞤊𞤢𞤤𞤮" to "Hippopotame",
        "𞤑𞤮𞤤𞤭" to "Singe",
        
        // Family
        "𞤄𞤢𞤦𞤢" to "Père",
        "𞤃𞤢𞤥𞤢" to "Mère",
        "𞤄𞤭𞤯𞤮" to "Enfant",
        "𞤃𞤢𞤱𞤯𞤮" to "Grand",
        "𞤘𞤮𞤪𞤳𞤮" to "Homme",
        "𞤁𞤫𞤦𞤦𞤮" to "Femme",
        
        // Nature
        "𞤐𞤢𞤲𞤺𞤫" to "Soleil",
        "𞤂𞤫𞤱𞤪𞤵" to "Lune",
        "𞤑𞤮𞤯𞤮" to "Étoile",
        "𞤐𞤣𞤭𞤴𞤢𞤥" to "Eau",
        "𞤔𞤢𞤱𞤪𞤫" to "Forêt",
        
// Food
        "𞤐𞤴𞤢𞤥𞤪𞤭" to "Nourriture",
        "𞤑𞤮𞤧𞤢𞤥" to "Lait",
        "𞤱𞤭𞤪𞤢𞤣𞤢𞤥" to "Lait frais",
        "𞤃𞤢𞤪𞤮" to "Riz",

        // Colors
        "𞤐𞤢𞤥𞤪𞤭" to "Rouge",
        "𞤁𞤫𞤤𞤢𞤤" to "Noir",
        "𞤂𞤫𞤺𞤢𞤤" to "Blanc",
        "𞤃𞤵𞤱𞤢𞤥" to "Vert",
        "𞤁𞤮𞤥𞤭𞤤𞤮" to "Bleu",
        "𞤁𞤢𞤤𞤢𞤤" to "Jaune",
        "𞤃𞤮𞤤𞤭𞤲𞤢𞤤" to "Orange",
        "𞤑𞤮𞤯𞤮𞤥" to "Violet",
        "𞤐𞤭𞤲𞤢𞤥𞤫𞤤" to "Gris",
        "𞤒𞤭𞤲𞤢𞤤" to "Marron",

        // Numbers
        "𞤐𞤮𞤤𞤤𞤵" to "Un",
        "𞤁𞤫𞤱𞤢" to "Deux",
        "𞤃𞤵𞤖𞤢" to "Trois",
        "𞤊𞤫𞤲𞤭" to "Quatre",
        "𞤂𞤴𞤢" to "Cinq",
        "𞤐𞤸𞤭" to "Six",
        "𞤃𞤵𞤱𞤢" to "Sept",
        "𞤊𞤵𞤱𞤢𞤱𞤮" to "Huit",
        "𞤐𞤢𞤼𞤭𞤱𞤮" to "Neuf",
        "𞤃𞤵𞤼𞤴𞤵𞤱𞤢" to "Dix",

        // Objects
        "𞤁𞤮𞤣𞤫" to "Maison",
        "𞤂𞤫𞤤𞤫𞤪𞤵" to "Livre",
        "𞤙𞤭𞤲𞤣𞤫" to "Couteau",
        "𞤃𞤵𞤱𞤢𞤣𞤫" to "_TABLE",
        "𞤐𞤭𞤲𞤢𞤣𞤫" to "Chair",
        "𞤑𞤢𞤲𞤣𞤫" to "Canne",
        "𞤁𞤢𞤪𞤧𞤵" to "Pierre",
        "𞤊𞤫𞤪𞤿𞤫" to "Feuille",
        "𞤃𞤵𞤯𞤭𞤲𞤢𞤣𞤫" to "Fenêtre",
        "𞤂𞤭𞤤𞤵𞤱𞤢𞤤" to "Clé",
        "𞤐𞤢𞤲𞤺𞤫" to "Soleil",
        "𞤑𞤢𞤤𞤭𞤪𞤫" to "Calebasse",
        "𞤙𞤢𞤲𞤺𞤢𞤤" to "Panier",
        "𞤁𞤫𞤬𞤭𞤱𞤢𞤤" to "Pan",
        "𞤃𞤢𞤥𞤦𞤢𞤤" to "Main"
    )

    fun getTranslation(word: String): String {
        return translations[word] ?: "Mot" // Default placeholder
    }
}
