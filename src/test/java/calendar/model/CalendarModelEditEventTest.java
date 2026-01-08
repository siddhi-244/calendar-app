package calendar.model;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import calendar.helper.CalendarModelTestsSetup;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.junit.AfterClass;
import org.junit.Test;

/**
 * Class representing tests for edit commands.
 */
public class CalendarModelEditEventTest extends CalendarModelTestsSetup {

  /**
   * Remove all the unnecessary tests after executing tests.
   *
   * @throws IOException in case of any collisions
   */
  @AfterClass
  public static void tearDown() throws IOException {
    for (String filePath : new String[] {
        "test-private.csv", "test-public.csv", "null-test.csv", "comma-test.csv"
    }) {
      Files.deleteIfExists(Paths.get(filePath));
    }
  }

  @Test
  public void testEditSubject() {
    Event event =
        new Event.EventBuilder("New Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30").build();
    calendarModel.editSingleEvent(
        "Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30", Map.of("subject", "New Meeting 3")
    );
    assertTrue(calendarModel.printEvents("2025-10-30").contains(event.toString()));
  }

  @Test
  public void testEditStart() {
    Event event =
        new Event.EventBuilder("Meeting 3", "2025-10-30T15::00", "2025-10-30T16::30").build();
    calendarModel.editSingleEvent(
        "Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30", Map.of("start", "2025-10-30T15::00")
    );
    assertTrue(calendarModel.printEvents("2025-10-30").contains(event.toString()));
  }

  @Test
  public void testEditEnd() {
    Event event =
        new Event.EventBuilder("Meeting 3", "2025-10-30T15::30", "2025-10-30T16::00").build();
    calendarModel.editSingleEvent(
        "Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30", Map.of("end", "2025-10-30T16::00")
    );
    assertTrue(calendarModel.printEvents("2025-10-30").contains(event.toString()));
  }

  @Test
  public void testEditDescription() {
    Event event = new Event.EventBuilder("Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30")
        .description("Meeting kept for discussion")
        .build();
    calendarModel.editSingleEvent(
        "Meeting 3", "2025-10-30T15::30",
        "2025-10-30T16::30", Map.of("description", "Meeting kept for discussion")
    );
    assertTrue(calendarModel.printEvents("2025-10-30").contains(event.toString()));
  }

  @Test
  public void testEditLocation() {
    Event event =
        new Event.EventBuilder("Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30")
            .location("Paris")
            .build();
    calendarModel.editSingleEvent(
        "Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30", Map.of("location", "Paris")
    );
    assertTrue(calendarModel.printEvents("2025-10-30").contains(event.toString()));
  }

  @Test
  public void testEditStatus() {
    Event event =
        new Event.EventBuilder("Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30")
            .status("public")
            .build();
    calendarModel.editSingleEvent(
        "Meeting 3", "2025-10-30T15::30", "2025-10-30T16::30", Map.of("status", "public")
    );
    assertTrue(calendarModel.printEvents("2025-10-30").contains(event.toString()));
  }

  @Test
  public void testSingleEventEdit() {
    CalendarModel calendarModel1 = new CalendarModelImpl();
    events.forEach(calendarModel1::createEvent);
    Event event = events.get(4);
    final Event event2 = new Event.EventBuilder(
        event.getSubject(), "2025-11-02T00::00", "2025-11-02T23::59"
    ).build();
    calendarModel1.editSingleEvent(
        event.getSubject(), convertDateTimeToString(event.getStartDateTime()),
        convertDateTimeToString(event.getEndDateTime()), Map.of("end", "2025-11-02T23::59")
    );
    calendarModel1.editSingleEvent(
        event.getSubject(), convertDateTimeToString(event.getStartDateTime()),
        "2025-11-02T23::59", Map.of("start", "2025-11-02T00::00")
    );
    String allEvents = calendarModel1.printEvents("2023-01-01T00::00", "2027-12-12T23::59");
    events.stream()
        .filter(e -> !e.equals(event))
        .forEach(e -> assertTrue(
            "event " + e + " not found in all events",
            allEvents.contains(e.toString())
        ));
    assertTrue(allEvents.contains(event2.toString()));
  }

  @Test
  public void testSingleEventInSeriesEdit() {
    Event edit =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    final Event event1 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-07T10::00", "2025-11-07T13::00")
            .build();
    final Event event2 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .location("Boston")
            .status("private")
            .build();
    final Event event3 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-21T10::00", "2025-11-21T13::00")
            .build();
    calendarModel.editSingleEvent(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        convertDateTimeToString(edit.getEndDateTime()), Map.of("location", "Boston")
    );
    calendarModel.editSingleEvent(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        convertDateTimeToString(edit.getEndDateTime()), Map.of("status", "private")
    );
    String allEvents = calendarModel.printEvents("2023-01-01T00::00", "2027-12-12T23::59");
    events.forEach(e -> assertTrue(
        "event " + e + " not found in all events",
        allEvents.contains(e.toString())
    ));
    assertTrue(allEvents.contains(event1.toString()));
    assertTrue(allEvents.contains(event2.toString()));
    assertTrue(allEvents.contains(event3.toString()));
  }

  @Test
  public void testEventsEdit() {
    Event edit =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    final Event event1 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-07T10::00", "2025-11-07T13::00")
            .build();
    final Event event2 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .location("Boston")
            .status("private")
            .build();
    final Event event3 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-21T10::00", "2025-11-21T13::00")
            .location("Boston")
            .status("private")
            .build();
    calendarModel.editFutureEvents(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        Map.of("location", "Boston")
    );
    calendarModel.editFutureEvents(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        Map.of("status", "private")
    );
    String allEvents = calendarModel.printEvents("2023-01-01T00::00", "2027-12-12T23::59");
    assertTrue(allEvents.contains(event1.toString()));
    assertTrue(allEvents.contains(event2.toString()));
    assertTrue(allEvents.contains(event3.toString()));
  }

  @Test
  public void testSeriesEdit() {
    Event edit =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    final Event event1 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-07T10::00", "2025-11-07T13::00")
            .location("Boston")
            .status("private")
            .build();
    final Event event2 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .location("Boston")
            .status("private")
            .build();
    final Event event3 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-21T10::00", "2025-11-21T13::00")
            .location("Boston")
            .status("private")
            .build();
    calendarModel.editSeriesEvents(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        Map.of("location", "Boston")
    );
    calendarModel.editSeriesEvents(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        Map.of("status", "private")
    );
    String allEvents = calendarModel.printEvents("2023-01-01T00::00", "2027-12-12T23::59");
    assertTrue(allEvents.contains(event1.toString()));
    assertTrue(allEvents.contains(event2.toString()));
    assertTrue(allEvents.contains(event3.toString()));
  }

  @Test
  public void testEditEventsDoesNotChangePastOrSingleEvents() {
    final Event singleEvent =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-10-31T10::00", "2025-10-31T13::00")
            .build();
    final Event pastEvent =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-07T10::00", "2025-11-07T13::00")
            .build();
    final Event edit =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    final Event event1 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .location("Boston")
            .build();
    calendarModel.createEvent(singleEvent);
    calendarModel.editFutureEvents(
        edit.getSubject(), convertDateTimeToString(edit.getStartDateTime()),
        Map.of("location", "Boston")
    );
    String allEvents = calendarModel.printEvents("2023-01-01T00::00", "2027-12-12T23::59");
    assertTrue(allEvents.contains(singleEvent.toString()));
    assertTrue(allEvents.contains(pastEvent.toString()));
    assertTrue(allEvents.contains(event1.toString()));
  }

  @Test
  public void testEditSeriesDoesNotChangeSingleEvents() {
    final Event singleEvent =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-10-31T10::00", "2025-10-31T13::00")
            .build();
    final Event pastEvent =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-07T10::00", "2025-11-07T13::00")
            .location("Boston")
            .build();
    final Event edit =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    final Event event1 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .location("Boston")
            .build();
    calendarModel.createEvent(singleEvent);
    calendarModel.editSeriesEvents(edit.getSubject(),
        convertDateTimeToString(edit.getStartDateTime()), Map.of("location", "Boston"));
    String allEvents = calendarModel.printEvents("2023-01-01T00::00", "2027-12-12T23::59");
    assertTrue(allEvents.contains(singleEvent.toString()));
    assertTrue(allEvents.contains(pastEvent.toString()));
    assertTrue(allEvents.contains(event1.toString()));
  }

  @Test
  public void testInvalidDateCausesException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSingleEvent(
            "Friday Lecture",
            "2025-01-01T00::00", "2025-1-1-1T12::00", Map.of("location", "Boston")
        )
    );
  }

  @Test
  public void testConflictingSingleEditCausesException1() {
    Event event = events.get(0);
    calendarModel.editSingleEvent(
        event.getSubject(), convertDateTimeToString(event.getStartDateTime()),
        convertDateTimeToString(event.getEndDateTime()), Map.of("end", "2025-10-22T16::00")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSingleEvent(
            event.getSubject(), convertDateTimeToString(event.getStartDateTime()),
            convertDateTimeToString(event.getEndDateTime()), Map.of("start", "2025-10-22T15::30")
        )
    );
  }

  @Test
  public void testConflictingSingleEditCausesException2() {
    Event event =
        new Event.EventBuilder("Friday Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    calendarModel.createEvent(event);
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSingleEvent(
            event.getSubject(), convertDateTimeToString(event.getStartDateTime()),
            convertDateTimeToString(event.getEndDateTime()),
            Map.of("subject", "Friday 3 Hour Lecture")
        )
    );
  }

  @Test
  public void testConflictingSingleEditCausesException3() {
    Event event =
        new Event.EventBuilder("Friday Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    calendarModel.createEvent(event);
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSeriesEvents(
            event.getSubject(),
            convertDateTimeToString(event.getStartDateTime()),
            Map.of("subject", "Friday 3 Hour Lecture")
        )
    );
  }

  @Test
  public void testInvalidEditProperty() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSingleEvent(
            "Meeting 3", "2025-10-30T15::30",
            "2025-10-30T16::30", Map.of("randomproperty", "New Meeting 3")
        ));
  }

  @Test
  public void testConflictThrowsException() {
    Event event = events.get(2);
    calendarModel.editSingleEvent(
        event.getSubject(), convertDateTimeToString(event.getStartDateTime()),
        convertDateTimeToString(event.getEndDateTime()), Map.of("subject", "Meeting 1")
    );
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSingleEvent(
            "Meeting 1", convertDateTimeToString(event.getStartDateTime()),
            convertDateTimeToString(event.getEndDateTime()), Map.of("end", "2025-10-21T16::00")
        )
    );
  }

  @Test
  public void testEditStartTimeOfSeries() {
    Event edit =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    calendarModel.editFutureEvents(
        edit.getSubject(),
        convertDateTimeToString(edit.getStartDateTime()), Map.of("start", "2025-11-14T10::30")
    );
    assertTrue(calendarModel.printEvents("2025-11-14").contains(edit.getSubject()));
  }

  @Test
  public void testEditStartTimeOfSingleEventInSeries() {
    calendarModel.editSingleEvent(
        "Friday 3 Hour Lecture", "2025-11-14T10::00",
        "2025-11-14T13::00", Map.of("start", "2025-11-14T11::00")
    );
    Event updatedEvent = new Event.EventBuilder(
        "Friday 3 Hour Lecture", "2025-11-14T11::00", "2025-11-14T13::00"
    ).build();
    assertTrue(calendarModel.printEvents("2025-11-14").contains(updatedEvent.toString()));
    Event unchanged = new Event.EventBuilder(
        "Friday 3 Hour Lecture", "2025-11-07T10::00", "2025-11-07T13::00"
    ).build();
    assertTrue(calendarModel.printEvents("2025-11-07").contains(unchanged.toString()));
  }

  @Test
  public void testEditStartTimeRemovesEmptySeries() {
    Event singleEventSeries = new Event.EventBuilder(
        "One Time Meeting", "2025-12-05T14::00", "2025-12-05T15::00"
    ).build();
    calendarModel.createEvent(singleEventSeries, "F", "1", null);
    calendarModel.editSingleEvent(
        "One Time Meeting", "2025-12-05T14::00",
        "2025-12-05T15::00", Map.of("start", "2025-12-05T14::30")
    );
    assertTrue(calendarModel.printEvents("2025-12-05").contains("One Time Meeting"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditFutureEventsWithInvalidDateTime() {
    calendarModel.editFutureEvents(
        "Friday 3 Hour Lecture", "invalid-datetime", Map.of("location", "Boston")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesEventsWithInvalidDateTime() {
    calendarModel.editSeriesEvents(
        "Friday 3 Hour Lecture", "2025-13-45T99::99", Map.of("location", "Boston")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditNonExistentEvent() {
    calendarModel.editFutureEvents(
        "NonExistent Meeting", "2025-11-14T10::00", Map.of("location", "Boston")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesNonExistentEvent() {
    calendarModel.editSeriesEvents(
        "NonExistent Event", "2025-11-14T10::00", Map.of("status", "Private")
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventsInFutureCreatesDuplicate() {
    Event base = new Event.EventBuilder("Daily", "2024-10-28T09::00", "2024-10-28T09::30").build();
    calendarModel.createEvent(base, "MTWRF", "5", null);
    Event existing = new Event.EventBuilder(
        "Daily", "2024-10-29T10::00", "2024-10-29T10::30"
    ).build();
    calendarModel.createEvent(existing);
    calendarModel.editFutureEvents("Daily", "2024-10-29T09::00",
        Map.of("start", "2024-10-29T10::00"));
  }

  @Test
  public void testEditFutureOfSingleEvent() {
    Event single = new Event.EventBuilder("Solo", "2024-11-05T10::00", "2024-11-05T11::00").build();
    calendarModel.createEvent(single);
    calendarModel.editFutureEvents("Solo", "2024-11-05T10::00", Map.of("location", "NYC"));
    assertTrue(calendarModel.printEvents("2024-11-05").contains("NYC"));
  }

  @Test
  public void testEditSeriesWithStartTimeChange() {
    Event base = new Event.EventBuilder("Weekly", "2024-10-28T14::00", "2024-10-28T15::00").build();
    calendarModel.createEvent(base, "M", "3", null);
    calendarModel.editSeriesEvents(
        "Weekly", "2024-10-28T14::00",
        Map.of("start", "2024-10-28T14::30")
    );
    String output = calendarModel.printEvents("2024-10-28T00::00", "2024-11-30T23::59");
    assertTrue(output.contains("2:30 PM"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditSeriesEndCreatesDuplicate() {
    calendarModel.editSeriesEvents("Friday 3 Hour Lecture", "2025-11-07T10::00",
        Map.of("end", "2025-11-07T13::00"));
  }

  @Test
  public void testEditSeriesKeepsNonStartTimeChanges() {
    Event base = new Event.EventBuilder("Weekly", "2024-11-11T10::00", "2024-11-11T11::00").build();
    calendarModel.createEvent(base, "M", "2", null);
    calendarModel.editSeriesEvents("Weekly", "2024-11-11T10::00", Map.of("location", "NYC"));
    assertTrue(calendarModel.printEvents("2024-11-11").contains("NYC"));
  }

  @Test
  public void testEditFutureEventsWithStartTimeInSeries() {
    Event base = new Event.EventBuilder("Series", "2024-11-18T09::00", "2024-11-18T10::00").build();
    calendarModel.createEvent(base, "MW", "3", null);
    calendarModel.editFutureEvents(
        "Series", "2024-11-20T09::00",
        Map.of("start", "2024-11-20T10::00")
    );
    assertTrue(calendarModel.printEvents("2024-11-20").contains("10:00 AM"));
  }

  @Test
  public void testEditNonStartPropertyDoesNotRemoveFromSeries() {
    Event base =
        new Event.EventBuilder("Keep In Series", "2024-11-25T10::00", "2024-11-25T11::00").build();
    calendarModel.createEvent(base, "M", "2", null);
    calendarModel.editSingleEvent(
        "Keep In Series", "2024-11-25T10::00",
        "2024-11-25T11::00", Map.of("location", "Boston")
    );
    String output = calendarModel.printEvents("2024-11-25T00::00", "2024-12-10T23::59");
    int occurrences = output.split("Keep In Series").length - 1;
    assertTrue(occurrences >= 2);
  }

  @Test
  public void testEditSeriesCausesConflictWithSingleThrowsException() {
    Event event1 =
        new Event.EventBuilder("Lecture on Friday", "2025-11-14T10::00", "2025-11-14T13::00")
            .build();
    Event event2 =
        new Event.EventBuilder("Friday 3 Hour Lecture", "2025-11-14T10::30", "2025-11-14T13::00")
            .build();
    calendarModel.createEvent(event1);
    calendarModel.createEvent(event2);
    assertThrows(
        IllegalArgumentException.class,
        () -> calendarModel.editSeriesEvents(
            "Friday 3 Hour Lecture",
            "2025-11-14T10::00", Map.of("subject", "Lecture on Friday")
        )
    );
  }

  /**
   * Convert {@code LocalDateTime} object to a string.
   *
   * @param dateTime date time object
   * @return String representation of the date time object
   */
  protected String convertDateTimeToString(LocalDateTime dateTime) {
    return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm"));
  }
}
