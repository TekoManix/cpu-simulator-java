public class Shifter {
    public static void LeftShift(Word32 source, int amount, Word32 result) {
        amount = amount & 0x1F; // only lowest 5 bits
        Bit temp = new Bit(false);
        Bit zero = new Bit(false);
        for (int i = 0; i < 32; i++) {
            if (i + amount < 32) {
                source.getBitN(i + amount, temp);
                result.setBitN(i, temp);
            } else  {
                result.setBitN(i, zero);
            }
        }

    }

    public static void RightShift(Word32 source, int amount, Word32 result) {
        amount = amount & 0x1F;
        Bit temp = new Bit(false);
        Bit zero = new Bit(false);
        for (int i = 0; i < 32; i++) {
            if (i - amount >= 0) {
                source.getBitN(i - amount, temp);
                result.setBitN(i, temp);
            } else   {
                result.setBitN(i, zero);
            }
        }
    }
}
