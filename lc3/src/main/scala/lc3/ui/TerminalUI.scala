package lc3.ui

import lc3.utils.Base
import lc3.utils.Terminal
import lc3.utils.Color
import scala.io.StdIn
import lc3.sim.SpinalBackend

import de.vandermeer.asciitable.AsciiTable

/**
 * Interface utilisateur en mode terminal pour LC3.
 * Gère l'affichage et l'interaction avec l'utilisateur.
 */
final class TerminalUI(backend: SpinalBackend, origin: Int, programName: String) {

  var convertBase = "hexadecimal"

  /** Demande à l'utilisateur de choisir le mode (cycles ou instructions) */
  def chooseMode(): String = {
    while (true) {
      println(Color.bold("Parcours : 'cycles' ou 'instructions' ? (par défaut appuyez sur entrée pour : cycles)"))
      print(Color.bold("> "))
      val in = Option(StdIn.readLine()).getOrElse("").trim.toLowerCase
      in match {
        case "" | "cycles" => return "cycles"
        case "instructions" => return "instructions"
        case _ => println(Color.color("Entrée invalide. Tape 'cycles' ou 'instructions'.", Color.RED, false))
      }
    }
    "cycles"
  }

  /** Lance la boucle principale du simulateur */
  def run(mode: String): Unit = {
    Terminal.clear()
    var running = true

    backend.reset(origin)

    println()
    println(Terminal.center(Color.color("====== LC-3 ======", Color.CYAN, true)))
    printCmd()

    while (running) {
      render(mode)

      val cmd = Option(StdIn.readLine()).getOrElse("")
      cmd.trim.toLowerCase match {
        case "q" | "quitter" =>
          // Arrêt du programme
          running = false

        case "r" | "reset" =>
          // Réinitialisation
          backend.reset(origin)
          println("Réinitialisation : PC = origin, regs = 0")

        case "hexa" | "hexadecimal" | "hexadécimal" =>
          convertBase = "hexadecimal"

        case "deci" | "decimal" | "décimal" =>
          convertBase = "decimal"

        case "bin" | "binaire" =>
          convertBase = "binaire"

        case "c" | "clear" =>
          Terminal.clear()

        case "?" | "help" =>
          printCmd()

        case "b" | "back" =>
          // if (mode == "instructions") backend.undoInstruction()
          // else backend.undoCycle()

        case "ch" | "choose" =>
          changeValue()

        case _ =>
          // Avancer d'une étape : 1 phase en mode 'cycles', 3 phases en mode 'instructions'
          if (mode == "instructions") backend.stepInstruction()
          else backend.stepCycle()

          // On quitte le programme si on atteint la fin
          if ((backend.ir & 0xFFFF) == 0xF025) {
            println(Color.blink("Fin du programme", Color.CYAN, true)); running = false
          }
      }
    }
  }

  private def printCmd(): Unit = {
    println(Color.bold("Commandes : "))
    println("'↵' = step   'c' = clear   'r' = reset   'q' = quitter   'hexa' = hexadécimal")
    println("'deci' = décimal   'bin' = binaire   '?' = help   'b' = back   'ch' = choose")
  }

  private def changeValue() : Unit = {
    println(Color.bold("Changer la valeur :"))

    val choix = Terminal.selectOption(List(Color.bold("1. D'un registre ?"), Color.bold("2. Des flags NZP ?"), Color.bold("3. En vrai de vrai... J'annule...")))

    choix match {
      case 1 =>
        print(Color.bold("Numéro du registre > "))
        val reg = Option(StdIn.readLine()).getOrElse("").trim.toInt
        if (reg < 0 || reg > 7) {
          println(Color.color("Numéro de registre invalide. Doit être entre 0 et 7.", Color.RED, false))
          return
        }

        print(Color.bold("Nouvelle valeur > "))
        val value = Option(StdIn.readLine()).getOrElse("").trim.toInt
        //backend.setReg(reg, value)

      case 2 =>
        print(Color.bold("Nouvelle valeur des flags NZP (binaire, ex: 010) > "))
        val nzpStr = Option(StdIn.readLine()).getOrElse("").trim
        if (!nzpStr.matches("[01]{3}")) {
          println(Color.color("Format invalide. Entrer 3 bits comme 010.", Color.RED, false))
          return
        }
        val nzpValue = Integer.parseInt(nzpStr, 2)
        //backend.setNZP(nzpValue)

      case 3 | _ =>
        return
    }
  }

  /** Affiche l'état courant du processeur */
  private def render(mode: String): Unit = {
    val pc  = backend.pc
    val ir  = backend.ir
    val nzp = backend.nzp

    var logo = "📄"
    if (programName.contains(".asm")) logo = "💻"

    println(Terminal.center("------------------------------------------------------------"))
    println(s"${Color.bold("Programme : ")}${logo}$programName    ${Color.bold("Execution :")} $mode")
    println(s"${Color.bold("PC :")} ${Base.w16(convertBase, pc)}")
    println(s"${Color.bold("IR :")} ${Base.w16(convertBase, ir)}   ${Color.bold("Opcode :")} ${Base.w4(convertBase, {(ir >>> 12) & 0xF})}")
    println(s"${Color.bold("NZP :")} ${fmtNZP(nzp)}")

    println(Terminal.center("------------------------------------------------------------"))
    println(renderRegs())
    println(Terminal.center("------------------------------------------------------------"))
    print(Color.bold("Action > "))
  }

  /** Formate l'affichage des 8 registres R0-R7 */
  private def renderRegs(): String = {
    val at = new AsciiTable()
    at.addRule()

    at.addRow("Regitres", "Valeur du registre")
    at.addRule()
    for (i <- 0 until 8) {
      at.addRow(s"R${Base.w3("decimal", i)}", s"${Base.w16(convertBase, backend.reg(i))}")
    }
    at.addRule()
    
    val brut =  at.render()
    val lignes = brut.split("\n").toBuffer

    lignes(1) = Color.color(lignes(1), Color.CYAN, true)

    for (i <- lignes.indices) {
      for (r <- 0 until 8) {
        val reg = s"R${Base.w3("decimal", r)}"
        lignes(i) = lignes(i).replace(reg, Color.bold(reg))
      }
    }

    lignes.mkString("\n")
  }

  /** Formate les codes de condition (NZP : Négatif, Zéro, Positif) */
  private def fmtNZP(nzp: Int): String = {
    val n = if ((nzp & 0x4) != 0) Color.blink("N", Color.RED, true) else "n"
    val z = if ((nzp & 0x2) != 0) Color.blink("Z", Color.YELLOW, true) else "z"
    val p = if ((nzp & 0x1) != 0) Color.blink("P", Color.GREEN, true) else "p"
    s"$n$z$p"
  }
}