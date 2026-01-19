package lc3

import lc3.loader.AsmPicker
import lc3.model.PrototypeState
import lc3.ui.TerminalUI

import scala.io.StdIn
import java.nio.file.Path

object Main {

  def main(args: Array[String]): Unit = {
    // Liste tous les fichiers .asm du dossier 'assembleur'
    val asmDir = AsmPicker.defaultAsmDir()
    val files = AsmPicker.listAsmFiles(asmDir)

    // Vérifie qu'au moins un fichier est présent
    if (files.isEmpty) {
      println(s"Aucun .asm trouvé dans '${asmDir.toAbsolutePath}'.")
      println("Veuillez créer un dossier 'assembleur/' et y mettre au moins un fichier .asm.")
      sys.exit(1)
    }

    // Demande à l'utilisateur de choisir un fichier
    val chosen: Path = chooseAsm(files)
    
    // On parse le fichier
    val lines = AsmPicker.readLines(chosen)
    val origin = AsmPicker.findOrigin(lines)
    val addrToLine = AsmPicker.buildAddrToLine(lines, origin)

    // On lance l'interface utilisateur
    val ui = new TerminalUI(addrToLine, origin)
    val mode = ui.chooseMode()

    val init = PrototypeState.initial(chosen.getFileName.toString, origin)
    ui.run(init, mode)
  }

  /**
   * Demande à l'utilisateur de choisir un fichier .asm parmi la liste disponible.
   * 
   * @param files Le vecteur de tous les fichiers .asm disponibles
   * @return Le chemin du fichier choisi
   */
  private def chooseAsm(files: Vector[Path]): Path = {
    println("Fichiers .asm disponibles :")
    files.zipWithIndex.foreach { case (p, i) => println(s"  ${i + 1}. ${p.getFileName}") }

    while (true) {
      print("Numéro > ")
      val in = Option(StdIn.readLine()).getOrElse("").trim
      val idx = in.toIntOption.getOrElse(-1)

      // On vérif que le num est valide
      if (idx >= 1 && idx <= files.length) return files(idx - 1)
      println("Numéro invalide.")
    }

    files.head
  }
}
