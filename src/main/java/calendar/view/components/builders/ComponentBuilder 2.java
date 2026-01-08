package calendar.view.components.builders;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.util.function.BiConsumer;
import javax.swing.JComponent;
import javax.swing.border.Border;

/**
 * A generic builder class for configuring Swing {@link JComponent}
 * instances with a fluent, chainable API. This class provides convenience methods
 * for setting common component properties such as layout, colors, borders,
 * dimensions, mouse listeners, and child components.
 *
 * @param <T> the type of {@link JComponent} being built
 * @param <U> the self-referential builder type
 */
public class ComponentBuilder<T extends JComponent, U extends ComponentBuilder<T, U>> {

  protected final T component;

  /**
   * Returns the current builder instance.
   * Used to support self-referential generics for fluent chaining.
   *
   * @return this builder instance
   */
  protected final U self() {
    return (U) this;
  }

  /**
   * Creates a new builder for the specified component.
   *
   * @param component the Swing component to wrap and configure
   */
  public ComponentBuilder(T component) {
    this.component = component;
  }

  /**
   * Sets the layout manager for this component.
   *
   * @param layout the layout manager to apply
   * @return this builder instance
   */
  public U layout(LayoutManager layout) {
    component.setLayout(layout);
    return self();
  }

  /**
   * Sets the opacity of this component.
   *
   * @param opaque whether the component should be opaque
   * @return this builder instance
   */
  public U opaque(boolean opaque) {
    component.setOpaque(opaque);
    return self();
  }

  /**
   * Sets the font used by this component.
   *
   * @param font the font to apply
   * @return this builder instance
   */
  public U font(Font font) {
    component.setFont(font);
    return self();
  }

  /**
   * Sets the border of this component.
   *
   * @param border the border to apply
   * @return this builder instance
   */
  public U border(Border border) {
    component.setBorder(border);
    return self();
  }

  /**
   * Sets the preferred size of this component.
   *
   * @param width  the preferred width
   * @param height the preferred height
   * @return this builder instance
   */
  public U dimensions(int width, int height) {
    component.setPreferredSize(new Dimension(width, height));
    return self();
  }

  /**
   * Sets the maximum size of this component.
   *
   * @param width  the maximum width
   * @param height the maximum height
   * @return this builder instance
   */
  public U maxSize(int width, int height) {
    component.setMaximumSize(new Dimension(width, height));
    return self();
  }

  /**
   * Sets the foreground color of this component.
   *
   * @param color the color to apply
   * @return this builder instance
   */
  public U foreground(Color color) {
    component.setForeground(color);
    return self();
  }

  /**
   * Sets the background color of this component.
   *
   * @param background the color to apply
   * @return this builder instance
   */
  public U background(Color background) {
    component.setBackground(background);
    return self();
  }

  /**
   * Sets the horizontal alignment of this component.
   *
   * @param alignment alignment value between 0.0 (left) and 1.0 (right)
   * @return this builder instance
   */
  public U alignment(float alignment) {
    component.setAlignmentX(alignment);
    return self();
  }

  /**
   * Applies a custom modification to the underlying component using
   * a functional-style {@link BiConsumer}.
   *
   * @param <V>        the type of the value supplied to the modification
   * @param modification a function that mutates the component
   * @param value        the value passed to the modification function
   * @return this builder instance
   */
  public <V> U apply(BiConsumer<T, V> modification, V value) {
    modification.accept(component, value);
    return self();
  }

  /**
   * Adds a child component to this component.
   *
   * @param child the child component to add
   * @return this builder instance
   */
  public U child(Component child) {
    component.add(child);
    return self();
  }

  /**
   * Adds a child component using a layout constraint.
   *
   * @param child  the child component to add
   * @param layout the layout constraint object
   * @return this builder instance
   */
  public U child(Component child, LayoutManager layout) {
    component.add(child, layout);
    return self();
  }

  /**
   * Adds a child component using a position string.
   *
   * @param child    the child component to add
   * @param position the layout constraint string (e.g., BorderLayout.NORTH)
   * @return this builder instance
   */
  public U child(Component child, String position) {
    component.add(child, position);
    return self();
  }

  /**
   * Sets the cursor used when hovering over this component.
   *
   * @param cursor the cursor to apply
   * @return this builder instance
   */
  public U cursor(Cursor cursor) {
    component.setCursor(cursor);
    return self();
  }

  /**
   * Adds a mouse listener to this component.
   *
   * @param adapter the mouse adapter to attach
   * @return this builder instance
   */
  public U mouseListener(MouseAdapter adapter) {
    component.addMouseListener(adapter);
    return self();
  }

  /**
   * Builds and returns the fully configured Swing component.
   *
   * @return the configured component instance
   */
  public T build() {
    return component;
  }

}