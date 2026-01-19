package lc3.loader

import java.nio.file.{Files, Path, Paths}
import scala.jdk.CollectionConverters._

/**
 * Classe utilitaire pour choisir et traiter des fichiers asm
 */
object AsmPicker {

  /**
   * Liste tous les fichiers .asm dans un répertoire donné.
   * 
   * @param dir Le répertoire à scanner
   * @return Un vecteur de chemins vers les fichiers .asm, triés par nom de fichier
   */
  def listAsmFiles(dir: Path): Vector[Path] = {
    if (!Files.isDirectory(dir)) return Vector.empty

    // On parcourt tous les fichiers du répertoire& on garde que les asm
    Files.list(dir).iterator().asScala
      .filter(p => p.getFileName.toString.toLowerCase.endsWith(".asm"))
      .toVector
      .sortBy(_.getFileName.toString.toLowerCase)
  }

  /**
   * Lit toutes les lignes d'un fichier.
   * 
   * @param path Le chemin vers le fichier à lire
   * @return Un vecteur contenant toutes les lignes du fichier
   */
  def readLines(path: Path): Vector[String] =
    Files.readAllLines(path).asScala.toVector

  /**
   * Trouve l'adresse d'origine (.ORIG) d'un programme LC-3.
   * Si pas d'adresse on utilise 0x3000 par défaut.
   * 
   * @param lines Les lignes du fichier assembleur
   * @return L'adresse d'origine du programme (sinon 0x3000 si non trouvée)
   */
  def findOrigin(lines: Vector[String]): Int = {
    val maybe = lines
      .map(stripComment) // On ignore les commentaires
      .map(_.trim) // on vire les lignes vides
      .find(_.toUpperCase.startsWith(".ORIG"))
      .flatMap(_.split("\\s+").lift(1)) // on prend ce qui suit .ORIG

    maybe.map(parseNumber).getOrElse(0x3000)
  }

  /**
   * Construit une correspondance entre adresses mémoire et lignes de code source.
   * 
   * TODO : à revoir car très simple pour le moment (1 instruction = 1 adresse)
   *
   * @param lines Les lignes du fichier assembleur
   * @param origin L'adresse de départ du programme
   * @return Une Map associant chaque adresse mémoire à sa ligne source correspondante
   */
  def buildAddrToLine(lines: Vector[String], origin: Int): Map[Int, String] = {
    var addr = origin  // Commence à l'adresse d'origine
    val out = scala.collection.mutable.Map.empty[Int, String]

    lines.foreach { raw =>
      // On enlève les commentaires, espaces, lignes vides
      val code = stripComment(raw).trim
      if (code.isEmpty) ()
      else if (code.toUpperCase.startsWith(".ORIG")) ()  // On ignore .ORIG
      else if (code.toUpperCase.startsWith(".END")) {
        out.update(addr, ".END")  // Fin du programme
      } else {
        out.update(addr, raw.trim)  // Associe l'adresse à la ligne source
        addr = (addr + 1) & 0xFFFF  // Incrémente l'adresse
      }
    }
    out.toMap
  }

  /**
   * Enlève les commentaires d'une ligne
   * 
   * @param s La ligne à traiter
   * @return La ligne sans son commentaire
   */
  private def stripComment(s: String): String = s.takeWhile(_ != ';')

  /**
   * Parse un nombre en format décimal ou hexadécimal.
   * 
   * @param s La chaîne à parser
   * @return Le nombre entier correspondant
   */
  private def parseNumber(s: String): Int = {
    val t = s.trim
    if (t.startsWith("x") || t.startsWith("X")) Integer.parseInt(t.drop(1), 16)  // Hexa en xFFFF
    else if (t.startsWith("0x") || t.startsWith("0X")) Integer.parseInt(t.drop(2), 16)  // Hexa en 0xFFFF
    else t.toInt  // Décimal
  }

  /**
   * Retourne le répertoire par défaut des fichiers assembleur.
   * 
   * @return Le chemin vers le répertoire "assembleur"
   */
  def defaultAsmDir(): Path = Paths.get("assembleur")
}
