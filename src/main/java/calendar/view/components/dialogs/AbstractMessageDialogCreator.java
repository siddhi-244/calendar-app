package calendar.view.components.dialogs;

import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Base class for message dialogs, provides title, message text, and a styled OK button,
 * supports custom background and accent colors, layouts content vertically using BoxLayout,
 * used as a superclass for specific message dialogs like
 * SuccessMessageDialog and ErrorMessageDialog.
 */
public abstract class AbstractMessageDialogCreator extends AbstractDialogCreator {

  protected static final Color TEXT_DARK = new Color(15, 23, 42);

  protected final String message;

  /**
   * Constructs a message dialog with parent frame, title, and message text.
   *
   * @param main the parent JFrame
   * @param title the title of the dialog
   * @param message the message content displayed in the dialog
   */
  protected AbstractMessageDialogCreator(JFrame main, String title, String message) {
    super(main, title, 400, 200);
    this.message = message;
  }

  /**
   * Builds the main panel with specified background and accent colors,
   * includes title, message, and OK button.
   *
   * @param parent the parent JDialog
   * @param bgColor background color of the dialog
   * @param accentColor color for title text and OK button
   * @return the constructed JPanel
   */
  protected JPanel mainPanel(JDialog parent, Color bgColor, Color accentColor) {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .border(new EmptyBorder(30, 40, 30, 40))
        .background(bgColor)
        .child(
            new LabelBuilder(title)
                .horizontalAlignment(SwingConstants.CENTER)
                .font(getArialFontWithSize(Font.BOLD, 20))
                .foreground(accentColor)
                .alignment(Component.CENTER_ALIGNMENT)
                .build(),
            15
        )
        .child(
            new LabelBuilder("<html><center>" + message + "</center></html>")
                .horizontalAlignment(SwingConstants.CENTER)
                .font(getArialFontWithSize(Font.PLAIN, 14))
                .foreground(TEXT_DARK)
                .alignment(Component.CENTER_ALIGNMENT)
                .build(),
            20
        )
        .child(createOkButton(accentColor, parent))
        .build();
  }

  private JButton createOkButton(Color accentColor, JDialog dialog) {
    JButton okButton = new JButton("Got it!");
    okButton.setBackground(accentColor);
    okButton.setForeground(Color.WHITE);
    okButton.setFont(getArialFontWithSize(Font.BOLD, 14));
    okButton.setFocusPainted(false);
    okButton.setBorderPainted(false);
    okButton.setOpaque(true);
    okButton.setPreferredSize(new Dimension(120, 40));
    okButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    okButton.addActionListener(e -> dialog.dispose());
    return okButton;
  }

}
