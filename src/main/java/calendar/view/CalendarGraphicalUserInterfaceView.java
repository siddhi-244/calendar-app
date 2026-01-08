package calendar.view;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import java.time.LocalDate;
import java.util.Collection;

/**
 * A graphical user interface view for calendar application. This view, unlike a command
 * line only view, provides more than one publish method. Events, calendars, active calendar
 * etc. components can be displayed on different sections of the UI. This view is dependent
 * on {@link CalendarActions} for delegating handling of user inputs happening on its UI.
 *
 * @see CalendarActions
 */
public interface CalendarGraphicalUserInterfaceView {

  /**
   * Displays this view. In most implementations, this method will set the main window
   * of the calendar application as visible to user. This method accepts a routine
   * {@code setup} which is run after this view is completely initialized and main window
   * is visible. This is provided so that whatever the initial setup (for e.g. selecting
   * some box, highlighting etc.) the user wants to perform on this view.
   *
   * @param calendarActions instance of {@link CalendarActions} responsible for handling user
   *                        input events like button click on this UI
   * @param setup           initial setup to perform after showing the main window
   */
  void display(CalendarActions calendarActions, Runnable setup);

  /**
   * Publishes active calendar with name {@code activeCalendar} and timezone
   * {@code timezone} to this view. If the view has a separate section (like textbox or
   * title pane etc.), it can display the name and timezone.
   *
   * @param activeCalendar the name of active calendar
   * @param timezone       the timezone of active calendar
   */
  void publishActiveCalendar(String activeCalendar, String timezone);

  /**
   * Publishes all the calendars that are created until now to this UI. If the view
   * shows list of all calendars, this method is useful to update this list.
   *
   * @param names a collection of all calendar names
   */
  void publishAllCalendarList(Collection<String> names);

  /**
   * Publishes events to be displayed on this calendar. This method is useful to
   * the UI in various ways. a UI can decide to show only events that are set on
   * the selected day or another UI can display a list of all events. Regardless,
   * this method will pass the currently created events of the currently selected
   * calendar to this view.
   *
   * @param events a collection of events that the view is supposed to display
   */
  void publishEventsList(Collection<Event> events);

  /**
   * Changes the selected date that is highlighted on the view.
   *
   * @param selectedDate the date which is to be selected
   */
  void changeSelectedDate(LocalDate selectedDate);

  /**
   * Publishes a success message. Depending on the UI, it can have a separate dialog
   * box for showing this dialog box, or it can have some dedicated space on the main
   * window for displaying this message.
   *
   * @param title   the title of the success message
   * @param message the message to be displayed
   */
  void publishSuccessMessage(String title, String message);

  /**
   * Publishes an error message.  Depending on the UI, it can have a separate dialog
   * box for showing this dialog box, or it can have some dedicated space on the main
   * window for displaying this message.
   *
   * @param title   the title of the error message
   * @param message the message to be displayed
   */
  void publishErrorMessage(String title, String message);

}
