package calendar.helper;

import calendar.model.Event;
import calendar.model.MultipleCalendar;
import java.io.IOException;
import java.time.ZoneId;
import java.util.Map;
import java.util.Set;

/**
 * A mock calendar model for testing {@link calendar.controller.GuiCalendarControllerImpl}.
 * This mock view will store the signature of the method called of it. These signatures are
 * stored along with values of the arguments that are passed to it. Thus, it can be tested
 * whether a particular method has been called or not. The method {@link #getAction} is used
 * to get this signature. This mock also provides opportunity to mock failures while performing
 * a specific actions to test if controller takes appropriate action after failure. The method
 * {@link #fail} is used to mock failure.
 */
public class MockCalendarModel implements MultipleCalendar {

  private Appendable appendable;
  private boolean toFail;

  /**
   * Initializes this mock. Initially the {@link #getAction} method should return
   * an empty string as no method has been called.
   */
  public MockCalendarModel() {
    this.appendable = new StringBuilder();
    toFail = false;
  }

  @Override
  public void createCalendar(String name, String timezone) {
    append("createCalendar(%s, %s)", name, timezone);
  }

  @Override
  public void useCalendar(String name) {
    append("useCalendar(%s)", name);
  }

  @Override
  public void editCalendarProperty(String calendarName, String property, String newValue) {
    append("editCalendarProperty(%s, %s, %s)", calendarName, property, newValue);
  }

  @Override
  public String getCurrentCalendarName() {
    return "Default";
  }

  @Override
  public Set<String> getAllCalendarNames() {
    return Set.of();
  }

  @Override
  public void copyEvent(
      String eventSubject, String sourceDateTime, String targetCalendarName, String targetDateTime
  ) {
    append(
        "copyEvent(%s, %s, %s)", eventSubject, sourceDateTime, targetCalendarName, targetDateTime
    );
  }

  @Override
  public void copyEventsOnDate(String sourceDate, String targetCalendarName, String targetDate) {
    append("copyEventsOnDate(%s, %s, %s)", sourceDate, targetCalendarName, targetDate);
  }

  @Override
  public void copyEventsBetweenDates(
      String startDate, String endDate, String targetCalendarName, String targetStartDate
  ) {
    append(
        "copyEventsBetweenDates(%s, %s, %s)",
        startDate, endDate, targetCalendarName, targetStartDate
    );
  }

  @Override
  public void createEvent(Event event) {
    append("createEvent(%s)", event);
  }

  @Override
  public void createEvent(Event event, String repeatsOn, String occurrence, String until) {
    append("createEvent(%s, %s, %s, %s)", event, repeatsOn, occurrence, until);
  }

  @Override
  public String printEvents(String startDateTime, String endDateTime) {
    append("printEvents(%s, %s)", startDateTime, endDateTime);
    return "";
  }

  @Override
  public String printEvents(String date) {
    append("printEvents(%s, %s)", date);
    return "";
  }

  @Override
  public String getUserStatus(String dateTime) {
    append("getUserStatus(%s, %s)", dateTime);
    return "";
  }

  @Override
  public void editSingleEvent(
      String subject, String startDateTime, String endDateTime, Map<String, String> propertyValueMap
  ) {
    append(
        "editSingleEvent(%s, %s, %s, %s)", subject, startDateTime, endDateTime, propertyValueMap
    );
  }

  @Override
  public void editFutureEvents(
      String subject, String startDateTime, Map<String, String> propertyValueMap
  ) {
    append("editFutureEvents(%s, %s, %s)", subject, startDateTime, propertyValueMap);
  }

  @Override
  public void editSeriesEvents(
      String subject, String startDateTime, Map<String, String> propertyValueMap
  ) {
    append("editSeriesEvents(%s, %s, %s)", subject, startDateTime, propertyValueMap);
  }

  @Override
  public ZoneId getCurrentCalendarTimezone() {
    append("getCurrentCalendarTimezone()");
    return ZoneId.of("America/New_York");
  }

  @Override
  public Set<Event> getEvents() {
    return Set.of();
  }

  /**
   * Prepares this mock to fail for any of the interface methods which will be called
   * after this point on this mock object. The execution will produce an
   * {@link IllegalStateException} if this method has been called.
   */
  public void fail() {
    toFail = true;
  }

  /**
   * Returns all the signatures of the methods that are called until now on this model.
   *
   * @return a string containing all called method signatures
   */
  public String getAction() {
    return appendable.toString();
  }

  /**
   * Clears any stored signatures in this mock.
   */
  public void clear() {
    appendable = new StringBuilder();
  }

  private void append(String format, Object... args) {
    try {
      appendable.append(String.format(format, args));
      appendable.append(System.lineSeparator());
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
    if (toFail) {
      throw new IllegalStateException();
    }
  }

}
