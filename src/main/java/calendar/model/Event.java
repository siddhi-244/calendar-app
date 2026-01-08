package calendar.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * This class represents a calendar event and all the operations on an event.
 */
public class Event {

  private final String subject;
  private final LocalDateTime startDateTime;
  private final LocalDateTime endDateTime;
  private final String description;
  private final String location;
  private final String status;

  /**
   * Builder class for constructing instances of {@code Event}. It allows
   * customizing properties of events.
   */
  public static class EventBuilder {
    final String subject;
    final String startDateTime;
    final String endDateTime;
    String description;
    String location;
    String status;
    LocalDateTime parsedStartDateTime;
    LocalDateTime parsedEndDateTime;

    /**
     * Constructs a new Builder instance for configuring and creating {@link Event} objects
     * with a startDate.
     *
     * @param subject   subject of the event
     * @param startDate start date of the event
     */
    public EventBuilder(String subject, String startDate) {
      if (subject == null || subject.trim().isEmpty()) {
        throw new IllegalArgumentException("Subject is required and cannot be empty");
      }
      if (startDate == null || startDate.trim().isEmpty()) {
        throw new IllegalArgumentException("Start date is required and cannot be empty");
      }
      this.subject = subject;
      LocalDate date = parseDateString(startDate);
      this.startDateTime
          = date.atTime(8, 0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm"));
      this.endDateTime
          = date.atTime(17, 0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm"));
    }

    /**
     * Constructs a new Builder instance for configuring and creating {@link Event} objects
     * with startDateTime and endDateTime.
     *
     * @param subject       subject of the event
     * @param startDateTime start date and time of the event
     * @param endDateTime   end date and time of the event
     */
    public EventBuilder(String subject, String startDateTime, String endDateTime) {
      if (subject == null || subject.trim().isEmpty()) {
        throw new IllegalArgumentException("Subject is required and cannot be empty");
      }
      if (startDateTime == null || startDateTime.trim().isEmpty()) {
        throw new IllegalArgumentException("Start date/time is required and cannot be empty");
      }
      if (endDateTime == null || endDateTime.trim().isEmpty()) {
        throw new IllegalArgumentException("End date/time is required and cannot be empty");
      }
      this.subject = subject;
      this.startDateTime = startDateTime.trim();
      this.endDateTime = endDateTime.trim();
    }

    /**
     * Customizes the object with given description.
     *
     * @param description description of the event
     * @return {@code EventBuilder} object
     */
    public EventBuilder description(String description) {
      this.description = description;
      return this;
    }

    /**
     * Customizes the object with given location.
     *
     * @param location location of the event
     * @return {@code EventBuilder} object
     */
    public EventBuilder location(String location) {
      this.location = location;
      return this;
    }

    /**
     * Customizes the object with given status.
     *
     * @param status location of the event
     * @return {@code EventBuilder} object
     */
    public EventBuilder status(String status) {
      this.status = status;
      return this;
    }

    private LocalDate parseDateString(String dateString) {
      try {
        return LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
      } catch (DateTimeParseException e) {
        throw new IllegalArgumentException("Invalid Date string format");
      }
    }

    private LocalDateTime parseDateTimeString(String dateTimeString) {
      try {
        return LocalDateTime.parse(
            dateTimeString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH::mm")
        );
      } catch (DateTimeParseException e) {
        throw new IllegalArgumentException("Invalid DateTime string format");
      }
    }

    /**
     * Builds and returns the {@link Event} instance configured with the current builder values.
     *
     * @return {@code EventBuilder} object
     */
    public Event build() {
      this.parsedStartDateTime = parseDateTimeString(this.startDateTime);
      this.parsedEndDateTime = parseDateTimeString(this.endDateTime);
      if (this.parsedEndDateTime.isBefore(this.parsedStartDateTime)) {
        throw new IllegalArgumentException("End date/time cannot be before start date/time");
      }
      return new Event(this);
    }

  }

  /**
   * Initializes a calendar event.
   *
   * @param eventBuilder event builder object.
   */
  Event(EventBuilder eventBuilder) {
    this.subject = eventBuilder.subject;
    this.startDateTime = eventBuilder.parsedStartDateTime;
    this.endDateTime = eventBuilder.parsedEndDateTime;
    this.description = eventBuilder.description;
    this.location = eventBuilder.location;
    this.status = eventBuilder.status;
  }

  /**
   * Checks if an event is an all day event.
   *
   * @return a boolean indicating if the event is a all day event.
   */
  public boolean isAllDayEvent() {
    return (this.startDateTime.getHour() == 8 && this.startDateTime.getMinute() == 0
        && this.endDateTime.getHour() == 17 && this.endDateTime.getMinute() == 0
        && startDateTime.toLocalDate().equals(endDateTime.toLocalDate()));
  }

  public String getSubject() {
    return subject;
  }

  public LocalDateTime getStartDateTime() {
    return startDateTime;
  }

  public LocalDateTime getEndDateTime() {
    return endDateTime;
  }

  public String getDescription() {
    return description;
  }

  public String getLocation() {
    return location;
  }

  public String getStatus() {
    return status;
  }

  @Override
  public String toString() {
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");
    StringBuilder result = new StringBuilder();
    result.append("- ").append(subject)
        .append(" starting on ")
        .append(startDateTime.format(dateFormatter))
        .append(" at ")
        .append(startDateTime.format(timeFormatter))
        .append(", ending on ")
        .append(endDateTime.format(dateFormatter))
        .append(" at ")
        .append(endDateTime.format(timeFormatter));

    if (location != null && !location.isEmpty()) {
      result.append(" at ").append(location);
    }
    result.append(System.lineSeparator());
    return result.toString();
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Event event = (Event) obj;
    return subject.equals(event.getSubject())
        && startDateTime.equals(event.getStartDateTime())
        && endDateTime.equals(event.getEndDateTime());
  }

  @Override
  public int hashCode() {
    return Objects.hash(subject, startDateTime, endDateTime);
  }
}