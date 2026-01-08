package calendar.view.components.dialogs;

import java.awt.Color;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * A dialog component used to display success messages in the application.
 * This dialog inherits from {@link AbstractMessageDialogCreator}, providing a
 * predefined success-themed visual style using green accent colors.
 * It is typically shown after a user successfully completes an action such as
 * adding, editing, or deleting an event.
 */
public class SuccessMessageDialog extends AbstractMessageDialogCreator {

  private static final Color SUCCESS_BG = new Color(220, 252, 231);
  private static final Color SUCCESS_ACCENT = new Color(34, 197, 94);

  /**
   * Creates a new success message dialog.
   *
   * @param main     the main application frame
   * @param title    the title displayed at the top of the dialog
   * @param message  the body text shown in the dialog
   */
  public SuccessMessageDialog(JFrame main, String title, String message) {
    super(main, title, message);
  }

  /**
   * Builds the main panel of the dialog using the success color scheme.
   * This overrides the default implementation to apply success colors.
   *
   * @param parent the parent dialog instance
   * @return a JPanel styled for success messages
   */
  @Override
  protected JPanel mainPanel(JDialog parent) {
    return mainPanel(parent, SUCCESS_BG, SUCCESS_ACCENT);
  }

}

