package lc3.sim

import lc3.hdl.Lc3Mini
import spinal.core.sim._

/**
 * Backend de simulation pour le DUT Lc3Mini.
 *
 * Fournit des accès à l'état interne du coeur (PC, IR, NZP, registres)
 * et des utilitaires pour réinitialiser et avancer la simulation par cycle
 * ou par instruction.
 * 
 */
final class SpinalBackend(dut: Lc3Mini) {

  def pc: Int  = dut.io.pcDbg.toBigInt.toInt & 0xFFFF

  def ir: Int  = dut.io.irDbg.toBigInt.toInt & 0xFFFF

  def nzp: Int = dut.io.nzpDbg.toBigInt.toInt & 0x7

  def reg(i: Int): Int = dut.regs.registers(i).toBigInt.toInt & 0xFFFF

  /**
   * Réinitialise l'état pour démarrer une simulation depuis l'adresse spécifiée.
   * @param origin L'adresse de départ (valeur initiale du PC)
   */
  def reset(origin: Int): Unit = {
    dut.pc   #= origin
    dut.ir   #= 0
    dut.phase #= false
    (0 until 8).foreach(i => dut.regs.registers(i) #= 0)
    dut.nzp  #= 0x2 // flag Z = 1 par défaut (valeur zéro)
  }

  /**
    * Avance d'une étape
    */
  def stepCycle(): Unit = {
    dut.io.step #= true
    dut.clockDomain.waitSampling()
    dut.io.step #= false
  }

  /**
   * Avance d'une instruction complète (FETCH puis EXECUTE).
   */
  def stepInstruction(): Unit = {
    stepCycle() // FETCH
    stepCycle() // EXECUTE
  }
}