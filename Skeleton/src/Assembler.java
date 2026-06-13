import java.util.HashMap;
import java.util.LinkedList;

public class Assembler {

    // Maps opcode names to their 5-bit binary strings
    private static final HashMap<String, String> opcodes = new HashMap<>();
    // Maps register names (r0-r31) to their 5-bit binary strings
    private static final HashMap<String, String> registers = new HashMap<>();
    // Instructions that use the call/return/branch format (opcode + 11-bit value)
    private static final HashMap<String, Boolean> callReturnFormat = new HashMap<>();

    static {
        opcodes.put("halt",       "00000");
        opcodes.put("add",        "00001");
        opcodes.put("and",        "00010");
        opcodes.put("multiply",   "00011");
        opcodes.put("leftshift",  "00100");
        opcodes.put("subtract",   "00101");
        opcodes.put("or",         "00110");
        opcodes.put("rightshift", "00111");
        opcodes.put("syscall",    "01000");
        opcodes.put("call",       "01001");
        opcodes.put("return",     "01010");
        opcodes.put("compare",    "01011");
        opcodes.put("ble",        "01100");
        opcodes.put("blt",        "01101");
        opcodes.put("bge",        "01110");
        opcodes.put("bgt",        "01111");
        opcodes.put("beq",        "10000");
        opcodes.put("bne",        "10001");
        opcodes.put("load",       "10010");
        opcodes.put("store",      "10011");
        opcodes.put("copy",       "10100");

        for (int i = 0; i < 32; i++) {
            registers.put("r" + i, toBinary(i, 5));
        }

        // These instructions use call/return format: opcode(5) + value(11)
        callReturnFormat.put("halt", true);
        callReturnFormat.put("syscall", true);
        callReturnFormat.put("call", true);
        callReturnFormat.put("return", true);
        callReturnFormat.put("ble", true);
        callReturnFormat.put("blt", true);
        callReturnFormat.put("bge", true);
        callReturnFormat.put("bgt", true);
        callReturnFormat.put("beq", true);
        callReturnFormat.put("bne", true);
    }

    public static String[] assemble(String[] input) {
        String[] result = new String[input.length];

        for (int i = 0; i < input.length; i++) {
            String[] parts = input[i].trim().toLowerCase().split("\\s+");
            String mnemonic = parts[0];
            String opcode = opcodes.get(mnemonic);

            if (callReturnFormat.containsKey(mnemonic)) {
                // Call/Return/Branch format: opcode(5) + value(11)
                int value = (parts.length > 1) ? Integer.parseInt(parts[1]) : 0;
                result[i] = opcode + toSignedBinary(value, 11);
            } else if (parts.length == 3 && parts[1].startsWith("r")) {
                // 2R format: opcode(5) + 0(1) + src_reg(5) + dst_reg(5)
                result[i] = opcode + "0" + registers.get(parts[1]) + registers.get(parts[2]);
            } else {
                // Immediate format: opcode(5) + 1(1) + imm(5, signed) + dst_reg(5)
                int imm = Integer.parseInt(parts[1]);
                result[i] = opcode + "1" + toSignedBinary(imm, 5) + registers.get(parts[2]);
            }
        }

        return result;
    }

    // Converts a non-negative integer to a binary string of the given width
    private static String toBinary(int value, int bits) {
        StringBuilder sb = new StringBuilder();
        for (int i = bits - 1; i >= 0; i--) {
            sb.append((value >> i) & 1);
        }
        return sb.toString();
    }

    // Converts an integer (possibly negative) to a two's complement binary string
    private static String toSignedBinary(int value, int bits) {
        if (value >= 0) {
            return toBinary(value, bits);
        } else {
            // Two's complement: add 2^bits to the negative value
            return toBinary((1 << bits) + value, bits);
        }
    }

    public static String[] finalOutput(String[] input) {
        // If odd number of lines, pad with a halt instruction
        String[] assembled = input;
        if (assembled.length % 2 != 0) {
            String[] padded = new String[assembled.length + 1];
            System.arraycopy(assembled, 0, padded, 0, assembled.length);
            padded[assembled.length] = "0000000000000000";
            assembled = padded;
        }
        // Merge consecutive pairs into 32-bit lines
        String[] result = new String[assembled.length / 2];
        for (int i = 0; i < result.length; i++) {
            result[i] = assembled[i * 2] + assembled[i * 2 + 1];
        }
        return result;
    }
}