package calendar.helper;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import calendar.view.CalendarGraphicalUserInterfaceView;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Collection;

/**
 * A mock gui view for testing {@link calendar.controller.GuiCalendarControllerImpl}. This
 * mock view will store the signature of the method called of it. These signatures are stored
 * along with values of the arguments that are passed to it. Thus, it can be tested whether a
 * particular method has been called or not. The method {@link #getAction} is used to get this
 * signature.
 */
public class MockGuiView implements CalendarGraphicalUserInterfaceView {

  private Appendable appendable;

  /**
   * Constructs this mock view. Initially the {@link #getAction} method should return
   * an empty string as no method has been called.
   */
  public MockGuiView() {
    clear();
  }

  @Override
  public void display(CalendarActions calendarActions, Runnable setup) {
    append("display(%s, %s)", calendarActions, setup);
    setup.run();
  }

  @Override
  public void publishActiveCalendar(String activeCalendar, String timezone) {
    append("publishActiveCalendar(%s, %s)", activeCalendar, timezone);
  }

  @Override
  public void publishAllCalendarList(Collection<String> names) {
    append("publishAllCalendarList(%s)", names);
  }

  @Override
  public void publishEventsList(Collection<Event> events) {
    append("publishEventsList(%s)", events);
  }

  @Override
  public void changeSelectedDate(LocalDate selectedDate) {
    append("changeSelectedDate(%s)", selectedDate);
  }

  @Override
  public void publishSuccessMessage(String title, String message) {
    append("publishSuccessMessage(%s, %s)", title, message);
  }

  @Override
  public void publishErrorMessage(String title, String message) {
    append("publishErrorMessage(%s, %s)", title, message);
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
  }

}
