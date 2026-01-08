package calendar.view.components.builders;

import javax.swing.JLabel;

/**
 * A builder class specifically for configuring and creating Swing {@link JLabel} instances.
 */
public class LabelBuilder extends ComponentBuilder<JLabel, LabelBuilder> {

  /**
   * Creates a new {@code LabelBuilder} with the specified label text.
   *
   * @param text the text to display in the label
   */
  public LabelBuilder(String text) {
    super(new JLabel(text));
  }

  /**
   * Sets the vertical alignment of the label's content.
   *
   * @param verticalAlignment the vertical alignment constant
   * @return this builder instance for fluent chaining
   */
  public LabelBuilder verticalAlignment(int verticalAlignment) {
    component.setVerticalAlignment(verticalAlignment);
    return self();
  }

  /**
   * Sets the horizontal alignment of the label's content.
   *
   * @param horizontalAlignment the horizontal alignment constant
   * @return this builder instance for fluent chaining
   */
  public LabelBuilder horizontalAlignment(int horizontalAlignment) {
    component.setHorizontalAlignment(horizontalAlignment);
    return self();
  }

}
