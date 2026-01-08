package calendar.view.components;

import calendar.view.components.builders.ComponentBuilder;
import calendar.view.components.builders.LabelBuilder;
import calendar.view.components.builders.PanelBuilder;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;
import java.util.function.Supplier;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * A reusable UI component that pairs a label with an input field.
 */
public class LabeledField extends AbstractComponentCreator<JPanel> {

  private final String labelText;
  private final Supplier<String> valueProvider;
  private final JComponent input;
  private final int height;

  /**
   * Creates a labeled single-line text field with a placeholder.
   *
   * @param main        the main application frame
   * @param labelText   the label displayed on the left
   * @param placeholder text initially shown inside the input field
   */
  public LabeledField(JFrame main, String labelText, String placeholder) {
    super(main);
    this.labelText = labelText;
    JTextField field = new ComponentBuilder<>(new JTextField(25))
        .apply(JTextField::setPreferredSize, new Dimension(300, 30))
        .apply(JTextField::setText, placeholder)
        .build();
    input = field;
    height = 30;
    valueProvider = field::getText;
  }

  /**
   * Creates a labeled dropdown field with selectable options.
   *
   * @param main      the main application frame
   * @param labelText the label displayed on the left
   * @param options   list of selectable values (null-safe)
   */
  public LabeledField(JFrame main, String labelText, String[] options) {
    super(main);
    this.labelText = labelText;
    JComboBox<String> comboBox = new ComponentBuilder<>(new JComboBox<>(
        options == null ? new String[] {} : options
    )).dimensions(300, 30).build();
    input = comboBox;
    height = 30;
    valueProvider = () -> Objects.requireNonNull(comboBox.getSelectedItem()).toString();
  }

  /**
   * Creates a labeled dropdown with selectable options and a default value.
   *
   * @param main         the main application frame
   * @param labelText    the label displayed on the left
   * @param options      list of selectable values (must not be null)
   * @param initialValue the initially selected option
   */
  public LabeledField(JFrame main, String labelText, String[] options, String initialValue) {
    super(main);
    this.labelText = labelText;
    JComboBox<String> comboBox = new ComponentBuilder<>(new JComboBox<>(options))
        .dimensions(300, 30)
        .apply(JComboBox::setSelectedItem, initialValue == null ? options[0] : initialValue)
        .build();
    input = comboBox;
    height = 30;
    valueProvider = () -> Objects.requireNonNull(comboBox.getSelectedItem()).toString();
  }

  /**
   * Creates a labeled multi-line text area with a fixed number of rows.
   *
   * @param main      the main application frame
   * @param labelText the label displayed on the left
   * @param rows      number of visible rows in the text area
   */
  public LabeledField(JFrame main, String labelText, int rows) {
    super(main);
    this.labelText = labelText;
    JTextArea textArea = new ComponentBuilder<>(new JTextArea(rows, 25))
        .apply(JTextArea::setLineWrap, true)
        .apply(JTextArea::setWrapStyleWord, true)
        .build();
    input = new JScrollPane(textArea);
    height = 80;
    valueProvider = textArea::getText;
  }

  /**
   * Creates a labeled multi-line text area with placeholder text.
   *
   * @param main        the main application frame
   * @param labelText   the label displayed on the left
   * @param placeholder initial text displayed in the text area
   * @param rows        number of visible rows in the text area
   */
  public LabeledField(JFrame main, String labelText, String placeholder, int rows) {
    super(main);
    this.labelText = labelText;
    JTextArea textArea = new ComponentBuilder<>(new JTextArea(rows, 25))
        .apply(JTextArea::setLineWrap, true)
        .apply(JTextArea::setWrapStyleWord, true)
        .apply(JTextArea::setText, placeholder)
        .build();
    input = new JScrollPane(textArea);
    height = 80;
    valueProvider = textArea::getText;
  }

  /**
   * Builds and returns the final Swing component for this labeled field.
   *
   * @return a JPanel containing the labeled field
   */
  @Override
  public JPanel createComponent() {
    return new PanelBuilder()
        .layout(new FlowLayout(FlowLayout.LEFT, 5, 0))
        .opaque(false)
        .dimensions(Integer.MAX_VALUE, height)
        .child(
            new LabelBuilder(labelText)
                .font(getArialFontWithSize(Font.BOLD, 14))
                .dimensions(120, 30)
                .build()
        )
        .child(input)
        .build();
  }

  /**
   * Disables user interaction with the input component.
   * Useful for read-only views or forms where editing is not permitted.
   */
  public void disable() {
    input.setEnabled(false);
  }

  /**
   * Retrieves the current value of the input field,
   * regardless of whether it's a text field, combo box, or text area.
   *
   * @return the current text/value of the input field
   */
  public String getText() {
    return valueProvider.get();
  }

}
