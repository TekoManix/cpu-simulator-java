public class Word32 {

    private Bit[] bits;

    public Word32() {
        bits = new Bit[32];
        for (int i = 0; i < 32; i++) {
            bits[i] = new Bit(false);
        }
    }

    public Word32(Bit[] in) {
        bits = new Bit[32];
        for (int i = 0; i < 32; i++) {
            bits[i] = new Bit(in[i].getValue());
        }
    }

    public void getTopHalf(Word16 result) {
        for (int i = 0; i < 16; i++) {
            Bit temp = new Bit(false);
            getBitN(i, temp);
            result.setBitN(i, temp);
        }
    }

    public void getBottomHalf(Word16 result) {
        for (int i = 0; i < 16; i++) {
            Bit temp = new Bit(false);
            getBitN(i + 16, temp);
            result.setBitN(i, temp);
        }
    }

    public void copy(Word32 result) {
        for (int i = 0; i < 32; i++) {
            if (bits[i].getValue()) {
                result.bits[i].assign(Bit.boolValues.TRUE);
            } else {
                result.bits[i].assign(Bit.boolValues.FALSE);
            }
        }
    }

    public boolean equals(Word32 other) {
        return equals(this, other);
    }

    public static boolean equals(Word32 a, Word32 b) {
        for (int i = 0; i < 32; i++) {
            if (a.bits[i].getValue()) {
                if (!b.bits[i].getValue()) {
                    return false;
                }
            } else {
                if (b.bits[i].getValue()) {
                    return false;
                }
            }
        }
        return true;
    }

    public void getBitN(int n, Bit result) {
        if (bits[n].getValue()) {
            result.assign(Bit.boolValues.TRUE);
        } else {
            result.assign(Bit.boolValues.FALSE);
        }
    }

    public void setBitN(int n, Bit source) {
        if (source.getValue()) {
            bits[n].assign(Bit.boolValues.TRUE);
        } else {
            bits[n].assign(Bit.boolValues.FALSE);
        }
    }

    public void and(Word32 other, Word32 result) {
        and(this, other, result);
    }

    public static void and(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.and(a.bits[i], b.bits[i], result.bits[i]);
        }
    }

    public void or(Word32 other, Word32 result) {
        or(this, other, result);
    }

    public static void or(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.or(a.bits[i], b.bits[i], result.bits[i]);
        }
    }

    public void xor(Word32 other, Word32 result) {
        xor(this, other, result);
    }

    public static void xor(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.xor(a.bits[i], b.bits[i], result.bits[i]);
        }
    }

    public void not(Word32 result) {
        not(this, result);
    }

    public static void not(Word32 a, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.not(a.bits[i], result.bits[i]);
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Bit bit : bits) {
            sb.append(bit.toString());
            sb.append(",");
        }
        return sb.toString();
    }
}
