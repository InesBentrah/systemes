package lc3.hdl

import spinal.core._
import spinal.lib._

class RAM(dataInit : Array[Int]) extends Component {
    val depth_memory = 1 << 16

    val io = new Bundle {
        val addr = in UInt(16 bits)
        val data_w = in Bits(16 bits)
        val data_r = out Bits(16 bits)

        val save = in Bool()
        val load = in Bool()
    }

    val memory = Mem(Bits(16 bits), depth_memory)

    if (dataInit != null) {
        require(dataInit.length == (1 << 16), s"initMem doit faire ${1 << 16} mots")
        memory.initBigInt(dataInit.map(w => BigInt(w & 0xFFFF)))
    }

    io.data_r := 0

    when(io.load) {
        io.data_r := memory.readAsync(io.addr)
    }

    when (io.save) {
        memory.write(
            address = io.addr,
            data = io.data_w
        )
    }
}