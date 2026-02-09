import spinal.core._
import spinal.lib._

class RAM(dataInit : Seq[BigInt]) extends Component {
    val depth_memory = 286
    val width_memory = 16

    val io = new Bundle {
        val r_addr = in UInt(16 bits)
        val dat_r = out Bits(16 bits)

        val data_w = in Bits(16 bits)
        val w_addr = in Uint(16 bits)
        val we = in Bool()

        val load = in Bool()
        val save = in Bool()
        val fetch = in Bool()
    }

    val mem = Mem(Bits(width_memory bits), depth_memory)

    mem.ini(dataInit.map(B(x, widt_memory bits)))

    val clockDomainRead = clockDomain {
        clock = io.load,
        config = ClockDomainConfig(clockEdge = RISING)
    }

    val clockDomainWrite = clockDomain {
        clock = io.save,
        config = ClockDomainConfig(clockEdge = RISING)
    }

    val readArea = new ClockingArea(lockDomainRead) {
        io.dat_r := mem.readSync(io.r_addr)
    }

    val writeArea = new ClockArea(clockDomainWrite) {
        when (io.save) {
            mem.write(
                address = io.w_adr,
                data = io.data_w
            )
        }
    }
}