public class L2Cache {
    private static final int NUM_LINES = 4;
    private static final int LINE_SIZE = 8;

    private Word32[][] cacheData = new Word32[NUM_LINES][LINE_SIZE];
    private Word32[] cachedAddresses = new Word32[NUM_LINES];
    private boolean[] isValid = new boolean[NUM_LINES];
    private int[] accessOrder = new int[NUM_LINES]; // For LRU eviction
    private int accessCounter = 0;
    private Memory mainMemory;

    public long clockCycles = 0;

    public L2Cache(Memory mem) {
        mainMemory = mem;
        for (int i = 0; i < NUM_LINES; i++) {
            cachedAddresses[i] = new Word32();
            for (int j = 0; j < LINE_SIZE; j++) {
                cacheData[i][j] = new Word32();
            }
            isValid[i] = false;
            accessOrder[i] = -1;
        }
    }

    public void read(Word32 address, Word32 result) {
        int addrInt = addressAsInt(address);
        int lineStart = (addrInt / LINE_SIZE) * LINE_SIZE;

        int lineIndex = findLine(lineStart);
        if (lineIndex != -1) {
            // L2 hit - 20 cycles
            clockCycles += 20;
            int offset = addrInt - lineStart;
            cacheData[lineIndex][offset].copy(result);
            accessOrder[lineIndex] = accessCounter++;
        } else {
            // L2 miss - 360 cycles (20 to check + 340 to fill from main memory)
            clockCycles += 360;
            fillLine(lineStart);
            lineIndex = findLine(lineStart);
            int offset = addrInt - lineStart;
            cacheData[lineIndex][offset].copy(result);
            accessOrder[lineIndex] = accessCounter++;
        }
    }

    public void write(Word32 address, Word32 value) {
        int addrInt = addressAsInt(address);
        int lineStart = (addrInt / LINE_SIZE) * LINE_SIZE;

        int lineIndex = findLine(lineStart);
        if (lineIndex != -1) {
            // L2 hit - 20 cycles
            clockCycles += 20;
            int offset = addrInt - lineStart;
            value.copy(cacheData[lineIndex][offset]);
            // Write through to main memory
            value.copy(mainMemory.value);
            address.copy(mainMemory.address);
            mainMemory.write();
            accessOrder[lineIndex] = accessCounter++;
        } else {
            // L2 miss - 360 cycles
            clockCycles += 360;
            fillLine(lineStart);
            lineIndex = findLine(lineStart);
            int offset = addrInt - lineStart;
            value.copy(cacheData[lineIndex][offset]);
            // Write through to main memory
            value.copy(mainMemory.value);
            address.copy(mainMemory.address);
            mainMemory.write();
            accessOrder[lineIndex] = accessCounter++;
        }
    }

    private int findLine(int lineStart) {
        for (int i = 0; i < NUM_LINES; i++) {
            if (isValid[i] && addressAsInt(cachedAddresses[i]) == lineStart) {
                return i;
            }
        }
        return -1;
    }

    private void fillLine(int startAddress) {
        // Find LRU line to evict
        int lineToReplace = 0;
        int minAccess = accessOrder[0];
        for (int i = 1; i < NUM_LINES; i++) {
            if (!isValid[i]) {
                lineToReplace = i;
                break;
            }
            if (accessOrder[i] < minAccess) {
                minAccess = accessOrder[i];
                lineToReplace = i;
            }
        }

        TestConverter.fromInt(startAddress, cachedAddresses[lineToReplace]);
        isValid[lineToReplace] = true;

        for (int i = 0; i < LINE_SIZE; i++) {
            Word32 addr = new Word32();
            TestConverter.fromInt(startAddress + i, addr);
            addr.copy(mainMemory.address);
            mainMemory.read();
            mainMemory.value.copy(cacheData[lineToReplace][i]);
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