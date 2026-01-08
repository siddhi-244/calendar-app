package calendar.model;


import java.util.Map;

/**
 * Represents a class that defines all operations that can be performed on a single Calendar
 * such as creating an event, editing an event, creating recurring events, editing series of events
 * and printing events.
 */
public interface CalendarModel {

  /**
   * Creates and adds an event in the calendar and its stored independently as it's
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
   * Returns bulleted list of events on a specified date.
   *
   * @param dateString the date for which the events should be listed
   * @return a formatted bulleted list of events occurring on the given date
   */
  String printEvents(String dateString);

  /**
   * Returns bulleted list of events in a specified time range.
   *
   * @param startDateTimeString the start date and time of the range.
   * @param endDateTimeString   the end date and time of the range.
   * @return a formatted bulleted list of events occurring between the specified range.
   */
  String printEvents(String startDateTimeString, String endDateTimeString);

  /**
   * Returns the status on a specified date.
   *
   * @param dateTimeString the date on which user status needs to be checked. It should be in the
   *                       format yyyy-MM-dd HH:mm
   * @return "available" if no event is scheduled at this time, "busy" otherwise
   * @throws IllegalArgumentException when the dateTimeString is wrongly formatted
   */
  String getUserStatus(String dateTimeString) throws IllegalArgumentException;

  /**
   * Edit event/events in a calendar.
   *
   * @param subject          subject of the event.
   * @param startDateTime    start date time string of the event.
   * @param endDateTime      end date time string of the event.
   * @param propertyValueMap mapping of property and its value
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
   * @param propertyValueMap mapping of property and its value
   */
  void editFutureEvents(String subject, String startDateTime, Map<String, String> propertyValueMap);

  /**
   * Edit events in the calendar for all the events that have subject {@code subject},
   * and start at {@code startDateTime}. If the match is found to be in a series,
   * then all the events that belong to this series will be edited.
   *
   * @param subject          subject of the event.
   * @param startDateTime    start date time string of the event.
   * @param propertyValueMap mapping of property and its value
   */
  void editSeriesEvents(String subject, String startDateTime, Map<String, String> propertyValueMap);

}
