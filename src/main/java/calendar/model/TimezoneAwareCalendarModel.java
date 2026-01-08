package calendar.model;

import java.time.ZoneId;
import java.util.Set;

/**
 * Represents a calendar model which is aware of the timezone in which it is present.
 * The export functionality of this calendar should generate csv as well as ical format
 * files based on the passed filename. The exported files will contain the timezone
 * information as well. This calendar also supports providing it a unique name.
 */
public interface TimezoneAwareCalendarModel extends CalendarModel {

  /**
   * Returns the name of this calendar model.
   *
   * @return the name of this calendar
   */
  String getName();

  /**
   * Sets the name of the calendar.
   *
   * @param name name of the calendar
   */
  void setName(String name);

  /**
   * Returns the timezone of this calendar model.
   *
   * @return the zone id of the timezone which belongs to this calendar
   */
  ZoneId getTimezone();

  /**
   * Sets the timezone of the calendar.
   *
   * @param timezoneStr timezone of the calendar
   */
  void setTimezone(String timezoneStr);

  /**
   * get a set of all the events in current calendar.
   *
   * @return set of events
   */
  Set<Event> getEvents();

}
