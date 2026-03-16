.ORIG x3000

; ADD : R1 = 5 (flag P)
AND R1, R1, #0        ; R1 = 0 (mise à zéro)
ADD R1, R1, #5        ; R1 = 5 => flag P

; AND : R2 = R1 AND #6 = 5 AND 6 = 4 (flag P)
AND R2, R1, #6        ; R2 = 5 & 6 = 0b0100 = 4 => flag P

; AND : R3 = 0xC AND 0xA = 8 (flag P)
AND R3, R3, #0
ADD R3, R3, #12       ; R3 = 12 = 0b1100
AND R4, R4, #0
ADD R4, R4, #10       ; R4 = 10 = 0b1010
AND R3, R3, R4        ; R3 = 8  = 0b1000 => flag P

; NOT : R4 = ~1 = 0xFFFE = -2 (flag N)
AND R4, R4, #0
ADD R4, R4, #1       ; R4 = 1
NOT R4, R4           ; R4 = -2 (0xFFFE) => flag N

; ADD : R5 = 7 + (-2) = 5 (flag P)
AND R5, R5, #0
ADD R5, R5, #7       ; R5 = 7
ADD R5, R5, R4       ; R5 = 7 + (-2) = 5 => flag P

; BRz : pris car Z est levé après AND #0
AND R6, R6, #0       ; R6 = 0  →  flag Z
BRz BRZ_OK           ; pris (Z = 1)
ADD R6, R6, #-1      ; ne s'exécute pas
BRZ_OK
ADD R6, R6, #1       ; R6 = 1 : BRz confirmé

; BRp : pris car P est levé après ADD R1
ADD R1, R1, #0       ; rafraîchit les flags : R1 = 5 => P
BRp BRP_OK           ; pris (P = 1)
ADD R1, R1, #-1      ; ne s'exécute pas
BRP_OK
ADD R1, R1, #1       ; R1 = 6 : BRp confirmé

; BRn - pris car N est levé après ADD R4
ADD R4, R4, #0       ; rafraîchit les flags : R4 = -2 => N
BRn BRN_OK           ; pris (N = 1)
ADD R4, R4, #1       ; ne s'exécute pas
BRN_OK
ADD R4, R4, #1       ; R4 = -1 : BRn confirmé

; JMP - saut inconditionnel via registre, LEA charge l'adresse de JMP_TARGET dans R0
LEA R0, JMP_TARGET   ; R0 = adresse de JMP_TARGET => flag P
JMP R0               ; saut vers l'adresse dans R0
TRAP x25             ; ne s'exécute pas (arrêterait le CPU si atteint)

JMP_TARGET
AND R7, R7, #0
ADD R7, R7, #1       ; R7 = 1 : JMP confirmé

TRAP x25
.END