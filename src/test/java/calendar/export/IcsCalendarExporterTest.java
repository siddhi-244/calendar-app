package calendar.export;

import static org.junit.Assert.assertEquals;

import calendar.model.Event;
import calendar.model.TimezoneAwareCalendarModelImpl;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Set;
import org.junit.AfterClass;
import org.junit.Test;

/**
 * Class for testing {@link IcsCalendarExporter}. ICS or ICAL files do not represent
 * fields in comma separated fashion, but they write the fields in a new line in a specific
 * format. The characters like newline are escaped instead of just keeping.
 */
public class IcsCalendarExporterTest extends CalendarExporterTest {

  /**
   * Deletes the files created in the tests present in this class.
   *
   * @throws IOException when error occurs while deleting any file
   */
  @AfterClass
  public static void tearDown() throws IOException {
    Files.deleteIfExists(Paths.get("events.ical"));
  }

  @Test
  public void testExportWithEventWithDetails() throws IOException {
    calendarModel = new TimezoneAwareCalendarModelImpl("1", "America/Los_Angeles");
    Event event = new Event.EventBuilder("Test", "2024-11-01T10::00", "2024-11-01T11::00")
        .description("Event 1")
        .description("Random description")
        .status("busy")
        .location("online")
        .build();
    new IcsCalendarExporter(ZoneId.of("America/Los_Angeles")).export(Set.of(event), "events.ical");
    String content = new String(Files.readAllBytes(Paths.get("events.ical")));
    String uidString = Arrays.stream(content.split("\n"))
        .filter(str -> str.startsWith("UID:"))
        .findFirst()
        .orElse(null);
    String expectedContent = "BEGIN:VCALENDAR" + System.lineSeparator()
        + "VERSION:2.0" + System.lineSeparator()
        + "PRODID:-//Calendar Application//EN" + System.lineSeparator()
        + "CALSCALE:GREGORIAN" + System.lineSeparator()
        + "X-WR-TIMEZONE:America/Los_Angeles" + System.lineSeparator()
        + "BEGIN:VEVENT" + System.lineSeparator()
        + uidString + "" + System.lineSeparator()
        + "DTSTART;TZID=America/Los_Angeles:20241101T100000" + System.lineSeparator()
        + "DTEND;TZID=America/Los_Angeles:20241101T110000" + System.lineSeparator()
        + "SUMMARY:Test" + System.lineSeparator()
        + "DESCRIPTION:Random description" + System.lineSeparator()
        + "LOCATION:online" + System.lineSeparator()
        + "STATUS:BUSY" + System.lineSeparator()
        + "END:VEVENT" + System.lineSeparator()
        + "END:VCALENDAR" + System.lineSeparator();
    assertEquals(expectedContent, content);
  }

  @Override
  protected CalendarExporter getCalendarExporter() {
    return new IcsCalendarExporter(ZoneId.of("America/New_York"));
  }

  @Override
  protected String convertDoubleQuotes(String doubleQuotesString) {
    return doubleQuotesString;
  }

  @Override
  protected String convertNewLineString(String newLineString) {
    return newLineString.replace("\n", "\\n");
  }

  @Override
  protected String convertCommaString(String commaString) {
    return commaString.replace(",", "\\,");
  }

}
