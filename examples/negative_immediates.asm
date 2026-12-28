/* Test of negative immediate operands (MOVI / ADDI / SUBI / MULI / DIVI).
   java -jar wia32_negative.jar negative_immediates.asm <out_dir> negative_immediates.wia
   The program computes the values and stores them in r1..r14, then loops. Expected values (signed, 32 bit):
     r1=-5   r2=-8   r3=17   r4=-12  r5=-5   r6=5    r7=-262143  r8=262143
     r9=-150 r10=7   r11=27  r12=7   r13=-6  r14=-7
   (r12: DIVI by 0 does nothing, like DIV; r13: signed division rounding toward zero)
   Immediate range: -262143..262143, the compiler reports an error outside of it. */
.DataSection
.Types
.EndTypes
.Declaration
 r1:  dword;
 r2:  dword;
 r3:  dword;
 r4:  dword;
 r5:  dword;
 r6:  dword;
 r7:  dword;
 r8:  dword;
 r9:  dword;
 r10: dword;
 r11: dword;
 r12: dword;
 r13: dword;
 r14: dword;
.EndDeclaration
.EndDataSection
.Program
MOVI R1 -5;
SDRI R1 r1;
MOVI R1 -5;
ADDI R1 -3;
SDRI R1 r2;
MOVI R2 10;
SUBI R2 -7;
SDRI R2 r3;
MOVI R3 6;
MULI R3 -2;
SDRI R3 r4;
MOVI R4 20;
DIVI R4 -4;
SDRI R4 r5;
MOVI R5 20;
DIVI R5 4;
SDRI R5 r6;
MOVI R6 -262143;
SDRI R6 r7;
MOVI R7 262143;
SDRI R7 r8;
MOVI R1 100;
ADDI R1 -250;
SDRI R1 r9;
MOVI R2 -7;
DIVI R2 -1;
SDRI R2 r10;
MOVI R3 -9;
MULI R3 -3;
SDRI R3 r11;
MOVI R4 7;
DIVI R4 0;
SDRI R4 r12;
MOVI R5 -20;
DIVI R5 3;
SDRI R5 r13;
MOVI R6 5;
SUBI R6 12;
SDRI R6 r14;
done:
JMPI done;
.EndProgram
