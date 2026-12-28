parser grammar ASM;

options {
    tokenVocab = Literals;
}

program
    : (preprocessorBlock | dataBlock | programBlock)+ EOF
    ;

preprocessorBlock
    : PREPROCESSOR_START anyPreprocessorToken* PREPROCESSOR_END
    ;
dataBlock
    : DATA_START dataSectionElement* DATA_END
    ;
dataSectionElement
    : TYPES typeDefDecl* ENDTYPES
    | DECL (declarationField | initialData | arrayInit)* ENDDECL
    | SEMI
    ;

programBlock
    : PROGRAM_START line+ PROGRAM_END
    ;

anyPreprocessorToken
    : ~(PREPROCESSOR_END | EOF)
    ;

typeDefDecl
    : ID TYPEDEF LBRACE typeFieldDecl* RBRACE
    ;

typeFieldDecl
    : ID COLON typeDirective arraySpecifier? SEMI?
    ;

declarationField
    : complexId COLON typeDirective arraySpecifier? SEMI
    ;

typeDirective
    : primitiveType
    | ID
    ;

primitiveType
    : BYTE | WORD | DWORD | QUWORD | REAL | POINTER
    ;

arraySpecifier
    : (LBRACK INT RBRACK)+
    ;
arrayInit
    : complexId EQUETE arrayMatrix SEMI?
    ;

initialData
    : complexId EQUETE value SEMI?
    | complexId EQUETE complexId SEMI?
    ;

arrayMatrix
    : LPRNTHESIS valueList RPRNTHESIS
    ;

valueList
    : valueOrArray (COMMA valueOrArray)*
    ;

valueOrArray
    : value
    | arrayMatrix
    ;

value
    : signedInt | signedFloat | STRING_LITERAL | ID | HEX
    ;

line
    : labelDef (instruction | directive)

    | (instruction | directive)
    | labelDef
    | SEMI
    ;

directive
    : DIR_LABOFFSET LPRNTHESIS ID RPRNTHESIS
    | DIR_LABADDR   LPRNTHESIS ID RPRNTHESIS
    | DIR_SYMADDR   LPRNTHESIS (complexId | ID | register) RPRNTHESIS
    | DIR_SIZE LPRNTHESIS complexId RPRNTHESIS
    | DIR_INC LPRNTHESIS INT RPRNTHESIS
    | DIR_DEC LPRNTHESIS ID RPRNTHESIS
    | DIR_RES LPRNTHESIS INT RPRNTHESIS
    | DIR_DEF LPRNTHESIS ID RPRNTHESIS
    ;

instruction
    : nop | addrh | addrl | ldr | ldw | ldb | ldri | ldwi | ldbi | ldphy

    | sdr | sdw | sdb | sdri | sdwi | sdbi | sdphy
    | and_ | andi | andm | nandm | or_ | ori | orm | xor_ | xori | xorm | not_
    | shl | shli | shr | shri | sar | sari | sbit | cbit | rbit
    | add_ | addi | addm | sub_ | subi | subm | mul_ | muli | mulm | div_ | divi | divm
    | addf | addfi | addfm | subf | subfi | subfm | mulf | mulfi | mulfm | divf | divfi | divfm
    | mov | movi | movf | movif | movrf | movfr | movarr
    | jmpi | jmp | jtrue | jflse | jisbit | jnobit | jismsk | jneql
    | jgre | jgref | jgeq | jgeqf | jleq | jleqf
    | push | pop | call | ret | rwcntx |  extfn | modeInstr
    ;

modeInstr : MODE INT SEMI? ;
nop       : NOP (register | ID | INT)? SEMI ;
addrh     : ADDRH register (complexId | INT | directive) SEMI ;
addrl     : ADDRL register (complexId | INT | directive) SEMI ;

// The offset and the step of LDR LDW LDB SDR SDW SDB:  "R1 4"  "R1 4 ++"  "R1 ++ 4"  "R1 --"  "R1 ++"
// ++ / -- move the address register after the access (by the number, or by the size of the access when there is none).
memarg
    : stepop offset?
    | offset stepop?
    ;
stepop : INCREMENT | DECREMENT ;
offset : INT | directive ;

ldr       : LDR register register memarg? SEMI ;
ldw       : LDW register register memarg? SEMI ;
ldb       : LDB register register memarg? SEMI ;

ldri      : LDRI register (complexId | INT) SEMI ;
ldwi      : LDWI register (complexId | INT) SEMI ;
ldbi      : LDBI register (complexId | INT) SEMI ;
ldphy     : LDPHY register register SEMI ;

sdr       : SDR register register memarg? SEMI ;
sdw       : SDW register register memarg? SEMI ;
sdb       : SDB register register memarg? SEMI ;

sdri      : SDRI register (complexId | INT) SEMI ;
sdwi      : SDWI register (complexId | INT) SEMI ;
sdbi      : SDBI register (complexId | INT) SEMI ;
sdphy     : SDPHY register register SEMI ;
and_      : AND register register register SEMI ;
andi      : ANDI register INT INT SEMI ;
andm      : ANDM register (complexId | INT)? SEMI ;
nandm     : NANDM register (complexId | INT)? SEMI ;
or_       : OR register register register SEMI ;
ori       : ORI register INT INT SEMI ;
orm       : ORM register (complexId | INT)? SEMI ;
xor_      : XOR register register register SEMI ;
xori      : XORI register INT INT SEMI ;
xorm      : XORM register (complexId | INT)? SEMI ;
not_      : NOT register register SEMI ;
shl       : SHL register register register SEMI ;
shli      : SHLI register INT INT SEMI ;
shr       : SHR register register register SEMI ;
shri      : SHRI register INT INT SEMI ;
sar       : SAR register register register SEMI ;
sari      : SARI register INT INT SEMI ;
sbit      : SBIT register bit SEMI ;
cbit      : CBIT register bit SEMI ;
rbit      : RBIT register bit SEMI ;
add_      : ADD register register register SEMI ;
addi      : ADDI register (signedInt | directive) SEMI ;
addm      : ADDM register (complexId | INT | directive) SEMI ;
sub_      : SUB register register register SEMI ;
subi      : SUBI register (signedInt | directive) SEMI ;
subm      : SUBM register (complexId | INT | directive)? SEMI ;
mul_      : MUL register register register SEMI ;
muli      : MULI register (signedInt | directive) SEMI ;
mulm      : MULM register (complexId | INT | directive)? SEMI ;
div_      : DIV register register register SEMI ;
divi      : DIVI register (signedInt | directive) SEMI ;
divm      : DIVM register (complexId | INT | directive)? SEMI ;
addf      : ADDF register register register SEMI ;
addfi     : ADDFI register FLOAT SEMI ;
addfm     : ADDFM register (complexId | INT | directive)? SEMI ;
subf      : SUBF register register register SEMI ;
subfi     : SUBFI register FLOAT SEMI ;
subfm     : SUBFM register (complexId | INT | directive)? SEMI ;
mulf      : MULF register register register SEMI ;
mulfi     : MULFI register FLOAT SEMI ;
mulfm     : MULFM register (complexId | INT | directive)? SEMI ;
divf      : DIVF register register register SEMI ;
divfi     : DIVFI register FLOAT SEMI ;
divfm     : DIVFM register (complexId | INT | directive)? SEMI ;
mov       : MOV register register SEMI ;
movi      : MOVI register (signedInt | directive) SEMI ;
movf      : MOVF register register SEMI ;
movif     : MOVIF register FLOAT SEMI ;
movrf     : MOVRF register register SEMI ;
movfr     : MOVFR register register SEMI ;
movarr    : MOVARR register register register SEMI ;
jmpi      : JMPI (ID | INT) SEMI ;
jmp       : JMP register SEMI ;
jtrue     : JTRUE register (ID | INT) SEMI ;
jflse     : JFLSE register (ID | INT) SEMI ;
jisbit    : JISBIT register bit (ID | INT) SEMI ;
jnobit    : JNOBIT register bit (ID | INT) SEMI ;
jismsk    : JISMSK register register (ID | INT) SEMI ;
jneql     : JNEQL register register (ID | INT) SEMI ;
jgre      : JGRE register register (ID | INT) SEMI ;
jgref     : JGREF register register (ID | INT) SEMI ;
jgeq      : JGEQ register register (ID | INT) SEMI ;
jgeqf     : JGEQF register register (ID | INT) SEMI ;
jleq      : JLEQ register register (ID | INT) SEMI ;
jleqf     : JLEQF register register (ID | INT) SEMI ;
push      : PUSH register SEMI ;
pop       : POP register SEMI ;
rwcntx    : RWCNTX (READ | WRITE | RDCD | WRCD| PSHR| POPR) (INT | register | directive | complexId) SEMI ;
call      : CALL (ID | INT) SEMI ;
ret       : RET SEMI ;
extfn     : EXTFN register register? register? INT SEMI ;

register
    : R0 | R1 | R2 | R3 | R4 | R5 | R6 | R7 | CNXT | PC | FP | SP | LP

    | R13 | R14 | R15 | R16 | R17 | R18 | R19 | R20 | R21 | R22 | R23
    | R24 | R25 | R26 | R27 | R28 | R29 | R30 | R31
    ;

complexId
    : ID ( (DOT ID) | (LBRACK (INT | ID) RBRACK) )*
    ;

bit : INT   ;
signedInt   :   MINUS? INT ;
signedFloat : MINUS? FLOAT ;
labelDef : ID COLON ;
