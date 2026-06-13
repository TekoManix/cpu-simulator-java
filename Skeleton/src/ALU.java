public class ALU {
    public Word16 instruction = new Word16();
    public Word32 op1 = new Word32();
    public Word32 op2 = new Word32();
    public Word32 result = new Word32();
    public Bit less = new Bit(false);
    public Bit equal = new Bit(false);

    public void doInstruction()
    {
        int opcode = 0;
        Bit temp = new Bit(false);
        for (int i = 0; i < 5; i++) {
            instruction.getBitN(i, temp);
            if (temp.getValue()) {
                opcode += (1 << (4 - i));
            }
        }

        switch (opcode) {
            case 1:
                Adder.add(op1, op2, result);
                break;
            case 2:
                op1.and(op2, result);
                break;
            case 3:
                Word32 mulResult = new Word32();
                Multiplier.multiply(op1, op2, mulResult);
                mulResult.copy(result);
                break;
            case 4:
                Shifter.LeftShift(op1, shiftAmount(), result);
                break;
            case 5:
                Adder.subtract(op1, op2, result);
                break;
            case 6:
                op1.or(op2, result);
                break;
            case 7:
                Shifter.RightShift(op1, shiftAmount(), result);
                break;
            case 11:
                Word32 diff = new Word32();
                Adder.subtract(op1, op2, diff);
                Bit sign = new Bit(false);
                diff.getBitN(0, sign);
                less.assign(sign.getValue() ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
                boolean isZero = true;
                Bit check = new Bit(false);
                for (int i = 0; i < 32; i++) {
                    diff.getBitN(i, check);
                    if (check.getValue()) {
                        isZero = false;
                        break;
                    }
                }
                equal.assign(isZero ? Bit.boolValues.TRUE : Bit.boolValues.FALSE);
                break;
            case 9:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
                Adder.add(op1, op2, result);
                break;
        }
    }

    private int shiftAmount() {
        int amount = 0;
        Bit temp = new Bit(false);
        for (int i = 27; i < 32; i++) {
            op2.getBitN(i, temp);
            if (temp.getValue()) {
                amount += (1 << (31 - i));
            }
        }

        return amount;
    }
}
