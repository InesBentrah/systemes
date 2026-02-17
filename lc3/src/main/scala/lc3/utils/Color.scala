package lc3.utils

object Color {
    val RED = "\u001b[31m"
    val GREEN = "\u001b[32m"
    val YELLOW = "\u001b[33m"
    val BLUE = "\u001b[34m"
    val CYAN = "\u001b[36m"    

    val RESET = "\u001b[0m"

    val BOLD = "\u001b[1m"
    val BLINK = "\u001b[5m"

    def color(text :String, color : String, bold : Boolean) : String = {
        if (bold) {
            s"$BOLD$color$text$RESET"
        } else {
            s"$color$text$RESET"
        }
    }

    def bold(text :String) : String = {
        s"$BOLD$text$RESET"
    }

    def blink (text :String, color : String, bold : Boolean) : String = {
        if (bold) {
            s"$BLINK$BOLD$color$text$RESET"
        } else {
            s"$BLINK$color$text$RESET"
        }
    }
}