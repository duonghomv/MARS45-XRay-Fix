.data
slot: .word 0, 0

.text
.globl main
main:
    addi $t0, $zero, 7
    addi $t1, $zero, -3
    add  $t2, $t0, $t1
    sub  $t3, $t0, $t1

    lui  $s0, 0x1001
    sw   $t3, 4($s0)
    lw   $t4, 4($s0)

    addi $t5, $zero, 0
    beq  $t4, $t2, equal
    addi $t5, $t5, 1
    beq  $t4, $t3, equal
    addi $t5, $t5, 2

equal:
    j    done
    addi $t5, $t5, 4

done:
    addi $v0, $zero, 10
    syscall
