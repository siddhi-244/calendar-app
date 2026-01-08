package calendar.view.components;

import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * A UI component for selecting dates, displays a button with the current selected date,
 * opens a modal calendar popup for selecting a new date, supports month navigation,
 * highlights today's date and the currently selected date, provides getters and setters
 * for the selected date, used in dialogs like NewEventDialog and EditEventDialog.
 */
public class DatePicker extends AbstractComponentCreator<JPanel> {

  private LocalDate selectedDate;
  private final JButton displayButton;

  /**
   * Constructs a DatePicker with the given parent frame, initializes selected date to today,
   * sets up the display button for the date.
   *
   * @param main parent JFrame
   */
  public DatePicker(JFrame main) {
    super(main);
    selectedDate = LocalDate.now();
    displayButton = createDisplayButton();
  }

  @Override
  public JPanel createComponent() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 0, 0))
        .opaque(false)
        .child(displayButton)
        .build();
  }

  public LocalDate getSelectedDate() {
    return selectedDate;
  }

  /**
   * Sets the selected date and updates the display button text.
   *
   * @param selectedDate date to select
   */
  public void setSelectedDate(LocalDate selectedDate) {
    this.selectedDate = selectedDate;
    displayButton.setText(formatDate(selectedDate));

  }

  private JButton createDisplayButton() {
    JButton btn;
    btn = new JButton(formatDate(selectedDate));
    btn.setPreferredSize(new Dimension(200, 30));
    btn.setBackground(Color.WHITE);
    btn.setForeground(PINK_DARK);
    btn.setFont(getArialFontWithSize(Font.PLAIN, 14));
    btn.setFocusPainted(false);
    btn.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.addActionListener(e -> showCalendarPopup());
    return btn;
  }

  private String formatDate(LocalDate date) {
    return date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
  }

  private void showCalendarPopup() {
    JDialog popup = new JDialog(main, "Select Date", true);
    popup.setSize(350, 320);
    popup.setLocationRelativeTo(displayButton);
    popup.setResizable(false);
    popup.add(
        new PanelBuilder()
            .layout(new BorderLayout())
            .background(Color.WHITE)
            .border(new EmptyBorder(15, 15, 15, 15))
            .child(
                createCalendarPanel(
                    YearMonth.of(selectedDate.getYear(), selectedDate.getMonth()), popup
                ),
                BorderLayout.CENTER
            )
            .build()
    );
    popup.setVisible(true);
  }

  private JPanel createCalendarPanel(YearMonth month, JDialog popup) {
    return new PanelBuilder()
        .layout(new BorderLayout())
        .background(Color.WHITE)
        .child(createMonthHeader(month, popup), BorderLayout.NORTH)
        .child(createDayGrid(month, popup), BorderLayout.CENTER)
        .build();
  }

  private JPanel createMonthHeader(YearMonth month, JDialog popup) {
    JButton prevBtn = styleHeaderButton("<");
    prevBtn.addActionListener(e -> {
      popup.getContentPane().removeAll();
      popup.add(createCalendarPanel(month.minusMonths(1), popup));
      popup.revalidate();
      popup.repaint();
    });
    JButton nextBtn = styleHeaderButton(">");
    nextBtn.addActionListener(e -> {
      popup.getContentPane().removeAll();
      popup.add(createCalendarPanel(month.plusMonths(1), popup));
      popup.revalidate();
      popup.repaint();
    });
    return new PanelBuilder()
        .layout(new BorderLayout())
        .background(PINK_ACCENT)
        .border(new EmptyBorder(10, 10, 10, 10))
        .child(prevBtn, BorderLayout.WEST)
        .child(
            new LabelBuilder(month.getMonth().toString() + " " + month.getYear())
                .horizontalAlignment(SwingConstants.CENTER)
                .font(getArialFontWithSize(Font.BOLD, 16))
                .foreground(Color.WHITE)
                .build(),
            BorderLayout.CENTER
        )
        .child(nextBtn, BorderLayout.EAST)
        .build();
  }

  private JPanel createDayGrid(YearMonth month, JDialog popup) {
    JPanel grid = new PanelBuilder()
        .layout(new GridLayout(7, 7, 5, 5))
        .background(Color.WHITE)
        .border(new EmptyBorder(10, 10, 10, 10))
        .build();
    for (String day : new String[] {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"}) {
      grid.add(
          new LabelBuilder(day)
              .horizontalAlignment(SwingConstants.CENTER)
              .font(getArialFontWithSize(Font.BOLD, 12))
              .foreground(PINK_DARK)
              .build()
      );
    }
    int dayOfWeek = month.atDay(1).getDayOfWeek().getValue() % 7;
    for (int i = 0; i < dayOfWeek; i++) {
      grid.add(new JLabel(""));
    }
    for (int day = 1; day <= month.lengthOfMonth(); day++) {
      LocalDate date = month.atDay(day);
      JButton dayButton = createDayButton(String.valueOf(day), date);
      dayButton.addActionListener(e -> {
        setSelectedDate(date);
        popup.dispose();
      });
      grid.add(dayButton);
    }
    return grid;
  }

  private JButton createDayButton(String text, LocalDate date) {
    JButton btn = new JButton(text);
    btn.setFont(getArialFontWithSize(Font.PLAIN, 13));
    btn.setFocusPainted(false);
    btn.setBorder(BorderFactory.createEmptyBorder());
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    if (date.equals(selectedDate)) {
      btn.setBackground(PINK_ACCENT);
      btn.setForeground(Color.WHITE);
      btn.setOpaque(true);
    } else if (date.equals(LocalDate.now())) {
      btn.setBackground(PINK_SOFT);
      btn.setForeground(PINK_DARK);
      btn.setOpaque(true);
    } else {
      btn.setBackground(Color.WHITE);
      btn.setForeground(new Color(15, 23, 42));
      btn.setOpaque(false);
    }

    btn.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        if (!date.equals(selectedDate)) {
          btn.setBackground(PINK_PRIMARY);
          btn.setOpaque(true);
        }
      }

      @Override
      public void mouseExited(MouseEvent e) {
        if (!date.equals(selectedDate) && !date.equals(LocalDate.now())) {
          btn.setOpaque(false);
        } else if (date.equals(LocalDate.now()) && !date.equals(selectedDate)) {
          btn.setBackground(PINK_SOFT);
        }
      }
    });

    return btn;
  }

  private JButton styleHeaderButton(String text) {
    JButton headerButton = createStyledButton(text, PINK_ACCENT);
    headerButton.setForeground(Color.WHITE);
    headerButton.setPreferredSize(new Dimension(40, 30));
    return headerButton;
  }

}