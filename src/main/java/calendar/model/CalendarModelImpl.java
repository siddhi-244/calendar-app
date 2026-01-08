package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * This class implements {@code CalendarModel} interface and consists of
 * implementations for all the operations provided by a Single Calendar.
 */
public class CalendarModelImpl implements CalendarModel {

  protected final Set<Event> calendarEvents;
  protected final Map<String, List<Event>> eventSeries;

  protected static final DateTimeFormatter DATE_FORMATTER_HYPHEN
      = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  protected static final DateTimeFormatter TIME_FORMATTER_HYPHEN =
      DateTimeFormatter.ofPattern("HH::mm");
  protected static final DateTimeFormatter DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm");
  protected final Map<Character, DayOfWeek> dayMap = Map.of(
      'M', DayOfWeek.MONDAY,
      'T', DayOfWeek.TUESDAY,
      'W', DayOfWeek.WEDNESDAY,
      'R', DayOfWeek.THURSDAY,
      'F', DayOfWeek.FRIDAY,
      'S', DayOfWeek.SATURDAY,
      'U', DayOfWeek.SUNDAY
  );

  /**
   * Initializes a calendar model.
   */
  public CalendarModelImpl() {
    this.calendarEvents = new HashSet<>();
    this.eventSeries = new HashMap<>();
  }

  @Override
  public void createEvent(Event event) {
    if (event == null) {
      throw new IllegalArgumentException("Event cant be null");
    }
    if (calendarEvents.contains(event)) {
      throw new IllegalArgumentException(
          "Event with the same subject, start date/time, and end date/time already exists"
      );
    }
    calendarEvents.add(event);
  }

  @Override
  public void createEvent(Event event, String repeatsOn, String occurrence, String until) {
    if (event == null) {
      throw new IllegalArgumentException("Event cannot be null");
    }
    if ((occurrence == null && until == null) || (occurrence != null && until != null)) {
      throw new IllegalArgumentException(
          "Must specify either number of occurrences OR end date, not both"
      );
    }
    if (!event.getStartDateTime().toLocalDate().equals(event.getEndDateTime().toLocalDate())) {
      throw new IllegalArgumentException("Events must start and end on the same day");
    }
    if (occurrence != null && Integer.parseInt(occurrence) <= 0) {
      throw new IllegalArgumentException("Occurrence cannot be negative");
    }
    String seriesId = UUID.randomUUID().toString();
    List<Event> seriesEvents = generateSeriesEvents(event, repeatsOn, occurrence, until);
    if (!seriesEvents.isEmpty()) {
      eventSeries.put(seriesId, seriesEvents);
    }
  }

  private String findSeriesId(Event event) {
    return eventSeries.entrySet()
        .stream()
        .filter(entry -> entry.getValue().contains(event))
        .map(Map.Entry::getKey)
        .findFirst()
        .orElse(null);
  }

  private void removeFromSeries(Event event) {
    String seriesId = findSeriesId(event);
    if (seriesId != null) {
      List<Event> series = eventSeries.get(seriesId);
      series.remove(event);
      if (series.isEmpty()) {
        eventSeries.remove(seriesId);
      }
    }
  }

  private Event applyEdit(Event originalEvent, Map<String, String> propertyValueMap) {
    Map<String, String> fields = new HashMap<>(8);
    fields.put("subject", originalEvent.getSubject());
    fields.put("start", originalEvent.getStartDateTime().format(DATE_TIME_FORMATTER));
    fields.put("end", originalEvent.getEndDateTime().format(DATE_TIME_FORMATTER));
    fields.put("description", originalEvent.getDescription());
    fields.put("location", originalEvent.getLocation());
    fields.put("status", originalEvent.getStatus());

    for (Map.Entry<String, String> entry : propertyValueMap.entrySet()) {
      String key = entry.getKey().toLowerCase();
      String value = entry.getValue();

      if (!fields.containsKey(key)) {
        throw new IllegalArgumentException("Invalid property: " + entry.getKey());
      }

      if ((key.equals("start") || key.equals("end")) && !value.contains("T")) {
        LocalDateTime originalDateTime = key.equals("start")
            ? originalEvent.getStartDateTime()
            : originalEvent.getEndDateTime();
        String dateStr = originalDateTime.toLocalDate().format(DATE_FORMATTER_HYPHEN);
        value = dateStr + "T" + value;
      }

      fields.put(key, value);
    }

    Event newEvent =
        new Event.EventBuilder(fields.get("subject"), fields.get("start"), fields.get("end"))
            .description(fields.get("description"))
            .location(fields.get("location"))
            .status(fields.get("status"))
            .build();
    if (isEventDuplicate(newEvent, originalEvent)) {
      throw new IllegalArgumentException("Edit would create duplicate event");
    }
    return newEvent;
  }

  private boolean isEventDuplicate(Event editedEvent, Event originalEvent) {
    return calendarEvents.stream()
        .anyMatch(event -> event != originalEvent && event.equals(editedEvent));
  }

  private Map<Boolean, List<Event>> partitionEventsByStartTime(
      List<Event> events, LocalDateTime startDateTime
  ) {
    return events.stream()
        .collect(Collectors.partitioningBy(
            event -> !event.getStartDateTime().isBefore(startDateTime)
        ));
  }

  private void updateSeriesMappings(
      String oldSeriesId, List<Event> eventsToKeep, String newSeriesId,
      List<Event> editedEvents, boolean isEditingStartTime
  ) {
    if (isEditingStartTime) {
      if (eventsToKeep.isEmpty()) {
        eventSeries.remove(oldSeriesId);
      } else {
        eventSeries.put(oldSeriesId, eventsToKeep);
      }
      if (!editedEvents.isEmpty()) {
        eventSeries.put(newSeriesId, editedEvents);
      }
    } else {
      List<Event> allEvents = new ArrayList<>(eventsToKeep);
      allEvents.addAll(editedEvents);
      if (allEvents.isEmpty()) {
        eventSeries.remove(oldSeriesId);
      } else {
        eventSeries.put(oldSeriesId, allEvents);
      }
    }
  }

  private void editFutureEventsHelper(
      String seriesId, LocalDateTime startDateTime, Map<String, String> propertyValueMap
  ) {
    List<Event> series = new ArrayList<>(eventSeries.get(seriesId));
    Map<Boolean, List<Event>> partitioned = partitionEventsByStartTime(series, startDateTime);
    List<Event> eventsToEdit = partitioned.get(true);
    List<Event> eventsToKeep = partitioned.get(false);
    boolean isEditingStartTime = propertyValueMap.keySet().stream()
        .anyMatch(key -> key.equalsIgnoreCase("start"));
    String newSeriesId = isEditingStartTime ? UUID.randomUUID().toString() : seriesId;
    List<Event> editedEvents = eventsToEdit.stream()
        .map(event -> applyEdit(event, propertyValueMap))
        .collect(Collectors.toList());
    eventsToEdit.forEach(calendarEvents::remove);
    calendarEvents.addAll(editedEvents);
    updateSeriesMappings(seriesId, eventsToKeep, newSeriesId, editedEvents, isEditingStartTime);
  }

  private void editAllInSeries(String seriesId, Map<String, String> propertyValueMap) {
    List<Event> series = new ArrayList<>(eventSeries.get(seriesId));

    boolean isEditingStartTime =
        propertyValueMap.keySet().stream().anyMatch(key -> key.equalsIgnoreCase("start"));
    String newSeriesId = isEditingStartTime ? UUID.randomUUID().toString() : seriesId;
    List<Event> updatedSeriesEvents = new ArrayList<>();

    for (Event event : series) {
      Event editedEvent = applyEdit(event, propertyValueMap);
      calendarEvents.remove(event);
      calendarEvents.add(editedEvent);
      updatedSeriesEvents.add(editedEvent);
    }
    eventSeries.put(newSeriesId, updatedSeriesEvents);
    if (isEditingStartTime) {
      eventSeries.remove(seriesId);
    }
  }

  private void handleSingleEventEdit(Event existingEvent, Map<String, String> propertyValueMap) {
    editEvent(existingEvent, propertyValueMap);
  }

  private void handleFutureEventsEdit(
      Event existingEvent, String seriesId, Map<String, String> propertyValueMap
  ) {
    if (seriesId == null) {
      editEvent(existingEvent, propertyValueMap);
    } else {
      editFutureEventsHelper(seriesId, existingEvent.getStartDateTime(), propertyValueMap);
    }
  }

  private void handleSeriesEdit(
      Event existingEvent, String seriesId, Map<String, String> propertyValueMap
  ) {
    if (seriesId == null) {
      editEvent(existingEvent, propertyValueMap);
    } else {
      editAllInSeries(seriesId, propertyValueMap);
    }
  }

  private List<DayOfWeek> parseWeekDays(String repeatsOn) {
    if (repeatsOn == null || repeatsOn.isEmpty()) {
      throw new IllegalArgumentException("Repeat days cannot be empty");
    }
    return repeatsOn.toUpperCase().chars()
        .mapToObj(c -> (char) c)
        .map(ch -> Optional.ofNullable(dayMap.get(ch))
            .orElseThrow(() -> new IllegalArgumentException("Invalid day letter: " + ch)))
        .collect(Collectors.toList());
  }

  private boolean shouldGenerateEvents(
      int count, Integer occurrence, LocalDate current, LocalDate until
  ) {
    if (occurrence != null && count >= occurrence) {
      return false;
    }
    return until == null || !current.isAfter(until);
  }

  private Event createEventObjectForDate(Event event, LocalDate current) {
    String startDateTimeStr = current.format(DATE_FORMATTER_HYPHEN)
        + "T" + event.getStartDateTime().format(TIME_FORMATTER_HYPHEN);
    String endDateTimeStr = current.format(DATE_FORMATTER_HYPHEN)
        + "T" + event.getEndDateTime().format(TIME_FORMATTER_HYPHEN);
    return new Event.EventBuilder(event.getSubject(), startDateTimeStr, endDateTimeStr)
        .description(event.getDescription())
        .location(event.getLocation())
        .status(event.getStatus())
        .build();
  }

  private List<Event> generateSeriesEvents(
      Event event, String repeatsOn, String occurrence, String until
  ) {
    List<Event> seriesEvents = new ArrayList<>();
    List<DayOfWeek> repeatDays = parseWeekDays(repeatsOn);
    LocalDate current = event.getStartDateTime().toLocalDate();
    int count = 0;
    Integer occurs = null;
    LocalDate untilDate = null;
    if (occurrence != null) {
      occurs = Integer.parseInt(occurrence);
    }
    if (until != null) {
      try {
        untilDate = LocalDate.parse(until, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
      } catch (DateTimeParseException e) {
        throw new IllegalArgumentException("Invalid date/time format. Expected format: yyyy-MM-dd");
      }
    }
    while (shouldGenerateEvents(count, occurs, current, untilDate)) {
      if (repeatDays.contains(current.getDayOfWeek())) {
        Event newEvent = createEventObjectForDate(event, current);
        createEvent(newEvent);
        seriesEvents.add(newEvent);
        count++;
      }
      current = current.plusDays(1);
    }
    return seriesEvents;
  }

  private String formatEvents(List<Event> events) {
    return events.stream().map(Event::toString).collect(Collectors.joining());
  }

  @Override
  public String printEvents(String startDateTimeString, String endDateTimeString) {
    LocalDateTime startDateTime = LocalDateTime.parse(startDateTimeString, DATE_TIME_FORMATTER);
    LocalDateTime endDateTime = LocalDateTime.parse(endDateTimeString, DATE_TIME_FORMATTER);

    List<Event> eventsInRange = calendarEvents.stream()
        .filter(event ->
            !event.getStartDateTime().isAfter(endDateTime)
                && !event.getEndDateTime().isBefore(startDateTime)
        )
        .sorted(Comparator.comparing(Event::getStartDateTime))
        .collect(Collectors.toList());

    return eventsInRange.isEmpty()
        ? "No events found in the specified range" : formatEvents(eventsInRange);
  }

  @Override
  public String printEvents(String dateString) {
    LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    List<Event> eventsOnDate = calendarEvents.stream()
        .filter(event ->
            !date.isBefore(event.getStartDateTime().toLocalDate())
                && !date.isAfter(event.getEndDateTime().toLocalDate())
        )
        .sorted(Comparator.comparing(Event::getStartDateTime))
        .collect(Collectors.toList());
    return eventsOnDate.isEmpty()
        ? "No events found on " + dateString + System.lineSeparator() : formatEvents(eventsOnDate);
  }

  @Override
  public String getUserStatus(String dateTimeString) throws IllegalArgumentException {
    LocalDateTime parsedDateTime = parse(dateTimeString);
    return calendarEvents.stream()
        .anyMatch(calendarEvent ->
            !parsedDateTime.isBefore(calendarEvent.getStartDateTime())
                && !parsedDateTime.isAfter(calendarEvent.getEndDateTime())
        ) ? "busy" : "available";
  }

  private void editEvent(Event event, Map<String, String> propertyValueMap) {
    Event editedEvent = applyEdit(event, propertyValueMap);
    if (propertyValueMap.keySet().stream().anyMatch(key -> key.equalsIgnoreCase("start"))) {
      removeFromSeries(event);
    }
    calendarEvents.remove(event);
    calendarEvents.add(editedEvent);
  }

  @Override
  public void editSingleEvent(
      String subject, String startDateTime, String endDateTime, Map<String, String> propertyValueMap
  ) {
    LocalDateTime parsedStartDateTime;
    LocalDateTime parsedEndDateTime;
    try {
      parsedStartDateTime = LocalDateTime.parse(startDateTime, DATE_TIME_FORMATTER);
      parsedEndDateTime = LocalDateTime.parse(endDateTime, DATE_TIME_FORMATTER);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date/time format");
    }
    Event existingEvent = findEventBySubjectAndStartEnd(
        subject, parsedStartDateTime, parsedEndDateTime
    );
    if (existingEvent == null) {
      throw new IllegalArgumentException("Event not found");
    }
    handleSingleEventEdit(existingEvent, propertyValueMap);
  }

  @Override
  public void editFutureEvents(
      String subject, String startDateTime, Map<String, String> propertyValueMap
  ) {
    List<Event> existingEventList = findEventBySubjectAndStart(subject, parse(startDateTime));
    if (existingEventList.isEmpty()) {
      throw new IllegalArgumentException("Event not found");
    }
    Event existingEvent = existingEventList.get(0);
    String seriesId = findSeriesId(existingEvent);
    handleFutureEventsEdit(existingEvent, seriesId, propertyValueMap);
  }

  @Override
  public void editSeriesEvents(
      String subject, String startDateTime, Map<String, String> propertyValueMap
  ) {
    List<Event> existingEventList = findEventBySubjectAndStart(subject, parse(startDateTime));
    if (existingEventList.isEmpty()) {
      throw new IllegalArgumentException("Event not found");
    }
    Event existingEvent = existingEventList.get(0);
    String seriesId = findSeriesId(existingEvent);
    handleSeriesEdit(existingEvent, seriesId, propertyValueMap);
  }

  private LocalDateTime parse(String dateTime) {
    try {
      return LocalDateTime.parse(dateTime, DATE_TIME_FORMATTER);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date/time format");
    }
  }

  private List<Event> findEventBySubjectAndStart(String subject, LocalDateTime startDateTime) {
    return calendarEvents.stream()
        .filter(event ->
            event.getSubject().equals(subject) && event.getStartDateTime().equals(startDateTime)
        )
        .collect(Collectors.toList());
  }

  private Event findEventBySubjectAndStartEnd(
      String subject, LocalDateTime startDateTime, LocalDateTime endDateTime
  ) {
    return calendarEvents.stream()
        .filter(event ->
            event.getSubject().equals(subject)
                && event.getStartDateTime().equals(startDateTime)
                && event.getEndDateTime().equals(endDateTime)
        )
        .findFirst()
        .orElse(null);
  }
}
