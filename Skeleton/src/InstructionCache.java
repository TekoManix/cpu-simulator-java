public class InstructionCache {
    private Word32[] cacheData = new Word32[8];
    private Word32 cachedAddress = new Word32();
    private boolean isValid = false;
    private Memory mainMemory;

    public long clockCycles = 0;

    public InstructionCache(Memory mem) {
        mainMemory = mem;
        for (int i = 0; i < 8; i++) {
            cacheData[i] = new Word32();
        }
    }

    public void read(Word32 address, Word32 result) {
        int addrInt = addressAsInt(address);
        int cacheAddrInt = addressAsInt(cachedAddress);
        int lineStart = (addrInt / 8) * 8;

        // Check if address is in current cache line
        if (isValid && cacheAddrInt == lineStart) {
            // Cache hit - 10 cycles
            clockCycles += 10;
            int offset = addrInt - lineStart;
            cacheData[offset].copy(result);
        } else {
            // Cache miss - 350 cycles (10 to check + 340 to fill)
            clockCycles += 350;
            fillCacheLine(lineStart);
            int offset = addrInt - lineStart;
            cacheData[offset].copy(result);
        }
    }

    private void fillCacheLine(int startAddress) {
        TestConverter.fromInt(startAddress, cachedAddress);
        isValid = true;

        for (int i = 0; i < 8; i++) {
            Word32 addr = new Word32();
            TestConverter.fromInt(startAddress + i, addr);
            addr.copy(mainMemory.address);
            mainMemory.read();
            mainMemory.value.copy(cacheData[i]);
        }
    }

    private int addressAsInt(Word32 addr) {
        int val = 1, retVal = 0;
        Bit cur = new Bit(false);
        for (int i = 31; i > 0; i--) {
            addr.getBitN(i, cur);
            if (cur.getValue())
                retVal += val;
            val *= 2;
        }
        return retVal;
    }
}