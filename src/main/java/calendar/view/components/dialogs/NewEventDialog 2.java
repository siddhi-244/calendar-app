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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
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
 * A dialog window used for creating new calendar events, including both single
 * events and recurring events. This dialog collects event details such as
 * subject, date, description, location, start/end times, and optional recurrence
 * rules.
 *
 */
public class NewEventDialog extends AbstractDialogCreator {

  private static final Map<String, String> weekDaysMap = Map.of(
      "Sun", "U", "Mon", "M", "Tue", "T", "Wed",
      "W", "Thu", "R", "Fri", "F", "Sat", "S"
  );

  private final LabeledField eventSubjectField;
  private final DatePicker datePicker;
  private final DatePicker untilDatePicker;
  private final LabeledField eventDescriptionField;
  private final LabeledField eventLocationField;
  private final JCheckBox recurring;
  private final List<JCheckBox> weekdaysCheckBoxes;
  private final JSpinner startTimeHour;
  private final JSpinner startTimeMin;
  private final JSpinner endTimeHour;
  private final JSpinner endTimeMin;
  private final JRadioButton times;
  private final JSpinner timesCount;
  private final JRadioButton until;
  private final CalendarActions calendarActions;

  /**
   * Creates a new dialog for creating an event. Initializes all UI components,
   * input fields, date pickers, time selectors, and recurrence controls.
   *
   * @param main            the parent application window
   * @param calendarActions the action handler used to trigger event creation
   */
  public NewEventDialog(JFrame main, CalendarActions calendarActions) {
    super(main, "Create New Event", 600, 750);
    eventSubjectField = new LabeledField(main, "Event Subject:", "");
    datePicker = new DatePicker(main);
    untilDatePicker = new DatePicker(main);
    eventDescriptionField = new LabeledField(main, "Description:", 3);
    eventLocationField = new LabeledField(main, "Location:", "");
    startTimeHour = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
    startTimeMin = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    endTimeHour = new JSpinner(new SpinnerNumberModel(10, 0, 23, 1));
    endTimeMin = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    recurring = new ComponentBuilder<>(new JCheckBox("Recurring Event"))
        .font(getArialFontWithSize(Font.BOLD, 14))
        .opaque(false)
        .alignment(Component.CENTER_ALIGNMENT)
        .build();
    weekdaysCheckBoxes = new ArrayList<>(8);
    ButtonGroup endsGroup = new ButtonGroup();
    times = new ComponentBuilder<>(new JRadioButton("After"))
        .opaque(false)
        .apply(JRadioButton::setSelected, true)
        .build();
    endsGroup.add(times);
    timesCount = new ComponentBuilder<>(
        new JSpinner(new SpinnerNumberModel(10, 1, 999, 1))
    ).dimensions(60, 25).build();
    until = new ComponentBuilder<>(new JRadioButton("On")).opaque(false).build();
    endsGroup.add(until);
    this.calendarActions = calendarActions;
  }

  /**
   * Constructs the main content panel for the dialog, arranging all input
   * components vertically and configuring dynamic behavior such as showing or
   * hiding the recurrence settings.
   *
   * @param parent the parent {@link JDialog} instance
   * @return the fully constructed main panel
   */
  protected JPanel mainPanel(JDialog parent) {
    JPanel recurringPanel = createRecurringEventPanel();
    recurring.addActionListener(e -> {
      recurringPanel.setVisible(recurring.isSelected());
      parent.revalidate();
      parent.repaint();
    });
    recurringPanel.setVisible(false);
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .border(new EmptyBorder(20, 30, 20, 30))
        .background(AbstractComponentCreator.PINK_BACKGROUND)
        .child(createTitleForDialog("Create New Event"), 15)
        .child(eventSubjectField.createComponent(), -50)
        .child(createDatePickerPanel(), 8)
        .child(createTimePanel(startTimeHour, startTimeMin, endTimeHour, endTimeMin), 8)
        .child(eventLocationField.createComponent(), -50)
        .child(eventDescriptionField.createComponent(), 8)
        .child(recurring, 8)
        .child(recurringPanel, 0)
        .child(Box.createVerticalGlue())
        .child(createButtonsPanel(parent))
        .build();
  }

  /**
   * Creates the panel containing dialog action buttons ("Cancel" and
   * "Create Event").
   *
   * @param dialog the parent dialog that should close on cancel
   * @return a panel with action buttons aligned to the right
   */
  private JPanel createButtonsPanel(JDialog dialog) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 40)
        .child(createDialogButton("Cancel", new Dimension(100, 35), dialog))
        .child(createDialogButton(
            "Create Event",
            new Dimension(170, 35),
            dialog,
            e -> handleCreateEventClick()
        ))
        .build();
  }

  /**
   * Builds the panel that contains recurrence configuration options.
   *
   * @return a panel wrapped in a titled border
   */
  private JPanel createRecurringEventPanel() {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .opaque(false)
        .border(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AbstractComponentCreator.PINK_PRIMARY, 2),
            "Recurrence Settings",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            getArialFontWithSize(Font.BOLD, 13),
            AbstractComponentCreator.PINK_DARK
        ))
        .maxSize(Integer.MAX_VALUE, 220)
        .child(createLabel("Repeat on:"), 8)
        .child(createWeekdaysPanel(), 12)
        .child(createLabel("Ends:"), 8)
        .child(createRadioButtonsPanel(), 8)
        .build();
  }

  private JPanel createRadioButtonsPanel() {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .opaque(false)
        .child(createPanelWithChildren(new JComponent[] {
            times, timesCount, new JLabel("occurrences")
        }))
        .child(createPanelWithChildren(new JComponent[] {until, untilDatePicker.createComponent()}))
        .build();
  }

  private JPanel createPanelWithChildren(JComponent[] children) {
    PanelBuilder builder = new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false);
    for (JComponent child : children) {
      builder.child(child);
    }
    return builder.build();
  }

  private JPanel createWeekdaysPanel() {
    JPanel weekdaysPanel = new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 8, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 35)
        .build();
    for (String day : weekDaysMap.keySet()) {
      JCheckBox checkBox = new ComponentBuilder<>(new JCheckBox(day)).opaque(false).build();
      weekdaysPanel.add(checkBox);
      weekdaysCheckBoxes.add(checkBox);
    }
    return weekdaysPanel;
  }

  private JLabel createLabel(String text) {
    return new LabelBuilder(text)
        .font(getArialFontWithSize(Font.BOLD, 13))
        .alignment(Component.LEFT_ALIGNMENT)
        .build();
  }

  private void handleCreateEventClick() {
    String eventName = eventSubjectField.getText().trim();
    if (eventName.isEmpty()) {
      new ErrorMessageDialog(main, "Error", "Please enter an event name!")
          .createComponent().setVisible(true);
      return;
    }
    callAndCheckCreateEventFunctionResult();
  }

  private void callAndCheckCreateEventFunctionResult() {
    Event event = getEventFromFilledDetails();
    if (!recurring.isSelected()) {
      calendarActions.createSingleEventButtonPressed(event);
    } else {
      String weekdays = weekdaysCheckBoxes.stream()
          .filter(JCheckBox::isSelected)
          .map(JCheckBox::getText)
          .map(weekDaysMap::get)
          .collect(Collectors.joining(""));
      if (times.isSelected()) {
        calendarActions.createRecurringEventForTimesButtonPressed(
            event, weekdays, (int) timesCount.getValue()
        );
      } else {
        calendarActions.createRecurringEventUntilDateButtonPressed(
            event, weekdays, convertDateFormat(untilDatePicker.getSelectedDate())
        );
      }
    }
  }

  private Event getEventFromFilledDetails() {
    String date = convertDateFormat(datePicker.getSelectedDate());
    return new Event.EventBuilder(
        eventSubjectField.getText(),
        String.format(
            "%sT%02d::%02d", date, (int) startTimeHour.getValue(), (int) startTimeMin.getValue()
        ),
        String.format(
            "%sT%02d::%02d", date, (int) endTimeHour.getValue(), (int) endTimeMin.getValue()
        )
    ).location(eventLocationField.getText())
        .description(eventDescriptionField.getText())
        .build();
  }

  private JPanel createDatePickerPanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 35)
        .child(
            new LabelBuilder("Date:")
                .font(getArialFontWithSize(Font.BOLD, 14))
                .dimensions(120, 25)
                .build()
        )
        .child(datePicker.createComponent())
        .build();
  }
}
