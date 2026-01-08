package calendar.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implements the {@code MultipleCalendar} interface and provides functionality to manage
 * and perform operations on multiple calendars.
 */
public class MultipleCalendarImpl implements MultipleCalendar {

  private final Map<String, TimezoneAwareCalendarModel> calendars;
  private TimezoneAwareCalendarModel currentCalendar;
  private static final DateTimeFormatter DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm");
  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd");

  /**
   * Initializes new instance of {@code MultipleCalendarImpl}.
   */
  public MultipleCalendarImpl() {
    this.calendars = new HashMap<>();
    currentCalendar = null;
  }

  @Override
  public void createCalendar(String name, String timezone) {
    if (calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar already exists: " + name);
    }
    TimezoneAwareCalendarModel calendar = new TimezoneAwareCalendarModelImpl(name, timezone);
    calendars.put(name, calendar);
  }

  @Override
  public void useCalendar(String name) {
    currentCalendar = getCalendar(name);
  }

  @Override
  public void editCalendarProperty(String calendarName, String property, String newValue) {
    TimezoneAwareCalendarModel calendar = getCalendar(calendarName);

    if ("name".equalsIgnoreCase(property)) {
      renameCalendar(calendarName, newValue, calendar);
    } else if ("timezone".equalsIgnoreCase(property)) {
      calendar.setTimezone(newValue);
    } else {
      throw new IllegalArgumentException("Invalid property: " + property);
    }
  }

  @Override
  public String getCurrentCalendarName() {
    return currentCalendar.getName();
  }

  @Override
  public Set<String> getAllCalendarNames() {
    return calendars.keySet();
  }

  @Override
  public void copyEvent(
      String eventSubject, String sourceDateTime, String targetCalendarName, String targetDateTime
  ) {
    TimezoneAwareCalendarModel targetCalendar = getCalendar(targetCalendarName);
    List<Event> matchingEvents =
        findEventBySubjectAndTime(eventSubject, parseDateTime(sourceDateTime));
    LocalDateTime targetDt = parseDateTime(targetDateTime);
    matchingEvents.forEach(sourceEvent -> createCopiedEvent(
        sourceEvent, targetCalendar, targetDt, targetDt.plus(getEventDuration(sourceEvent))
    ));
  }

  @Override
  public void copyEventsOnDate(String sourceDate, String targetCalendarName, String targetDate) {
    TimezoneAwareCalendarModel targetCalendar = getCalendar(targetCalendarName);
    LocalDate tgtDate = parseDate(targetDate);
    for (Event event : getEventsOnDate(parseDate(sourceDate))) {
      copyEventWithTimezoneConversion(event, targetCalendar, tgtDate);
    }
  }

  @Override
  public void copyEventsBetweenDates(
      String startDate, String endDate, String targetCalendarName, String targetStartDate
  ) {
    TimezoneAwareCalendarModel targetCalendar = getCalendar(targetCalendarName);
    LocalDate start = parseDate(startDate);
    long daysDifference = calculateDaysDifference(start, parseDate(targetStartDate));
    for (Event event : getEventsBetweenDates(start, parseDate(endDate))) {
      copyEventWithOffsetAndTimezone(event, targetCalendar, daysDifference);
    }
  }

  @Override
  public void createEvent(Event event) {
    checkIfCalendarSelected();
    currentCalendar.createEvent(event);
  }

  @Override
  public void createEvent(Event event, String repeatsOn, String occurrence, String until) {
    checkIfCalendarSelected();
    currentCalendar.createEvent(event, repeatsOn, occurrence, until);
  }

  @Override
  public String printEvents(String startDateTime, String endDateTime) {
    checkIfCalendarSelected();
    return currentCalendar.printEvents(startDateTime, endDateTime);
  }

  @Override
  public String printEvents(String date) {
    checkIfCalendarSelected();
    return currentCalendar.printEvents(date);
  }

  @Override
  public String getUserStatus(String dateTime) {
    checkIfCalendarSelected();
    return currentCalendar.getUserStatus(dateTime);
  }

  @Override
  public void editSingleEvent(
      String subject, String startDateTime, String endDateTime, Map<String, String> propertyValueMap
  ) {
    checkIfCalendarSelected();
    currentCalendar.editSingleEvent(subject, startDateTime, endDateTime, propertyValueMap);
  }

  @Override
  public void editFutureEvents(
      String subject, String startDateTime, Map<String, String> propertyValueMap
  ) {
    checkIfCalendarSelected();
    currentCalendar.editFutureEvents(subject, startDateTime, propertyValueMap);
  }

  @Override
  public void editSeriesEvents(
      String subject, String startDateTime, Map<String, String> propertyValueMap
  ) {
    checkIfCalendarSelected();
    currentCalendar.editSeriesEvents(subject, startDateTime, propertyValueMap);
  }

  @Override
  public ZoneId getCurrentCalendarTimezone() {
    checkIfCalendarSelected();
    return currentCalendar.getTimezone();
  }

  @Override
  public Set<Event> getEvents() {
    checkIfCalendarSelected();
    return currentCalendar.getEvents();
  }

  private TimezoneAwareCalendarModel getCalendar(String name) {
    TimezoneAwareCalendarModel calendar = calendars.get(name);
    if (calendar == null) {
      throw new IllegalArgumentException("Calendar not found: " + name);
    }
    return calendar;
  }

  private void renameCalendar(String oldName, String newName, TimezoneAwareCalendarModel calendar) {
    if (calendars.containsKey(newName)) {
      throw new IllegalArgumentException("Calendar already exists: " + newName);
    }
    calendars.remove(oldName);
    calendar.setName(newName);
    calendars.put(newName, calendar);
  }

  private LocalDateTime parseDateTime(String dateTime) {
    return LocalDateTime.parse(dateTime, DATE_TIME_FORMATTER);
  }

  private LocalDate parseDate(String date) {
    return LocalDate.parse(date, DATE_FORMATTER);
  }

  private List<Event> findEventBySubjectAndTime(String subject, LocalDateTime dateTime) {
    checkIfCalendarSelected();
    return currentCalendar.getEvents()
        .stream()
        .filter(e -> e.getSubject().equals(subject) && e.getStartDateTime().equals(dateTime))
        .collect(Collectors.toList());
  }

  private Duration getEventDuration(Event event) {
    return Duration.between(event.getStartDateTime(), event.getEndDateTime());
  }

  private List<Event> getEventsOnDate(LocalDate date) {
    checkIfCalendarSelected();
    return currentCalendar.getEvents()
        .stream()
        .filter(e -> e.getStartDateTime().toLocalDate().equals(date))
        .collect(Collectors.toList());
  }

  private List<Event> getEventsBetweenDates(LocalDate start, LocalDate end) {
    checkIfCalendarSelected();
    return currentCalendar.getEvents()
        .stream()
        .filter(e -> isEventInDateRange(e, start, end))
        .sorted(Comparator.comparing(Event::getStartDateTime))
        .collect(Collectors.toList());
  }

  private boolean isEventInDateRange(Event event, LocalDate start, LocalDate end) {
    LocalDate eventDate = event.getStartDateTime().toLocalDate();
    return !eventDate.isBefore(start) && !eventDate.isAfter(end);
  }

  private long calculateDaysDifference(LocalDate start, LocalDate targetStart) {
    return Duration.between(start.atStartOfDay(), targetStart.atStartOfDay()).toDays();
  }

  private ZonedDateTime toZonedDateTime(
      LocalDateTime dateTime, TimezoneAwareCalendarModel calendar
  ) {
    return ZonedDateTime.of(dateTime, calendar.getTimezone());
  }

  private LocalDateTime convertDateTimeWithOffset(
      LocalDateTime sourceDateTime, TimezoneAwareCalendarModel targetCalendar, long dayOffset
  ) {
    return toZonedDateTime(sourceDateTime, currentCalendar)
        .withZoneSameInstant(targetCalendar.getTimezone())
        .plusDays(dayOffset)
        .toLocalDateTime();
  }

  private void copyEventWithTimezoneConversion(
      Event event, TimezoneAwareCalendarModel targetCalendar, LocalDate targetDate
  ) {
    ZonedDateTime convertedTime = toZonedDateTime(event.getStartDateTime(), currentCalendar)
        .withZoneSameInstant(targetCalendar.getTimezone());
    LocalDateTime newStart = LocalDateTime.of(targetDate, convertedTime.toLocalTime());
    Duration duration = getEventDuration(event);
    LocalDateTime newEnd = newStart.plus(duration);
    createCopiedEvent(event, targetCalendar, newStart, newEnd);
  }

  private void copyEventWithOffsetAndTimezone(
      Event event, TimezoneAwareCalendarModel targetCalendar, long dayOffset
  ) {
    LocalDateTime newStart = convertDateTimeWithOffset(
        event.getStartDateTime(), targetCalendar, dayOffset
    );
    LocalDateTime newEnd = convertDateTimeWithOffset(
        event.getEndDateTime(), targetCalendar, dayOffset
    );
    createCopiedEvent(event, targetCalendar, newStart, newEnd);
  }

  private void createCopiedEvent(
      Event sourceEvent, TimezoneAwareCalendarModel targetCalendar,
      LocalDateTime newStart, LocalDateTime newEnd
  ) {
    Event copiedEvent = buildEventCopy(sourceEvent, newStart, newEnd);
    targetCalendar.createEvent(copiedEvent);
  }

  private Event buildEventCopy(Event sourceEvent, LocalDateTime newStart, LocalDateTime newEnd) {
    return new Event.EventBuilder(
        sourceEvent.getSubject(),
        newStart.format(DATE_TIME_FORMATTER),
        newEnd.format(DATE_TIME_FORMATTER)
    ).description(sourceEvent.getDescription())
        .location(sourceEvent.getLocation())
        .status(sourceEvent.getStatus())
        .build();
  }

  private void checkIfCalendarSelected() {
    if (currentCalendar == null) {
      throw new IllegalArgumentException("No calendar selected!");
    }
  }

}