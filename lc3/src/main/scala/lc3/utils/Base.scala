package lc3.utils


/**
 * Utilitaires pour formater des nombres en représentation hexadécimale, binaire ou décimale.
 * 
 * Fournit des fonctions de formatage standardisées pour l'affichage des valeurs
 */
object Base {
    /**
    * Formate un nombre entier comme un mot de 16 bits dans la base souhaitée.
    * 
    * Applique un masque de 16 bits (0xFFFF) et formate le résultat sur 4 chiffres
    * hexadécimaux avec le préfixe "0x".
    * 
    * @param x Le nombre entier à formater
    * @return Une chaîne au bon format
    */
    def w16(base : String, x : Int) : String = {
        val value = x & 0xFFFF
        base.toLowerCase match {
            case "decimal" =>
                value.toString

            case "binaire" =>
                value.toBinaryString.reverse.padTo(16, '0').reverse

            case "hexadecimal" =>
                f"0x$value%04X"

            case _ =>
                s"Format inconnu : $base"
        }
    }



    /**
    * Formate un nombre entier sur 3 bits en hexadecimal, binaire ou en décimal.
    * 
    * Applique un masque de 3 bits (0x7 = 0b111) et formate le résultat.
    * Utilisé notamment pour les numéros de registres (R0-R7).
    * 
    * Exemple : w3("hexadecimal", 5) = "5"; w3("hexadecimal", 9) = "1" (car 9 & 0x7 = 1)
    * 
    * @param x Le nombre entier à formater
    * @return Une chaîne représentant le nombre entre 0 et 7
    */
    def w3(base : String, x: Int): String = {
        base.toLowerCase match {
            case "hexadecimal" =>
                f"${x & 0x7}%X"
            
            case "binaire" =>
                {x & 0x7}.toBinaryString

            case "decimal" =>
                {x & 0x7}.toString

            case _ =>
                s"Format inconnu : $base"
        }
    }

    /**
    * Formate un nombre entier sur 4 bits en hexadecimal, binaire ou en décimal.
    * 
    * Applique un masque de 4 bits (0x7 = 0b111) et formate le résultat.
    * Utilisé notamment pour les numéros de registres (R0-R7).
    * 
    * Exemple : w4(5) = "5"; w4(9) = "1" (car 9 & 0x7 = 1)
    * 
    * @param x Le nombre entier à formater
    * @return Une chaîne représentant le nombre entre 0 et 15
    */
    def w4(base : String, x: Int): String = {
        val value = {x & 0xF}
        base.toLowerCase match {
            case "hexadecimal" =>
                f"$value%X"
            
            case "binaire" =>
                String.format("%4s", value.toBinaryString).replace(' ', '0')

            case "decimal" =>
                value.toString

            case _ =>
                s"Format inconnu : $base"
        }
    }
}