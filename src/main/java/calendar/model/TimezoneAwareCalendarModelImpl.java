package calendar.model;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

/**
 * Extends {@link CalendarModel} to provide a calendar model which represents a
 * calendar with a name and timezone as its properties.
 */
public class TimezoneAwareCalendarModelImpl extends CalendarModelImpl
    implements TimezoneAwareCalendarModel {

  private String name;
  private ZoneId timezone;

  /**
   * Initializes a Calendar with given name and timezone.
   *
   * @param name     name of the calendar
   * @param timezone time zone of the calendar
   * @throws IllegalArgumentException when calendar name is empty or null.
   */
  public TimezoneAwareCalendarModelImpl(String name, String timezone) {
    setName(name);
    setTimezoneInternal(timezone);
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public void setName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Calendar name cannot be empty");
    }
    this.name = name;
  }

  @Override
  public ZoneId getTimezone() {
    return timezone;
  }

  @Override
  public void setTimezone(String timezoneStr) {
    ZoneId oldTimezone = this.timezone;
    setTimezoneInternal(timezoneStr);
    convertAllEventTimezones(oldTimezone, this.timezone);
  }

  public Set<Event> getEvents() {
    return calendarEvents;
  }

  private void setTimezoneInternal(String timezoneStr) {
    try {
      this.timezone = ZoneId.of(timezoneStr);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid timezone: " + timezoneStr);
    }
  }

  private void convertAllEventTimezones(ZoneId oldTimeZone, ZoneId newTimeZone) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm");
    Set<Event> currentEvents = new java.util.HashSet<>(calendarEvents);
    Set<Event> eventsSet = calendarEvents;
    for (Event event : currentEvents) {
      eventsSet.remove(event);
      eventsSet.add(
          new Event.EventBuilder(
              event.getSubject(),
              ZonedDateTime.of(event.getStartDateTime(), oldTimeZone)
                  .withZoneSameInstant(newTimeZone)
                  .toLocalDateTime().format(DATE_TIME_FORMATTER),
              ZonedDateTime.of(event.getEndDateTime(), oldTimeZone)
                  .withZoneSameInstant(newTimeZone)
                  .toLocalDateTime().format(formatter)
          ).description(event.getDescription())
              .location(event.getLocation())
              .status(event.getStatus())
              .build()
      );
    }
  }

}