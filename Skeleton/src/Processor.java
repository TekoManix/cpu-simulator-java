import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

public class Processor {
    private Memory mem;
    private InstructionCache iCache;
    private L2Cache l2Cache;

    public List<String> output = new LinkedList<>();
    public long clockCycles = 0;

    private Word32[] registers = new Word32[32];
    private ALU alu = new ALU();
    private int pc = 0;
    private boolean halted = false;
    private Stack<Integer> callStack = new Stack<>();

    // Current 16-bit instruction
    private Word16 currentInstruction = new Word16();

    // Decoded fields
    private int opcode;
    private boolean isCallReturnFormat;
    private boolean isImmediate;
    private int srcReg;
    private int dstReg;
    private int immediateValue;
    private int callReturnValue;

    // Operands and result
    private Word32 op1 = new Word32();
    private Word32 op2 = new Word32();
    private Word32 result = new Word32();

    public Processor(Memory m) {
        mem = m;
        iCache = new InstructionCache(m);
        l2Cache = new L2Cache(m);
        for (int i = 0; i < 32; i++) {
            registers[i] = new Word32();
        }
    }

    public void run() {
        halted = false;
        pc = 0;
        clockCycles = 0;
        while (!halted) {
            fetch();
            decode();
            execute();
            store();
        }
    }

    private void fetch() {
        int memAddr = pc / 2;
        Word32 memAddrWord = new Word32();
        TestConverter.fromInt(memAddr, memAddrWord);

        Word32 fullWord = new Word32();
        iCache.read(memAddrWord, fullWord);
        clockCycles += iCache.clockCycles;
        iCache.clockCycles = 0;

        currentInstruction = new Word16();
        if (pc % 2 == 0) {
            fullWord.getTopHalf(currentInstruction);
        } else {
            fullWord.getBottomHalf(currentInstruction);
        }
    }

    // Extract 'count' bits started at position 'start' from a Word16, MSB-first
    private int extractBits(Word16 instr, int start, int count) {
        int value = 0;
        Bit temp = new Bit(false);
        for (int i = 0; i < count; i++) {
            instr.getBitN(start + i, temp);
            if (temp.getValue()) {
                value += (1 << (count - 1 - i));
            }
        }
        return value;
    }

    // Sign-extend an unsigned value of the given bit-width to a Java int
    private int signExtend(int value, int bits) {
        if ((value & (1 << (bits - 1))) != 0) {
            value -= (1 << bits);
        }
        return value;
    }

    private void decode() {
        opcode = extractBits(currentInstruction, 0, 5);

        // Call/return format: halt(0), syscall(8), call(9), return(10), branches (12-17)
        isCallReturnFormat = (opcode == 0 || opcode == 8 || opcode == 9
                || opcode == 10 || (opcode >= 12 && opcode <= 17));

        op1 = new Word32();
        op2 = new Word32();
        result = new Word32();

        if (isCallReturnFormat) {
            callReturnValue = signExtend(extractBits(currentInstruction, 5, 11), 11);

            // For call and branches, prepare op1 = pc/2, op2 = offset for ALU address calculation
            if (opcode == 9 || (opcode >= 12 && opcode <= 17)) {
                TestConverter.fromInt(pc / 2, op1);
                TestConverter.fromInt(callReturnValue, op2);
            }
        } else {
            Bit bit5 = new Bit(false);
            currentInstruction.getBitN(5, bit5);
            isImmediate = bit5.getValue();

            if (isImmediate) {
                immediateValue = signExtend(extractBits(currentInstruction, 6, 5), 5);
                dstReg = extractBits(currentInstruction, 11, 5);
            } else {
                srcReg = extractBits(currentInstruction, 6, 5);
                dstReg = extractBits(currentInstruction, 11, 5);
            }

            // Prepare operands based on instruction type
            switch (opcode) {
                case 20: // copy
                    if (isImmediate) {
                        TestConverter.fromInt(immediateValue, op1);
                    } else {
                        registers[srcReg].copy(op1);
                    }
                    break;
                case 19: // store
                    if (isImmediate) {
                        TestConverter.fromInt(immediateValue, op1);
                        registers[dstReg].copy(op2);
                    } else {
                        registers[srcReg].copy(op1);
                        registers[dstReg].copy(op2);
                    }
                    break;
                case 18: // load
                    registers[dstReg].copy(op1);
                    if (isImmediate) {
                        TestConverter.fromInt(immediateValue, op2);
                    } else {
                        registers[dstReg].copy(op2);
                    }
                    break;
                default: // ALU ops
                    registers[dstReg].copy(op1);
                    if (isImmediate) {
                        TestConverter.fromInt(immediateValue, op2);
                    } else {
                        registers[srcReg].copy(op2);
                    }
                    break;
            }
        }
    }

    // Set the ALU's instruction word so it executes the right operation
    private void setALUInstruction(int opcode) {
        Bit t = new Bit(true);
        Bit f = new Bit(false);
        for (int i = 0; i < 5; i++) {
            alu.instruction.setBitN(i, ((opcode >> (4 - i)) & 1) == 1 ? t : f);
        }
    }

    private void addALUCycles(int opcode) {
        switch (opcode) {
            case 3: // multiply
                clockCycles += 10;
                break;
            case 1: case 2: case 5: case 6: case 7: // add, and, subtract, or, rightshift
                clockCycles += 2;
                break;
            case 4: // leftshift
                clockCycles += 2;
                break;
            case 11: // compare
                clockCycles += 2;
                break;
        }
    }

    private void execute() {
        switch (opcode) {
            case 0: // halt
                halted = true;
                break;
            case 8: // syscall
                if (callReturnValue == 0) {
                    printReg();
                } else if (callReturnValue == 1) {
                    printMem();
                }
                break;
            case 9: // call
                callStack.push(pc / 2 + 1);
                op1.copy(alu.op1);
                op2.copy(alu.op2);
                alu.result = new Word32();
                setALUInstruction(opcode);
                alu.doInstruction();
                alu.result.copy(result);
                clockCycles += 2; // ALU operation cost
                break;
            case 10: // return
                break;
            case 18: // load
                Word32 loadAddr = new Word32();
                Adder.add(op1, op2, loadAddr);
                clockCycles += 2; // add operation

                Word32 loadResult = new Word32();
                l2Cache.read(loadAddr, loadResult);
                clockCycles += l2Cache.clockCycles;
                l2Cache.clockCycles = 0;
                loadResult.copy(result);
                break;
            case 19: // store (memory)
                Word32 storeAddr = new Word32();
                Adder.add(op2, new Word32(), storeAddr);
                clockCycles += 2;

                l2Cache.write(storeAddr, op1);
                clockCycles += l2Cache.clockCycles;
                l2Cache.clockCycles = 0;
                break;
            case 20: // copy
                op1.copy(result);
                break;
            default: // ALU operations
                op1.copy(alu.op1);
                op2.copy(alu.op2);
                alu.result = new Word32();
                setALUInstruction(opcode);
                alu.doInstruction();
                alu.result.copy(result);
                addALUCycles(opcode);
                break;
        }
    }

    private void store() {
        switch (opcode) {
            case 0: // halt — nothing to do
                break;
            case 8: // syscall
                pc++;
                break;
            case 9: // call — jump to target pair
                pc = TestConverter.toInt(result) * 2;
                break;
            case 10: // return — pop return address
                pc = callStack.pop() * 2;
                break;
            case 12: // ble
                if (alu.less.getValue() || alu.equal.getValue()) {
                    pc = TestConverter.toInt(result) * 2;
                } else { pc++; }
                break;
            case 13: // blt
                if (alu.less.getValue()) {
                    pc = TestConverter.toInt(result) * 2;
                } else { pc++; }
                break;
            case 14: // bge
                if (!alu.less.getValue()) {
                    pc = TestConverter.toInt(result) * 2;
                } else { pc++; }
                break;
            case 15: // bgt
                if (!alu.less.getValue() && !alu.equal.getValue()) {
                    pc = TestConverter.toInt(result) * 2;
                } else { pc++; }
                break;
            case 16: // beq
                if (alu.equal.getValue()) {
                    pc = TestConverter.toInt(result) * 2;
                } else { pc++; }
                break;
            case 17: // bne
                if (!alu.equal.getValue()) {
                    pc = TestConverter.toInt(result) * 2;
                } else { pc++; }
                break;
            case 11: // compare — only sets flags, no register write
                pc++;
                break;
            case 18: // load
            case 20: // copy
                result.copy(registers[dstReg]);
                pc++;
                break;
            case 19: // store (memory) — no register write
                pc++;
                break;
            default: // ALU result → destination register
                result.copy(registers[dstReg]);
                pc++;
                break;
        }
    }

    private void printReg() {
        for (int i = 0; i < 32; i++) {
            var line = "r" + i + ":" + registers[i].toString();
            output.add(line);
            System.out.println(line);
        }
    }

    private void printMem() {
        for (int i = 0; i < 1000; i++) {
            Word32 addr = new Word32();
            TestConverter.fromInt(i, addr);
            Word32 value = new Word32();
            l2Cache.read(addr, value);
            clockCycles += l2Cache.clockCycles;
            l2Cache.clockCycles = 0;
            var line = i + ":" + value + "(" + TestConverter.toInt(value) + ")";
            output.add(line);
            System.out.println(line);
        }
    }
}