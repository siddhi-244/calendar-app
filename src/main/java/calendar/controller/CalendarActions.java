package calendar.controller;

import calendar.model.Event;
import java.time.LocalDate;
import java.util.Map;

/**
 * Represents a set of actions performed on calendar GUI. Implementation of
 * this interface should provide action listeners of all the actions provided in this
 * interface. It should be noted that while this interface exposes different handlers
 * for similar functions (for e.g. there are different handlers for
 * {@link #createSingleEventButtonPressed} and {@link #createRecurringEventForTimesButtonPressed}
 * and {@link #createRecurringEventUntilDateButtonPressed}), it is possible for a GUI
 * to have only 1 button for that. In this case, the controller can have similar action
 * for all these 3 handlers and then differentiate the behaviour on other user events. This
 * interface assumes that there are separate events for most possible calendar functions to
 * maintain openness to be implemented for many GUI implementations.
 */
public interface CalendarActions {

  /**
   * Handler for create calendar button. The arguments like {@code calendarName} and
   * {@code timezone} are passed to this handler and are received by individual UI based
   * on the specific implementation. For example, a UI using Swing library may have a
   * {@code JTextField} for entering name or timezones. The implementation assumes that
   * the passed values are the values that are to be passed while creating calendar.
   *
   * @param calendarName the name of calendar to be created
   * @param timezone     the timezone of calendar to be created
   */
  void createCalendarButtonPressed(String calendarName, String timezone);

  /**
   * Handler for edit calendar function. The view will be gathering the arguments
   * for this method from its input fields and passing to this method. This method assumes
   * that the edit is to be performed on currently selected calendar. It can be possible
   * that the name or timezone to be edited are equal to their previous values and the
   * implementation needs to handle this case.
   *
   * @param calendarName the new name of calendar
   * @param timezone     the new timezone of calendar
   */
  void editCalendarButtonPressed(String calendarName, String timezone);

  /**
   * Handler for create single event button. It is possible that the UI has only one
   * button for creating single or recurring events. In this case, it needs to appropriately
   * gather the correct condition according to fields (like checkboxes or radio buttons).
   *
   * @param event the event to be created
   */
  void createSingleEventButtonPressed(Event event);

  /**
   * Handler for create recurring event for specific times. It is possible that the UI has
   * only one button for creating single or recurring events. In this case, it needs to
   * appropriately gather the correct condition according to fields (like checkboxes or radio
   * buttons).
   *
   * @param event    the event to be created
   * @param weekdays weekdays on which the event repeats
   * @param times    number of times the event should repeat
   */
  void createRecurringEventForTimesButtonPressed(Event event, String weekdays, int times);

  /**
   * Handler for create recurring event until specific date. It is possible that the UI has
   * only one button for creating single or recurring events. In this case, it needs to
   * appropriately gather the correct condition according to fields (like checkboxes or radio
   * buttons).
   *
   * @param event    the event to be created
   * @param weekdays weekdays on which the event repeats
   * @param until    date until event should repeat
   */
  void createRecurringEventUntilDateButtonPressed(Event event, String weekdays, String until);

  /**
   * Handler for editing a single event button. It is possible that the UI has a single edit
   * button and some other field like radio button decides whether to edit single event or
   * whole series. In that case, all edit functions can be delegated to a single method.
   *
   * @param subject       subject of the event to be edited
   * @param startDateTime start date time of event to be edited
   * @param endDateTime   end date time of event to be edited
   * @param edits         a map containing edits to be performed on the event
   */
  void editSingleEventButtonPressed(
      String subject, String startDateTime, String endDateTime, Map<String, String> edits
  );

  /**
   * Handler for editing an event series. It is possible that the UI has a single edit
   * button and some other field like radio button decides whether to edit single event or
   * whole series. In that case, all edit functions can be delegated to a single method.
   *
   * @param subject       subject of the event in series to be edited
   * @param startDateTime the start date of event to be edited
   * @param edits         a map containing edits to be performed on the event
   */
  void editSeriesEventsButtonPressed(
      String subject, String startDateTime, Map<String, String> edits
  );

  /**
   * Handler for editing all future events in an event series. It is possible that the
   * UI has a single edit button and some other field like radio button decides whether
   * to edit single event or whole series. In that case, all edit functions can be
   * delegated to a single method.
   *
   * @param subject       subject of the event in series to be edited
   * @param startDateTime the start date of event to be edited
   * @param edits         a map containing edits to be performed on the event
   */
  void editFutureEventsButtonPressed(
      String subject, String startDateTime, Map<String, String> edits
  );

  /**
   * Handler for when a day tile of the month view is clicked. It is assumed that most
   * GUI views will be having a month view containing day tiles. In case any view does
   * not provide such option, this method can be left empty.
   *
   * @param date the date which the tile is representing
   */
  void dayTileClicked(LocalDate date);

  /**
   * Handler for when a calendar is selected from list of currently created calendars.
   * The argument {@code calendarName} corresponds to the name of the calendar to be
   * pressed. It can be possible for a view to ask for confirmation before actually
   * changing calendar after user clicks while some views can directly change the
   * calendars. Depending on use case, the state of model needs to be changed or a
   * confirmation dialog can be displayed.
   *
   * @param calendarName the name of calendar which is selected in list
   */
  void calendarListSelectionClicked(String calendarName);

  /**
   * Handler for copying a single event button. This handler corresponds to copying an event
   * from one calendar to another.
   *
   * @param subject        the subject of event to be copied
   * @param startTime      the start time of event to be copied
   * @param target         target calendar where event needs to be copied
   * @param targetDateTime the target date time when this event will be copied
   */
  void copySingleEventButtonPressed(
      String subject, String startTime, String target, String targetDateTime
  );

  /**
   * Handler for copying events within a range of dates. This handler corresponds to
   * copying all events between a range from one calendar to another.
   *
   * @param fromDate   starting date from which to start copying events
   * @param toDate     ending date until which to copy events
   * @param target     target calendar where the events need to be copied
   * @param targetDate the target date to be considered as starting date for copying events
   */
  void copyEventsForRangeButtonPressed(
      String fromDate, String toDate, String target, String targetDate
  );

  /**
   * Handler for export calendar button.
   *
   * @param calendarName name of calendar which is selected in view
   * @param filename     the filename of the export file
   * @param format       format of the exported file (e.g. csv, ics)
   */
  void exportCalendarButtonPressed(String calendarName, String filename, String format);

}
