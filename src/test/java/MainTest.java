import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.Test;

/**
 * Represents tests for main method of this application. This class tests the command
 * line arguments that are supported throughout the program.
 */
public class MainTest {

  @Test
  public void testMainClassConstructor() {
    CalendarRunner runner = new CalendarRunner();
    assertNotNull(runner);
  }

  @Test
  public void testMain() throws IOException {
    String simulatedInput = "print events on 2024-05-06\nexit\n";
    ByteArrayInputStream inputStream = new ByteArrayInputStream(simulatedInput.getBytes());
    System.setIn(inputStream);

    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outputStream));

    CalendarRunner.main(new String[] {"--mode", "interactive"});

    String output = outputStream.toString();
    assertNotNull(output);
    assertFalse(output.isEmpty());
  }

  @Test
  public void testInvalidFilePrintsError() throws IOException {
    String simulatedInput = "print events on 2024-05-06\nexit\n";
    ByteArrayInputStream inputStream = new ByteArrayInputStream(simulatedInput.getBytes());
    System.setIn(inputStream);

    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outputStream));

    CalendarRunner.main(new String[] {"--mode", "headless", "randomFileName.abc"});

    String output = outputStream.toString();
    assertNotNull(output);
    assertTrue(output.contains("file not present"));
  }

  @Test
  public void testMainWithWrongArgumentsPrintsUsage1() throws IOException {
    CalendarRunner.main(new String[] {"--mode", "abc"});
    testMainWithWrongArguments("");
    testMainWithWrongArguments("--random");
    testMainWithWrongArguments("--mode", "interactive", "filename.txt");
    testMainWithWrongArguments("--mode");
    testMainWithWrongArguments("--mode", "abc");
    testMainWithWrongArguments("--mode", "headless");
    testMainWithWrongArguments("--mode", "headless", "abc.txt", "abc2.txt");
    testMainWithWrongArguments("--mode", "headless");
  }

  private void testMainWithWrongArguments(String... args) throws IOException {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outputStream));
    CalendarRunner.main(args);
    assertTrue(outputStream.toString().contains("usage"));
  }

}
