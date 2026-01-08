package calendar.parser;

import calendar.parser.querystates.QueryState;
import java.util.EnumMap;
import java.util.Map;

/**
 * This class represents a complete context for a single calendar query.
 */
public class ParserContext {

  /**
   * An enum which represents all the parameters supported by this context. Any parameter
   * which is not supported by this context will not be able to be set as a context
   * param. This is to ensure that no state stores anything other than necessary in the
   * parameters map.
   */
  public enum SupportedParams {
    WEEKDAYS, N_REPEATS, UNTIL, COPY_EVENT_TYPE, EDIT_EVENT_TYPE, EDIT_PROPERTY_KEY,
    EDIT_PROPERTY_VALUE, SUBJECT, FROM, ON, TO, COPY_TO, FILENAME, CALENDAR_NAME, TIMEZONE
  }

  private QueryType queryType;
  private final Map<SupportedParams, String> contextParams;
  private QueryState lastParsedQueryState;
  private String lastParsedToken;
  private StringBuilder propertyBuilder;

  /**
   * Initializes this context as empty context for now. The parser needs to populate
   * it as it keeps parsing the tokens in query.
   */
  public ParserContext() {
    contextParams = new EnumMap<>(SupportedParams.class);
  }

  /**
   * Gets the type of query that is parsed.
   *
   * @return the type of parsed query
   * @see QueryType
   */
  public QueryType getQueryType() {
    return queryType;
  }

  /**
   * Sets the type of query that is being parsed. This method is recommended to get called
   * as soon as possible after knowing the type of query which at most times will be
   * the first token in the query.
   *
   * @param queryType the type of query
   * @see QueryType
   */
  public void setQueryType(QueryType queryType) {
    this.queryType = queryType;
  }

  /**
   * Gets a certain context parameter which was previously set while parsing the query
   * until now.
   *
   * @param key the key associated with the string value to be returned
   * @return the string value to which specified key is mapped
   */
  public String getContextParam(SupportedParams key) {
    return contextParams.get(key);
  }

  /**
   * Sets a certain context parameter in this context with the provided string value.
   *
   * @param key   the key associated with the string value
   * @param value the value to be associated with the key
   */
  public void setContextParam(SupportedParams key, String value) {
    contextParams.put(key, value);
  }

  /**
   * Gets the last successfully parsed token which did not create parsing error.
   *
   * @return last parsed token which is set in this context
   */
  public String getLastParsedToken() {
    return lastParsedToken;
  }

  /**
   * Sets the provided token as the last parsed token in this context. It is expected
   * that at each token, if the token is correct, the parser should call this method to
   * store the last parsed token.
   *
   * @param lastParsedToken the token to store as last parsed
   */
  public void setLastParsedToken(String lastParsedToken) {
    this.lastParsedToken = lastParsedToken;
  }

  /**
   * Gets the last parsed non-error state while parsing the query.
   *
   * @return the non-error query state which is stored in this context
   */
  public QueryState getLastParsedQueryState() {
    return lastParsedQueryState;
  }

  /**
   * Sets the provided state as last parsed state in this context. It is expected that at
   * each state which is not {@link QueryState#ERROR}, the parser should call this method
   * to store the state.
   *
   * @param lastParsedQueryState the state to store as last parsed
   */
  public void setLastParsedQueryState(QueryState lastParsedQueryState) {
    this.lastParsedQueryState = lastParsedQueryState;
  }

  /**
   * Initializes a string builder to start building subject/description for event. This
   * method can be used if some property in a query is split into multiple tokens as
   * subject can be multi-word. For appending subsequent words, {@link #appendPropertyWord}
   * method should be used.
   *
   * @param firstWord the first word of the subject
   */
  public void initialisePropertyBuilder(String firstWord) {
    propertyBuilder = new StringBuilder();
    propertyBuilder.append(firstWord);
  }

  /**
   * Appends the property word {@code word} to the string builder to build subject.
   *
   * @param word the word to append to subject
   */
  public void appendPropertyWord(String word) {
    propertyBuilder.append(" ").append(word);
  }

  /**
   * Finalizes the property and stores the resulting multi-word token into the context
   * parameters. The key which is used while storing the subject context parameters is
   * taken from the provided parameter {@code targetKey}.
   *
   * @param targetKey the key to use when storing the formed subject
   */
  public void finaliseProperty(SupportedParams targetKey) {
    setContextParam(targetKey, propertyBuilder.toString());
  }

  /**
   * Checks whether subject key is already set in the context parameters or not.
   *
   * @return true if subject is set, false otherwise
   */
  public boolean isSubjectSet() {
    return getContextParam(SupportedParams.SUBJECT) != null;
  }

}
