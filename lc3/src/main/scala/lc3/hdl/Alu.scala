package lc3.hdl

import spinal.core._

class Alu extends Component {
    val io = new Bundle {
        val IR = in(Bits(16 bits)) // Instruction courante
        val src1 = in(Bits(16 bits)) // Valeur du premier registre
        val src2 = in(Bits(16 bits)) // Valeur du deuxième registre
        val res = out(Bits(16 bits)) // Résultat du calcul
    }

    val op = io.IR(15 downto 12) // Opération envoyé dans l'instruction
    val isImm = io.IR(5) // Est ce que l'un des src est un immédiat ?
    val imm5 = io.IR(4 downto 0).asSInt.resize(16) // Valeur de l'immédiat

    io.res := B(0, 16 bits)

    switch(op) {
        is(B"0001") { // 0001 -> ADD
            val op2 = Mux(isImm, imm5.asBits, io.src2)
            io.res := (io.src1.asSInt + op2.asSInt).asBits
        }

        is (B"0101") { // 0101 -> AND
            val op2 = Mux(isImm, imm5.asBits, io.src2)
            io.res := (io.src1 & op2)
        }  

        is (B"1001") { // 1001 -> NOT
            io.res := ~io.src1
        } 
    }
}