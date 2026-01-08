package calendar.view.components.dialogs;

import calendar.controller.CalendarActions;
import calendar.view.components.AbstractComponentCreator;
import calendar.view.components.LabeledField;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

/**
 * A dialog window that allows users to export a calendar to either ICS or CSV format.
 * Users can select the calendar, choose an output filename, and specify the export format.
 *
 * <p>This dialog delegates export actions to {@link CalendarActions} and does not
 * perform any file generation by itself.</p>
 */
public class ExportCalendarDialog extends AbstractDialogCreator {

  private final LabeledField calendarSelect;
  private final LabeledField filename;
  private final JRadioButton icsButton;
  private final JRadioButton csvButton;
  private final CalendarActions calendarActions;

  /**
   * Constructs an export dialog.
   *
   * @param main the parent application frame
   * @param calendarActions the controller responsible for handling export logic
   * @param options the list of calendar names the user can choose from
   */
  public ExportCalendarDialog(JFrame main, CalendarActions calendarActions, String[] options) {
    super(main, "Export Calendar", 550, 400);
    calendarSelect = new LabeledField(main, "Select calendar: ", options);
    filename = new LabeledField(main, "Filename: ", "calendar.csv");
    ButtonGroup formatGroup = new ButtonGroup();
    icsButton =
        createRadioButtonFor(formatGroup, "iCalendar (.ics) - Standard calendar format", true);
    csvButton = createRadioButtonFor(formatGroup, "CSV (.csv) - Spreadsheet format", false);
    this.calendarActions = calendarActions;
  }

  /**
   * Builds the main panel containing all interactive components of the dialog.
   *
   * @param parent the parent dialog
   * @return the constructed JPanel
   */
  protected JPanel mainPanel(JDialog parent) {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .border(new EmptyBorder(25, 35, 25, 35))
        .background(AbstractComponentCreator.PINK_BACKGROUND)
        .child(createTitleForDialog("Export Calendar"), 10)
        .child(createTitleLabel(), 25)
        .child(calendarSelect.createComponent(), 20)
        .child(filename.createComponent(), 20)
        .child(createFormatPanel(), 20)
        .child(Box.createVerticalGlue())
        .child(createButtonsPanel(parent))
        .build();
  }

  private JLabel createTitleLabel() {
    return new LabelBuilder("Export your calendar events to a file")
        .font(getArialFontWithSize(Font.PLAIN, 13))
        .foreground(new Color(100, 100, 100))
        .alignment(Component.LEFT_ALIGNMENT)
        .build();
  }

  private JPanel createFormatPanel() {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .opaque(false)
        .border(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AbstractComponentCreator.PINK_PRIMARY, 2),
            "Export Format",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            getArialFontWithSize(Font.BOLD, 14),
            AbstractComponentCreator.PINK_DARK
        ))
        .maxSize(Integer.MAX_VALUE, 130)
        .gap(10)
        .child(icsButton, 8)
        .child(csvButton, 10)
        .build();
  }

  private JPanel createButtonsPanel(JDialog dialog) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 45)
        .child(createDialogButton("Cancel", new Dimension(100, 35), dialog))
        .child(createDialogButton(
            "Export", new Dimension(100, 35), dialog, e -> handleExport()
        ))
        .build();
  }

  private void handleExport() {
    calendarActions.exportCalendarButtonPressed(
        calendarSelect.getText(), filename.getText(), icsButton.isSelected() ? "ics" : "csv"
    );
  }

}
