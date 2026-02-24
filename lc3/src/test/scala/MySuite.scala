package lc3

import lc3.hdl.Lc3Mini
import lc3.sim.SpinalBackend
import spinal.core.sim._

class MySuite extends munit.FunSuite {
  private val MemDepth = 1 << 16
  private val Origin   = 0x3000

  private def memWith(program: Seq[(Int, Int)]): Array[Int] = {
    val mem = Array.fill(MemDepth)(0)
    program.foreach { case (addr, word) =>
      mem(addr & 0xFFFF) = word & 0xFFFF
    }
    mem
  }

  private def withDut(mem: Array[Int])(body: (Lc3Mini, SpinalBackend) => Unit): Unit = {
    SimConfig.withWave.compile(new Lc3Mini(initMem = mem)).doSim { dut =>
      dut.clockDomain.forkStimulus(period = 10)
      dut.io.step #= false
      dut.clockDomain.waitSampling()
      val backend = new SpinalBackend(dut)
      body(dut, backend)
    }
  }

  test("ADD registre-registre met à jour R0 et NZP") {
    val addR = 0x1042 // ADD R0, R1, R2
    val mem = memWith(Seq(Origin -> addR))

    withDut(mem) { (dut, backend) =>
      backend.reset(Origin)
      dut.regs(1) #= 1
      dut.regs(2) #= 2

      backend.stepInstruction()
      dut.clockDomain.waitSampling()

      assertEquals(backend.reg(0), 3)
      assertEquals(backend.nzp, 0x1) // P
      assertEquals(backend.pc, Origin + 1)
    }
  }

  test("ADD immédiat gère le signe et met NZP à Z") {
    val addI = 0x107F // ADD R0, R1, #-1
    val mem = memWith(Seq(Origin -> addI))

    withDut(mem) { (dut, backend) =>
      backend.reset(Origin)
      dut.regs(1) #= 1

      backend.stepInstruction()
      dut.clockDomain.waitSampling()

      assertEquals(backend.reg(0), 0)
      assertEquals(backend.nzp, 0x2) // Z
      assertEquals(backend.pc, Origin + 1)
    }
  }

  test("AND immédiat conserve le bit de signe (NZP = N)") {
    val andI = 0x547F // AND R2, R1, #-1
    val mem = memWith(Seq(Origin -> andI))

    withDut(mem) { (dut, backend) =>
      backend.reset(Origin)
      dut.regs(1) #= 0x8000

      backend.stepInstruction()
      dut.clockDomain.waitSampling()

      assertEquals(backend.reg(2), 0x8000)
      assertEquals(backend.nzp, 0x4) // N
      assertEquals(backend.pc, Origin + 1)
    }
  }

  test("NOT inverse correctement et met NZP à N") {
    val notR = 0x96BF // NOT R3, R2
    val mem = memWith(Seq(Origin -> notR))

    withDut(mem) { (dut, backend) =>
      backend.reset(Origin)
      dut.regs(2) #= 0x0F0F

      backend.stepInstruction()
      dut.clockDomain.waitSampling()

      assertEquals(backend.reg(3), 0xF0F0)
      assertEquals(backend.nzp, 0x4) // N
      assertEquals(backend.pc, Origin + 1)
    }
  }
}
