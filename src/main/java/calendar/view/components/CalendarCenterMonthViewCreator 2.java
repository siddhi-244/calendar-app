package calendar.view.components;

import calendar.controller.CalendarActions;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Class representing month view in the center panel of calendar UI.
 * This component renders the month title, navigation buttons, weekday headers,
 * and a grid representing all the days in the current month.
 */
public class CalendarCenterMonthViewCreator extends AbstractComponentCreator<JPanel> {

  private static final String[] monthNames = {
      "January", "February", "March", "April", "May", "June",
      "July", "August", "September", "October", "November", "December"
  };
  private static final String[] weekDays = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

  private final JLabel monthLabel;
  private final JPanel calendarGrid;
  private final CalendarActions calendarActions;

  private int currentYear;
  private int currentMonth;
  private int selectedDay;
  private Collection<LocalDate> datesWithEvents;

  /**
   * Constructs the month view creator and initializes the calendar state
   * using the system's current date.
   *
   * @param main            the main application frame
   * @param calendarActions the controller for calendar actions
   */
  public CalendarCenterMonthViewCreator(JFrame main, CalendarActions calendarActions) {
    super(main);
    Calendar cal = Calendar.getInstance();
    currentYear = cal.get(Calendar.YEAR);
    currentMonth = cal.get(Calendar.MONTH);
    selectedDay = cal.get(Calendar.DAY_OF_MONTH);
    monthLabel = new LabelBuilder("")
        .font(getArialFontWithSize(Font.BOLD, 28))
        .horizontalAlignment(SwingConstants.CENTER)
        .foreground(PINK_DARK)
        .build();
    calendarGrid = new PanelBuilder()
        .layout(new GridLayout(7, 7, 8, 8))
        .opaque(false)
        .build();
    this.calendarActions = calendarActions;
    datesWithEvents = Collections.emptyList();
    updateCalendarView();
  }

  @Override
  public JPanel createComponent() {
    return new PanelBuilder()
        .layout(new BorderLayout())
        .border(new EmptyBorder(15, 15, 15, 15))
        .background(PINK_BACKGROUND)
        .child(createTitlePanel(), BorderLayout.NORTH)
        .child(calendarGrid, BorderLayout.CENTER)
        .build();
  }

  /**
   * Updates the calendar UI to reflect the current month and highlight
   * the dates that have events.
   *
   * @param datesWithEvents a collection of {@link LocalDate} objects representing
   *                        the dates that have scheduled events
   */
  public void updateCalendarView(Collection<LocalDate> datesWithEvents) {
    this.datesWithEvents = datesWithEvents;
    calendarGrid.removeAll();
    monthLabel.setText(monthNames[currentMonth] + " " + currentYear);
    Arrays.stream(weekDays).forEach(day -> calendarGrid.add(
        new LabelBuilder(day)
            .font(getArialFontWithSize(Font.BOLD, 14))
            .horizontalAlignment(SwingConstants.CENTER)
            .foreground(PINK_DARK)
            .build()
    ));
    populateDayTiles(datesWithEvents);
    calendarGrid.revalidate();
    calendarGrid.repaint();
  }

  private void updateCalendarView() {
    updateCalendarView(datesWithEvents);
  }

  private JPanel createTitlePanel() {
    return new PanelBuilder()
        .layout(new BorderLayout())
        .opaque(false)
        .border(new EmptyBorder(0, 0, 20, 0))
        .child(createLeftPanel(), BorderLayout.WEST)
        .child(monthLabel, BorderLayout.CENTER)
        .child(createRightPanel(), BorderLayout.EAST)
        .build();
  }

  private JPanel createLeftPanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 8, 0))
        .opaque(false)
        .child(withActionListener(
            styleNavButton("Prev"),
            e -> {
              currentMonth--;
              if (currentMonth < 0) {
                currentMonth = 11;
                currentYear--;
              }
              updateCalendarView();
            }
        ))
        .child(withActionListener(
            createStyledButton("Today", Color.WHITE),
            e -> {
              Calendar cal = Calendar.getInstance();
              currentYear = cal.get(Calendar.YEAR);
              currentMonth = cal.get(Calendar.MONTH);
              selectedDay = cal.get(Calendar.DAY_OF_MONTH);
              calendarActions.dayTileClicked(
                  LocalDate.of(currentYear, currentMonth + 1, selectedDay)
              );
              updateCalendarView();
            }
        ))
        .build();
  }

  private JPanel createRightPanel() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.RIGHT, 8, 0))
        .opaque(false)
        .child(withActionListener(
            styleNavButton("Next"),
            e -> {
              currentMonth++;
              if (currentMonth > 11) {
                currentMonth = 0;
                currentYear++;
              }
              updateCalendarView();
            }
        ))
        .build();
  }

  private void populateDayTiles(Collection<LocalDate> datesWithEvents) {
    Calendar cal = Calendar.getInstance();
    cal.set(currentYear, currentMonth, 1);
    int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;
    for (int i = 0; i < firstDayOfWeek; i++) {
      calendarGrid.add(new PanelBuilder().background(PINK_BACKGROUND).build());
    }
    Calendar today = Calendar.getInstance();
    int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    for (int day = 1; day <= daysInMonth; day++) {
      calendarGrid.add(createDayTile(
          day,
          datesWithEvents.contains(LocalDate.of(currentYear, currentMonth + 1, day)),
          day == selectedDay,
          day == today.get(Calendar.DAY_OF_MONTH)
              && currentMonth == today.get(Calendar.MONTH)
              && currentYear == today.get(Calendar.YEAR)
      ));
    }

    int remainingCells = 42 - (firstDayOfWeek + daysInMonth);
    for (int i = 0; i < remainingCells; i++) {
      calendarGrid.add(new PanelBuilder().background(PINK_BACKGROUND).build());
    }
  }

  private JPanel createDayTile(
      int dayNumber, boolean hasEvents, boolean isSelected, boolean isToday
  ) {
    JPanel tile = new PanelBuilder()
        .layout(new BorderLayout())
        .background(decideTileColor(isSelected, isToday))
        .border(BorderFactory.createLineBorder(PINK_PRIMARY, 2))
        .cursor(new Cursor(Cursor.HAND_CURSOR))
        .dimensions(100, 85)
        .mouseListener(new java.awt.event.MouseAdapter() {
          @Override
          public void mouseClicked(java.awt.event.MouseEvent e) {
            selectedDay = dayNumber;
            calendarActions.dayTileClicked(
                LocalDate.of(currentYear, currentMonth + 1, selectedDay)
            );
            updateCalendarView();
          }
        })
        .child(
            new LabelBuilder(String.valueOf(dayNumber))
                .font(getArialFontWithSize(Font.BOLD, 16))
                .horizontalAlignment(SwingConstants.RIGHT)
                .foreground(isSelected ? Color.WHITE : PINK_DARK)
                .border(new EmptyBorder(8, 8, 5, 8))
                .build(),
            BorderLayout.NORTH
        ).build();
    if (hasEvents) {
      tile.add(
          new PanelBuilder()
              .background(isSelected ? Color.WHITE : PINK_ACCENT)
              .dimensions(tile.getWidth(), 4)
              .build(),
          BorderLayout.SOUTH
      );
    }
    return tile;
  }

  private Color decideTileColor(boolean isSelected, boolean isToday) {
    if (isSelected) {
      return PINK_ACCENT;
    } else {
      return (isToday ? PINK_SOFT : Color.WHITE);
    }
  }

  private JButton withActionListener(JButton btn, ActionListener listener) {
    btn.addActionListener(listener);
    return btn;
  }

  private JButton styleNavButton(String text) {
    JButton btn = createStyledButton(text, Color.WHITE);
    btn.setPreferredSize(new Dimension(80, 40));
    return btn;
  }

}
