package lc3.utils

import scala.io.StdIn
import scala.sys.process._

object Terminal {
    private val ansiRegex = "\u001B\\[[;\\d]]*m".r

    def visibleLength(str : String) : Int = ansiRegex.replaceAllIn(str, "").length

    def terminalWidth : Int = 
        try {
            "tput cols".!!.trim.toInt
        } catch {
            case _ : Throwable => 80
        }

    def center(text : String) : String = {
        val width = terminalWidth
        val padding = (width - visibleLength(text)) / 2
        " " * math.max(0, padding) + text
    }

    def clear() : Unit = {
        print("\u001b[2J\u001b[H")
        Console.out.flush()
    }

    def selectOption(options: List[String]): Int = {
        var selected = 0
        var running = true

        def printMenu(): Unit = {
            // Efface l’écran
            print("\u001b[H\u001b[2J")
            println("Utilisez ↑ ↓ pour naviguer et Entrée pour valider\n")
            options.zipWithIndex.foreach { case (opt, i) =>
            if (i == selected) println(s"> $opt") else println(s"  $opt")
            }
        }

        printMenu()

        while (running) {
            val c = System.in.read().toChar
            c match {
            case '\u001b' => // ESC sequence pour les flèches
                if (System.in.available() >= 2) {
                val next1 = System.in.read().toChar
                val next2 = System.in.read().toChar
                next2 match {
                    case 'A' => // flèche haut
                    selected = (selected - 1 + options.length) % options.length
                    printMenu()
                    case 'B' => // flèche bas
                    selected = (selected + 1) % options.length
                    printMenu()
                    case _ => ()
                }
                }
            case '\r' | '\n' => // Entrée
                running = false
            case _ => ()
            }
        }

        selected
    }
}