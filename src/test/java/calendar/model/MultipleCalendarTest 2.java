package calendar.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Class representing unit tests for the {@code MultipleCalendarImpl}.
 */
public class MultipleCalendarTest {

  private MultipleCalendar multipleCalendar;
  private MultipleCalendar eventsFilledMultipleCalendar;

  /**
   * set up events before executing the tests.
   */
  @Before
  public void setUp() {
    multipleCalendar = new MultipleCalendarImpl();
    eventsFilledMultipleCalendar = new MultipleCalendarImpl();
    setupEventsFilledMultipleCalendar();
  }

  /**
   * creates different calendars and populates them.
   */
  public void setupEventsFilledMultipleCalendar() {
    eventsFilledMultipleCalendar.createCalendar("1", "America/New_York");
    eventsFilledMultipleCalendar.createCalendar("2", "Asia/Kolkata");
    eventsFilledMultipleCalendar.createCalendar("3", "Australia/Sydney");

    eventsFilledMultipleCalendar.useCalendar("1");
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 1", "2025-12-31").build()
    );
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 2", "2026-01-01").build()
    );

    eventsFilledMultipleCalendar.useCalendar("2");
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 3", "2025-12-30").build()
    );
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 4", "2026-01-02").build()
    );
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 5", "2025-12-31T14::30", "2025-12-31T15::30")
            .build()
    );
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 6", "2025-12-31").build()
    );
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 5", "2011-12-31").build()
    );
    eventsFilledMultipleCalendar.createEvent(
        new Event.EventBuilder("event 7", "2025-12-31T14::30", "2025-12-31T15::30")
            .build()
    );
  }

  @Test
  public void testCreateCalendar() {
    multipleCalendar.createCalendar("calendar1", "America/New_York");
    multipleCalendar.createCalendar("calendar2", "Asia/Kolkata");
    Set<String> calendars = multipleCalendar.getAllCalendarNames();
    assertTrue(calendars.contains("calendar1"));
    assertTrue(calendars.contains("calendar2"));
  }

  @Test
  public void testCreateCalendarWithInvalidInput() {
    assertThrows(
        IllegalArgumentException.class,
        () -> eventsFilledMultipleCalendar.createCalendar("2", "Asia/Kolkata")
    );
  }

  @Test
  public void testEditCalendarName() {
    multipleCalendar.createCalendar("calendar1", "America/New_York");
    multipleCalendar.createCalendar("calendar2", "Asia/Kolkata");
    multipleCalendar.editCalendarProperty("calendar1", "name", "calendar3");
    Set<String> calendars = multipleCalendar.getAllCalendarNames();
    assertFalse(calendars.contains("calendar1"));
    assertTrue(calendars.contains("calendar2"));
    assertTrue(calendars.contains("calendar3"));
  }

  @Test
  public void testEditThrowsExceptionForInvalidProperty() {
    multipleCalendar.createCalendar("calendar1", "America/New_York");
    multipleCalendar.createCalendar("calendar2", "Asia/Kolkata");
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.editCalendarProperty("calendar1", "color", "invalid")
    );
  }

  @Test
  public void testUseThrowsExceptionWhenCalendarNotPresent() {
    multipleCalendar.createCalendar("calendar1", "America/New_York");
    multipleCalendar.createCalendar("calendar2", "Asia/Kolkata");
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.useCalendar("calendar3")
    );
  }

  @Test
  public void testUseThrowsExceptionWhenCalendarIsEmpty() {
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.useCalendar("calendar1")
    );
  }

  @Test
  public void testUseChoosesCorrectCalendar() {
    String events;

    eventsFilledMultipleCalendar.useCalendar("1");
    assertEquals("1", eventsFilledMultipleCalendar.getCurrentCalendarName());
    events = eventsFilledMultipleCalendar.printEvents("2024-01-01T00::00", "2027-01-01T00::00");
    assertTrue(events.contains("event 1"));
    assertTrue(events.contains("event 2"));
    assertFalse(events.contains("event 3"));
    assertFalse(events.contains("event 4"));
    assertFalse(events.contains("event 5"));

    eventsFilledMultipleCalendar.useCalendar("2");
    assertEquals("2", eventsFilledMultipleCalendar.getCurrentCalendarName());
    events = eventsFilledMultipleCalendar.printEvents("2024-01-01T00::00", "2027-01-01T00::00");
    assertFalse(events.contains("event 1"));
    assertFalse(events.contains("event 2"));
    assertTrue(events.contains("event 3"));
    assertTrue(events.contains("event 4"));
    assertTrue(events.contains("event 5"));
  }

  @Test
  public void testCopyEvent() {
    eventsFilledMultipleCalendar.useCalendar("2");
    eventsFilledMultipleCalendar.copyEvent(
        "event 5", "2025-12-31T14::30", "1", "2026-12-31T16::30"
    );
    eventsFilledMultipleCalendar.useCalendar("1");
    String events = eventsFilledMultipleCalendar.printEvents("2026-12-31");
    Event event = new Event.EventBuilder("event 5", "2026-12-31T16::30", "2026-12-31T17::30")
        .build();
    assertTrue(events.contains(event.toString()));
  }

  @Test
  public void testCopyEventsOnDate() {
    eventsFilledMultipleCalendar.useCalendar("2");
    eventsFilledMultipleCalendar.copyEventsOnDate("2025-12-31", "1", "2025-12-29");
    Event event =
        new Event.EventBuilder("event 5", "2025-12-29T04::00", "2025-12-29T05::00").build();
    Event event2 =
        new Event.EventBuilder("event 6", "2025-12-29T21::30", "2025-12-30T06::30").build();
    eventsFilledMultipleCalendar.useCalendar("1");
    String events = eventsFilledMultipleCalendar.printEvents("2025-12-29");
    assertTrue(events.contains(event.toString()));
    assertTrue(events.contains(event2.toString()));
  }

  @Test
  public void testCopyEventsBetweenDates() {
    eventsFilledMultipleCalendar.useCalendar("2");
    eventsFilledMultipleCalendar.copyEventsBetweenDates(
        "2025-12-31", "2026-01-01", "1", "2026-01-31"
    );
    final Event event =
        new Event.EventBuilder("event 5", "2026-01-31T04::00", "2026-01-31T05::00").build();
    final Event event2 =
        new Event.EventBuilder("event 6", "2026-01-30T21::30", "2026-01-31T06::30").build();
    eventsFilledMultipleCalendar.useCalendar("1");
    String events = eventsFilledMultipleCalendar.printEvents("2026-01-31");
    System.out.println(events);
    assertTrue(events.contains(event.toString()));
    assertTrue(events.contains(event2.toString()));
  }

  @Test
  public void testUseInvalidCalendarThrowsException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.useCalendar("invalid")
    );
  }

  @Test
  public void testOperationsWithoutCalendarSelectThrowException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.createEvent(new Event.EventBuilder("test", "2025-12-01").build())
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.createEvent(
            new Event.EventBuilder("test", "2025-12-01").build(), "MT", "10", null
        )
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.printEvents("2025-01-01")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.printEvents("2025-01-01T00::00", "2025-01-01T00::30")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.getUserStatus("2025-12-31")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.editSingleEvent(
            "subject", "event 1", "2025-01-01T00::00", Map.of("2025-01-01T00::30", "event2")
        )
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> multipleCalendar.editFutureEvents(
            "subject", "event 1", Map.of("2025-01-01T00::00", "event2")
        )
    );
  }

  @Test
  public void testRenamingToExistingNameThrowsException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> eventsFilledMultipleCalendar.editCalendarProperty("2", "name", "1")
    );
  }

}
