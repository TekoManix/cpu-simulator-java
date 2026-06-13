public class Bit {
    public enum boolValues { FALSE, TRUE }

    private boolean value;

    public Bit(boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    public void assign(boolValues value) {
        if (value == boolValues.TRUE) {
            this.value = true;
        } else {
            this.value = false;
        }
    }

    public void and(Bit b2, Bit result) {
        and(this, b2, result);
    }

    public static void and(Bit b1, Bit b2, Bit result) {
        // AND: only true if both are true
        if (b1.getValue()) {
            if (b2.getValue()) {
                result.assign(boolValues.TRUE);
            } else {
                result.assign(boolValues.FALSE);
            }
        } else {
            result.assign(boolValues.FALSE);
        }
    }

    public void or(Bit b2, Bit result) {
        or(this, b2, result);
    }

    public static void or(Bit b1, Bit b2, Bit result) {
        // OR: true if either is true
        if (b1.getValue()) {
            result.assign(boolValues.TRUE);
        } else if (b2.getValue()) {
            result.assign(boolValues.TRUE);
        } else {
            result.assign(boolValues.FALSE);
        }
    }

    public void xor(Bit b2, Bit result) {
        xor(this, b2, result);
    }

    public static void xor(Bit b1, Bit b2, Bit result) {
        // XOR: true if exactly one is true
        if (b1.getValue()) {
            if (b2.getValue()) {
                result.assign(boolValues.FALSE);
            } else {
                result.assign(boolValues.TRUE);
            }
        } else {
            if (b2.getValue()) {
                result.assign(boolValues.TRUE);
            } else {
                result.assign(boolValues.FALSE);
            }
        }
    }

    public static void not(Bit b2, Bit result) {
        // NOT: flip the value
        if (b2.getValue()) {
            result.assign(boolValues.FALSE);
        } else {
            result.assign(boolValues.TRUE);
        }
    }

    public void not(Bit result) {
        not(this, result);
    }

    public String toString() {
        if (value) {
            return "1";
        } else {
            return "0";
        }
    }
}
