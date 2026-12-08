package jp.co.monocrea.user;

import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class UserSearchCriteria {

  private static final Set<String> FIELDS = Set.of("id", "name", "email");
  private static final Set<String> RESERVED = Set.of("_sort", "_page", "_per_page", "_embed", "_where");

  private final List<String> clauses = new ArrayList<>();
  private final Map<String, Object> params = new HashMap<>();
  private final Sort sort;

  private UserSearchCriteria(Sort sort) {
    this.sort = sort;
  }

  public static UserSearchCriteria none() {
    return new UserSearchCriteria(Sort.by("id"));
  }

  public static UserSearchCriteria from(MultivaluedMap<String, String> query) {
    UserSearchCriteria criteria = new UserSearchCriteria(parseSort(query.getFirst("_sort")));
    query.forEach(
        (key, values) -> {
          if (RESERVED.contains(key)) {
            return;
          }
          int colon = key.indexOf(':');
          String field = colon < 0 ? key : key.substring(0, colon);
          String operator = colon < 0 ? "eq" : key.substring(colon + 1);
          if (FIELDS.contains(field)) {
            values.forEach(value -> criteria.addCondition(field, operator, value));
          }
        });
    return criteria;
  }

  public String where() {
    return clauses.isEmpty() ? "1 = 1" : String.join(" and ", clauses);
  }

  public Map<String, Object> params() {
    return params;
  }

  public Sort sort() {
    return sort;
  }

  private void addCondition(String field, String operator, String value) {
    String op = operator.toLowerCase(Locale.ROOT);
    switch (op) {
      case "contains" -> addLike(field, "%" + escapeLike(value) + "%");
      case "startswith" -> addLike(field, escapeLike(value) + "%");
      case "endswith" -> addLike(field, "%" + escapeLike(value));
      case "in" -> addIn(field, value);
      case "eq", "ne", "lt", "lte", "gt", "gte" -> addComparison(field, op, value);
      default -> {
      }
    }
  }

  private void addComparison(String field, String op, String value) {
    Object typed = typedValue(field, value);
    if (typed == null) {
      // id is not a number: nothing matches (except for ne)
      if (!op.equals("ne")) {
        clauses.add("1 = 0");
      }
      return;
    }
    String sqlOp =
        switch (op) {
          case "ne" -> "<>";
          case "lt" -> "<";
          case "lte" -> "<=";
          case "gt" -> ">";
          case "gte" -> ">=";
          default -> "=";
        };
    clauses.add(field + " " + sqlOp + " :" + param(typed));
  }

  private void addIn(String field, String value) {
    List<Object> values =
        Arrays.stream(value.split(","))
            .map(String::strip)
            .map(v -> typedValue(field, v))
            .filter(v -> v != null)
            .toList();
    if (values.isEmpty()) {
      clauses.add("1 = 0");
      return;
    }
    clauses.add(field + " in :" + param(values));
  }

  private void addLike(String field, String pattern) {
    String column = field.equals("id") ? "cast(id as String)" : field;
    clauses.add("lower(" + column + ") like :" + param(pattern.toLowerCase(Locale.ROOT)) + " escape '\\'");
  }

  private static Object typedValue(String field, String value) {
    if (!field.equals("id")) {
      return value;
    }
    try {
      return Long.valueOf(value.strip());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private String param(Object value) {
    String name = "p" + params.size();
    params.put(name, value);
    return name;
  }

  private static String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }

  static Sort parseSort(String sortParam) {
    Sort sort = null;
    boolean hasId = false;
    if (sortParam != null) {
      for (String raw : sortParam.split(",")) {
        String key = raw.strip();
        boolean desc = key.startsWith("-");
        String field = desc ? key.substring(1) : key;
        if (!FIELDS.contains(field)) {
          continue;
        }
        hasId |= field.equals("id");
        Sort.Direction direction = desc ? Sort.Direction.Descending : Sort.Direction.Ascending;
        sort = sort == null ? Sort.by(field, direction) : sort.and(field, direction);
      }
    }
    // sort by id last so paging is stable
    if (sort == null) {
      return Sort.by("id");
    }
    return hasId ? sort : sort.and("id");
  }
}
