package lc3

import lc3.model.PrototypeState
import lc3.ui.TerminalUI
import lc3.loader.ObjLoader

import scala.io.StdIn
import java.nio.file.Path

object Main {

  def main(args: Array[String]): Unit = {
    // Liste tous les fichiers .obj du dossier 'binaries'
    val binDir = ObjLoader.defaultBinDir()
    val files = ObjLoader.listObjFiles(binDir)

    // Vérifie qu'au moins un fichier est présent
    if (files.isEmpty) {
      println(s"Aucun .obj trouvé dans '${binDir.toAbsolutePath}'.")
      println("Veuillez créer un dossier 'binaries/' et y mettre au moins un fichier .obj.")
      sys.exit(1)
    }

    // Demande à l'utilisateur de choisir un fichier
    val chosen: Path = chooseBinary(files)
    
    // On charge le fichier binaire
    val prog = ObjLoader.load(chosen)
    val mem = ObjLoader.toMemory(prog)

    // On lance l'interface utilisateur
    val ui = new TerminalUI(mem, prog.origin)
    val mode = ui.chooseMode()

    val init = PrototypeState.initial(chosen.getFileName.toString, prog.origin)
    ui.run(init, mode)
  }

  /**
   * Demande à l'utilisateur de choisir un fichier .obj parmi la liste disponible.
   * 
   * @param files Le vecteur de tous les fichiers .obj disponibles
   * @return Le chemin du fichier choisi
   */
  private def chooseBinary(files: Vector[Path]): Path = {
    println("Fichiers .obj disponibles :")
    files.zipWithIndex.foreach { case (p, i) => println(s"  ${i + 1}. ${p.getFileName}") }

    while (true) {
      print("Numéro > ")
      val in = Option(StdIn.readLine()).getOrElse("").trim
      val idx = try in.toInt catch { case _: NumberFormatException => -1 }

      // On vérif que le num est valide
      if (idx >= 1 && idx <= files.length) return files(idx - 1)
      println("Numéro invalide.")
    }

    files.head
  }
}
