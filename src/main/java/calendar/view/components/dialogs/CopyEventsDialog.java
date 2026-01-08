package calendar.view.components.dialogs;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import calendar.view.components.AbstractComponentCreator;
import calendar.view.components.DatePicker;
import calendar.view.components.LabeledField;
import calendar.view.components.builders.ComponentBuilder;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

/**
 * A dialog that represents UI for copying event from current calendar
 * to target calendar.
 */
public class CopyEventsDialog extends AbstractDialogCreator {

  private final LabeledField source;
  private final LabeledField target;
  private final DatePicker fromDateField;
  private final DatePicker toDateField;
  private final DatePicker copyToDate;
  private final JSpinner copyToHour;
  private final JSpinner copyToMin;
  private final JComboBox<String> eventCombo;
  private final JRadioButton singleEvent;
  private final JRadioButton multiEvent;
  private final CalendarActions calendarActions;
  private final List<Event> events;

  /**
   * Creates a new dialog with given width and height and initializes fields.
   *
   * @param main            the main application frame
   * @param calendarActions the controller for event modification actions
   * @param options         an array of calendar names; index 0 is assumed to be the
   *                        source calendar and index 1 the default target calendar
   * @param events          the collection of events available for copying; used to
   *                        populate the single-event selection dropdown
   */
  public CopyEventsDialog(
      JFrame main, CalendarActions calendarActions, String[] options, Collection<Event> events
  ) {
    super(main, "Copy Events", 600, 650);
    this.events = new ArrayList<>(events);
    source = new LabeledField(main, "Source calendar:", options[0]);
    source.disable();
    target = new LabeledField(main, "Target calendar:", options, options[1]);
    fromDateField = new DatePicker(main);
    toDateField = new DatePicker(main);
    copyToDate = new DatePicker(main);
    copyToHour = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
    copyToMin = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    eventCombo = new ComponentBuilder<>(new JComboBox<>(
        this.events.stream().map(this::representEvent).toArray(String[]::new)
    )).dimensions(300, 30).build();
    ButtonGroup copyGroup = new ButtonGroup();
    singleEvent = createRadioButtonFor(
        copyGroup, "Single Event",
        true, e -> eventCombo.setEnabled(true)
    );
    multiEvent = createRadioButtonFor(
        copyGroup, "All events in date range",
        false, e -> eventCombo.setEnabled(false)
    );
    this.calendarActions = calendarActions;
  }

  /**
   * Builds and returns the main panel for the Copy Events dialog. The panel includes
   * the dialog title, a subtitle describing the copy operation, the source and target
   * calendar fields, the copy mode selection controls, the destination date fields,
   * and the action buttons, all arranged vertically with consistent spacing and
   * padding to match the application's layout style.
   *
   * @param parent the parent dialog used for button actions
   * @return the fully assembled main panel for this dialog
   */
  protected JPanel mainPanel(JDialog parent) {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .border(new EmptyBorder(25, 35, 25, 35))
        .background(AbstractComponentCreator.PINK_BACKGROUND)
        .child(createTitleForDialog(title), 10)
        .child(
            new LabelBuilder("Copy events from one calendar to another")
                .font(getArialFontWithSize(Font.PLAIN, 13))
                .foreground(AbstractComponentCreator.PINK_DARK)
                .alignment(Component.CENTER_ALIGNMENT)
                .build(),
            25
        )
        .child(source.createComponent(), 10)
        .child(target.createComponent(), 20)
        .child(createCopyOptionsPanel(), 20)
        .child(createTargetDatePanel())
        .child(Box.createVerticalGlue())
        .child(createButtonsPanel(parent))
        .build();
  }

  private JPanel createTargetDatePanel() {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .opaque(false)
        .border(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AbstractComponentCreator.PINK_PRIMARY, 2),
            "Copy To",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            getArialFontWithSize(Font.BOLD, 14),
            AbstractComponentCreator.PINK_DARK
        ))
        .maxSize(Integer.MAX_VALUE, 120)
        .gap(10)
        .child(createStartingDatePanel(), 5)
        .child(createStartingTimePanel(), 10)
        .build();
  }

  private JPanel createStartingDatePanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false)
        .apply(JPanel::setMaximumSize, new Dimension(Integer.MAX_VALUE, 35))
        .child(
            new LabelBuilder("Starting Date:")
                .font(getArialFontWithSize(Font.BOLD, 13))
                .dimensions(110, 25)
                .build()
        )
        .child(copyToDate.createComponent())
        .build();
  }

  private JPanel createStartingTimePanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 35)
        .child(
            new LabelBuilder("Starting Time:")
                .font(getArialFontWithSize(Font.BOLD, 13))
                .dimensions(110, 25)
                .build()
        )
        .child(copyToHour)
        .child(new JLabel(":"))
        .child(copyToMin)
        .build();
  }

  private JPanel createCopyOptionsPanel() {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .opaque(false)
        .border(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AbstractComponentCreator.PINK_PRIMARY, 2),
            "What to Copy",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            getArialFontWithSize(Font.BOLD, 14),
            AbstractComponentCreator.PINK_DARK
        ))
        .apply(JPanel::setMaximumSize, new Dimension(Integer.MAX_VALUE, 200))
        .gap(10)
        .child(singleEvent, 5)
        .child(createSelectEventPanel(eventCombo), 10)
        .child(multiEvent, 5)
        .child(createTimePanel(), 10)
        .build();
  }

  private String representEvent(Event event) {
    String eventStr = event.toString();
    return new String(eventStr.toCharArray(), 2, eventStr.length() - 2);
  }

  private JPanel createSelectEventPanel(JComboBox<String> eventCombo) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 35)
        .child(new JLabel("    "))
        .child(new JLabel("Select event:"))
        .child(eventCombo)
        .build();
  }

  private JPanel createTimePanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 40)
        .child(new JLabel("From:"))
        .child(fromDateField.createComponent())
        .child(new JLabel("To:"))
        .child(toDateField.createComponent())
        .child(new JLabel("  "))
        .build();
  }

  private JPanel createButtonsPanel(JDialog dialog) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 45)
        .child(createDialogButton("Cancel", new Dimension(100, 35), dialog))
        .child(createDialogButton(
            "Copy", new Dimension(120, 35), dialog, e -> this.handleCopyButton()
        ))
        .build();
  }

  private JRadioButton createRadioButtonFor(
      ButtonGroup group, String text, boolean selected, ActionListener listener
  ) {
    JRadioButton radioButton = createRadioButtonFor(group, text, selected);
    radioButton.addActionListener(listener);
    return radioButton;
  }

  private void handleCopyButton() {
    if (singleEvent.isSelected()) {
      handleCopySingleEvent();
    } else {
      handleCopyMultiEvent();
    }
  }

  private void handleCopySingleEvent() {
    Event event = events.get(eventCombo.getSelectedIndex());
    calendarActions.copySingleEventButtonPressed(
        event.getSubject(),
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm").format(event.getStartDateTime()),
        target.getText(),
        String.format(
            "%sT%02d::%02d",
            convertDateFormat(copyToDate.getSelectedDate()),
            (int) copyToHour.getValue(),
            (int) copyToMin.getValue()
        )
    );
  }

  private void handleCopyMultiEvent() {
    calendarActions.copyEventsForRangeButtonPressed(
        convertDateFormat(fromDateField.getSelectedDate()),
        convertDateFormat(toDateField.getSelectedDate()),
        target.getText(),
        convertDateFormat(copyToDate.getSelectedDate())
    );
  }

}
