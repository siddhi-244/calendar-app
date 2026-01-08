package calendar.export;

import static org.junit.Assert.assertTrue;

import calendar.helper.CalendarModelTestsSetup;
import calendar.model.Event;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Abstract class for testing any implementation of {@link CalendarExporter}. This class
 * provides tests for files with various symbols like double quotes, commas, newline etc.
 * to export. Each calendar file type may represent these symbols differently, hence any
 * extending class needs to provide their own handling of these symbols by overriding the
 * methods {@link #convertCommaString}, {@link #convertDoubleQuotes},
 * {@link #convertNewLineString} in this class.
 */
public abstract class CalendarExporterTest extends CalendarModelTestsSetup {

  CalendarExporter calendarExporter;

  @Before
  @Override
  public void setUp() {
    super.setUp();
    calendarExporter = getCalendarExporter();
  }

  /**
   * Returns the instance of {@link CalendarExporter} to be tested.
   *
   * @return calendar exporter to be tested
   */
  protected abstract CalendarExporter getCalendarExporter();

  @Test
  public void testExportAllDayEvent() throws Exception {
    Event allDay = new Event.EventBuilder("All Day", "2024-11-15").build();
    Set<Event> testEvents = new HashSet<>(events);
    testEvents.add(allDay);
    String path = calendarExporter.export(testEvents, "allday-test.csv");
    String content = new String(Files.readAllBytes(Paths.get(path)));
    assertTrue(content.contains("All Day"));
  }

  @Test
  public void testExportWithQuotesInField() throws Exception {
    Event event = new Event.EventBuilder("Test", "2024-11-01T10::00", "2024-11-01T11::00")
        .description("Has \"quotes\"")
        .build();
    Set<Event> testEvents = new HashSet<>(events);
    testEvents.add(event);
    String path = calendarExporter.export(testEvents, "quotes-test.csv");
    String content = new String(Files.readAllBytes(Paths.get(path)));
    assertTrue(content.contains(convertDoubleQuotes("Has \"quotes\"")));
  }

  @Test
  public void testExportWithNewlineInField() throws Exception {
    Event event = new Event.EventBuilder("Test", "2024-11-01T10::00", "2024-11-01T11::00")
        .location("Line1\nLine2")
        .status("Private")
        .build();
    Set<Event> testEvents = new HashSet<>(events);
    testEvents.add(event);
    String path = calendarExporter.export(testEvents, "newline-test.csv");
    String content = new String(Files.readAllBytes(Paths.get(path)));
    System.out.println(content);
    assertTrue(content.contains(convertNewLineString("Line1\nLine2")));
  }

  @Test
  public void testExportCommaInField() throws Exception {
    Event event = new Event.EventBuilder("Test, Meeting", "2024-11-01T10::00", "2024-11-01T11::00")
        .description("Line1\nLine2")
        .build();
    Set<Event> testEvents = new HashSet<>(events);
    testEvents.add(event);
    String path = calendarExporter.export(testEvents, "newline-test.csv");
    String content = new String(Files.readAllBytes(Paths.get(path)));
    assertTrue(content.contains(convertCommaString("Test, Meeting")));
  }

  /**
   * Converts a field containing double quotes into a string which should be present in
   * the exported file. For example, for a file format the double quotes may be escaped
   * with a forward slash character.
   *
   * @param doubleQuotesString the string with double quotes to be converted
   * @return string after conversion which is expected to be present in exported file
   */
  protected abstract String convertDoubleQuotes(String doubleQuotesString);

  /**
   * Converts a field containing a newline {@code '\n'} character into a string which
   * should be present in the exported file.
   *
   * @param newLineString the string to with new line character be converted
   * @return string after conversion which is expected to be present in exported file
   */
  protected abstract String convertNewLineString(String newLineString);

  /**
   * Converts a field containing one or more commas into a string which should be present in
   * the exported file. These commas can be escaped with a forward slash or can be kept as it
   * is depending on the file format.
   *
   * @param commaString the string with commas to be converted
   * @return string after conversion which is expected to be present in exported file
   */
  protected abstract String convertCommaString(String commaString);

}
