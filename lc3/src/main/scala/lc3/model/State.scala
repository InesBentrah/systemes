package lc3.model

/**
 * Représente les différentes phases du cycle d'exécution d'une instruction LC-3.
 * 
 * Le cycle d'exécution se déroule en 3 phases successives :
 * - Fetch : Récupération de l'instruction depuis la mémoire
 * - AGEX : Address Generation / Execute (calcul d'adresse et exécution)
 * - Execute : Finalisation de l'exécution et mise à jour de l'état
 */
sealed trait Phase { def label: String }

/**
 * Définit les trois phases du cycle d'instruction.
 */
object Phase {
  /** Récupération de l'instruction & chargement en mémoire */
  case object Fetch extends Phase { val label = "Fetch" }
  
  /** Calcul d'adresse et d'exécution (Address Generation / Execute) */
  case object AGEX extends Phase { val label = "AGEX" }
  
  /** Finalisation de l'exécution et mise à jour de l'état */
  case object Execute extends Phase { val label = "Execute" }

  /**
   * Retourne la phase suivante dans le cycle d'exécution.
   * 
   * Le cycle est : Fetch puis AGEX puis Execute puis Fetch etc
   * 
   * @param p La phase actuelle
   * @return La phase suivante dans le cycle
   */
  def next(p: Phase): Phase =
    p match {
      case Fetch => AGEX
      case AGEX => Execute
      case Execute => Fetch
    }
}

/**
 * État prototype du simulateur LC-3 pour l'affichage.
 * 
 * Représente l'état minimal nécessaire pour afficher
 * l'état du processeur LC-3 durant l'exécution d'un programme.
 * 
 * @param programName Nom du programme en cours d'exécution
 * @param pc Program Counter - adresse de l'instruction courante (16 bits)
 * @param ir Instruction Register - instruction en cours d'exécution (16 bits)
 * @param phase Phase actuelle du cycle d'exécution (Fetch / AGEX / Execute)
 * @param nzpBits Codes de condition : N=4 (négatif), Z=2 (zéro), P=1 (positif)
 * @param regs Registres R0 à R7 (8 registres de 16 bits chacun)
 */
final case class PrototypeState(
  programName: String,
  pc: Int,
  ir: Int,
  phase: Phase,
  nzpBits: Int,
  regs: Vector[Int]
)

object PrototypeState {
  
  /**
   * Crée un état initial pour un programme LC-3.
   * 
   * L'état initial a :
   * - PC initialisé à l'adresse d'origine (par défaut 0x3000)
   * - IR à 0x0000 (pas d'instruction chargée)
   * - Phase Fetch (prêt à récupérer la première instruction)
   * - Code de condition Z (zéro) actif
   * - Tous les registres R0-R7 initialisés à 0x0000
   * 
   * @param programName Nom du programme à exécuter
   * @param origin Adresse de départ du programme (par défaut 0x3000)
   * @return Un nouvel état initial prêt pour l'exécution
   */
  def initial(programName: String, origin: Int = 0x3000): PrototypeState =
    PrototypeState(
      programName = programName,
      pc = origin,
      ir = 0x0000,
      phase = Phase.Fetch,
      nzpBits = 0x2,                 // Z au démarrage (code de condition zéro)
      regs = Vector.fill(8)(0x0000)  // 8 registres initialisés à 0
    )
}
