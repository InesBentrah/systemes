; Programme de test pour le prototype
.ORIG x3000
ADD R1, R1, #1
ADD R2, R2, #2
AND R3, R3, #0
NOT R4, R4
ADD R5, R1, R2
BRz END
ADD R0, R0, #1
END TRAP x25
.END