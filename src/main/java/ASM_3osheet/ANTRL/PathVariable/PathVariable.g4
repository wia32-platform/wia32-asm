grammar PathVariable;

path
    : IDENTIFIER pathTail* EOF
    ;

pathTail
    : '.' IDENTIFIER
    | indexing+
    ;

indexing
    : '[' index ']'
    ;

index
    : INT
    | STRING_LITERAL
    ;

IDENTIFIER
    : [a-zA-Z_][a-zA-Z0-9_]*
    ;

INT
    : [0-9]+
    ;

STRING_LITERAL
    : '"' ( '\\' . | ~["\\\r\n] )* '"'
    ;

WS
    : [ \t\f\r\n]+ -> skip
    ;
