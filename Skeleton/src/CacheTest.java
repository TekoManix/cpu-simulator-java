import org.junit.jupiter.api.Test;

public class CacheTest {

    private static Processor runProgram(String[] program) {
        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);
        var m = new Memory();
        m.load(merged);
        var p = new Processor(m);
        p.run();
        return p;
    }

    @Test
    public void testSum1To100() {
        // Sum 1-100 in a loop
        String[] program = {
                "copy 0 r0",        // r0 = sum (accumulator)
                "copy 1 r1",        // r1 = counter
                "copy 100 r2",      // r2 = limit
                "add r0 r1",        // r0 += r1
                "add 1 r1",         // r1++
                "compare r1 r2",    // compare counter to limit
                "ble -2",           // if <=, loop back
                "syscall 0",        // print registers
                "halt"
        };
        var p = runProgram(program);
        System.out.println("Sum 1-100: Cycles = " + p.clockCycles);
        // Expected sum = 5050
    }

    @Test
    public void testArraySum() {
        // Create array in memory and sum it
        String[] program = {
                "copy 200 r10",     // r10 = array start address
                "copy 0 r0",        // r0 = sum
                "copy 0 r1",        // r1 = index
                "copy 100 r2",      // r2 = array size

                // Initialize array
                "copy 1 r3",        // r3 = value to store
                "store r3 r10",     // store at address
                "add 1 r10",        // increment address
                "add 1 r3",         // increment value
                "add 1 r1",         // increment index
                "compare r1 r2",    // compare index to size
                "blt -4",           // loop if <

                // Sum array
                "copy 200 r10",     // r10 = array start
                "copy 0 r1",        // r1 = index
                "copy 0 r0",        // r0 = sum
                "load r10 r3",      // load from array
                "add r3 r0",        // add to sum
                "add 1 r10",        // next address
                "add 1 r1",         // next index
                "compare r1 r2",    // compare
                "blt -4",           // loop

                "syscall 0",        // print
                "halt"
        };
        var p = runProgram(program);
        System.out.println("Array Sum: Cycles = " + p.clockCycles);
    }

    @Test
    public void testLinkedListSum() {
        // Create linked list and sum it
        String[] program = {
                "copy 300 r10",     // r10 = list head
                "copy 0 r0",        // r0 = sum
                "copy 0 r1",        // r1 = counter
                "copy 100 r2",      // r2 = size

                // Build list
                "copy 1 r3",        // r3 = value
                "store r3 r10",     // store value
                "add 1 r10",        // next node address
                "add 1 r3",         // next value
                "add 1 r1",         // counter++
                "compare r1 r2",    // done?
                "blt -4",           // loop

                // Sum list
                "copy 300 r10",     // back to head
                "copy 0 r1",        // reset counter
                "copy 0 r0",        // reset sum
                "load r10 r3",      // load value
                "add r3 r0",        // add to sum
                "add 1 r10",        // next node
                "add 1 r1",         // counter++
                "compare r1 r2",    // done?
                "blt -4",           // loop

                "syscall 0",
                "halt"
        };
        var p = runProgram(program);
        System.out.println("Linked List Sum: Cycles = " + p.clockCycles);
    }
}