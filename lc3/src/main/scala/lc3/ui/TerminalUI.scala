package lc3.ui

import lc3.model.{Phase, PrototypeState}
import lc3.utils.Hex
import scala.io.StdIn

/**
 * Interface utilisateur en mode terminal pour LC3.
 * Gère l'affichage et l'interaction avec l'utilisateur.
 */
final class TerminalUI(
  addrToLine: Map[Int, String],
  origin: Int
) {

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
  // TODO : pour l'instant ne fait que de l'affichage, pas d'exécution
  def run(initial: PrototypeState, mode: String): Unit = {
    var st = initial.copy(pc = origin)
    var running = true
    var ticks = 0

    println()
    println("=== LC-3 (prototype terminal) ===")
    println("Prototype : affichage + navigation uniquement.")
    println("Commandes : 'Entrée' = step   'r' = reset   'q' = quitter")
    println()

    while (running) {
      render(st, mode)

      val cmd = Option(StdIn.readLine()).getOrElse("")
      cmd.trim.toLowerCase match {
        case "q" =>
          // Arrêt du programme
          running = false

        case "r" =>
          // Réinitialisation
          st = PrototypeState.initial(st.programName, origin)
          ticks = 0
          println("Réinitialisation : PC = origin, regs = 0")

        case _ =>
          // Avancer d'une étape : 1 phase en mode 'cycles', 3 phases en mode 'instructions'
          val nTicks = if (mode == "instructions") 3 else 1
          (0 until nTicks).foreach { _ =>
            ticks += 1
            st = fowardPhase(st, ticks)
          }

          // On quitte le programme si on atteint la fin
          val line = addrToLine.getOrElse(st.pc, ".END").trim.toUpperCase
          if (line == ".END") {
            render(st, mode)
            println("\n.END atteint. Arrêt du programme.")
            running = false
          }
      }
    }
  }

  /** Affiche l'état courant du processeur */
  private def render(st: PrototypeState, mode: String): Unit = {
    val nextLine = addrToLine.getOrElse(st.pc, ".END")
    println("------------------------------------------------------------")
    println(s"Programme : ${st.programName}    Mode : $mode")
    println(s"PC : ${Hex.w16(st.pc)}   IR : ${Hex.w16(st.ir)}   Phase : ${st.phase.label}")
    println(s"Prochaine instruction : $nextLine")
    println(s"NZP : ${fmtNZP(st.nzpBits)}")
    println(renderRegs(st.regs))
    println("------------------------------------------------------------")
    print("Action > ")
  }

  /** Formate l'affichage des 8 registres R0-R7 */
  private def renderRegs(regs: Vector[Int]): String = {
    val pairs = regs.zipWithIndex.map { case (v, i) => s"R$i=${Hex.w16(v)}" }
    "Registres : " + pairs.mkString(" ")
  }

  /** Formate les codes de condition (NZP : Négatif, Zéro, Positif) */
  private def fmtNZP(nzp: Int): String = {
    val n = if ((nzp & 0x4) != 0) "N" else "n"
    val z = if ((nzp & 0x2) != 0) "Z" else "z"
    val p = if ((nzp & 0x1) != 0) "P" else "p"
    s"$n$z$p"
  }

  /**
   * Simule l'avancement du processeur d'une phase d'exécution (tick).
   * - Change de phase (Fetch → AGEX → Execute → Fetch)
   * - À la phase Execute : incrémente PC et modifie R0/R1
   * - Met à jour les codes de condition NZP
   */
  private def fowardPhase(st: PrototypeState, ticks: Int): PrototypeState = {
    val nextPhase = Phase.next(st.phase)

    if (nextPhase == Phase.Execute) {
      val newPc = (st.pc + 1) & 0xFFFF  // Incrémente PC

      val r0 = (st.regs(0) + 1) & 0xFFFF
      val r1 = (st.regs(1) + (if (ticks % 2 == 0) 1 else 0)) & 0xFFFF
      val regs2 = st.regs.updated(0, r0).updated(1, r1)

      // Met à jour NZP selon R0
      val nzp2 =
        if (r0 == 0) 0x2 // Z (zéro)
        else if ((r0 & 0x8000) != 0) 0x4 // N (négatif)
        else 0x1 // P (positif)

      st.copy(pc = newPc, phase = nextPhase, regs = regs2, nzpBits = nzp2)
    } else {
      st.copy(phase = nextPhase)
    }
  }
}
