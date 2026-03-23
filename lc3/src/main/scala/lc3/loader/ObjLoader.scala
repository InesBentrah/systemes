package lc3.loader

import java.nio.file.{Files, Path, Paths}
import scala.collection.JavaConverters._

final case class LoadedProgram(origin: Int, words: Vector[Int])

/**
 * Classe utilitaire pour choisir et traiter des fichiers obj (LC-3 binaire)
 */
object ObjLoader {

  /** Lit un .obj LC-3 binaire :
   * - 1er mot (16 bits) = origin
   * - puis suite de mots 16 bits
   *
   * @param path Le chemin vers le fichier .obj
   * @return Le programme chargé en mémoire
   */
  def load(path: Path): LoadedProgram = {
    val bytes = Files.readAllBytes(path)
    // Déjà on s'assure que le fichier est cohérent
    require(bytes.length >= 2, s"Fichier .obj trop court : ${path.getFileName}")
    require(bytes.length % 2 == 0, s"Fichier .obj de taille impaire : ${bytes.length} octets")

    /**
     * Lit un entier non signé 16 bits en big-endian à partir d'un tableau d'octets
     * @param i L'index de départ dans le tableau d'octets
     * @return L'entier non signé 16 bits
     */
    def u16be(i: Int): Int = {
      val hi = bytes(i) & 0xFF
      val lo = bytes(i + 1) & 0xFF
      (hi << 8) | lo
    }

    // On lit le ORIGIN et les mots suivants
    val origin = u16be(0)
    val words = (2 until bytes.length by 2).map(u16be).toVector // on saute les 2 premiers octets (origin) et on lit chaque mot (2 octets)
    LoadedProgram(origin, words) // On retourne le programme chargé
  }

  /** 
   * Charge en mémoire 16 bits
   * @param prog Le programme chargé
   * @return Un tableau de 65536 entiers représentant la mémoire
   */
  def toMemory(prog: LoadedProgram): Array[Int] = {
    val mem = Array.fill(1 << 16)(0) // On initialise la mémoire à 0
    prog.words.zipWithIndex.foreach { case (w, k) => // On charge chaque mot à l'adresse appropriée
      mem((prog.origin + k) & 0xFFFF) = w & 0xFFFF
    }
    mem // On retourne la mémoire chargée
  }

  /**
   * Liste les fichiers .obj dans un répertoire donné, triés par ordre alphabétique
   * 
   * @param dir Le répertoire contenant les fichiers .obj
   * @return Un vecteur de chemins vers les fichiers .obj
   */
  def listObjFiles(dir: Path): Vector[Path] = {
    if (!Files.isDirectory(dir)) return Vector.empty
    if (!Files.isDirectory(dir)) return Vector.empty
    Files.list(dir).iterator().asScala.toSeq
      .filter(p => p.getFileName.toString.toLowerCase.endsWith(".obj"))
      .toVector
      .sortBy(_.getFileName.toString.toLowerCase)
  }

  /**
   * Retourne le répertoire par défaut des fichiers binaires.
   * 
   * @return Le chemin vers le répertoire "binaries"
   */
  def defaultBinDir(): Path = Paths.get("binaries")
}
