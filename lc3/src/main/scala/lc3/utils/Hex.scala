package lc3.utils

/**
 * Utilitaires pour formater des nombres en représentation hexadécimale ou décimale.
 * 
 * Fournit des fonctions de formatage standardisées pour l'affichage des valeurs
 */
object Hex {
  
  /**
   * Formate un nombre entier comme un mot de 16 bits en hexadécimal.
   * 
   * Applique un masque de 16 bits (0xFFFF) et formate le résultat sur 4 chiffres
   * hexadécimaux avec le préfixe "0x".
   * 
   * @param x Le nombre entier à formater
   * @return Une chaîne au format "0xXXXX"
   */
  def w16(x: Int): String = f"0x${x & 0xFFFF}%04X"
  
  /**
   * Formate un nombre entier sur 3 bits en décimal.
   * 
   * Applique un masque de 3 bits (0x7 = 0b111) et formate le résultat en décimal.
   * Utilisé notamment pour les numéros de registres (R0-R7).
   * 
   * Exemple : w3(5) = "5"; w3(9) = "1" (car 9 & 0x7 = 1)
   * 
   * @param x Le nombre entier à formater
   * @return Une chaîne représentant le nombre entre 0 et 7
   */
  def w3(x: Int): String = f"${x & 0x7}%d"
}
