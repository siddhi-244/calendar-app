package calendar.parser;

/**
 * Represents a parser which parses user queries. This parser will parse the provided
 * query given to it in {@link #execute} method and return the context finalised after
 * fully parsing the query.
 *
 * @see ParserContext
 */
public interface QueryParser {

  /**
   * Parses the query {@code query} and returns the context after completely parsing it.
   * If some wrong or unsupported query is provided or any error occurs while parsing the
   * query, an {@link IncorrectQueryException} will be raised.
   *
   * @param query the query to parse and execute
   * @return the context after parsing the query
   * @throws IncorrectQueryException if query is not supported or error occurred while parsing
   */
  ParserContext execute(String query) throws IncorrectQueryException;

}
