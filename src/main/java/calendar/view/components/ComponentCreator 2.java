package calendar.view.components;

import java.awt.Component;

/**
 * A generic interface for UI components, provides a single method to create and return
 * a component of type T, allows consistent creation of Swing components across the application.
 *
 * @param <T> the type of AWT/Swing component to create
 */
public interface ComponentCreator<T extends Component> {

  /**
   * Creates and returns the component instance.
   *
   * @return the created component of type T
   */
  T createComponent();

}
