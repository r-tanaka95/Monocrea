package jp.co.monocrea.common;

import java.util.List;
import java.util.function.Function;

/**
 * The pagination envelope returned for {@code ?_page=}, in the same shape as json-server v1:
 *
 * <pre>{"first":1,"prev":null,"next":2,"last":4,"pages":4,"items":100,"data":[...]}</pre>
 */
public record PageResponse<T>(
    int first, Integer prev, Integer next, int last, int pages, long items, List<T> data) {

  public <R> PageResponse<R> map(Function<T, R> mapper) {
    return new PageResponse<>(first, prev, next, last, pages, items, data.stream().map(mapper).toList());
  }
}
