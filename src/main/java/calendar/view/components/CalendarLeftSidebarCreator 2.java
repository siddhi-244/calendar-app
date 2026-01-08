package calendar.view.components;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import calendar.view.components.builders.ComponentBuilder;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import calendar.view.components.dialogs.CalendarDialog;
import calendar.view.components.dialogs.CalendarDialogConfiguration;
import calendar.view.components.dialogs.CopyEventsDialog;
import calendar.view.components.dialogs.ErrorMessageDialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Collection;
import java.util.List;
import java.util.Spliterators;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

/**
 * Creates the left sidebar panel for the calendar UI.
 * This panel displays the list of calendars, allows selecting
 * an active calendar, editing a calendar, and copying events
 * between calendars. Supports custom rendering for calendar
 * names and integrates with {@link CalendarActions}.
 */
public class CalendarLeftSidebarCreator extends AbstractComponentCreator<JPanel> {

  private final DefaultListModel<String> calendars;
  private final CalendarActions calendarActions;

  private String activeCalendar;
  private String activeTimezone;
  private Collection<Event> events;

  private static class ColoredCalendarListRenderer extends DefaultListCellRenderer {

    private static final Color[] CALENDAR_COLORS = {
        new Color(255, 182, 193),
        new Color(144, 238, 144),
        new Color(173, 216, 230),
        new Color(255, 218, 185),
        new Color(221, 160, 221),
        new Color(255, 255, 153)
    };

    @Override
    public Component getListCellRendererComponent(
        JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
    ) {
      JLabel label = (JLabel) super.getListCellRendererComponent(
          list, value, index, isSelected, cellHasFocus
      );
      if (index >= 0 && index < CALENDAR_COLORS.length) {
        label.setForeground(CALENDAR_COLORS[index]);
      }
      if (isSelected) {
        label.setBackground(PINK_PRIMARY);
        label.setForeground(PINK_DARK);
      }
      label.setBorder(new EmptyBorder(5, 10, 5, 10));
      return label;
    }

  }

  /**
   * Constructs the left sidebar creator with the main frame
   * and calendar actions.
   *
   * @param main            the main JFrame that contains the calendar UI
   * @param calendarActions the controller responsible for calendar interactions
   */
  public CalendarLeftSidebarCreator(JFrame main, CalendarActions calendarActions) {
    super(main);
    calendars = new DefaultListModel<>();
    this.calendarActions = calendarActions;
  }

  @Override
  public JPanel createComponent() {
    return new PanelBuilder()
        .layout(new BorderLayout())
        .dimensions(280, 0)
        .border(new EmptyBorder(15, 15, 15, 15))
        .background(PINK_LIGHT)
        .child(createLeftSidebarTitle(), BorderLayout.NORTH)
        .child(createLeftSidebarList(), BorderLayout.CENTER)
        .child(createButtonsPanel(), BorderLayout.SOUTH)
        .build();
  }

  /**
   * Sets the collection of calendar names to be displayed
   * in the sidebar list.
   *
   * @param names the collection of calendar names
   */
  public void setCalendars(Collection<String> names) {
    calendars.removeAllElements();
    calendars.addAll(names);
  }

  /**
   * Sets the currently active calendar and its timezone.
   *
   * @param activeCalendar the name of the active calendar
   * @param timezone       the timezone associated with the active calendar
   */
  public void setActiveCalendar(String activeCalendar, String timezone) {
    this.activeCalendar = activeCalendar;
    this.activeTimezone = timezone;
  }

  /**
   * Updates the collection of events for the active calendar.
   * This collection is used when copying events between calendars.
   *
   * @param events the collection of events for the active calendar
   */
  public void updateEvents(Collection<Event> events) {
    this.events = events;
  }

  private JLabel createLeftSidebarTitle() {
    return new LabelBuilder("My Calendars")
        .font(getArialFontWithSize(Font.BOLD, 18))
        .foreground(PINK_DARK)
        .border(new EmptyBorder(0, 5, 15, 5))
        .build();
  }

  private JScrollPane createLeftSidebarList() {
    JList<String> list = new ComponentBuilder<>(new JList<>(calendars))
        .font(getArialFontWithSize(Font.PLAIN, 14))
        .background(Color.WHITE)
        .border(BorderFactory.createLineBorder(PINK_PRIMARY, 2))
        .apply(JList::setSelectionMode, ListSelectionModel.SINGLE_SELECTION)
        .apply(JList::setFixedCellHeight, 35)
        .apply(JList::setCellRenderer, new ColoredCalendarListRenderer())
        .build();
    list.addListSelectionListener(
        e -> calendarActions.calendarListSelectionClicked(list.getSelectedValue())
    );
    return new JScrollPane(list);
  }

  private JPanel createButtonsPanel() {
    return new PanelBuilder()
        .layout(new GridLayout(3, 1, 5, 8))
        .opaque(false)
        .border(new EmptyBorder(10, 0, 0, 0))
        .child(createEditCalendarButton())
        .child(createCopyEventButton())
        .build();
  }

  private JButton createEditCalendarButton() {
    JButton btn = createStyledButton("Edit Calendar", PINK_SOFT);
    btn.addActionListener(e -> new CalendarDialog(
        main,
        new CalendarDialogConfiguration.CalendarDialogConfigurationBuilder()
            .title("Edit Calendar")
            .subTitle("Modify the configurations of this calendar")
            .actionButtonTitle("Save")
            .placeholder(activeCalendar)
            .selectedOption(activeTimezone)
            .action(calendarActions::editCalendarButtonPressed)
            .build()
    ).createComponent().setVisible(true));
    return btn;
  }

  private JButton createCopyEventButton() {
    JButton btn = createStyledButton("Copy Events", PINK_SOFT);
    btn.addActionListener(e -> {
      if (calendars.size() < 2) {
        new ErrorMessageDialog(
            main, "Error", "More than 1 calendars need to be created for copying events"
        ).createComponent().setVisible(true);
      } else {
        List<String> options = StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(calendars.elements().asIterator(), 0),
            false
        ).filter(s -> !s.equals(activeCalendar)).collect(Collectors.toList());
        options.add(0, activeCalendar);
        new CopyEventsDialog(main, calendarActions, options.toArray(String[]::new), events)
            .createComponent().setVisible(true);
      }
    });
    return btn;
  }

}
