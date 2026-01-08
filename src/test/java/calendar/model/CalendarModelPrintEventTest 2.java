package calendar.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.helper.CalendarModelTestsSetup;
import org.junit.Test;

/**
 * Class representing tests for print command.
 */
public class CalendarModelPrintEventTest extends CalendarModelTestsSetup {

  @Test
  public void testPrintOnDate() {
    String eventsOnFirstNov = calendarModel.printEvents("2025-11-01");
    assertTrue(eventsOnFirstNov.contains(events.get(4).toString()));
    assertFalse(eventsOnFirstNov.contains(events.get(0).toString()));
  }

  @Test
  public void testPrintForRange() {
    String eventsForRange = calendarModel.printEvents("2025-10-30T16::29", "2025-10-30T16::31");
    assertTrue(eventsForRange.contains(events.get(2).toString()));
    assertFalse(eventsForRange.contains(events.get(0).toString()));
  }

  @Test
  public void testPrintForDateWithNoEvents() {
    assertTrue(
        calendarModel.printEvents("2010-11-01").contains("No events found on 2010-11-01")
    );
  }

  @Test
  public void testPrintForRangeWithNoEvents() {
    assertTrue(
        calendarModel.printEvents("2010-11-01T00::00", "2010-11-02T23::59")
            .contains("No events found in the specified range")
    );
  }

}
