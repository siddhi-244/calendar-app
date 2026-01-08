package calendar.view;

import java.io.PrintStream;

/**
 * Represents a simple calendar view implemented for publishing messages to some output
 * print stream. It will simply write the messages to the stream immediately to update
 * the results. This print stream can be standard output or other advanced stream like
 * a file.
 */
public class CalendarViewImpl implements CalendarView {

  private final PrintStream out;

  /**
   * Initializes this view using the output stream {@code out}. Any message published
   * to this view using {@link #publish} method will be written on this output stream.
   *
   * @param out the {@link PrintStream} to initialize this view with
   */
  public CalendarViewImpl(PrintStream out) {
    this.out = out;
  }

  @Override
  public void publish(String message) {
    out.println(message);
  }

  @Override
  public void close() {
    out.close();
  }

}
