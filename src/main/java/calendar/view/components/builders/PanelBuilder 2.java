package calendar.view.components.builders;

import java.awt.Component;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * A builder class for constructing and configuring {@link JPanel} instances using
 * a fluent, chainable API. This class extends {@link ComponentBuilder} and adds
 * panel-specific utilities such as inserting gaps and using predefined layout
 * configurations (e.g., {@link BoxLayout}).
 */
public class PanelBuilder extends ComponentBuilder<JPanel, PanelBuilder> {

  /**
   * Creates a new {@code PanelBuilder} with a default, empty {@link JPanel}.
   */
  public PanelBuilder() {
    super(new JPanel());
  }

  /**
   * Private constructor used internally when creating panels with predefined layouts.
   *
   * @param panel the panel instance to wrap in this builder
   */
  private PanelBuilder(JPanel panel) {
    super(panel);
  }

  /**
   * Adds a vertical gap (empty space) to the panel using a {@link Box#createVerticalStrut(int)}.
   *
   * @param height the height in pixels of the vertical gap
   * @return this builder instance for fluent chaining
   */
  public PanelBuilder gap(int height) {
    component.add(Box.createVerticalStrut(height));
    return self();
  }

  /**
   * Adds a child component to the panel followed by a specified vertical gap.
   *
   * @param child the component to add
   * @param gap the vertical gap in pixels to insert after the component
   * @return this builder instance for fluent chaining
   */
  public PanelBuilder child(Component child, int gap) {
    return child(child).gap(gap);
  }

  /**
   * Creates a new {@code PanelBuilder} wrapping a {@link JPanel} configured
   * with a {@link BoxLayout}.
   *
   * @param axis the axis for the layout, e.g. {@link BoxLayout#X_AXIS} or {@link BoxLayout#Y_AXIS}
   * @return a new {@code PanelBuilder} containing a panel with the specified box layout
   */
  public static PanelBuilder withBoxLayout(int axis) {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, axis));
    return new PanelBuilder(panel);
  }

}
