package lc3.utils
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

}