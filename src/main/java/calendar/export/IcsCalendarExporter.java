package calendar.export;

import calendar.model.Event;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

/**
 * The {@code IcsCalendarExporter} class implements {@code CalendarExporter} interface
 * and exports events to a standard icalendar(ical) format.
 * Each {@code Event} is converted into a VEVENT block.
 */
public class IcsCalendarExporter implements CalendarExporter {

  private final ZoneId timezone;

  /**
   * initializes a IcsCalendarExporter object with given timezone.
   *
   * @param timezone representing the time zone to be used
   *                 when exporting events
   */
  public IcsCalendarExporter(ZoneId timezone) {
    this.timezone = timezone;
  }

  @Override
  public String export(Set<Event> events, String filename) throws IOException {
    Path filePath = Paths.get(filename);
    try (FileWriter writer = new FileWriter(filePath.toFile())) {
      writeHeader(writer);
      for (Event event : events) {
        writeEventAsIcalEvent(writer, event);
      }

      writer.append("END:VCALENDAR").append(System.lineSeparator());
    }

    return filePath.toAbsolutePath().toString();
  }

  private void writeHeader(Appendable writer) throws IOException {
    writer.append("BEGIN:VCALENDAR").append(System.lineSeparator())
        .append("VERSION:2.0").append(System.lineSeparator())
        .append("PRODID:-//Calendar Application//EN").append(System.lineSeparator())
        .append("CALSCALE:GREGORIAN").append(System.lineSeparator())
        .append("X-WR-TIMEZONE:").append(timezone.getId()).append(System.lineSeparator());
  }

  private void writeEventAsIcalEvent(Appendable writer, Event event) throws IOException {
    DateTimeFormatter icsFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

    writer.append("BEGIN:VEVENT").append(System.lineSeparator())
        .append("UID:").append(UUID.randomUUID().toString()).append(System.lineSeparator())
        .append("DTSTART;TZID=").append(timezone.getId()).append(":")
        .append(event.getStartDateTime().format(icsFormatter)).append(System.lineSeparator())
        .append("DTEND;TZID=").append(timezone.getId()).append(":")
        .append(event.getEndDateTime().format(icsFormatter)).append(System.lineSeparator())
        .append("SUMMARY:").append(escapeIcsText(event.getSubject()))
        .append(System.lineSeparator());

    if (event.getDescription() != null) {
      writer.append("DESCRIPTION:")
          .append(escapeIcsText(event.getDescription()))
          .append(System.lineSeparator());
    }

    if (event.getLocation() != null) {
      writer.append("LOCATION:")
          .append(escapeIcsText(event.getLocation()))
          .append(System.lineSeparator());
    }

    if (event.getStatus() != null) {
      writer.append("STATUS:")
          .append(event.getStatus().toUpperCase())
          .append(System.lineSeparator());
    }

    writer.append("END:VEVENT").append(System.lineSeparator());
  }

  private static String escapeIcsText(String text) {
    return text.replace("\\", "\\\\")
        .replace(",", "\\,")
        .replace(";", "\\;")
        .replace("\n", "\\n");
  }
}