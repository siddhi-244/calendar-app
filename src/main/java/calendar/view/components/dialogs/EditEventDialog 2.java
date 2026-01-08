package calendar.view.components.dialogs;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import calendar.view.components.AbstractComponentCreator;
import calendar.view.components.DatePicker;
import calendar.view.components.LabeledField;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

/**
 * Dialog representing editing of an existing calendar event.
 */
public class EditEventDialog extends AbstractDialogCreator {

  private final LabeledField eventSubjectField;
  private final DatePicker datePicker;
  private final LabeledField eventDescriptionField;
  private final LabeledField eventLocationField;
  private final JSpinner startTimeHour;
  private final JSpinner startTimeMin;
  private final JSpinner endTimeHour;
  private final JSpinner endTimeMin;

  private final CalendarActions calendarActions;
  private final Event event;

  /**
   * Creates a new dialog for editing the given event.
   *
   * @param main            the main application frame
   * @param calendarActions the controller for event modification actions
   * @param event           the event to be edited
   */
  public EditEventDialog(JFrame main, CalendarActions calendarActions, Event event) {
    super(main, "Edit Event", 600, 450);
    this.event = event;
    this.calendarActions = calendarActions;
    eventSubjectField = new LabeledField(main, "Event Subject:", event.getSubject());
    datePicker = new DatePicker(main);
    datePicker.setSelectedDate(event.getStartDateTime().toLocalDate());
    eventDescriptionField = new LabeledField(main, "Description:", event.getDescription(), 3);
    eventLocationField = new LabeledField(main, "Location:", event.getLocation());
    startTimeHour = new JSpinner(new SpinnerNumberModel(10, 0, 23, 1));
    LocalDateTime startDateTime = event.getStartDateTime();
    LocalTime startTime = startDateTime.toLocalTime();
    startTimeHour.setValue(startTime.getHour());
    startTimeMin = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    startTimeMin.setValue(startTime.getMinute());
    endTimeHour = new JSpinner(new SpinnerNumberModel(11, 0, 23, 1));
    LocalTime endTime = event.getEndDateTime().toLocalTime();
    endTimeHour.setValue(endTime.getHour());
    endTimeMin = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    endTimeMin.setValue(endTime.getMinute());
  }

  /**
   * Builds the main content panel of the dialog with input fields, datepicker,
   * buttons etc.
   *
   * @param parent the parent dialog instance
   * @return a fully assembled JPanel representing the UI
   */
  protected JPanel mainPanel(JDialog parent) {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .border(new EmptyBorder(20, 30, 20, 30))
        .background(AbstractComponentCreator.PINK_BACKGROUND)
        .child(createTitleForDialog("Edit Event"), 15)
        .child(eventSubjectField.createComponent())
        .child(createDatePickerPanel(), 8)
        .child(createTimePanel(startTimeHour, startTimeMin, endTimeHour, endTimeMin), 8)
        .child(eventLocationField.createComponent(), 8)
        .child(eventDescriptionField.createComponent(), 12)
        .child(Box.createVerticalGlue())
        .child(createButtonsPanel(parent))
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

  private JPanel createButtonsPanel(JDialog dialog) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 10, 0))
        .opaque(false)
        .maxSize(Integer.MAX_VALUE, 45)
        .child(createDialogButton("Cancel", new Dimension(100, 35), dialog))
        .child(createDialogButton(
            "Save This", new Dimension(110, 35),
            dialog, e -> this.handleSingleEdit()
        ))
        .child(createDialogButton(
            "Save Future",
            new Dimension(120, 35),
            dialog,
            e -> this.handleMultiEdit(false)
        ))
        .child(createDialogButton(
            "Save All",
            new Dimension(100, 35),
            dialog,
            e -> this.handleMultiEdit(true)
        ))
        .build();
  }

  private void handleSingleEdit() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm");
    calendarActions.editSingleEventButtonPressed(
        event.getSubject(),
        formatter.format(event.getStartDateTime()),
        formatter.format(event.getEndDateTime()),
        createEditMap()
    );
  }

  private void handleMultiEdit(boolean includePastEvents) {
    String startTime = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm")
        .format(event.getStartDateTime());
    if (includePastEvents) {
      calendarActions.editSeriesEventsButtonPressed(event.getSubject(), startTime, createEditMap());
    } else {
      calendarActions.editFutureEventsButtonPressed(event.getSubject(), startTime, createEditMap());
    }
  }

  private Map<String, String> createEditMap() {
    Map<String, String> editMap = new HashMap<>();
    if (!event.getSubject().equals(eventSubjectField.getText())) {
      editMap.put("subject", eventSubjectField.getText());
    }
    LocalDate startDate = event.getStartDateTime().toLocalDate();
    LocalTime startTime = event.getStartDateTime().toLocalTime();
    if (
        !startDate.equals(datePicker.getSelectedDate())
            || startTime.getHour() != (int) startTimeHour.getValue()
            || startTime.getMinute() != (int) startTimeMin.getValue()
    ) {
      editMap.put("start", String.format("%02d::%02d",
          (int) startTimeHour.getValue(),
          (int) startTimeMin.getValue()));
    }
    LocalTime endTime = event.getEndDateTime().toLocalTime();
    if (
        !startDate.equals(datePicker.getSelectedDate())
            || endTime.getHour() != (int) endTimeHour.getValue()
            || endTime.getMinute() != (int) endTimeMin.getValue()
    ) {
      editMap.put("end", String.format("%02d::%02d",
          (int) endTimeHour.getValue(),
          (int) endTimeMin.getValue()));
    }
    if (!event.getDescription().equals(eventDescriptionField.getText())) {
      editMap.put("description", eventDescriptionField.getText());
    }
    if (!event.getLocation().equals(eventLocationField.getText())) {
      editMap.put("location", eventLocationField.getText());
    }
    return editMap;
  }

}