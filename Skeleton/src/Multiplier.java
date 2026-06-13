public class Multiplier {
    public static void multiply(Word32 a, Word32 b, Word32 result) {
        // Shift-and-add: iterate from LSB (bit 31) to MSB (bit 0)
        Bit bitB = new Bit(false);
        Word32 shiftedA = new Word32();
        a.copy(shiftedA);

        for (int i = 31; i >= 0; i--) {
            b.getBitN(i, bitB);
            if (bitB.getValue()) {
                Adder.add(result, shiftedA, result);
            }

            if (i > 0) {
                Word32 temp = new Word32();
                Shifter.LeftShift(shiftedA, 1, temp);
                temp.copy(shiftedA);
            }
        }
    }
}
