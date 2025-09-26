grammar rix;

// Parser Rules (start with lowercase)
program: statement* EOF;

statement: assignment
         | expression ';'?
         ;

assignment: ID '=' expression ';'?;

expression: NUMBER
          | STRING
          | BOOLEAN
          | ID
          ;

// Lexer Rules (start with uppercase)

// Keywords
DEF: 'def';
END: 'end';
IF: 'if';
ELSE: 'else';
TRUE: 'true';
FALSE: 'false';

// Literals
NUMBER: [0-9]+ ('.' [0-9]+)?;  // Supports integers and decimals
STRING: '"' (~["])* '"';       // Double-quoted strings
BOOLEAN: TRUE | FALSE;

// Identifiers
ID: [a-zA-Z_][a-zA-Z0-9_]*;

// Operators
ASSIGN: '=';
PLUS: '+';
SEMICOLON: ';';

// Whitespace and Comments
WS: [ \t\r\n]+ -> skip;        // Skip whitespace
COMMENT: '#' ~[\r\n]* -> skip; // Skip line comments
