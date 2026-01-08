package calendar.model;

import static org.junit.Assert.assertEquals;

import calendar.helper.CalendarModelTestsSetup;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.AfterClass;
import org.junit.Test;

/**
 * Class representing tests for miscellaneous commands.
 */
public class CalendarMiscellaneousEventTest extends CalendarModelTestsSetup {

  /**
   * Remove all the unnecessary files after executing tests.
   *
   * @throws IOException in case there is any error while deleting the files
   */
  @AfterClass
  public static void tearDown() throws IOException {
    for (String filePath : new String[] {
        "allday-test.csv", "quotes-test.csv", "newline-test.csv"
    }) {
      Files.deleteIfExists(Paths.get(filePath));
    }
  }

  @Test
  public void testAvailableForNoEvent() {
    assertEquals("available", calendarModel.getUserStatus("1999-12-12T00::00"));
  }

  @Test
  public void testShowStatusAsBusyForSingleEvent() {
    assertEquals("busy", calendarModel.getUserStatus("2025-10-21T15::32"));
  }

  @Test
  public void testShowStatusAsBusyForSeriesEvent() {
    assertEquals("busy", calendarModel.getUserStatus("2025-11-07T10::00"));
  }

  @Test
  public void testAvailableBefore8ForAllDayEvent() {
    assertEquals("available", calendarModel.getUserStatus("2025-10-29T07::00"));
  }

  @Test
  public void testAvailableAfter5ForAllDayEvent() {
    assertEquals("available", calendarModel.getUserStatus("2025-10-29T17::01"));
  }

  @Test
  public void testBusyBetween8To5ForAllDayEvent() {
    assertEquals("busy", calendarModel.getUserStatus("2025-10-29T12::00"));
  }

}
