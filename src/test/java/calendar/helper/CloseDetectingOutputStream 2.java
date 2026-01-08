package calendar.helper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * This class extends the {@link ByteArrayOutputStream} to provide close detection
 * functionality. It provides additional method {@link #isClosed} which returns true
 * if the {@link #close} method is invoked for the stream. This is required to check
 * if the view or controller actually close the underlying stream when they are done
 * with it. The standard java output stream close method does not do anything so it
 * is not able to detect if close method is invoked or not.
 */
public class CloseDetectingOutputStream extends ByteArrayOutputStream {

  private boolean closed;

  /**
   * Initializes this output stream. The close method is not invoked yet, thus
   * it will mark closed as false.
   */
  public CloseDetectingOutputStream() {
    super();
    closed = false;
  }

  @Override
  public void close() throws IOException {
    super.close();
    closed = true;
  }

  /**
   * Checks if the {@link #close} method is invoked for this output stream or not.
   *
   * @return true if close is invoked, false otherwise
   */
  public  boolean isClosed() {
    return closed;
  }

}

