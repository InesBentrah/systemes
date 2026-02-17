import spinal.core._
import spinal.lib._

class RAM(dataInit : Seq[BigInt]) extends Component {
    val depth_memory = 286
    val width_memory = 16

    val io = new Bundle {
        val r_addr = in UInt(16 bits)
        val dat_r = out Bits(16 bits)

        val data_w = in Bits(16 bits)
        val w_addr = in UInt(16 bits)
        val we = in Bool()

        val load = in Bool()
        val save = in Bool()
        val fetch = in Bool()
    }

    val mem = Mem(Bits(width_memory bits), depth_memory)

    mem.init(dataInit.map(x => B(x, width_memory bits)))

    val clockDomainRead = ClockDomain (
        clock = io.load,
        config = ClockDomainConfig(clockEdge = RISING)
    )

    val clockDomainWrite = ClockDomain (
        clock = io.save,
        config = ClockDomainConfig(clockEdge = RISING)
    )

    val readArea = new ClockingArea(clockDomainRead) {
        io.dat_r := mem.readSync(io.r_addr)
    }

    val writeArea = new ClockingArea(clockDomainWrite) {
        when (io.save) {
            mem.write(
                address = io.w_addr,
                data = io.data_w
            )
        }
    }
}