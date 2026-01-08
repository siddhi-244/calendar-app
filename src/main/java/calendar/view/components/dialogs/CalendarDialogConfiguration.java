package calendar.view.components.dialogs;

import java.util.function.BiConsumer;

/**
 * Represents the configuration of a calendar dialog including its title, subtitle,
 * action button title, placeholder text, default selected option, and the action to
 * perform when submitted, provides a builder for fluent construction.
 */
public class CalendarDialogConfiguration {

  private final String title;
  private final String subTitle;
  private final String actionButtonTitle;
  private final String placeholder;
  private final String selectedOption;
  private final BiConsumer<String, String> action;

  /**
   * Builder class for creating a CalendarDialogConfiguration, allows setting
   * title, subtitle, action button title, placeholder, selected option, and action,
   * supports fluent chaining and builds the final immutable configuration object.
   */
  public static class CalendarDialogConfigurationBuilder {

    private String title;
    private String subTitle;
    private String actionButtonTitle;
    private String placeholder;
    private String selectedOption;
    private BiConsumer<String, String> action;

    /**
     * Sets the dialog title, returns the builder.
     *
     * @param title the dialog title
     * @return the builder instance
     */
    public CalendarDialogConfigurationBuilder title(String title) {
      this.title = title;
      return this;
    }

    /**
     * Sets the dialog subtitle, returns the builder.
     *
     * @param subTitle the subtitle text
     * @return the builder instance
     */
    public CalendarDialogConfigurationBuilder subTitle(String subTitle) {
      this.subTitle = subTitle;
      return this;
    }

    /**
     * Sets the action button title, returns the builder.
     *
     * @param actionButtonTitle the button title
     * @return the builder instance
     */
    public CalendarDialogConfigurationBuilder actionButtonTitle(String actionButtonTitle) {
      this.actionButtonTitle = actionButtonTitle;
      return this;
    }

    /**
     * Sets the placeholder text, returns the builder.
     *
     * @param placeholder placeholder text for input fields
     * @return the builder instance
     */
    public CalendarDialogConfigurationBuilder placeholder(String placeholder) {
      this.placeholder = placeholder;
      return this;
    }

    /**
     * Sets the selected option, returns the builder.
     *
     * @param opt the default selected option
     * @return the builder instance
     */
    public CalendarDialogConfigurationBuilder selectedOption(String opt) {
      this.selectedOption = opt;
      return this;
    }

    /**
     * Sets the action to perform on dialog submission, returns the builder.
     *
     * @param action the BiConsumer action with name and timezone parameters
     * @return the builder instance
     */
    public CalendarDialogConfigurationBuilder action(BiConsumer<String, String> action) {
      this.action = action;
      return this;
    }

    /**
     * Builds the CalendarDialogConfiguration instance using the configured parameters.
     * returns the immutable configuration object.
     *
     * @return the constructed CalendarDialogConfiguration
     */
    public CalendarDialogConfiguration build() {
      return new CalendarDialogConfiguration(this);
    }

  }

  private CalendarDialogConfiguration(CalendarDialogConfigurationBuilder builder) {
    this.title = builder.title;
    this.subTitle = builder.subTitle;
    this.actionButtonTitle = builder.actionButtonTitle;
    this.placeholder = builder.placeholder;
    this.selectedOption = builder.selectedOption;
    this.action = builder.action;
  }

  void takeAction(String name, String timezone) {
    action.accept(name, timezone);
  }

  public String getTitle() {
    return title;
  }

  public String getSubTitle() {
    return subTitle;
  }

  public String getActionButtonTitle() {
    return actionButtonTitle;
  }

  public String getPlaceholder() {
    return placeholder;
  }

  public String getSelectedOption() {
    return selectedOption;
  }

}