package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import calendar.helper.CloseDetectingInputReader;
import calendar.helper.CloseDetectingOutputStream;
import calendar.model.MultipleCalendarImpl;
import calendar.view.CalendarViewImpl;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.Test;

/**
 * Represents tests for class {@link CalendarControllerImpl}.
 */
public class CalendarControllerTest {

  private CloseDetectingOutputStream outputStream;
  private CloseDetectingInputReader inputReader;

  private void setController(String input) throws IOException {
    outputStream = new CloseDetectingOutputStream();
    inputReader = new CloseDetectingInputReader(input);
    new CalendarControllerImpl(
        new MultipleCalendarImpl(),
        new CalendarViewImpl(new PrintStream(outputStream)),
        inputReader
    ).run();
  }

  @Test
  public void testControllerDoesNotOutputForModification() throws IOException {
    setController("create event test on 2024-05-06\nexit\n");
    assertEquals("No calendar selected!\n", outputStream.toString());
  }

  @Test
  public void testControllerDoesNotOutputForBlankQuery() throws IOException {
    setController("\n\n\nexit");
    assertEquals("", outputStream.toString());
  }

  @Test
  public void testControllerPrintsErrorWithoutExit() throws IOException {
    setController("");
    assertTrue(outputStream.toString().contains("No further query provided"));
  }

  @Test
  public void testControllerPublishesErrorForWrongQuery() throws IOException {
    setController("create event abc on 2020");
    assertTrue(outputStream.toString().contains("Error"));
  }

  @Test
  public void testControllerOutputsForDataFetch() throws IOException {
    setController("print events on 2024-05-06\nexit\n");
    assertNotEquals("", outputStream.toString());
  }

  @Test
  public void testControllerClosesDelegatesAfterRun() throws IOException {
    setController("print events on 2024-05-06\nexit\n");
    assertTrue(inputReader.isClosed());
    assertTrue(outputStream.isClosed());
  }

}
