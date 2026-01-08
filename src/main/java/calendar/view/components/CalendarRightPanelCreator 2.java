package calendar.view.components;

import calendar.controller.CalendarActions;
import calendar.model.Event;
import calendar.view.components.builders.ComponentBuilder;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import calendar.view.components.dialogs.EditEventDialog;
import calendar.view.components.dialogs.NewEventDialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.util.Collection;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Manages the right panel of the calendar UI, displaying
 * scheduled events for a selected day, providing a scrollable list of event cards,
 * allowing users to create new events via a button, edit existing events by clicking
 * on event cards, and handling layout, styling, and interactions using CalendarActions
 * and the parent JFrame for dialog positioning.
 */
public class CalendarRightPanelCreator extends AbstractComponentCreator<JPanel> {

  private final JPanel eventsListPanel;
  private final CalendarActions calendarActions;

  /**
   * Creates the right-side panel of the calendar UI, displays scheduled events for a day,
   * allows adding and editing events, provides scrollable event list, handles event cards,
   * stores the main JFrame for dialogs and a reference to CalendarActions.
   *
   * @param main the parent JFrame used for positioning dialogs
   * @param calendarActions the controller handling calendar-related actions
   */
  public CalendarRightPanelCreator(JFrame main, CalendarActions calendarActions) {
    super(main);
    eventsListPanel = getEventListPanel();
    this.calendarActions = calendarActions;
  }

  /**
   * Creates the main right panel component for the calendar UI.
   * Sets up the layout, adds a header label "Scheduled Events",
   * includes a scrollable panel of events, and a button panel for creating new events.
   * Applies styling, dimensions, and borders.
   *
   * @return the fully constructed JPanel containing the scheduled events list and controls
   */
  public JPanel createComponent() {
    return new PanelBuilder()
        .layout(new BorderLayout())
        .dimensions(350, 0)
        .border(new EmptyBorder(15, 15, 15, 20))
        .background(PINK_LIGHT)
        .child(
            new LabelBuilder("Scheduled Events:")
                .font(getArialFontWithSize(Font.BOLD, 20))
                .verticalAlignment(SwingConstants.CENTER)
                .foreground(PINK_DARK)
                .border(new EmptyBorder(15, 10, 15, 10))
                .build(),
            BorderLayout.NORTH
        )
        .child(
            new ComponentBuilder<>(new JScrollPane(eventsListPanel))
                .border(BorderFactory.createLineBorder(PINK_PRIMARY, 2))
                .build(),
            BorderLayout.CENTER
        )
        .child(
            new PanelBuilder()
                .layout(new FlowLayout(FlowLayout.CENTER))
                .opaque(false)
                .child(createMenuButton())
                .build(),
            BorderLayout.SOUTH
        )
        .build();
  }

  /**
   * Updates the events list displayed in the right panel.
   * Clears existing event components, and if no events are present,
   * displays a placeholder message. Otherwise, generates event cards for each event
   * and updates the panel visually.
   *
   * @param events a collection of Event objects to be displayed in the events panel
   */
  public void updateEvents(Collection<Event> events) {
    eventsListPanel.removeAll();
    if (events.isEmpty()) {
      eventsListPanel.add(
          new LabelBuilder("No scheduled events found for this day...")
              .foreground(PINK_DARK)
              .font(getArialFontWithSize(Font.PLAIN, 14))
              .build()
      );
    } else {
      events.forEach(event -> eventsListPanel.add(createEventCard(event)));
    }
    eventsListPanel.add(Box.createVerticalGlue());
    eventsListPanel.revalidate();
    eventsListPanel.repaint();
  }

  private JPanel getEventListPanel() {
    return PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .background(Color.WHITE)
        .border(new EmptyBorder(15, 15, 15, 15))
        .build();
  }

  private JPanel createEventCard(Event event) {
    JPanel card = PanelBuilder.withBoxLayout(BoxLayout.Y_AXIS)
        .background(PINK_SOFT)
        .border(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PINK_PRIMARY, 1),
            new EmptyBorder(12, 12, 12, 12)
        ))
        .cursor(new Cursor(Cursor.HAND_CURSOR))
        .apply(JPanel::setMaximumSize, new Dimension(Integer.MAX_VALUE, 120))
        .mouseListener(new MouseAdapter() {
          @Override
          public void mouseClicked(java.awt.event.MouseEvent e) {
            new EditEventDialog(main, calendarActions, event).createComponent().setVisible(true);
          }
        })
        .child(createTitlePanel(event.getSubject()), 5)
        .child(
            new LabelBuilder(
                event.getStartDateTime().toLocalTime()
                    + " - "
                    + event.getEndDateTime().toLocalTime()
            ).font(getArialFontWithSize(Font.PLAIN, 13))
                .foreground(new Color(80, 80, 80))
                .alignment(Component.LEFT_ALIGNMENT)
                .build(),
            5
        )
        .build();
    if (!event.getLocation().isEmpty()) {
      card.add(Box.createVerticalStrut(3));
      card.add(
          new LabelBuilder(event.getLocation())
              .font(getArialFontWithSize(Font.PLAIN, 12))
              .foreground(new Color(100, 100, 100))
              .alignment(Component.LEFT_ALIGNMENT)
              .build()
      );
    }
    return card;
  }

  private JPanel createTitlePanel(String title) {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false)
        .alignment(Component.LEFT_ALIGNMENT)
        .child(
            new LabelBuilder(title)
                .font(getArialFontWithSize(Font.BOLD, 15))
                .foreground(PINK_DARK)
                .build()
        )
        .build();
  }

  private JButton createMenuButton() {
    JButton btn = createStyledButton("New Event", PINK_SOFT);
    btn.addActionListener(
        e -> new NewEventDialog(main, calendarActions).createComponent().setVisible(true)
    );
    return btn;
  }

}
