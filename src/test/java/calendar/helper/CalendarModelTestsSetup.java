package calendar.helper;

import calendar.model.CalendarModel;
import calendar.model.CalendarModelImpl;
import calendar.model.Event;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Before;

/**
 * Represents event objects initialized prior to test execution.
 */
public abstract class CalendarModelTestsSetup {

  protected CalendarModel calendarModel;
  protected List<Event> events;

  /**
   * Initializes the calendar model and populates it with sample events and
   * recurring series for testing.
   */
  @Before
  public void setUp() {
    calendarModel = new CalendarModelImpl();
    setupEventsInModel();
  }

  /**
   * populates the list of events.
   */
  protected void setupEventsInModel() {
    List<Event.EventBuilder> eventBuilders;
    List<Event.EventBuilder> seriesEventBuilders;
    final List<Event> seriesEvents;

    eventBuilders = Arrays.asList(
        new Event.EventBuilder("Meeting 1", "2025-10-21T15::30", "2025-10-21T16::00"),
        new Event.EventBuilder("Meeting 2", "2025-10-22T17::30", "2025-10-22T18::00"),
        new Event.EventBuilder("Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30"),
        new Event.EventBuilder("Meeting 1", "2025-10-22T15::30", "2025-10-22T16::00"),
        new Event.EventBuilder("Big Event 1, TBD", "2025-11-01T00::00", "2025-11-01T23::59"),
        new Event.EventBuilder("Full Day 1", "2025-10-29")
    );
    seriesEventBuilders = Arrays.asList(
        new Event.EventBuilder("Full Day 2", "2025-10-30"),
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-01T10::00", "2025-11-01T13::00")
    );
    events = eventBuilders.stream().map(Event.EventBuilder::build).collect(Collectors.toList());
    seriesEvents =
        seriesEventBuilders.stream().map(Event.EventBuilder::build).collect(Collectors.toList());

    events.forEach(calendarModel::createEvent);
    calendarModel.createEvent(seriesEvents.get(0), "MTWRFS", null, "2025-11-31");
    calendarModel.createEvent(seriesEvents.get(1), "F", "100", null);
  }

}
