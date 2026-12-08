package jp.co.monocrea.common;

public record PageRequest(int page, int perPage) {

  public static final int DEFAULT_PER_PAGE = 10;

  public static PageRequest of(int page, Integer perPage) {
    int size = perPage == null ? DEFAULT_PER_PAGE : Math.max(1, perPage);
    return new PageRequest(page, size);
  }

  public int pageCount(long totalItems) {
    return (int) Math.max(1, (totalItems + perPage - 1) / perPage);
  }

  public int currentPage(long totalItems) {
    return Math.max(1, Math.min(page, pageCount(totalItems)));
  }
}
