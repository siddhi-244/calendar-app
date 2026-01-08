package calendar.view.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;

/**
 * An abstract class for all the UI components creators in this application.
 *
 * @param <T> the type of Swing {@link Component} that the concrete subclass creates
 */
public abstract class AbstractComponentCreator<T extends Component> implements ComponentCreator<T> {

  protected static final Color PINK_PRIMARY = new Color(255, 182, 193);
  protected static final Color PINK_ACCENT = new Color(255, 105, 180);
  protected static final Color PINK_LIGHT = new Color(255, 228, 225);
  protected static final Color PINK_BACKGROUND = new Color(255, 240, 245);
  protected static final Color PINK_DARK = new Color(199, 21, 133);
  protected static final Color PINK_SOFT = new Color(255, 218, 224);

  protected final JFrame main;

  /**
   * Creates a new component creator bound to the main application frame.
   *
   * @param main the primary application frame
   */
  protected AbstractComponentCreator(JFrame main) {
    this.main = main;
  }

  /**
   * Creates a JButton styled consistently with the application's theme.
   *
   * @param text the text to be displayed on the button
   * @param bg the background color for the button
   * @return a themed and styled {@link JButton} instance
   */
  protected JButton createStyledButton(String text, Color bg) {
    JButton btn = new JButton(text);
    btn.setBackground(bg);
    btn.setForeground(AbstractComponentCreator.PINK_DARK);
    btn.setFont(getArialFontWithSize(Font.BOLD, 13));
    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return btn;
  }

  /**
   * Returns an Arial {@link Font} instance with the specified style and size.
   *
   * @param style the font style (e.g., {@link Font#PLAIN}, {@link Font#BOLD})
   * @param size the font size in points
   * @return an Arial font with the specified attributes
   */
  protected Font getArialFontWithSize(int style, int size) {
    return new Font("Arial", style, size);
  }

}
