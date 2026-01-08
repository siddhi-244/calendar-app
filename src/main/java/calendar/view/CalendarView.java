package calendar.view;

import java.io.Closeable;

/**
 * Represents any type of view which shows the output of queries on calendar. A view
 * can be as simple as just standard output, or it can also be a GUI. Any new message
 * can be published to this view using {@link #publish} method.
 */
public interface CalendarView extends Closeable {

  /**
   * Publishes message {@code message} to this view.
   *
   * @param message the message to be published
   */
  void publish(String message);

}
