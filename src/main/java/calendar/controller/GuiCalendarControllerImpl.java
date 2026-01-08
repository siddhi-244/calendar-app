package calendar.controller;

import calendar.export.CsvCalendarExporter;
import calendar.export.IcsCalendarExporter;
import calendar.model.Event;
import calendar.model.MultipleCalendar;
import calendar.view.CalendarGraphicalUserInterfaceView;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

/**
 * A controller implementation that connects the {@link MultipleCalendar} model
 * with a GUI view. This controller handles all user-driven actions such as creating
 * calendars, modifying events, changing the active calendar, and exporting data.
 * It also ensures the UI stays synchronized with updates in the model.
 */
public class GuiCalendarControllerImpl implements CalendarController, CalendarActions {

  private static final String defaultName = "Default Calendar";
  private static final String defaultTimezone = ZoneId.systemDefault().toString();

  private final MultipleCalendar calendarModel;
  private final CalendarGraphicalUserInterfaceView view;

  /**
   * Configuration storing strings that will be displayed on message dialog boxes that
   * the view shows. Depending on whether an action successfully completes, or fails,
   * {@link #showMessage} can show the corresponding dialog box by calling the related
   * method in view.
   */
  private class MessageConfiguration {

    final String successTitle;
    final String successMessage;
    final String errorTitle;
    final String errorMessage;

    /**
     * Creates this configuration with specified titles and messages.
     *
     * @param successTitle   success dialog box title
     * @param successMessage success dialog box message
     * @param errorTitle     error dialog box title
     * @param errorMessage   error dialog box message
     */
    MessageConfiguration(
        String successTitle, String successMessage, String errorTitle, String errorMessage
    ) {
      this.successTitle = successTitle;
      this.successMessage = successMessage;
      this.errorTitle = errorTitle;
      this.errorMessage = errorMessage;
    }

    /**
     * Creates this configuration with specified messages. Most of the success
     * dialog boxes will have {@code "Success"} and error dialog boxes will have
     * {@code "Error"} as title.
     *
     * @param successMessage success dialog box message
     * @param errorMessage   error dialog box message
     */
    MessageConfiguration(String successMessage, String errorMessage) {
      this("Success!", successMessage, "Error!", errorMessage);
    }

    void showMessage(boolean runStatus) {
      if (runStatus) {
        view.publishSuccessMessage(successTitle, successMessage);
      } else {
        view.publishErrorMessage(errorTitle, errorMessage);
      }
    }
  }

  /**
   * Constructs the GUI controller with the given calendar model.
   * Sets up a default calendar and initializes the graphical view.
   *
   * @param calendarModel the calendar model handling data storage and logic
   */
  public GuiCalendarControllerImpl(
      MultipleCalendar calendarModel, CalendarGraphicalUserInterfaceView view
  ) {
    this.calendarModel = calendarModel;
    this.view = view;
  }

  @Override
  public void run() {
    setupModel();
    view.display(this, this::setupView);
  }

  @Override
  public void createCalendarButtonPressed(String calendarName, String timezone) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.createCalendar(calendarName, timezone);
          view.publishAllCalendarList(calendarModel.getAllCalendarNames());
        },
        new MessageConfiguration(
            "Calendar created successfully",
            "Calendar with name already exists"
        )
    );
  }

  @Override
  public void editCalendarButtonPressed(String name, String timezone) {
    callActionFunctionAndShowMessage(
        () -> {
          editCalendarName(calendarModel.getCurrentCalendarName(), name);
          editCalendarTimezone(name, timezone);
        },
        new MessageConfiguration(
            "Calendar edited successfully",
            "Calendar with name already exists"
        )
    );
  }

  @Override
  public void editSingleEventButtonPressed(
      String subject, String startDateTime, String endDateTime, Map<String, String> edits
  ) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.editSingleEvent(subject, startDateTime, endDateTime, edits);
          view.publishEventsList(calendarModel.getEvents());
        },
        new MessageConfiguration("Edit success", "Some error occurred while editing")
    );
  }

  @Override
  public void editSeriesEventsButtonPressed(
      String subject, String startDateTime, Map<String, String> edits
  ) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.editSeriesEvents(subject, startDateTime, edits);
          view.publishEventsList(calendarModel.getEvents());
        },
        new MessageConfiguration("Edit success", "Some error occurred while editing")
    );
  }

  @Override
  public void editFutureEventsButtonPressed(
      String subject, String startDateTime, Map<String, String> edits
  ) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.editFutureEvents(subject, startDateTime, edits);
          view.publishEventsList(calendarModel.getEvents());
        },
        new MessageConfiguration("Edit success", "Some error occurred while editing")
    );
  }


  @Override
  public void calendarListSelectionClicked(String calendarName) {
    calendarModel.useCalendar(calendarName);
    view.publishActiveCalendar(calendarName, calendarModel.getCurrentCalendarTimezone().toString());
    view.publishEventsList(calendarModel.getEvents());
  }

  @Override
  public void dayTileClicked(LocalDate date) {
    view.changeSelectedDate(date);
    view.publishEventsList(calendarModel.getEvents());
  }

  @Override
  public void createSingleEventButtonPressed(Event event) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.createEvent(event);
          view.publishEventsList(calendarModel.getEvents());
        },
        new MessageConfiguration(
            "Event created successfully", "Event creation failed"
        )
    );
  }

  @Override
  public void createRecurringEventForTimesButtonPressed(Event event, String weekdays, int times) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.createEvent(event, weekdays, Integer.toString(times), null);
          view.publishEventsList(calendarModel.getEvents());
        },
        new MessageConfiguration(
            "Events created successfully", "Event creation failed"
        )
    );
  }

  @Override
  public void createRecurringEventUntilDateButtonPressed(
      Event event, String weekdays, String until
  ) {
    callActionFunctionAndShowMessage(
        () -> {
          calendarModel.createEvent(event, weekdays, null, until);
          view.publishEventsList(calendarModel.getEvents());
        },
        new MessageConfiguration(
            "Events created successfully", "Event creation failed"
        )
    );
  }

  @Override
  public void exportCalendarButtonPressed(String calendarName, String filename, String format) {
    callActionFunctionAndShowMessage(
        () -> {
          try {
            calendarModel.useCalendar(calendarName);
            if (format.equals("csv")) {
              new CsvCalendarExporter().export(calendarModel.getEvents(), filename);
            } else {
              new IcsCalendarExporter(calendarModel.getCurrentCalendarTimezone())
                  .export(calendarModel.getEvents(), filename);
            }
          } catch (Exception exception) {
            throw new RuntimeException();
          }
        },
        new MessageConfiguration(
            "Calendar exported successfully", "Error while exporting calendar"
        )
    );
  }

  @Override
  public void copySingleEventButtonPressed(
      String subject, String startTime, String target, String targetDateTime
  ) {
    callActionFunctionAndShowMessage(
        () -> calendarModel.copyEvent(subject, startTime, target, targetDateTime),
        new MessageConfiguration(
            "Event copied successfully", "Duplicate event observed while copying!"
        )
    );
  }

  @Override
  public void copyEventsForRangeButtonPressed(
      String fromDate, String toDate, String target, String targetDate
  ) {
    callActionFunctionAndShowMessage(
        () -> calendarModel.copyEventsBetweenDates(fromDate, toDate, target, targetDate),
        new MessageConfiguration(
            "All events copied successfully", "Duplicate event observed while copying!"
        )
    );
  }

  private void setupModel() {
    calendarModel.createCalendar(defaultName, defaultTimezone);
    calendarModel.useCalendar(defaultName);
  }

  private void setupView() {
    view.publishAllCalendarList(calendarModel.getAllCalendarNames());
    view.publishActiveCalendar(defaultName, defaultTimezone);
  }

  private void editCalendarName(String calendarName, String newName) {
    if (!calendarName.equals(newName)) {
      calendarModel.editCalendarProperty(calendarName, "name", newName);
      view.publishAllCalendarList(calendarModel.getAllCalendarNames());
    }
  }

  private void editCalendarTimezone(String calendarName, String timezone) {
    calendarModel.editCalendarProperty(calendarName, "timezone", timezone);
    view.publishEventsList(calendarModel.getEvents());
  }

  private void callActionFunctionAndShowMessage(
      Runnable function, MessageConfiguration configuration
  ) {
    configuration.showMessage(checkRunSuccessful(function));
  }

  private boolean checkRunSuccessful(Runnable runnable) {
    try {
      runnable.run();
      return true;
    } catch (Exception e) {
      return false;
    }
  }

}
