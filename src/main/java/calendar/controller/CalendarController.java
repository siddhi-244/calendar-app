package calendar.controller;

import java.io.IOException;

/**
 * A calendar controller working with the provided input and taking appropriate actions. The
 * {@link #run} method of this controller needs to be invoked to get it working.
 */
public interface CalendarController {

  /**
   * Starts the main loop of controller. It will receive the user input and appropriately
   * decide whether to update some model or publish any update to view.
   *
   * @throws IOException when the user input could not be read
   */
  void run() throws IOException;

}
