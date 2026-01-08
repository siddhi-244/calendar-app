package calendar.parser;

/**
 * Represents an exception occurred while parsing a calendar query.
 */
public class IncorrectQueryException extends RuntimeException {

  /**
   * Initializes this exception by forming appropriate error message from the
   * query parser context. This constructor takes the data it needs from context
   * {@code context} and calls {@link Exception#Exception(String)} constructor
   * with this message. It is assumed that the last parsed token and last parsed
   * state is populated properly in the context.
   *
   * @param context the parser context at the time of parsing error
   */
  public IncorrectQueryException(ParserContext context) {
    super(String.format(
        "Error at token %s while parsing query: %s",
        context.getLastParsedToken(),
        context.getLastParsedQueryState().getErrorMessage(context)
    ));
  }

}
