package calendar.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Represents unit tests for the {@code Event} class..
 */
public class EventTest {

  @Test
  public void testBuilder() {
    Event event = new Event.EventBuilder("Test Event", "2025-04-05")
        .description("Test Description")
        .location("Online")
        .status("private")
        .build();
    assertEquals("Test Event", event.getSubject());
    assertEquals("2025-04-05T08:00", event.getStartDateTime().toString());
    assertEquals("2025-04-05T17:00", event.getEndDateTime().toString());
    assertEquals("Test Description", event.getDescription());
    assertEquals("Online", event.getLocation());
    assertEquals("private", event.getStatus());
  }

  @Test
  public void testIsAllDayEvent() {
    Event event = new Event.EventBuilder("Test Event", "2024-05-06").build();
    assertTrue(event.isAllDayEvent());
    event = new Event.EventBuilder("Test Event", "2024-05-06T08::00", "2025-05-06T17::00").build();
    assertFalse(event.isAllDayEvent());
    event = new Event.EventBuilder("Test Event", "2024-05-06T08::00", "2025-05-06T17::01").build();
    assertFalse(event.isAllDayEvent());
    event = new Event.EventBuilder("Test Event", "2024-05-06T08::01", "2025-05-06T17::00").build();
    assertFalse(event.isAllDayEvent());
    event = new Event.EventBuilder("Test Event", "2024-05-06T09::00", "2025-05-06T17::00").build();
    assertFalse(event.isAllDayEvent());
    event = new Event.EventBuilder("Test Event", "2024-05-06T08::00", "2025-05-06T18::00").build();
    assertFalse(event.isAllDayEvent());
    event = new Event.EventBuilder("Test Event", "2024-05-06T08::00", "2025-05-07T17::00").build();
    assertFalse(event.isAllDayEvent());
  }

  @Test
  public void testEndTimeBeforeStartTimeThrowsException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "2024-05-06T08::00", "2024-05-06T07::00").build()
    );
  }

  @Test
  public void testNullArgumentsThrowException() {
    assertThrows(IllegalArgumentException.class, () -> new Event.EventBuilder(null, "2025-04-05"));
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder(null, "2025-04-05T00::00", "2025-04-05T00::30")
    );
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder("Subject 1", "2025-04-05T00::30", null));
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder(null, null, "2025-04-05T00::30"));
  }

  @Test
  public void testInvalidSubjectThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> new Event.EventBuilder("", "2025-04-05"));
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder("", "2025-04-05T00::00", "2025-04-05T00::30"));
  }

  @Test
  public void testInvalidDatesThrowException() {
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "2025-14-05"));
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "abcd"));
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "XXXX"));
    assertThrows(IllegalArgumentException.class, () -> new Event.EventBuilder("Test Event", "@"));
    assertThrows(IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "2025"));
    assertThrows(IllegalArgumentException.class, () -> new Event.EventBuilder("Test Event", ""));
    assertThrows(IllegalArgumentException.class, () -> new Event.EventBuilder("Test Event", null));
  }

  @Test
  public void testInvalidDateTimesThrowException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "2025-04-05T12::61", "2025-04-06T00::00")
            .build()
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder(
            "Test Event", "2025-04-06T00::00", "2025-04-07T00::70"
        ).build()
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", null, "2025-04-06T00::00")
            .build()
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "2025-04-06T00::00", null)
            .build()
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "", "2025-04-06T00::00")
            .build()
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> new Event.EventBuilder("Test Event", "2025-04-06T00::00", "")
            .build()
    );
  }

  @Test
  public void testEventsEquality() {
    Event event1 = new Event.EventBuilder("Test Event", "2025-04-05").build();
    assertFalse(event1.equals(new Object()));
    assertFalse(event1.equals(null));
    assertEquals(event1, event1);

    Event event2 = new Event.EventBuilder("Test Event", "2025-04-05").build();
    assertEquals(event1, event2);

    Event event3 =
        new Event.EventBuilder("Test Event", "2025-04-06T00::00", "2025-04-06T01::00").build();
    assertNotEquals(event1, event3);
    assertNotEquals(event2, event3);

    Event event4 = new Event.EventBuilder("Test Event 1", "2025-04-05").build();
    assertNotEquals(event1, event4);

    Event event5 =
        new Event.EventBuilder("Test Event", "2025-04-06T00::00", "2025-04-06T01::01").build();
    Event event6 =
        new Event.EventBuilder("Test Event", "2025-04-06T00::01", "2025-04-06T01::00").build();
    assertNotEquals(event1, event5);
    assertNotEquals(event1, event6);
    assertNotEquals(event3, event5);
    assertNotEquals(event3, event6);
  }

  @Test
  public void testHashCode() {
    Event event1 = new Event.EventBuilder("Test Event", "2025-04-05").build();
    Event event2 = new Event.EventBuilder("Test Event", "2025-04-05").build();
    Event event3 =
        new Event.EventBuilder("Test Event", "2025-04-06T00::00", "2025-04-06T01::00").build();
    assertEquals(event1.hashCode(), event2.hashCode());
    assertNotEquals(event1.hashCode(), event3.hashCode());
    assertNotEquals(event2.hashCode(), event3.hashCode());
  }

  @Test
  public void testToString() {
    Event event = new Event.EventBuilder("Test Event", "2025-04-05")
        .description("Test description")
        .location("Online")
        .status("public")
        .build();
    assertEquals(
        "- Test Event starting on 2025-04-05 at 8:00 AM, "
            + "ending on 2025-04-05 at 5:00 PM at Online\n",
        event.toString()
    );
  }

  @Test
  public void testToStringForMinimalEvent() {
    Event event = new Event.EventBuilder("Test Event", "2025-04-05").build();
    Event event2 = new Event.EventBuilder("Test Event", "2025-04-05").location("").build();
    String toString =
        "- Test Event starting on 2025-04-05 at 8:00 AM, ending on 2025-04-05 at 5:00 PM\n";
    assertEquals(toString, event.toString());
    assertEquals(toString, event2.toString());
  }

}
