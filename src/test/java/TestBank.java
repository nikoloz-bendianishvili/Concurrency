import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestBank {

    private static final String line = System.lineSeparator();

    private final String expectedSmall =
            "acct:0 bal:999 trans:1" + line +
                    "acct:1 bal:1001 trans:1" + line +
                    "acct:2 bal:999 trans:1" + line +
                    "acct:3 bal:1001 trans:1" + line +
                    "acct:4 bal:999 trans:1" + line +
                    "acct:5 bal:1001 trans:1" + line +
                    "acct:6 bal:999 trans:1" + line +
                    "acct:7 bal:1001 trans:1" + line +
                    "acct:8 bal:999 trans:1" + line +
                    "acct:9 bal:1001 trans:1" + line +
                    "acct:10 bal:999 trans:1" + line +
                    "acct:11 bal:1001 trans:1" + line +
                    "acct:12 bal:999 trans:1" + line +
                    "acct:13 bal:1001 trans:1" + line +
                    "acct:14 bal:999 trans:1" + line +
                    "acct:15 bal:1001 trans:1" + line +
                    "acct:16 bal:999 trans:1" + line +
                    "acct:17 bal:1001 trans:1" + line +
                    "acct:18 bal:999 trans:1" + line +
                    "acct:19 bal:1001 trans:1" + line;

    @Test
    public void TestTransactionToString() {
        Transaction t = new Transaction(4, 9, 250);
        assertEquals("from:4 to:9 amt:250", t.toString());
    }

    @Test
    public void TestAccountDeposit() {
        Account acc = new Account(null, 3, 500);
        acc.deposit(300);

        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        acc.printDetails();
        assertEquals("acct:3 bal:800 trans:1" + line, output.toString());
    }

    @Test
    public void TestAccountWithdraw() {
        Account acc = new Account(null, 7, 800);
        acc.withdraw(350);

        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        acc.printDetails();
        assertEquals("acct:7 bal:450 trans:1" + line, output.toString());
    }

    @Test
    public void TestSingleThread() throws InterruptedException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Bank.main(new String[]{"small.txt", "1"});
        assertEquals(expectedSmall, output.toString());
    }

    @Test
    public void TestMultiThread() throws InterruptedException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Bank.main(new String[]{"small.txt", "4"});
        assertEquals(expectedSmall, output.toString());
    }

    @Test
    public void TestDefaultOneWorker() throws InterruptedException {
        OutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        Bank.main(new String[]{"small.txt"});
        assertEquals(expectedSmall, output.toString());
    }

    @Test
    public void TestZeroArguments() {
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()) {
                @Override
                public void println(String x) {
                    if (x != null && x.contains("Args: transaction-file")) {
                        throw new RuntimeException(x);
                    }
                    super.println(x);
                }
            });
            Bank.main(new String[]{});
        } catch (RuntimeException | InterruptedException e) {
            assertEquals("Args: transaction-file [num-workers [limit]]", e.getMessage());
        } finally {
            System.setOut(original);
        }
    }
}