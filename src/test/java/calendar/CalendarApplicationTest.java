package calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.model.MultipleCalendar;
import calendar.model.MultipleCalendarImpl;
import calendar.view.CalendarView;
import calendar.view.CalendarViewImpl;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

/**
 * Class representing integration tests for {@code MultipleCalendarImpl} containing
 * end-to-end testing for all the multi-calendar operations.
 */
public class CalendarApplicationTest {

  private MultipleCalendar model;
  private ByteArrayOutputStream outputStream;
  private CalendarView view;

  /**
   * Set up model, output and view before each test.
   */
  @Before
  public void setUp() {
    model = new MultipleCalendarImpl();
    outputStream = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(outputStream);
    view = new CalendarViewImpl(printStream);
  }

  /**
   * Delete unnecessary csv files after executing test cases.
   */
  @AfterClass
  public static void tearDown() throws IOException {
    for (String filePath : new String[] {"filename.csv", "filename.ics", "filename.ical"}) {
      Files.deleteIfExists(Paths.get(filePath));
    }
  }

  private String withDefaultCalendar(String commands) {
    return "create calendar --name TestCal --timezone America/New_York\n"
        + "use calendar --name TestCal\n"
        + commands;
  }

  @Test
  public void testCreateAndPrintEvent() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            + "print events on 2024-10-27\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Meeting"));
    assertTrue(output.contains("10:00 AM"));
  }

  @Test
  public void testCreateEditAndPrint() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            +
            "edit event subject Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 with "
            +
            "\"Updated Meeting\"\n"
            + "print events on 2024-10-27\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Updated Meeting"));
  }

  @Test
  public void testRecurringEventAndStatus() {
    String input = withDefaultCalendar(
        "create event Standup from 2024-10-28T09::00 to "
            + "2024-10-28T09::30 repeats MTWRF for 5 times\n"
            + "show status on 2024-10-28T09::15\n"
            + "show status on 2024-10-28T10::00\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("busy"));
    assertTrue(output.contains("available"));
  }

  @Test
  public void testCreateAndExportCsvEvent() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            + "export cal filename.csv\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("filename.csv"));
  }

  @Test
  public void testCreateAndExportIcsEvent() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            + "export cal filename.ics\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("filename.ics"));
  }

  @Test
  public void testCreateAndExportIcalEvent() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            + "export cal filename.ical\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("filename.ical"));
  }

  @Test
  public void testCreateAndEditSeriesEvent() {
    String input = withDefaultCalendar(
        "create event Yoga on 2025-10-27 repeats MTWR until 2025-12-31\n"
            + "edit series subject Yoga from 2025-10-27T08::00 with Zumba\n"
            + "export cal filename.csv\n"
            + "print events from 2025-10-27T08::00 to 2025-12-31T17::00\n"
            + "exit\n");

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input));
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    System.out.println(output);
    assertTrue(output.contains("Zumba"));
  }

  @Test
  public void testEditFutureEvents() {
    String input = withDefaultCalendar(
        "create event Standup from 2024-10-28T09::00 to 2024-10-28T09::30 repeats MW for 3 times\n"
            + "edit events location Standup from 2024-10-28T09::00 with Boston\n"
            + "print events from 2024-10-28T00::00 to 2024-11-30T23::59\n"
            + "exit\n");

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input));
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    System.out.println(output);
    assertTrue(output.contains("Boston"));
  }

  @Test
  public void testExportWithInvalidPath() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            + "export cal /invalid/path/file.csv\n"
            + "exit\n");

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input));
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("FileNotFoundException") || output.contains("No such file"));
  }

  @Test
  public void testExitCommand() {
    String input = "exit\n";

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input));
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertEquals(0, output.length());
  }

  @Test
  public void testUseCalendarCommand() {
    String input = "create calendar --name WorkCal --timezone America/New_York\n"
        + "use calendar --name WorkCal\n"
        + "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
        + "print events on 2024-10-27\n"
        + "exit\n";

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input));
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Calendar created: WorkCal"));
    assertTrue(output.contains("Switched to calendar: WorkCal"));
    assertFalse(output.contains("Error"));
    assertTrue(output.contains("Meeting"));
  }

  @Test
  public void testEditCalendarCommand() {
    String input = "create calendar --name WorkCal --timezone America/New_York\n"
        + "edit calendar --name WorkCal --property timezone America/Los_Angeles\n"
        + "exit\n";

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input));
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Calendar created: WorkCal"));
    assertTrue(output.contains("Calendar property updated"));
    assertFalse(output.contains("Error"));
  }

  @Test
  public void testCopyEventCommand() {
    String input = withDefaultCalendar(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00\n"
            + "create calendar --name Cal2 --timezone America/New_York\n"
            + "copy event Meeting on 2024-10-27T10::00 --target Cal2 to 2024-10-28T14::00\n"
            + "use calendar --name Cal2\n"
            + "print events on 2024-10-28\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Calendar created: TestCal"));
    assertTrue(output.contains("Switched to calendar: TestCal"));
    assertTrue(output.contains("Calendar created: Cal2"));
    assertTrue(output.contains("Switched to calendar: Cal2"));
    assertFalse(output.contains("Error"));
    assertTrue(output.contains("Meeting"));
    assertTrue(output.contains("2:00 PM"));
  }

  @Test
  public void testCopyEventsOnDateCommand() {
    String input = withDefaultCalendar(
        "create event Meeting1 on 2024-10-27\n"
            + "create event Meeting2 on 2024-10-27\n"
            + "create calendar --name Cal2 --timezone America/New_York\n"
            + "copy events on 2024-10-27 --target Cal2 to 2024-11-15\n"
            + "use calendar --name Cal2\n"
            + "print events on 2024-11-15\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Calendar created"));
    assertTrue(output.contains("Switched to calendar"));
    assertFalse(output.contains("Error"));
    assertTrue(output.contains("Meeting1") || output.contains("Meeting2"));
  }

  @Test
  public void testCopyEventsBetweenDatesCommand() {
    String input = withDefaultCalendar(
        "create event Lecture1 on 2024-09-05\n"
            + "create event Lecture2 on 2024-09-12\n"
            + "create calendar --name Spring2025 --timezone America/New_York\n"
            + "copy events between 2024-09-05 and 2024-09-15 --target Spring2025 to 2025-01-08\n"
            + "use calendar --name Spring2025\n"
            + "print events from 2025-01-08T00::00 to 2025-01-20T23::59\n"
            + "exit\n"
    );

    CalendarController controller = new CalendarControllerImpl(
        model, view, new StringReader(input)
    );
    try {
      controller.run();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    String output = outputStream.toString();
    assertTrue(output.contains("Calendar created"));
    assertTrue(output.contains("Switched to calendar"));
    assertFalse(output.contains("Error"));
    assertTrue(output.contains("Lecture"));
  }

}