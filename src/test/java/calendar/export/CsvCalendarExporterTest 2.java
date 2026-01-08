package calendar.export;

import static org.junit.Assert.assertEquals;

import calendar.model.Event;
import calendar.model.TimezoneAwareCalendarModelImpl;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;
import org.junit.AfterClass;
import org.junit.Test;

/**
 * Class for testing {@link CsvCalendarExporter}. A csv file wraps fields containing
 * double quotes, newlines or commas into double quotes.
 */
public class CsvCalendarExporterTest extends CalendarExporterTest {

  /**
   * Deletes the files created in the tests present in this class.
   *
   * @throws IOException when error occurs while deleting any file
   */
  @AfterClass
  public static void tearDown() throws IOException {
    Files.deleteIfExists(Paths.get("events.csv"));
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
    new CsvCalendarExporter().export(Set.of(event), "events.csv");
    String content = new String(Files.readAllBytes(Paths.get("events.csv")));
    String expectedContent = "Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
        + "Description,Location,Private"
        + System.lineSeparator()
        + "Test,11/01/2024,10:00 AM,11/01/2024,11:00 AM,False,Random description,online,False"
        + System.lineSeparator();
    assertEquals(expectedContent, content);
  }

  @Override
  protected CalendarExporter getCalendarExporter() {
    return new CsvCalendarExporter();
  }

  @Override
  protected String convertDoubleQuotes(String doubleQuotesString) {
    return doubleQuotesString.replace("\"", "\"\"");
  }

  @Override
  protected String convertNewLineString(String newLineString) {
    return "\"" + newLineString + "\"";
  }

  @Override
  protected String convertCommaString(String commaString) {
    return "\"" + commaString + "\"";
  }

}
