package calendar.export;

import calendar.model.Event;
import java.io.IOException;
import java.util.Set;

/**
 * The {@code CalendarExporter} interface defines the methods to export {@code Event}
 * objects into a csv or ical file. Implementation of this interface should handle the
 * writing of events into specified file.
 */
public interface CalendarExporter {

  /**
   * Exports the given set of {@link Event} objects to a file with the specified name.
   *
   * @param events the set of events to export - must not be {@code null}
   * @param filename name of the file with extension where events will be written
   * @return absolute path of the generated file
   * @throws IOException if an I/O error occurs during file creation or writing
   */
  String export(Set<Event> events, String filename) throws IOException;
}