package calendar.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.helper.CloseDetectingOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.Before;
import org.junit.Test;

/**
 * Represents tests for class {@link CalendarViewImpl}.
 */
public class CalendarViewTest {

  CloseDetectingOutputStream outputStream;
  CalendarView view;

  /**
   * Sets up the output stream and view for tests. The output stream can be used
   * to check the output which has been published in the view.
   */
  @Before
  public void setUp() {
    outputStream = new CloseDetectingOutputStream();
    view = new CalendarViewImpl(new PrintStream(outputStream));
  }

  @Test
  public void testPublish() {
    view.publish("Hello");
    assertEquals("Hello\n", outputStream.toString());
  }

  @Test
  public void testOutputStreamClosesAfterClose() throws IOException {
    view.close();
    assertTrue(outputStream.isClosed());
  }

}
