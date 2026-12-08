package jp.co.monocrea.common;

/**
 * A requested page, normalized the same way json-server does it: {@code _per_page} defaults to 10
 * and values below 1 become 1; {@code _page} is clamped to the range {@code 1..pages}.
 */
public record PageRequest(int page, int perPage) {

  public static final int DEFAULT_PER_PAGE = 10;

  public static PageRequest of(int page, Integer perPage) {
    int size = perPage == null ? DEFAULT_PER_PAGE : Math.max(1, perPage);
    return new PageRequest(page, size);
  }

  /** Number of pages for {@code totalItems} items; at least 1, even when there are no items. */
  public int pageCount(long totalItems) {
    return (int) Math.max(1, (totalItems + perPage - 1) / perPage);
  }

  /** The requested page, clamped into {@code 1..pages}. */
  public int currentPage(long totalItems) {
    return Math.max(1, Math.min(page, pageCount(totalItems)));
  }
}
