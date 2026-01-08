package calendar.controller;

import calendar.export.CsvCalendarExporter;
import calendar.export.IcsCalendarExporter;
import calendar.model.Event;
import calendar.model.MultipleCalendar;
import calendar.parser.ParserContext;
import calendar.parser.QueryParser;
import calendar.parser.QueryParserImpl;
import calendar.parser.QueryType;
import calendar.view.CalendarView;
import java.io.IOException;
import java.time.ZoneId;
import java.util.Scanner;
import java.util.Set;

/**
 * Implements a calendar controller which uses a parser to parse input queries. This
 * controller can work with any type of input source which will provide string inputs
 * and any type of {@link CalendarView}.
 */
public class CalendarControllerImpl implements CalendarController {

  private final MultipleCalendar calendarModel;
  private final CalendarView calendarView;

  private final QueryParser queryParser;
  private final Scanner scanner;

  /**
   * Initializes this controller with the model {@code calendarModel}, view
   * {@code calendarView} and input source {@code readable}. The controller will read
   * queries from input source and then take appropriate actions to update model if
   * the query needs to update it. For queries regarding data, it will fetch the
   * required data from model if query asks and then publish that data to the view.
   *
   * @param calendarModel the model which this controller will interact (update data/query
   *                      data) with
   * @param calendarView  the view which this controller use to publish output messages
   * @param readable      input source to read queries from
   */
  public CalendarControllerImpl(
      MultipleCalendar calendarModel, CalendarView calendarView, Readable readable
  ) {
    this.calendarModel = calendarModel;
    this.queryParser = new QueryParserImpl();
    this.scanner = new Scanner(readable);
    this.calendarView = calendarView;
  }

  @Override
  public void run() throws IOException {
    while (scanner.hasNext()) {
      try {
        String query = scanner.nextLine();
        if (!query.isBlank()) {
          ParserContext context = queryParser.execute(query);
          QueryType queryType = context.getQueryType();
          if (queryType == QueryType.EXIT) {
            closeDelegates();
            return;
          } else if (queryType == QueryType.EXPORT) {
            String filename = context.getContextParam(ParserContext.SupportedParams.FILENAME);
            handleExport(filename);
          } else {
            String output = queryType.performQueryAction(calendarModel, context);
            if (output != null) {
              calendarView.publish(output);
            }
          }
        }
      } catch (RuntimeException e) {
        calendarView.publish(e.getMessage());
      }
    }
    calendarView.publish("No further query provided, exiting...");
    closeDelegates();
  }

  private void closeDelegates() throws IOException {
    scanner.close();
    calendarView.close();
  }

  private void handleExport(String filename) {
    Set<Event> events = calendarModel.getEvents();
    ZoneId timezone = calendarModel.getCurrentCalendarTimezone();
    String output;
    try {
      if (filename.endsWith(".csv")) {
        output = new CsvCalendarExporter().export(events, filename);
      } else {
        output = new IcsCalendarExporter(timezone).export(events, filename);
      }
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    calendarView.publish(output);
  }

}
