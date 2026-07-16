import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestCracker {

    private static final String line = System.lineSeparator();


    @Test
    public void TestHexToString() {
        byte[] bytes = new byte[]{(byte) 0xAB, (byte) 0x0F, (byte) 0xFF};
        assertEquals("ab0fff", Cracker.hexToString(bytes));
    }

    @Test
    public void TestHexToArray() {
        byte[] result = Cracker.hexToArray("ab0fff");
        assertEquals(3, result.length);
        assertEquals((byte) 0xAB, result[0]);
        assertEquals((byte) 0x0F, result[1]);
        assertEquals((byte) 0xFF, result[2]);
    }


    @Test
    public void TestGenerationModeKnownPasswords() throws InterruptedException, NoSuchAlgorithmException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Cracker.main(new String[]{"a!"});
        assertEquals("34800e15707fae815d7c90d49de44aca97e2d759" + line, output.toString());
    }

    @Test
    public void TestGenerationModeXyz() throws InterruptedException, NoSuchAlgorithmException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Cracker.main(new String[]{"xyz"});
        assertEquals("66b27417d37e024c46526c2f6d358a754fc552f3" + line, output.toString());
    }


    @Test
    public void TestCrackSingleThread() throws InterruptedException, NoSuchAlgorithmException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Cracker.main(new String[]{"86f7e437faa5a7fce15d1ddcb9eaeaea377667b8", "1", "1"});
        assertEquals("a" + line + "all done" + line, output.toString());
    }

    @Test
    public void TestCrackMultiThread() throws InterruptedException, NoSuchAlgorithmException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Cracker.main(new String[]{"34800e15707fae815d7c90d49de44aca97e2d759", "2", "4"});
        assertEquals("a!" + line + "all done" + line, output.toString());
    }

    @Test
    public void TestCrackDefaultOneWorker() throws InterruptedException, NoSuchAlgorithmException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Cracker.main(new String[]{"86f7e437faa5a7fce15d1ddcb9eaeaea377667b8", "1"});
        assertEquals("a" + line + "all done" + line, output.toString());
    }

    @Test
    public void TestCrackHashNotFound() throws InterruptedException, NoSuchAlgorithmException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Cracker.main(new String[]{"66b27417d37e024c46526c2f6d358a754fc552f3", "2", "4"});
        assertEquals("all done" + line, output.toString());
    }


    @Test
    public void TestZeroArguments() {
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()) {
                @Override
                public void println(String x) {
                    if (x != null && x.contains("Args:")) {
                        throw new RuntimeException(x);
                    }
                    super.println(x);
                }
            });
            Cracker.main(new String[]{});
        } catch (RuntimeException | InterruptedException e) {
            assertEquals("Args: target length [workers] or [password]", e.getMessage());
        } finally {
            System.setOut(original);
        }
    }
}