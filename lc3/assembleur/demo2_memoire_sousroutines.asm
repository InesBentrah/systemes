.ORIG x3000

; LEA : charge l'adresse de DATA_A dans R0
; R0 = PC + 1 + offset (pas d'accès mémoire)
LEA R0, DATA_A         ; R0 = adresse de DATA_A

; LD : charge la valeur en mémoire à DATA_A
; R1 = mem[DATA_A] = 42
LD R1, DATA_A          ; R1 = 42 => flag P

; ST : stocke R2 à l'adreesse DATA_B
; mem[DATA_B] = R1 + 1 = 43
ADD R2, R1, #1         ; R2 = 43
ST  R2, DATA_B         ; mem[DATA_B] = 43

; LDR : chargement mémoire base + offset
; R3 = adresse de base (DATA_A)
; R4 = mem[R3 + 0] = 42
LEA R3, DATA_A         ; R3 = &DATA_A  (registre de base)
LDR R4, R3, #0         ; R4 = mem[DATA_A + 0] = 42
LDR R5, R3, #1         ; R5 = mem[DATA_A + 1] = 43

; STR : stockage mémoire base + offset
; avec mem[R3 + 2] = mem[DATA_C] = -7
AND R6, R6, #0
ADD R6, R6, #-7        ; R6 = -7
STR R6, R3, #2         ; mem[DATA_A + 2] = mem[DATA_C] = -7

; JSR : appel de ss routine DOUBLE
; (entrée : R0 = 6, retour R0 = 12 (R0 * 2)
; et R7 reçoit automatiquement l'adresse de retour )
AND R0, R0, #0
ADD R0, R0, #6         ; argument : R0 = 6
JSR DOUBLE             ; appelle DOUBLE => R7 = adresse retour
                       ; après retour : R0 = 12

; JSRR : JSRR — appel de sous-routine via registre (on charge l'adresse de TRIPLE dans R1 avec LEA
; Entrrée : R0 = R4        
; Retour : R0 = 12 (R0 * 3))
LEA R1, TRIPLE         ; R1 = adresse de TRIPLE
AND R0, R0, #0
ADD R0, R0, #4         ; argument : R0 = 4
JSRR R1                ; appelle TRIPLE via R1 => R7 = adresse retour
                       ; après retour :  R0 = 12

TRAP x25

; ss routine DOUBLE : R0 = R0 * 2 (on utilise uniquement R0, sans toucher aux autres registres)
DOUBLE
ADD R0, R0, R0         ; R0 = R0 + R0 = 2 * R0
RET                     ; retour  (= JMP R7)

; ss routine TRIPLE : R0 = R0 * 3 (on utilise R0 et R2 comme registre temp)
TRIPLE
AND R2, R2, #0         ; mise à zéro de R2
ADD R2, R0, R0         ; R2 = 2 * R0
ADD R0, R0, R2         ; R0 = R0 + 2 * R0 = 3 * R0
RET                    ; retour (= JMP R7)

; zone de données statique
DATA_A .FILL #42               ; valeur initiale (lue par LD et LDR)
DATA_B .FILL #0                ; sera écrit par ST => 43
DATA_C .FILL #0                ; sera écrit par STR => -7

.END
