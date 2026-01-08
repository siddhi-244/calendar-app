package calendar.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

/**
 * Class representing tests for {@code TimezoneAwareCalendarModel}.
 */
public class TimezoneAwareCalendarModelTest extends CalendarMiscellaneousEventTest {

  private TimezoneAwareCalendarModelImpl model;

  @Before
  @Override
  public void setUp() {
    calendarModel = new TimezoneAwareCalendarModelImpl("1", "America/New_York");
    model = new TimezoneAwareCalendarModelImpl("1", "America/Los_Angeles");
    setupEventsInModel();
  }

  /**
   * deletes all the csv and ical files after all the tests are executed.
   *
   * @throws IOException in case of collisions
   */
  @AfterClass
  public static void tearDown() throws IOException {
    Files.deleteIfExists(Paths.get("quotes-test.ical"));
    Files.deleteIfExists(Paths.get("events.ical"));
    CalendarMiscellaneousEventTest.tearDown();
  }

  @Test
  public void testConstructor() {
    TimezoneAwareCalendarModel timezoneAwareCalendarModel =
        new TimezoneAwareCalendarModelImpl("1", "America/New_York");
    assertEquals("1", timezoneAwareCalendarModel.getName());
  }

  @Test
  public void testGetName() {
    assertEquals("1", model.getName());
  }

  @Test
  public void testSetName() {
    model.setName("2");
    assertEquals("2", model.getName());
  }

  @Test
  public void testGetTimezone() {
    assertEquals(ZoneId.of("America/Los_Angeles"), model.getTimezone());
  }

  @Test
  public void testSetTimezone() {
    model.setTimezone("Asia/Kolkata");
    assertEquals(ZoneId.of("Asia/Kolkata"), model.getTimezone());
  }

  @Test
  public void testInvalidArgumentsToConstructorThrowException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new TimezoneAwareCalendarModelImpl("", "America/New_York")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new TimezoneAwareCalendarModelImpl(null, "America/New_York")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new TimezoneAwareCalendarModelImpl("1", "invalid")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new TimezoneAwareCalendarModelImpl("1", null)
    );
  }

  @Test
  public void testInvalidSetNameThrowsException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> model.setName("")
    );
  }

  @Test
  public void testInvalidSetTimezoneThrowsException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new TimezoneAwareCalendarModelImpl("2", "invalid")
    );
  }

}
