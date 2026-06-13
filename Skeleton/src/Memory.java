public class Memory {
    public Word32 address= new Word32();
    public Word32 value = new Word32();

    private final Word32[] dram= new Word32[1000];

    public int addressAsInt() {
        int val = 1, retVal = 0;
        Bit cur = new Bit(false);
        for (int i = 31; i > 0; i--) {
            address.getBitN(i, cur);
            if (cur.getValue())
                retVal += val;
            val *= 2;
        }
        return retVal;
    }

    public Memory() {
        for (int i = 0; i < 1000; i++) {
            dram[i] = new Word32();
        }
    }

    public void read() {
        int addr = addressAsInt();
        dram[addr].copy(value);
    }

    public void write() {
        int addr =  addressAsInt();
        value.copy(dram[addr]);
    }

    public void load(String[] data) {
        Bit t = new Bit(true);
        Bit f = new Bit(false);
        for (int i = 0; i < data.length; i++) {
            if (data[i].length() != 32) {
                throw new RuntimeException("Invalid data length: expected 32, got " + data[i].length());
            }
            for (int j = 0; j < 32; j++) {
                dram[i].setBitN(j, data[i].charAt(j) == '1' ? t : f);
            }
        }
    }
}
