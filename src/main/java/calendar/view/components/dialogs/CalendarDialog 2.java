package calendar.view.components.dialogs;

import calendar.view.components.AbstractComponentCreator;
import calendar.view.components.LabeledField;
import calendar.view.components.builders.PanelBuilder;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.ZoneId;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Dialog for creating or editing a calendar, displays fields for calendar name and timezone,
 * uses a provided CalendarDialogConfiguration for titles, placeholders, selected options,
 * and action to perform when submitted, provides a panel layout with action and cancel buttons.
 */
public class CalendarDialog extends AbstractDialogCreator {

  private final LabeledField nameField;
  private final LabeledField timezoneField;
  private final CalendarDialogConfiguration configuration;

  /**
   * Constructs a CalendarDialog with a parent frame and configuration, initializes
   * name and timezone fields with placeholders and selected options from configuration.
   *
   * @param main the parent JFrame
   * @param configuration the CalendarDialogConfiguration containing titles, placeholders,
   *                      selected option, and action
   */
  public CalendarDialog(JFrame main, CalendarDialogConfiguration configuration) {
    super(main, configuration.getTitle(), 550, 300);
    this.configuration = configuration;
    nameField = new LabeledField(main, "Calendar Name:", configuration.getPlaceholder());
    timezoneField = new LabeledField(
        main,
        "Timezone:",
        ZoneId.getAvailableZoneIds().stream().sorted(String::compareTo).toArray(String[]::new),
        configuration.getSelectedOption()
    );
  }

  /**
   * Builds the main panel of the dialog with title, subtitle,
   * name field, timezone field, and buttons,
   * used internally by AbstractDialogCreator.
   *
   * @param parent the parent JDialog
   * @return the constructed JPanel
   */
  protected JPanel mainPanel(JDialog parent) {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .border(new EmptyBorder(25, 35, 25, 35))
        .background(AbstractComponentCreator.PINK_BACKGROUND)
        .child(createTitleForDialog(title), 10)
        .child(createSubTitleForDialog(configuration.getSubTitle()), 10)
        .child(nameField.createComponent(), 10)
        .child(timezoneField.createComponent(), 10)
        .child(createButtonsPanel(parent))
        .build();
  }

  private JPanel createButtonsPanel(JDialog dialog) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 45)
        .child(createDialogButton("Cancel", new Dimension(100, 35), dialog))
        .child(createDialogButton(
            configuration.getActionButtonTitle(),
            new Dimension(100, 35),
            dialog,
            e -> configuration.takeAction(
                nameField.getText().trim(), timezoneField.getText()
            )
        ))
        .build();
  }

}