package lc3.hdl

import spinal.core._
import spinal.core.sim._

// Cœur LC-3 MINIMAL en SpinalHDL
class Lc3Mini(memDepth: Int = 1 << 16, initMem: Array[Int] = null) extends Component {

    // Interface du processeur
    val io = new Bundle {
        val step   = in Bool()          // Impulsion : avance d’un micro-cycle
        val pcDbg  = out Bits(16 bits)  // PC pour affichage/debug
        val irDbg  = out Bits(16 bits)  // IR pour affichage/debug
        val nzpDbg = out Bits(3 bits)   // NZP pour affichage/debug
    }


    // Etat interne du processeur :

    // Program Counter (adresse de l'instruction courante)
    // Initialisé à 0x3000 (convention LC-3)
    val pc = Reg(Bits(16 bits)) init(B"0011_0000_0000_0000")
    pc.simPublic()

    // Instruction Register : instruction courante
    val ir = Reg(Bits(16 bits)) init(0)
    ir.simPublic()

    // Opcode LC-3 : bits [15..12]
    val opcode = ir(15 downto 12).asUInt

    // Champs d'instruction pour les différentes opérations
    val dst  = ir(11 downto 9).asUInt
    val sr1 = ir(8 downto 6).asUInt
    val sr2 = ir(2 downto 0).asUInt

    val phase = Reg(Bool()) init(False) // false = FETCH et true = EXEC
    phase.simPublic()

    // Banc de registres R0..R7
    val regs = new Registers
    regs.registers.simPublic()
    regs.io.regWrite := False
    regs.io.write := U(0)
    regs.io.writeData := B(0)

    regs.io.src1 := sr1
    regs.io.src2 := sr2

    val nzp = Reg(Bits(3 bits)) init(B"010") // Flags N,Z,P 
    nzp.simPublic()


    // Mémoire principale :

    // Mémoire de mots de 16 bits
    val mem = Mem(Bits(16 bits), memDepth)

    // Init mémoire si spécifiée
    if (initMem != null) {
        require(initMem.length == memDepth, s"initMem doit faire $memDepth mots")
        mem.initBigInt(initMem.map(w => BigInt(w & 0xFFFF)))
    }

    // Lecture mémoire asynchrone à l'adresse PC
    val memWord = mem.readAsync(pc.asUInt.resized)

    // Accès mémoire pour LD/ST/LDR/STR
    val dAddr = UInt(16 bits)
    val dRead = mem.readAsync(dAddr.resized)

    val doWrite = Bool()
    val wAddr = UInt(16 bits)
    val wData = Bits(16 bits)

    dAddr := 0
    doWrite := False
    wAddr := 0
    wData := 0

    mem.write(
        address = wAddr.resized,
        data = wData,
        enable = doWrite
    )

    // Sorties de debug :

    io.pcDbg  := pc
    io.irDbg  := ir
    io.nzpDbg := nzp


    // Decodeur minimal : 

    // Unité arithmétique et logique (ALU)
    val alu = new Alu
    alu.io.IR   := ir
    alu.io.src1 := regs.io.readData1
    alu.io.src2 := regs.io.readData2

    // Logique du processeur :

    when(io.step) {
        // phase FETCH
        when(!phase) {
            // On charge l'instruction depuis la mémoire
            ir := memWord
            // On passe en phase EXECUTE
            phase := True
        } .otherwise {
            // phase EXECUTE
            
            // On revient en phase FETCH pour la prochaine instruction
            phase := False

            // On incrémente le PC pour pointer vers la prochaine instruction
            val pcNext = (pc.asSInt + 1).asBits
            pc := pcNext

            // Registre pour les opérations de chargement / stockage
            val srStore = ir(11 downto 9).asUInt

            // Offsets pour les instructins LDR et SDR
            val off6 = ir(5 downto 0).asSInt.resize(16)

            // Exécution des instructions selon l'opcode
            // ADD, AND, NOT (opcodes = 0001, 0101, 1001)
            when(opcode === U(0x1) || opcode === U(0x5) || opcode === U(0x9)) {
                // Exécution de l'instruction via l'ALU
                val y = alu.io.res
                regs.io.regWrite := True
                regs.io.write := dst 
                regs.io.writeData := y

        
                // Mise à jour des flags NZP
                when(y === 0) {
                    nzp := B"010" // Z
                } elsewhen(y(15)) {
                    nzp := B"100" // N (bit de signe à 1)
                } otherwise {
                    nzp := B"001" // P
                }
            }
            // BR (opcode = 0000)
            when(opcode === U(0x0)) {
                // On récupère les flags NZP de l'instruction
                val n = ir(11)
                val z = ir(10)
                val p = ir(9)

                // On vérifie les conditions de saut en fonction des flags NZP
                val condOk = (n & nzp(2)) | (z & nzp(1)) | (p & nzp(0))

                // On calcule l'offset de saut (9 bits signés) à partir de l'instruction
                val off9 = ir(8 downto 0).asSInt.resize(16)

                when(condOk) {
                    // Si la condition est vérifiée, on modifie le PC pour sauter à l'adresse cible
                    pc := (pcNext.asSInt + off9).asBits
                }
            }
            // JMP / RET (opcode = 1100)
            when(opcode === U(0xC)) {
                // On modifie le PC pour sauter à l'adresse contenue dans le registre sr1
                regs.io.src1 := sr1
                pc := regs.io.readData1
            }
            // JSR / JSRR (opcode = 0100)
            when(opcode === U(0x4)) {
                // On sauvegarde l'adresse de retour (PC+1) dans R7
                regs.io.write := U(7)
                regs.io.writeData := pcNext
                regs.io.regWrite := True

                // On vérifie le bit 11 de l'instruction pour différencier JSR et JSRR
                when(ir(11)) {
                    // Si JSR : PC <- PC + offset avec offset de 11 bits
                    val off11 = ir(10 downto 0).asSInt.resize(16)
                    pc := (pcNext.asSInt + off11).asBits
                } otherwise {
                    // Si JSRR : PC <- R[BaseR] avec BaseR = sr1
                    regs.io.src1 := sr1
                    pc := regs.io.readData1
                }
            }
            // LEA (opcode = 1110)
            when(opcode === U(0xE)) {
                // On calcule l'adresse cible à partir du PC et de l'offset de 9 bits
                val off9 = ir(8 downto 0).asSInt.resize(16)
                val y = (pcNext.asSInt + off9).asBits

                // On charge l'adresse calculée dans le registre de destination
                regs.io.write := dst
                regs.io.writeData := y
                regs.io.regWrite := True

                // On met à jour les flags NZP en fonction de la valeur chargée dans le registre
                when(y === 0) {
                    nzp := B"010"
                } elsewhen(y(15)) {
                    nzp := B"100"
                } otherwise {
                    nzp := B"001"
                }
            }
            // LD (opcode = 0010)
            when(opcode === U(0x2)) {
                val off9 = ir(8 downto 0).asSInt.resize(16)
                val addr = (pcNext.asSInt + off9).asUInt

                dAddr := addr
                val y = dRead

                regs.io.write := dst
                regs.io.writeData := y
                regs.io.regWrite := True

                when(y === 0) {
                    nzp := B"010"
                } elsewhen(y(15)) {
                    nzp := B"100"
                } otherwise {
                    nzp := B"001"
                }
            }

            // ST (opcode = 0011)
            when(opcode === U(0x3)) {
                val off9 = ir(8 downto 0).asSInt.resize(16)
                val addr = (pcNext.asSInt + off9).asUInt

                doWrite := True
                wAddr := addr
                regs.io.src1 := srStore
                wData := regs.io.readData1
            }
            // LDR (opcode = 0110)
            when(opcode === U(0x6)) {
                regs.io.src1 := sr1
                val addr = (regs.io.readData1.asSInt + off6).asUInt

                dAddr := addr
                val y = dRead

                regs.io.write := dst
                regs.io.writeData := y
                regs.io.regWrite := True

                when(y === 0) { 
                    nzp := B"010"
                } elsewhen(y(15)) {
                    nzp := B"100"
                } otherwise {
                    nzp := B"001"
                }
            }

            // STR (opcode = 0111)
            when(opcode === U(0x7)) {
                regs.io.src1 := sr1 
                val addr = (regs.io.readData1.asSInt + off6).asUInt

                doWrite := True
                wAddr := addr
                regs.io.src2 := srStore
                wData := regs.io.readData2
            }
        }
    }
}