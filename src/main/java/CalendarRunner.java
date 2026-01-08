import calendar.controller.CalendarController;
import calendar.controller.CalendarControllerImpl;
import calendar.controller.GuiCalendarControllerImpl;
import calendar.model.MultipleCalendarImpl;
import calendar.view.CalendarGraphicalUserInterfaceViewImpl;
import calendar.view.CalendarViewImpl;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Program runner.
 */
public class CalendarRunner {

  private enum Mode {
    GUI {
      @Override
      CalendarController getRespectiveController(String[] args) {
        return new GuiCalendarControllerImpl(
            new MultipleCalendarImpl(), new CalendarGraphicalUserInterfaceViewImpl()
        );
      }
    },

    HEADLESS {
      @Override
      CalendarController getRespectiveController(String[] args) throws IOException {
        return new CalendarControllerImpl(
            new MultipleCalendarImpl(), new CalendarViewImpl(System.out), new FileReader(args[2])
        );
      }
    },

    INTERACTIVE {
      @Override
      CalendarController getRespectiveController(String[] args) {
        return new CalendarControllerImpl(
            new MultipleCalendarImpl(),
            new CalendarViewImpl(System.out),
            new InputStreamReader(System.in)
        );
      }
    };

    abstract CalendarController getRespectiveController(String[] args) throws IOException;
  }

  /**
   * The main method placeholder.
   */
  public static void main(String[] args) throws IOException {
    try {
      Mode mode = getInputModeFromArgs(args);
      if (mode != null) {
        mode.getRespectiveController(args).run();
      } else {
        System.out.print(
            "usage: \njava -jar <jarname>\n"
                +
                "java -jar <jarname> --mode interactive\n"
                +
                "java -jar <jarname> --mode headless filename\n"
        );
      }
    } catch (FileNotFoundException e) {
      System.out.println("specified file not present");
    }
  }

  private static Mode getInputModeFromArgs(String[] args) {
    if (args.length == 0) {
      return Mode.GUI;
    } else if (args[0].equals("--mode")) {
      if (args.length == 2) {
        return args[1].equals("interactive") ? Mode.INTERACTIVE : null;
      } else if (args.length == 3) {
        return args[1].equals("headless") ? Mode.HEADLESS : null;
      }
    }
    return null;
  }

}
