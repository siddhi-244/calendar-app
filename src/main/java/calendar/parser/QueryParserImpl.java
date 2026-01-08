package calendar.parser;

import static calendar.parser.querystates.CommonState.START;

import calendar.parser.querystates.QueryState;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Implements robust {@link QueryParser} to provide a parser for calendar queries. It supports
 * create, edit, print, show, exit etc queries.
 */
public class QueryParserImpl implements QueryParser {

  private Stream<String> tokenize(String query) {
    return Pattern.compile("(?<!\\\\)\"|[^\"\\s]+")
        .matcher(query)
        .results()
        .map(MatchResult::group);
  }

  @Override
  public ParserContext execute(String query) throws IncorrectQueryException {
    ParserContext context = new ParserContext();
    QueryState queryState = tokenize(query).reduce(
        START,
        (QueryState state, String token) -> state.updateContextAndGetNextState(token, context),
        (s1, s2) -> s2
    );
    if (!queryState.canEndQuery(context.getQueryType())) {
      throw new IncorrectQueryException(context);
    }
    return context;
  }

}
