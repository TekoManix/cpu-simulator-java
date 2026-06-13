import org.junit.jupiter.api.Test;

public class CacheComparativeTests {

    private static ProcessorNoCache runProgramNoCache(String[] program) {
        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);
        var m = new Memory();
        m.load(merged);
        var p = new ProcessorNoCache(m);
        p.run();
        return p;
    }

    private static ProcessorICOnly runProgramICOnly(String[] program) {
        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);
        var m = new Memory();
        m.load(merged);
        var p = new ProcessorICOnly(m);
        p.run();
        return p;
    }

    private static ProcessorICandL2 runProgramICandL2(String[] program) {
        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);
        var m = new Memory();
        m.load(merged);
        var p = new ProcessorICandL2(m);
        p.run();
        return p;
    }

    private static Processor runProgramICandL2Data(String[] program) {
        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);
        var m = new Memory();
        m.load(merged);
        var p = new Processor(m);
        p.run();
        return p;
    }

    @Test
    public void testSum1To100Comparative() {
        String[] program = {
                "copy 0 r0",
                "copy 1 r1",
                "copy 100 r2",
                "add r0 r1",
                "add 1 r1",
                "compare r1 r2",
                "ble -2",
                "syscall 0",
                "halt"
        };

        var pNoCache = runProgramNoCache(program);
        var pICOnly = runProgramICOnly(program);
        var pICandL2 = runProgramICandL2(program);
        var pICandL2Data = runProgramICandL2Data(program);

        System.out.println("\nSUM 1-100");
        System.out.println("No Cache:" + pNoCache.clockCycles + " cycles");
        System.out.println("IC Only:" + pICOnly.clockCycles + " cycles");
        System.out.println("IC & L2:" + pICandL2.clockCycles + " cycles");
        System.out.println("IC & L2 + Data:" + pICandL2Data.clockCycles + " cycles");
    }

    @Test
    public void testArraySumComparative() {
        String[] program = {
                "copy 200 r10",
                "copy 0 r0",
                "copy 0 r1",
                "copy 100 r2",

                "copy 1 r3",
                "store r3 r10",
                "add 1 r10",
                "add 1 r3",
                "add 1 r1",
                "compare r1 r2",
                "blt -4",

                "copy 200 r10",
                "copy 0 r1",
                "copy 0 r0",
                "load r10 r3",
                "add r3 r0",
                "add 1 r10",
                "add 1 r1",
                "compare r1 r2",
                "blt -4",

                "syscall 0",
                "halt"
        };

        var pNoCache = runProgramNoCache(program);
        var pICOnly = runProgramICOnly(program);
        var pICandL2 = runProgramICandL2(program);
        var pICandL2Data = runProgramICandL2Data(program);

        System.out.println("\nARRAY SUM");
        System.out.println("No Cache:" + pNoCache.clockCycles + " cycles");
        System.out.println("IC Only:" + pICOnly.clockCycles + " cycles");
        System.out.println("IC & L2:" + pICandL2.clockCycles + " cycles");
        System.out.println("IC & L2 + Data:" + pICandL2Data.clockCycles + " cycles");
    }

    @Test
    public void testLinkedListSumComparative() {
        String[] program = {
                "copy 300 r10",
                "copy 0 r0",
                "copy 0 r1",
                "copy 100 r2",

                "copy 1 r3",
                "store r3 r10",
                "add 1 r10",
                "add 1 r3",
                "add 1 r1",
                "compare r1 r2",
                "blt -4",

                "copy 300 r10",
                "copy 0 r1",
                "copy 0 r0",
                "load r10 r3",
                "add r3 r0",
                "add 1 r10",
                "add 1 r1",
                "compare r1 r2",
                "blt -4",

                "syscall 0",
                "halt"
        };

        var pNoCache = runProgramNoCache(program);
        var pICOnly = runProgramICOnly(program);
        var pICandL2 = runProgramICandL2(program);
        var pICandL2Data = runProgramICandL2Data(program);

        System.out.println("\nLINKED LIST SUM");
        System.out.println("No Cache:" + pNoCache.clockCycles + " cycles");
        System.out.println("IC Only:" + pICOnly.clockCycles + " cycles");
        System.out.println("IC & L2:" + pICandL2.clockCycles + " cycles");
        System.out.println("IC & L2 + Data:" + pICandL2Data.clockCycles + " cycles");
    }

    @Test
    public void generateComparativeTable() {
        System.out.println("CACHE PERFORMANCE COMPARATIVE ANALYSIS TABLE");

        testSum1To100Comparative();
        testArraySumComparative();
        testLinkedListSumComparative();

        System.out.println("\n\n");
    }
}