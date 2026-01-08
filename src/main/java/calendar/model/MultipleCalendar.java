package calendar.model;

import java.time.ZoneId;
import java.util.Map;
import java.util.Set;

/**
 * Represents a class that defines all operations that can be performed on multiple calendars
 * including creating a calendar, editing calendar properties, copying events into a calendar and
 * managing events in a calendar.
 */
public interface MultipleCalendar {

  /**
   * Creates a new calendar based on the given name and timezone.
   *
   * @param name     name of the calendar
   * @param timezone timezone of the calendar
   */
  void createCalendar(String name, String timezone);

  /**
   * Utilize a calendar from a collection of calendars to manage and organize events
   * within that specific calendar.
   *
   * @param name name of the calendar to be used
   */
  void useCalendar(String name);

  /**
   * Edits given property of the calendar. It also handles changing the timezone of the
   * events if the property to be edited is timezone.
   *
   * @param calendarName name of the calendar
   * @param property     property to be edited
   * @param newValue     value of the property
   */
  void editCalendarProperty(String calendarName, String property, String newValue);

  /**
   * get the name of currently used calendar.
   *
   * @return name of the calendar
   */
  String getCurrentCalendarName();

  /**
   * get a list of calendars.
   *
   * @return set of calendars
   */
  Set<String> getAllCalendarNames();

  /**
   * Copy event from targetCalendar to current calendar.
   *
   * @param eventSubject       subject of the event to be copied
   * @param sourceDateTime     datetime of the event to be copied
   * @param targetCalendarName name of the calendar where event is to be copied
   * @param targetDateTime     datetime of the event to be set after copying
   */
  void copyEvent(
      String eventSubject, String sourceDateTime, String targetCalendarName, String targetDateTime
  );

  /**
   * Copy event with given date from targetCalendar to current calendar.
   *
   * @param sourceDate         date of the event to be copied
   * @param targetCalendarName name of the calendar where event is to be copied
   * @param targetDate         date of the event to be set after copying
   */
  void copyEventsOnDate(String sourceDate, String targetCalendarName, String targetDate);

  /**
   * copies all events scheduled on that day.
   *
   * @param startDate          start date of the range
   * @param endDate            end date of the range
   * @param targetCalendarName name of the calendar where event is to be copied
   * @param targetStartDate    date of the event to be set after copying
   */
  void copyEventsBetweenDates(
      String startDate, String endDate, String targetCalendarName, String targetStartDate
  );

  /**
   * Creates and adds an event in the selected calendar and its stored independently as it's
   * not a part of any recurring event.
   *
   * @param event the {@code Event} object representing the single event to be added
   *              to the calendar. Contains details such as title, description,
   *              start and end times, and other optional metadata.
   */
  void createEvent(Event event);

  /**
   * create an event that repeats automatically over a defined interval — such as daily,
   * weekly, monthly, or yearly.
   *
   * @param event      the {@code Event} object representing the base event to be added
   *                   to the calendar. Contains details such as title, start and end times,
   *                   description, and location.
   * @param repeatsOn  a list or set of days of the week on which the event repeats
   *                   (e.g., MONDAY, WEDNESDAY, FRIDAY).
   * @param occurrence the total number of times the event should occur.
   *                   If set, the event will repeat for this many instances
   *                   unless an {@code until} date is also specified.
   * @param until      the end date indicating when the event series should stop repeating.
   */
  void createEvent(Event event, String repeatsOn, String occurrence, String until);

  /**
   * Returns bulleted list of events in a specified time range.
   *
   * @param startDateTime the start date and time of the range.
   * @param endDateTime   the end date and time of the range.
   * @return a formatted bulleted list of events occurring between the specified range.
   */
  String printEvents(String startDateTime, String endDateTime);

  /**
   * Returns bulleted list of events on a specified date.
   *
   * @param date the date for which the events should be listed
   * @return a formatted bulleted list of events occurring on the given date
   */
  String printEvents(String date);

  /**
   * Returns the status on a specified date.
   *
   * @param dateTime the date on which user status needs to be checked. It should be in the
   *                 format yyyy-MM-dd HH:mm
   * @return "available" if no event is scheduled at this time, "busy" otherwise
   * @throws IllegalArgumentException when the dateTimeString is wrongly formatted
   */
  String getUserStatus(String dateTime);

  /**
   * Edit event/events in a calendar.
   *
   * @param subject          subject of the event.
   * @param startDateTime    start date time string of the event.
   * @param endDateTime      end date time string of the event.
   * @param propertyValueMap mapping of property to its new value
   */
  void editSingleEvent(
      String subject, String startDateTime, String endDateTime, Map<String, String> propertyValueMap
  );

  /**
   * Edit events in the calendar for all the events that have subject {@code subject},
   * and start at {@code startDateTime}. If the match is found to be in a series, then
   * all the future events that belong to this series and lie after {@code startDateTime}
   * will be edited.
   *
   * @param subject          subject of the event.
   * @param startDateTime    start date time string of the event.
   * @param propertyValueMap mapping of property to its new value
   */
  void editFutureEvents(String subject, String startDateTime, Map<String, String> propertyValueMap);

  /**
   * Edit events in the calendar for all the events that have subject {@code subject},
   * and start at {@code startDateTime}. If the match is found to be in a series,
   * then all the events that belong to this series will be edited.
   *
   * @param subject          subject of the event.
   * @param startDateTime    start date time string of the event.
   * @param propertyValueMap mapping of property to its new value
   */
  void editSeriesEvents(String subject, String startDateTime, Map<String, String> propertyValueMap);

  /**
   * Returns the time zone of the currently active calendar.
   *
   * @return the {@link ZoneId} representing the calendar's time zone
   */
  ZoneId getCurrentCalendarTimezone();

  /**
   * Returns all events in the currently active calendar.
   *
   * @return a set of {@link Event} objects representing the events in the active calendar
   */
  Set<Event> getEvents();
}