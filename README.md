# ICSI404 — CPU Simulator

A Java implementation of a custom CPU with a 16-bit instruction set, 32-bit registers, two-level cache hierarchy, and an assembly language assembler.

## Project Structure

```
src/
├── Bit.java              # 1-bit abstraction with AND/OR/XOR/NOT
├── Word16.java           # 16-bit word (array of Bit)
├── Word32.java           # 32-bit word with bitwise ops and half-word splits
├── Adder.java            # Ripple-carry adder/subtractor
├── Shifter.java          # Left/right shift (0–31 positions)
├── Multiplier.java       # Shift-and-add multiplication
├── ALU.java              # Arithmetic Logic Unit (opcodes 1–7, 11)
├── Memory.java           # 1000×32-bit DRAM
├── InstructionCache.java # L1 instruction cache (8 words/line)
├── L2Cache.java          # L2 data cache (4 lines × 8 words, LRU)
├── Assembler.java        # Assembly mnemonic → 16-bit binary
├── TestConverter.java    # Java int ↔ Word32 conversion
├── Processor.java        # Base CPU (fetch-decode-execute-store)
├── ProcessorNoCache.java # Processor without caching
├── ProcessorICOnly.java  # Processor with instruction cache only
└── ProcessorICandL2.java # Processor with L1 + L2 cache
```

## Instruction Set Architecture

**16-bit instruction format — two variants:**

| Format | Bits [0–4] | Bit [5] | Bits [6–10] | Bits [11–15] |
|--------|-----------|---------|-------------|--------------|
| ALU/Mem | opcode | 0=reg / 1=imm | src or immediate | dest reg |
| Branch/Call | opcode | — | signed immediate (11 bits) | — |

**Opcodes:**

| Code | Mnemonic | Description |
|------|----------|-------------|
| 0 | halt | Stop execution |
| 1 | add | rd = rs + src |
| 2 | and | rd = rs & src |
| 3 | multiply | rd = rs × src |
| 4 | leftshift | rd = rs << src |
| 5 | subtract | rd = rs − src |
| 6 | or | rd = rs \| src |
| 7 | rightshift | rd = rs >> src |
| 8 | syscall | 0=print regs, 1=print mem |
| 9 | call | Push PC, jump to label |
| 10 | return | Pop PC from call stack |
| 11 | compare | Set less/equal flags |
| 12 | ble | Branch if ≤ |
| 13 | blt | Branch if < |
| 14 | bge | Branch if ≥ |
| 15 | bgt | Branch if > |
| 16 | beq | Branch if = |
| 17 | bne | Branch if ≠ |
| 18 | load | rd = mem[rs] |
| 19 | store | mem[rd] = rs |
| 20 | copy | rd = rs |

## Clock Cycle Costs

| Operation | Cycles |
|-----------|--------|
| ALU (add, sub, and, or, shift) | 2 |
| Multiply | 10 |
| Compare | 2 |
| Instruction cache hit | 10 |
| Instruction cache miss | 350 |
| L2 cache hit | 20 |
| L2 cache miss | 360 |

## Registers

32 general-purpose 32-bit registers (`r0`–`r31`) plus a program counter and call stack.

## Building & Running

Open in **IntelliJ IDEA** — the `.iml` project file is included.

Dependencies are declared in `Skeleton.iml`:
- JUnit Jupiter 5.8.1 (for tests)

Run tests via IntelliJ or any JUnit 5-compatible runner.

## Example: Writing a Program

```java
String[] program = {
    "copy 1 r1",       // r1 = 1
    "copy 0 r2",       // r2 = 0
    "add r1 r2 r2",    // r2 = r1 + r2
    "halt"
};
Memory mem = new Memory();
Assembler.assemble(program, mem);
Processor cpu = new Processor(mem);
cpu.run();
```

## Tests

| Test File | Coverage |
|-----------|----------|
| `BitTest.java` | Bit logic ops |
| `Word16Test.java` / `Word32Test.java` | Word operations |
| `AdderTest.java` / `MultiplierTest.java` / `ShifterTest.java` | Arithmetic units |
| `ALUTest.java` | ALU opcodes |
| `MemoryTest.java` | Load/store |
| `AssemblerTest.java` | Assembler encoding |
| `ProcessorTest.java` | Full programs (add, Fibonacci, power) |
| `CacheTest.java` / `CacheComparativeTests.java` | Cache performance |

Cache benchmark results are documented in `CacheResults.docx`.
