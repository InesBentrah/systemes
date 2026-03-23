package lc3

import lc3.ui.TerminalUI
import lc3.loader.ObjLoader
import lc3.utils.Color
import lc3.utils.Terminal

import scala.io.StdIn
import java.nio.file.Path
import lc3.hdl.Lc3Mini
import lc3.sim.SpinalBackend
import spinal.core.sim._

object Main {

  def main(args: Array[String]): Unit = {
    Terminal.clear()

    // Liste tous les fichiers .obj du dossier 'binaries'
    val binDir = ObjLoader.defaultBinDir()
    val files = ObjLoader.listObjFiles(binDir)

    // Vérifie qu'au moins un fichier est présent
    if (files.isEmpty) {
      println(Color.color(s"Aucun .obj trouvé dans '${binDir.toAbsolutePath}'.", Color.RED, false))
      println(Color.bold("Veuillez créer un dossier 'binaries/' et y mettre au moins un fichier .obj."))
      sys.exit(1)
    }

    // Demande à l'utilisateur de choisir un fichier
    val chosen: Path = chooseBinary(files)
    
    // On charge le fichier binaire
    val prog = ObjLoader.load(chosen)
    val mem = ObjLoader.toMemory(prog)

    // On compile un DUT dont la RAM est initialisée avec le programme
    SimConfig.withWave.compile(new Lc3Mini(initMem = mem)).doSim { dut =>
      dut.clockDomain.forkStimulus(period = 10)

      val backend = new SpinalBackend(dut)

      // On lance l'interface utilisateur
      val ui = new TerminalUI(backend, prog.origin, chosen.getFileName.toString)
      val mode = ui.chooseMode()
      ui.run(mode)
    }
  }

  /**
   * Demande à l'utilisateur de choisir un fichier .obj parmi la liste disponible.
   * 
   * @param files Le vecteur de tous les fichiers .obj disponibles
   * @return Le chemin du fichier choisi
   */
  private def chooseBinary(files: Vector[Path]): Path = {
    println(Color.bold("Fichiers .obj disponibles :"))
    files.zipWithIndex.foreach { case (p, i) => println(s"  ${i + 1}. ${p.getFileName}") }

    while (true) {
      print(Color.bold("\nNuméro > "))
      val in = Option(StdIn.readLine()).getOrElse("").trim
      val idx = try in.toInt catch { case _: NumberFormatException => -1 }

      // On vérif que le num est valide
      if (idx >= 1 && idx <= files.length) return files(idx - 1)
      println("Numéro invalide.")
    }

    files.head
  }
}
