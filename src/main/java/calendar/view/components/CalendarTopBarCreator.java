package calendar.view.components;

import calendar.controller.CalendarActions;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import calendar.view.components.dialogs.CalendarDialog;
import calendar.view.components.dialogs.CalendarDialogConfiguration;
import calendar.view.components.dialogs.ExportCalendarDialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Creates the top bar panel for the calendar application, displays the active calendar label,
 * provides buttons for creating new calendars, exporting calendars, and exiting the application,
 * allows setting active calendar name and available calendar list.
 */
public class CalendarTopBarCreator extends AbstractComponentCreator<JPanel> {

  private final JLabel activeCalendarLabel;
  private final CalendarActions calendarActions;
  private String[] calendars;

  /**
   * Initializes the top bar for the calendar application, sets up the active calendar label,
   * stores the CalendarActions reference, main JFrame for component positioning.
   *
   * @param main the parent JFrame, used for dialog positioning
   * @param calendarActions the controller handling calendar-related actions
   */
  public CalendarTopBarCreator(JFrame main, CalendarActions calendarActions) {
    super(main);
    activeCalendarLabel = createActiveCalendarLabel();
    this.calendarActions = calendarActions;
  }

  @Override
  public JPanel createComponent() {
    return new PanelBuilder()
        .layout(new BorderLayout())
        .border(new EmptyBorder(15, 20, 15, 20))
        .background(PINK_ACCENT)
        .child(activeCalendarLabel, BorderLayout.CENTER)
        .child(createButtonsPanel(), BorderLayout.EAST)
        .build();
  }

  /**
   * Sets the active calendar in the GUI.
   *
   * @param activeCalendar the current active calendar
   */
  public void setActiveCalendar(String activeCalendar) {
    if (activeCalendar == null) {
      activeCalendarLabel.setText("Select a calendar");
      activeCalendarLabel.setForeground(Color.RED);
    } else {
      activeCalendarLabel.setText("Active: " + activeCalendar);
      activeCalendarLabel.setForeground(Color.WHITE);
    }
  }

  public void setAllCalendarNames(String[] calendars) {
    this.calendars = calendars;
  }

  private JLabel createActiveCalendarLabel() {
    return new LabelBuilder("Please select a calendar")
        .font(getArialFontWithSize(Font.BOLD, 15))
        .foreground(Color.RED)
        .build();
  }

  private JPanel createButtonsPanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 10, 0))
        .opaque(false)
        .child(createExitButton())
        .child(createExportCalendarButton())
        .child(createNewCalendarButton())
        .build();
  }

  private JButton createNewCalendarButton() {
    JButton btn = createStyledButton("New Calendar", Color.WHITE);
    btn.addActionListener(e -> new CalendarDialog(
            main,
            new CalendarDialogConfiguration.CalendarDialogConfigurationBuilder()
                .title("Create New Calendar")
                .subTitle("Set up your new calendar with custom settings")
                .actionButtonTitle("Create")
                .placeholder("My Calendar")
                .action(calendarActions::createCalendarButtonPressed)
                .build()
        ).createComponent().setVisible(true)
    );
    return btn;
  }

  private JButton createExportCalendarButton() {
    JButton btn = createStyledButton("Export", Color.WHITE);
    btn.addActionListener(e -> new ExportCalendarDialog(main, calendarActions, calendars)
        .createComponent().setVisible(true));
    return btn;
  }

  private JButton createExitButton() {
    JButton btn = createStyledButton("Exit", Color.WHITE);
    btn.addActionListener(e -> {
      int confirm = javax.swing.JOptionPane.showConfirmDialog(
          main,
          "Are you sure you want to exit?",
          "Confirm Exit",
          javax.swing.JOptionPane.YES_NO_OPTION,
          javax.swing.JOptionPane.QUESTION_MESSAGE
      );
      if (confirm == javax.swing.JOptionPane.YES_OPTION) {
        System.exit(0);
      }
    });
    return btn;
  }
}
