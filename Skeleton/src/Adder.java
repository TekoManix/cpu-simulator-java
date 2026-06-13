public class Adder {
    public static void subtract(Word32 a, Word32 b, Word32 result) {
        // a - b = a + NOT(b) + 1 (two's complement subtraction
        //The +1 is achieved by setting initial carry to true
        Word32 notB = new Word32();
        b.not(notB);

        Bit carry = new Bit(true);
        Bit bitA = new Bit(false);
        Bit bitB = new Bit(false);
        Bit xorAB = new Bit(false);
        Bit andAB = new Bit(false);
        Bit andCarryXor =  new Bit(false);

        for (int i = 31; i >= 0; i--) {
            a.getBitN(i, bitA);
            notB.getBitN(i, bitB);

            // sum = bitA XOR bitB XOR carry
            Bit.xor(bitA, bitB, xorAB);
            Bit sum = new Bit(false);
            Bit.xor(xorAB, carry, sum);
            result.setBitN(i, sum);

            // carry = (bitA AND bitB) OR (carry AND (bitA XOR bitB))
            Bit.and(bitA, bitB, andAB);
            Bit.and(carry, xorAB, andCarryXor);
            Bit.or(andAB, andCarryXor, carry);
        }
    }

    public static void add(Word32 a, Word32 b, Word32 result) {
        Bit carry = new Bit(false);
        Bit bitA = new Bit(false);
        Bit bitB = new Bit(false);
        Bit xorAB = new Bit(false);
        Bit andAB = new Bit(false);
        Bit andCarryXor =  new Bit(false);

        // Ripple carry: iterate from LSB (index 31 to MSB (index 0)
        for (int i = 31; i >= 0; i--) {
            a.getBitN(i, bitA);
            b.getBitN(i, bitB);

            // sum = bitA XOR bitB XOR carry
            Bit.xor(bitA, bitB, xorAB);
            Bit sum = new Bit(false);
            Bit.xor(xorAB, carry, sum);
            result.setBitN(i, sum);

            // carry = (bitA AND bitB) OR (carry AND (bitA XOR bitB))
            Bit.and(bitA, bitB, andAB);
            Bit.and(carry, xorAB, andCarryXor);
            Bit.or(andAB, andCarryXor, carry);
        }
    }
}
