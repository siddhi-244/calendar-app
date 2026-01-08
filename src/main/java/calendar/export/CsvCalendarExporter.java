package calendar.export;

import calendar.model.Event;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The {@code CsvCalendarExporter} class implements {@code CalendarExporter} interface
 * and exports events to a comma seperated values(csv) format. Each {@code Event} is
 * written as a row in csv file.
 */
public class CsvCalendarExporter implements CalendarExporter {

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");
  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

  @Override
  public String export(Set<Event> events, String filename) throws IOException {
    Path filePath = Paths.get(filename);
    try (FileWriter writer = new FileWriter(filePath.toFile())) {
      writer.append(
          "Subject,Start Date,Start Time,End Date,End Time,"
              + "All Day Event,Description,Location,Private"
      ).append(System.lineSeparator());
      for (Event event : events) {
        writeEventRow(writer, event);
      }
    }

    return filePath.toAbsolutePath().toString();
  }

  private void writeEventRow(Appendable writer, Event event) throws IOException {
    List<String> fields = Arrays.asList(
        formatCsv(event.getSubject()),
        formatCsv(event.getStartDateTime().format(DATE_FORMATTER)),
        event.isAllDayEvent() ? "" : formatCsv(event.getStartDateTime().format(TIME_FORMATTER)),
        formatCsv(event.getEndDateTime().format(DATE_FORMATTER)),
        event.isAllDayEvent() ? "" : formatCsv(event.getEndDateTime().format(TIME_FORMATTER)),
        event.isAllDayEvent() ? "True" : "False",
        formatCsv(event.getDescription()),
        formatCsv(event.getLocation()),
        Objects.equals(event.getStatus(), "Private") ? "True" : "False"
    );

    writer.append(String.join(",", fields));
    writer.append(System.lineSeparator());
  }

  private static String formatCsv(String csvField) {
    if (csvField == null) {
      return "";
    }
    if (csvField.contains(",") || csvField.contains("\n") || csvField.contains("\"")) {
      return "\"" + csvField.replace("\"", "\"\"") + "\"";
    }
    return csvField;
  }
}