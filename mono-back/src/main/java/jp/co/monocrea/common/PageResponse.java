package jp.co.monocrea.common;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(
    int first, Integer prev, Integer next, int last, int pages, long items, List<T> data) {

  public <R> PageResponse<R> map(Function<T, R> mapper) {
    return new PageResponse<>(first, prev, next, last, pages, items, data.stream().map(mapper).toList());
  }
}
