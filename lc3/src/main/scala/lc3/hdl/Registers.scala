package lc3.hdl

import spinal.core._

class Registers extends Component {
    val io = new Bundle {
        val regWrite = in Bool() // Flag d'écriture
        val write = in UInt(3 bits) // Registre d'écriture
        val writeData = in Bits(16 bits) // Donnée à écrire
        val src1 = in UInt(3 bits) // Port de lecture 1
        val src2 = in UInt(3 bits) // Port de lecture 2

        // Valeurs des registres src1, src2 et dst
        val readData1 = out Bits(16 bits)
        val readData2 = out Bits(16 bits)
        val readDataDst = out Bits(16 bits)
    }

    val registers = Vec(Reg(Bits(16 bits)) init(0), 8) // Registres R0..R7

    // Vérification du flag d'écriture
    when (io.regWrite) { 
        registers(io.write) := io.writeData
    }

    // Écriture des valeurs des registres src1, src2 et dst
    io.readData1 := registers(io.src1)
    io.readData2 := registers(io.src2)
    io.readDataDst := registers(io.write)
}