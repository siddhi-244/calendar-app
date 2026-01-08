package calendar.view;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import calendar.view.components.CalendarCenterMonthViewCreator;
import calendar.view.components.CalendarLeftSidebarCreator;
import calendar.view.components.CalendarRightPanelCreator;
import calendar.view.components.CalendarTopBarCreator;
import calendar.view.components.dialogs.ErrorMessageDialog;
import calendar.view.components.dialogs.SuccessMessageDialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Represents graphical user interface for the calendar application. This implementation
 * of the view uses the Swing library to create a graphical user interface. This class is
 * responsible for constructing and updating the main window and its UI components,
 * including the top bar, left sidebar, center month view, and right event details panel.
 */
public class CalendarGraphicalUserInterfaceViewImpl implements CalendarGraphicalUserInterfaceView {

  private final JFrame frame;
  private CalendarTopBarCreator topBarCreator;
  private CalendarCenterMonthViewCreator centerMonthView;
  private CalendarLeftSidebarCreator leftSidebar;
  private CalendarRightPanelCreator rightSidebar;

  private LocalDate selected;

  /**
   * Constructs a new GUI view for the calendar application. Initializes main frame of
   * this UI.
   */
  public CalendarGraphicalUserInterfaceViewImpl() {
    frame = new JFrame("Calendar Application");
  }

  @Override
  public void display(CalendarActions calendarActions, Runnable setup) {
    selected = LocalDate.now();
    topBarCreator = new CalendarTopBarCreator(frame, calendarActions);
    centerMonthView = new CalendarCenterMonthViewCreator(frame, calendarActions);
    leftSidebar = new CalendarLeftSidebarCreator(frame, calendarActions);
    rightSidebar = new CalendarRightPanelCreator(frame, calendarActions);
    initializeFrame();
    setup.run();
    SwingUtilities.invokeLater(() -> frame.setVisible(true));
  }

  @Override
  public void publishActiveCalendar(String activeCalendar, String timezone) {
    topBarCreator.setActiveCalendar(activeCalendar);
    leftSidebar.setActiveCalendar(activeCalendar, timezone);
  }

  @Override
  public void publishAllCalendarList(Collection<String> names) {
    leftSidebar.setCalendars(names);
    topBarCreator.setAllCalendarNames(names.toArray(String[]::new));
  }

  @Override
  public void publishEventsList(Collection<Event> events) {
    Map<LocalDate, List<Event>> map = events.stream().collect(Collectors.groupingBy(
        event -> event.getStartDateTime().toLocalDate(), Collectors.toList()
    ));
    leftSidebar.updateEvents(events);
    rightSidebar.updateEvents(map.getOrDefault(selected, Collections.emptyList()));
    centerMonthView.updateCalendarView(map.keySet());
  }

  @Override
  public void changeSelectedDate(LocalDate selectedDate) {
    selected = selectedDate;
  }

  @Override
  public void publishSuccessMessage(String title, String message) {
    new SuccessMessageDialog(frame, title, message).createComponent().setVisible(true);
  }

  @Override
  public void publishErrorMessage(String title, String message) {
    new ErrorMessageDialog(frame, title, message).createComponent().setVisible(true);
  }

  private void initializeFrame() {
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.setExtendedState(Frame.MAXIMIZED_BOTH);
    frame.setLayout(new BorderLayout());
    frame.getContentPane().setBackground(new Color(255, 240, 245));
    frame.add(topBarCreator.createComponent(), BorderLayout.NORTH);
    frame.add(leftSidebar.createComponent(), BorderLayout.WEST);
    frame.add(centerMonthView.createComponent(), BorderLayout.CENTER);
    frame.add(rightSidebar.createComponent(), BorderLayout.EAST);
    frame.setLocationRelativeTo(null);
  }

}