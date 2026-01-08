package calendar.parser.querystates;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;

/**
 * Represents a state at a specific token while parsing query. This state can accept another
 * token and go to next state. A graph of such states can be formed so that a finite
 * automata for a simple query language can be formed.
 */
public interface QueryState {

  /**
   * Represents an error state. Any implementation of this interface can return
   * this error state when unexpected token if provided in {@link #acceptToken}
   * method.
   */
  QueryState ERROR = new QueryState() {

    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return this;
    }

    @Override
    public QueryState updateContextAndGetNextState(String token, ParserContext context) {
      return this;
    }

    @Override
    public boolean canEndQuery(QueryType queryType) {
      return false;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "error while parsing the provided query";
    }

  };

  /**
   * Accepts the token {@code token} and determines the next token. It optionally
   * uses / updates the parser context to query / populate necessary data in the
   * context. After accepting the token, it determines the next state to which
   * parser should go.
   *
   * @param token   the string token to accept by this state
   * @param context parser context to interact while accepting this token
   * @return the resulting state where parser should go after accepting this token
   */
  QueryState acceptToken(String token, ParserContext context);

  /**
   * Returns whether this state can be a terminal state (state indicating a complete
   * query which does not require any further token for a specific query type).
   *
   * @param queryType the type of query for which to check if this state is terminal state
   * @return true if state can be terminal, false otherwise
   */
  boolean canEndQuery(QueryType queryType);

  /**
   * Returns an error message if for some reason this state returns {@link #ERROR} state
   * in {@link #acceptToken} method. This method assumes that the last parsed token is
   * populated in the context.
   *
   * @param context the parser context which is populated until now
   * @return error message indicating the expected token and received token
   */
  String getErrorMessage(ParserContext context);

  /**
   * Updates the context for this token and state and calls {@link #acceptToken} method
   * to determine the next state. This method populates the last parsed token and last
   * parsed state in the context.
   *
   * @param token   the next string token in query
   * @param context the parser context to update
   * @return the next token returned by {@link #acceptToken}
   */
  default QueryState updateContextAndGetNextState(String token, ParserContext context) {
    context.setLastParsedQueryState(this);
    context.setLastParsedToken(token);
    return acceptToken(token, context);
  }

  /**
   * Expects {@code token} to be equal to {@code expected} and returns the
   * {@code stateIfTrue} if equal. If not equal, returns {@link #ERROR} state.
   *
   * @param token       the token to check
   * @param expected    the expected value of the token
   * @param stateIfTrue the state to return if token is equal to expected
   * @return specified state if token is equal to expected, {@link #ERROR} otherwise
   */
  default QueryState expect(String token, String expected, QueryState stateIfTrue) {
    return expect(token, expected, stateIfTrue, ERROR);
  }

  /**
   * Expects {@code token} to be equal to {@code expected} and returns the
   * {@code stateIfTrue} if equal. If not equal, returns {@code stateIfFalse} state.
   *
   * @param token        the token to check
   * @param expected     the expected value of the token
   * @param stateIfTrue  the state to return if token is equal to expected
   * @param stateIfFalse the state to return if token is not equal to expected
   * @return the correct state after checking the equality
   */
  default QueryState expect(
      String token, String expected, QueryState stateIfTrue, QueryState stateIfFalse
  ) {
    return expect(token.equalsIgnoreCase(expected), stateIfTrue, stateIfFalse);
  }

  /**
   * Checks the proposition to be true and returns {@code stateIfTrue} if it is true.
   * If not true, then returns {@link #ERROR} state.
   *
   * @param proposition the proposition to check
   * @param stateIfTrue the state if proposition is true
   * @return specified state if proposition is true, {@link #ERROR} otherwise
   */
  default QueryState expect(boolean proposition, QueryState stateIfTrue) {
    return expect(proposition, stateIfTrue, ERROR);
  }

  /**
   * Checks the proposition to be true and returns {@code stateIfTrue} if it is true.
   * If not true, then returns {@code stateIfFalse}.
   *
   * @param proposition  the proposition to check
   * @param stateIfTrue  the state if proposition is true
   * @param stateIfFalse the state if proposition is false
   * @return the correct state after checking the proposition
   */
  default QueryState expect(boolean proposition, QueryState stateIfTrue, QueryState stateIfFalse) {
    return proposition ? stateIfTrue : stateIfFalse;
  }

  /**
   * Checks if the token is in correct date-time format i.e. yyyy-mm-ddThh::mm
   *
   * @param token the token to check
   * @return true if token follows the date-time format, false otherwise
   */
  default boolean isDateTime(String token) {
    return token.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}::\\d{2}");
  }

  /**
   * Checks if the token is in correct date format i.e. yyyy-mm-dd
   *
   * @param token the token to check
   * @return true if token follows the date format, false otherwise
   */
  default boolean isDate(String token) {
    return token.matches("\\d{4}-\\d{2}-\\d{2}");
  }

  /**
   * Checks if the token represents expected weekdays string i.e. string
   * of characters M, T, W, R, F, S, U.
   *
   * @param token the token to check
   * @return true if token represents correct weekdays string, false otherwise
   */
  default boolean isWeekday(String token) {
    return token.matches("[MTWRFSU]{1,7}");
  }

  /**
   * Checks if the token is string number i.e. contains only numeric characters (digits).
   *
   * @param token the token to check
   * @return true if token represents a number, false otherwise
   */
  default boolean isNumber(String token) {
    return token.matches("\\d+");
  }

  /**
   * Checks if token is a valid csv or ical filename.
   *
   * @param token the token to check
   * @return true if token is valid csv filename, false otherwise
   */
  default boolean isValidFilename(String token) {
    return token.endsWith(".csv") || token.endsWith(".ical") || token.endsWith(".ics");
  }

}
