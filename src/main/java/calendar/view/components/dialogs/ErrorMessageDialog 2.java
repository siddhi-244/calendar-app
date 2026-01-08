package calendar.view.components.dialogs;

import java.awt.Color;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * A dialog for displaying error messages in the calendar application.
 */
public class ErrorMessageDialog extends AbstractMessageDialogCreator {

  private static final Color ERROR_BG = new Color(254, 226, 226);
  private static final Color ERROR_ACCENT = new Color(239, 68, 68);

  /**
   * Creates a new error message dialog.
   *
   * @param main the parent application frame
   * @param title the title to be displayed at the top of the dialog
   * @param message the body text describing the error
   */
  public ErrorMessageDialog(JFrame main, String title, String message) {
    super(main, title, message);
  }

  /**
   * Builds the main panel of the dialog using the predefined error color scheme.
   *
   * @param parent the parent dialog instance
   * @return a JPanel styled with error background and accents
   */
  @Override
  protected JPanel mainPanel(JDialog parent) {
    return mainPanel(parent, ERROR_BG, ERROR_ACCENT);
  }

}

