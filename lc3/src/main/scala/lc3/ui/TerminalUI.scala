package lc3.ui

import lc3.utils.Hex
import scala.io.StdIn
import lc3.sim.SpinalBackend

/**
 * Interface utilisateur en mode terminal pour LC3.
 * Gère l'affichage et l'interaction avec l'utilisateur.
 */
final class TerminalUI(backend: SpinalBackend, origin: Int, programName: String) {

  /** Demande à l'utilisateur de choisir le mode (cycles ou instructions) */
  def chooseMode(): String = {
    while (true) {
      println("Parcours : 'cycles' ou 'instructions' ? (par défaut appuyez sur entrée pour : cycles)")
      print("> ")
      val in = Option(StdIn.readLine()).getOrElse("").trim.toLowerCase
      in match {
        case "" | "cycles" => return "cycles"
        case "instructions" => return "instructions"
        case _ => println("Entrée invalide. Tape 'cycles' ou 'instructions'.")
      }
    }
    "cycles"
  }

  /** Lance la boucle principale du simulateur */
  def run(mode: String): Unit = {
    var running = true

    backend.reset(origin)

    println()
    println("=== LC-3 ===")
    println("Commandes : 'Entrée' = step   'r' = reset   'q' = quitter")
    println()

    while (running) {
      render(mode)

      val cmd = Option(StdIn.readLine()).getOrElse("")
      cmd.trim.toLowerCase match {
        case "q" =>
          // Arrêt du programme
          running = false

        case "r" =>
          // Réinitialisation
          backend.reset(origin)
          println("Réinitialisation : PC = origin, regs = 0")

        case _ =>
          // Avancer d'une étape : 1 phase en mode 'cycles', 3 phases en mode 'instructions'
          if (mode == "instructions") backend.stepInstruction()
          else backend.stepCycle()

          // On quitte le programme si on atteint la fin
          if ((backend.ir & 0xFFFF) == 0xF025) {
            println("Fin du programme"); running = false
          }
      }
    }
  }

  /** Affiche l'état courant du processeur */
  private def render(mode: String): Unit = {
    val pc  = backend.pc
    val ir  = backend.ir
    val nzp = backend.nzp

    println("------------------------------------------------------------")
    println(s"Programme : $programName    Mode : $mode")
    println(s"PC : ${Hex.w16(pc)}")
    println(s"IR : ${Hex.w16(ir)}   opcode=${(ir >>> 12) & 0xF}")
    println(s"NZP : ${fmtNZP(nzp)}")
    println(renderRegs())
    println("------------------------------------------------------------")
    print("Action > ")
  }

  /** Formate l'affichage des 8 registres R0-R7 */
  private def renderRegs(): String = {
    val pairs = (0 until 8).map(i => s"R$i=${Hex.w16(backend.reg(i))}")
    "Registres : " + pairs.mkString(" ")
  }

  /** Formate les codes de condition (NZP : Négatif, Zéro, Positif) */
  private def fmtNZP(nzp: Int): String = {
    val n = if ((nzp & 0x4) != 0) "N" else "n"
    val z = if ((nzp & 0x2) != 0) "Z" else "z"
    val p = if ((nzp & 0x1) != 0) "P" else "p"
    s"$n$z$p"
  }
}