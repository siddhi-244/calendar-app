package calendar.view.components.dialogs;

import calendar.view.components.AbstractComponentCreator;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;

/**
 * An abstract class for creating {@link JDialog} components. Most of the time, the purpose
 * of these dialog boxes is to provide option for user to fill in details of action the view
 * needs to perform. This class provides dialog box creation of specific title and dimensions.
 * Extending classes will have the {@link #createComponent} already implemented. However,
 * they will need to provide a {@link JPanel} which will be the main child of created dialog
 * box. This panel can contain the custom content which class wants.
 */
public abstract class AbstractDialogCreator extends AbstractComponentCreator<JDialog> {

  protected final String title;
  protected final int width;
  protected final int height;

  /**
   * Creates this dialog creator with the main JFrame which will be the parent frame
   * of this dialog box. Generally the lifespan of dialog boxes ends when parent is
   * forcefully closed. In other cases, clicking parent JFrame will first need this dialog
   * to be closed.
   *
   * @param main   the parent JFrame
   * @param title  title of this dialog box
   * @param width  width of the dialog box
   * @param height height of the dialog box
   */
  protected AbstractDialogCreator(JFrame main, String title, int width, int height) {
    super(main);
    this.title = title;
    this.width = width;
    this.height = height;
  }

  @Override
  public JDialog createComponent() {
    JDialog dialog = new JDialog(main, title, true);
    dialog.setSize(width, height);
    dialog.setLayout(new BorderLayout());
    dialog.setLocationRelativeTo(main);
    dialog.add(mainPanel(dialog));
    return dialog;
  }

  /**
   * Provides the main JPanel component which will be the main child of dialog box.
   * It should be taken care that the panel should be wrapped in a scrolling
   * panel if the contents are varying or the contents can be larger than specified
   * width and height of this dialog box.
   *
   * @param parent a reference to parent JFrame
   * @return the Sj
   */
  protected abstract JPanel mainPanel(JDialog parent);

  /**
   * Creates a styled title JLabel for the dialog.
   *
   * @param title text for the title
   * @return JLabel with specified title styling
   */
  protected JLabel createTitleForDialog(String title) {
    return new LabelBuilder(title)
        .font(getArialFontWithSize(Font.BOLD, 22))
        .foreground(PINK_DARK)
        .alignment(Component.CENTER_ALIGNMENT)
        .build();
  }

  /**
   * Creates a styled subtitle JLabel for the dialog.
   *
   * @param subTitle text for the subtitle
   * @return JLabel with specified subtitle styling
   */
  protected JLabel createSubTitleForDialog(String subTitle) {
    return new LabelBuilder(subTitle)
        .font(getArialFontWithSize(Font.PLAIN, 13))
        .foreground(new Color(100, 100, 100))
        .alignment(Component.CENTER_ALIGNMENT)
        .build();
  }

  /**
   * Creates a standard dialog button that closes the dialog when clicked.
   *
   * @param title button text
   * @param dimension preferred size of the button
   * @param dialog parent JDialog
   * @return JButton with default action
   */
  protected JButton createDialogButton(String title, Dimension dimension, JDialog dialog) {
    JButton btn = createStyledButton(title, PINK_SOFT);
    btn.setPreferredSize(dimension);
    btn.addActionListener(e -> dialog.dispose());
    return btn;
  }

  /**
   * Creates a dialog button that closes the dialog and executes additional action.
   *
   * @param title button text
   * @param dimension preferred size of the button
   * @param dialog parent JDialog
   * @param actionListener extra action listener to execute on click
   * @return JButton with combined actions
   */
  protected JButton createDialogButton(
      String title, Dimension dimension, JDialog dialog, ActionListener actionListener
  ) {
    JButton btn = createDialogButton(title, dimension, dialog);
    btn.addActionListener(actionListener);
    return btn;
  }

  /**
   * Creates a styled JRadioButton, adds it to a ButtonGroup.
   *
   * @param group ButtonGroup to add the radio button
   * @param text button text
   * @param selected initial selected state
   * @return configured JRadioButton
   */
  protected JRadioButton createRadioButtonFor(ButtonGroup group, String text, boolean selected) {
    JRadioButton radioButton = new JRadioButton(text);
    radioButton.setOpaque(false);
    radioButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    radioButton.setSelected(selected);
    group.add(radioButton);
    return radioButton;
  }

  /**
   * Creates a time selection panel with start and end hours/minutes spinners.
   *
   * @param startTimeHour spinner for start hour
   * @param startTimeMin spinner for start minute
   * @param endTimeHour spinner for end hour
   * @param endTimeMin spinner for end minute
   * @return JPanel containing labeled time spinners
   */
  protected JPanel createTimePanel(
      JSpinner startTimeHour, JSpinner startTimeMin, JSpinner endTimeHour, JSpinner endTimeMin
  ) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 30)
        .child(
            new LabelBuilder("Time:")
                .font(getArialFontWithSize(Font.BOLD, 14))
                .dimensions(120, 25)
                .build()
        )
        .child(startTimeHour)
        .child(new JLabel(":"))
        .child(startTimeMin)
        .child(new JLabel(" to "))
        .child(endTimeHour)
        .child(new JLabel(":"))
        .child(endTimeMin)
        .build();
  }

  /**
   * Converts LocalDate to formatted string yyyy-MM-dd.
   *
   * @param date LocalDate to format
   * @return formatted date string
   */
  protected String convertDateFormat(LocalDate date) {
    String year = String.valueOf(date.getYear());
    String month = String.format("%02d", date.getMonthValue());
    String day = String.format("%02d", date.getDayOfMonth());
    return String.format("%s-%s-%s", year, month, day);
  }

}
