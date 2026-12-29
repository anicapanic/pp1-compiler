# MicroJava Compiler

A compiler for MicroJava, a small Java-like teaching language, written in Java. It translates a `.mj` source file into bytecode for the MicroJava virtual machine. Developed as the course project for Compilers 1 (Programski prevodioci 1) at the School of Electrical Engineering, University of Belgrade (ETF).

## Features

- **Types**: `int`, `char`, `bool`, arrays and `set` (a set of integers)
- **Declarations**: constants, global and local variables, methods with parameters
- **Expressions**: arithmetic with operator precedence, unary minus, method calls, array creation and indexing
- **Conditions**: relational operators and short-circuit `&&` / `||`
- **Control flow**: `if` / `else`, `do-while`, `break`, `continue`, `return`
- **Extended `do-while`**: the condition is optional, and a statement can run before each repetition: `do ... while (i < 5, i++);`
- **Sets**: `new set[n]`, `union`, and the built-in methods `add` and `addAll`
- **Map**: `f map arr` calls `f` on every element of an `int` array and sums the results
- **Input and output**: `read` and `print`, with an optional print width for `int`, `char` and `bool`
- **Other built-in methods**: `ord`, `chr`, `len`

Example:

```
program demo
int arr[];
set a, b, c;
{
    int twice(int x) { return x * 2; }

    void main() int i; {
        arr = new int[3];
        i = 0;
        do { arr[i] = i + 1; } while (i < 2, i++);
        print(twice map arr);   // 12
        print(eol);

        a = new set[3]; b = new set[2]; c = new set[5];
        addAll(a, arr);
        add(b, 3); add(b, 4);
        c = a union b;
        print(c);               // 1 2 3 4
    }
}
```

## Architecture

| Phase | Files | Role |
|---|---|---|
| Lexical analysis | `mjlexer.lex` | JFlex specification, turns source text into tokens |
| Syntax analysis | `mjparser.cup` | CUP grammar, builds the abstract syntax tree (AST) |
| Semantic analysis | `SemAnalyzer`, `ActParCnt` | Visits the AST, fills the symbol table, checks types and declarations |
| Code generation | `CodeGenerator` | Visits the AST again and emits MicroJava bytecode |
| Driver | `Compiler` | Sets up the symbol table and runs all phases in order |

A set is stored as an integer array whose first element holds the current number of elements. `add`, `addAll`, `ord`, `chr` and `len` are emitted as bytecode at the start of every compiled program.

## Project structure

```
spec/   lexer and parser specifications
src/    semantic analysis and code generation
test/   compiler entry point
```

## Building and running

This repository contains only the code I wrote. The libraries (JFlex, CUP, log4j, the symbol table and the MicroJava runtime), the logging setup (`Log4JUtils`, `log4j.xml`), the build script and the test programs are not included, so the project does not build on its own.

With those files in place:

1. Run JFlex on `spec/mjlexer.lex` to generate `Yylex`.
2. Run CUP on `spec/mjparser.cup` to generate `MJParser`, `sym` and the AST classes.
3. Compile the sources and run `rs.ac.bg.etf.pp1.Compiler`. It reads `test/program.mj` and writes `test/program.obj`.
4. Run `test/program.obj` with `rs.etf.pp1.mj.runtime.Run`.

## Limitations

- Classes, records, `for` loops and logical negation (`!`) are not implemented.
- Recursive calls are rejected when the method has parameters.
- `len` accepts sets but rejects arrays. For a set it returns the capacity, not the number of elements.
- `union` adds to the target set without clearing it first.
- After a syntax error the compiler stops instead of recovering. Lexical errors are only reported and do not stop compilation.
- Source files must use Windows (CRLF) line endings.
