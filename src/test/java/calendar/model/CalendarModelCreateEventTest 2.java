package calendar.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;

/**
 * Class representing unit tests for {@code CalendarModel}.
 */
public class CalendarModelCreateEventTest {

  private CalendarModel calendarModel;

  /**
   * initialize calendar model before every test.
   */
  @Before
  public void setUp() {
    calendarModel = new CalendarModelImpl();
  }

  @Test
  public void testConstructor() {
    CalendarModel model = new CalendarModelImpl();
    assertEquals(
        "No events found in the specified range",
        model.printEvents("2024-04-05T12::00", "2024-04-05T23::59")
    );
  }

  @Test
  public void testCreateEvent() {
    Event event = new Event.EventBuilder("Meeting 1", "2024-04-05").build();
    calendarModel.createEvent(event);
    assertEquals(event.toString(), calendarModel.printEvents("2024-04-05"));
  }

  @Test
  public void testMultipleCreateEvents() {
    List<Event> events = List.of(
        new Event.EventBuilder("Meeting 1", "2024-04-05T01::00", "2024-04-05T02::00").build(),
        new Event.EventBuilder("Meeting 2", "2024-04-05").build(),
        new Event.EventBuilder("Meeting 3", "2024-04-05T23::30", "2024-04-06T00::30").build()
    );
    events.forEach(calendarModel::createEvent);
    assertEquals(
        events.stream().map(Event::toString).collect(Collectors.joining("")),
        calendarModel.printEvents("2024-04-05T00::00", "2024-04-07T00::00")
    );
  }

  @Test
  public void testSameEventCreationThrowsException() {
    Event event = new Event.EventBuilder("Meeting 1", "2024-04-05").build();
    calendarModel.createEvent(event);
    assertThrows(IllegalArgumentException.class, () -> calendarModel.createEvent(event));
  }

  @Test
  public void testEventWithSameSubjectAndDurationThrowsException() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2024-04-05T04::00", "2024-04-05T05::00").build();
    Event event2 =
        new Event.EventBuilder("Meeting 1", "2024-04-05T04::00", "2024-04-05T05::00").build();
    calendarModel.createEvent(event);
    assertThrows(IllegalArgumentException.class, () -> calendarModel.createEvent(event2));
  }

  @Test
  public void testOverlappingEventsCreation() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2024-04-05T04::00", "2024-04-05T05::00").build();
    Event event2 =
        new Event.EventBuilder("Meeting 2", "2024-04-05T04::00", "2024-04-05T05::00").build();
    calendarModel.createEvent(event);
    calendarModel.createEvent(event2);
    String printEvents = calendarModel.printEvents("2024-04-05");
    assertTrue(printEvents.contains(event.toString()));
    assertTrue(printEvents.contains(event2.toString()));
  }

  @Test
  public void testInvalidArguments() {
    assertThrows(IllegalArgumentException.class, () -> calendarModel.createEvent(null));
  }

  @Test
  public void testCreateEventSeriesWithnOccurrences() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T18::00").build();
    calendarModel.createEvent(event, "MTWRFSU", "10", null);
    checkAllEvents(
        "16::00", "18::00",
        "2025-10-27", "2025-10-28", "2025-10-29", "2025-10-30", "2025-10-31",
        "2025-11-01", "2025-11-02", "2025-11-03", "2025-11-04", "2025-11-05"
    );
  }

  @Test
  public void testCreateEventSeriesUntilaDate() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T18::00").build();
    calendarModel.createEvent(event, "MTWRFSU", null, "2025-11-06");
    checkAllEvents(
        "16::00", "18::00",
        "2025-10-27", "2025-10-28", "2025-10-29", "2025-10-30", "2025-10-31",
        "2025-11-01", "2025-11-02", "2025-11-03", "2025-11-04", "2025-11-05"
    );
  }

  @Test
  public void testCreateInvalidRepeatsOnThrowException() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T17::00").build();

    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "-10", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "10", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MTWK", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, null, "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "@", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "Monday", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MMMMMMMMMMMMMMMX", "5", null)
    );
  }

  @Test
  public void testCreateInvalidOccurrencesThrowsException() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T17::00").build();

    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "-5", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "0", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "5.2", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "MSMDFLSKDj", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "@", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "X", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "Ten", null));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "", null));
  }

  @Test
  public void testCreateInvalidUntilThrowsException() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T17::00").build();

    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "-5"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "2024"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "2024-04-05T00::00"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "0000-00-00"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "2024-XX-14"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "null"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, "next year"));
    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, ""));
  }

  @Test
  public void testOnlyOccurrenceOrUntilShouldBeGiven() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T17::00").build();

    assertThrows(IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", "5", "2025-10-10"));
  }

  @Test
  public void testBothOccurrenceAndUntilShouldNotBeGiven() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-27T16::00", "2025-10-27T17::00").build();

    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MRSU", null, null)
    );
  }

  @Test
  public void testEventShouldNotBeNullInSeries() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(null, "MT", "5", null)
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(null, "MT", null, "2024-04-05")
    );
  }

  @Test
  public void testSingleAndSeriesEventsCreation() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-26T12::00", "2025-10-26T17::00").build();
    Event event2 =
        new Event.EventBuilder("Meeting 1", "2025-10-21T12::00", "2025-10-21T17::00").build();
    calendarModel.createEvent(event2, "MTWRFSU", "5", null);
    calendarModel.createEvent(event);
    checkAllEvents(
        "12::00", "17::00",
        "2025-10-21", "2025-10-22", "2025-10-23", "2025-10-24", "2025-10-25", "2025-10-26"
    );
  }

  @Test
  public void testCreateThrowsExceptionIfConflictWithSeries() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-24T12::00", "2025-10-24T17::00").build();
    Event event2 =
        new Event.EventBuilder("Meeting 1", "2025-10-21T12::00", "2025-10-21T17::00").build();
    calendarModel.createEvent(event2, "MTWRFU", "5", null);
    assertThrows(IllegalArgumentException.class, () -> calendarModel.createEvent(event));
  }

  @Test
  public void testCreateThrowsExceptionIfConflictWithSingleEvent() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-24T12::00", "2025-10-24T17::00").build();
    Event event2 =
        new Event.EventBuilder("Meeting 1", "2025-10-21T12::00", "2025-10-21T17::00").build();
    calendarModel.createEvent(event);
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event2, "MTWRFU", "5", null)
    );
  }

  @Test
  public void testMultiDayRepeatingEventsNotAllowed() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-24T12::00", "2025-10-25T17::00").build();
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.createEvent(event, "MTW", "10", null)
    );
  }

  @Test
  public void testSeriesNotCreatedWhenUntilIsBefore() {
    Event event =
        new Event.EventBuilder("Meeting 1", "2025-10-24T12::00", "2025-10-24T17::00").build();
    calendarModel.createEvent(event, "MTW", null, "2024-10-24");
    assertFalse(
        calendarModel.printEvents("2023-01-01T00::00", "2026-12-31T23::59")
            .contains(event.getSubject())
    );
  }

  private void checkAllEvents(String startTime, String endTime, String... seriesTimes) {
    assertEquals(
        Arrays.stream(seriesTimes)
            .map(
                time -> new Event.EventBuilder(
                    "Meeting 1", time + "T" + startTime, time + "T" + endTime
                ).build().toString()
            )
            .collect(Collectors.joining("")),
        calendarModel.printEvents(
            seriesTimes[0] + "T00::00",
            seriesTimes[seriesTimes.length - 1] + "T23::59"
        )
    );
  }

}
