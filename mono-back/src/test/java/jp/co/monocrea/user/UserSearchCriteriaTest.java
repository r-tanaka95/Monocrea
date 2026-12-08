package jp.co.monocrea.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Plain unit tests (no Quarkus) for the json-server query translation. */
class UserSearchCriteriaTest {

  private static List<String> columns(Sort sort) {
    return sort.getColumns().stream().map(c -> (c.getDirection() == Sort.Direction.Descending ? "-" : "") + c.getName()).toList();
  }

  @Test
  void sortDefaultsToId() {
    assertEquals(List.of("id"), columns(UserSearchCriteria.parseSort(null)));
    assertEquals(List.of("id"), columns(UserSearchCriteria.parseSort("unknown")));
  }

  @Test
  void sortKeepsOrderAndDirectionAndAddsIdAsTieBreaker() {
    assertEquals(List.of("-name", "email", "id"), columns(UserSearchCriteria.parseSort("-name, email")));
    assertEquals(List.of("-id", "name"), columns(UserSearchCriteria.parseSort("-id,name")));
  }

  @Test
  void buildsParameterizedConditions() {
    var query = new MultivaluedHashMap<String, String>();
    query.add("name:contains", "50%_off");
    query.add("id:gte", "10");
    query.add("unknown", "ignored");
    query.add("_page", "2");

    UserSearchCriteria criteria = UserSearchCriteria.from(query);

    assertEquals(2, criteria.params().size());
    assertEquals(true, criteria.params().containsValue("%50\\%\\_off%"));
    assertEquals(true, criteria.params().containsValue(10L));
  }

  @Test
  void noConditionsMatchesEverything() {
    assertEquals("1 = 1", UserSearchCriteria.from(new MultivaluedHashMap<>()).where());
  }
}
