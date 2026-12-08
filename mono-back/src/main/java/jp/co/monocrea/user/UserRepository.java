package jp.co.monocrea.user;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import jp.co.monocrea.common.PageRequest;
import jp.co.monocrea.common.PageResponse;

/** Database access for {@link User} (Hibernate ORM with Panache, repository pattern). */
@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

  public List<User> search(UserSearchCriteria criteria) {
    return find(criteria.where(), criteria.sort(), criteria.params()).list();
  }

  public PageResponse<User> search(UserSearchCriteria criteria, PageRequest pageRequest) {
    long total = count(criteria.where(), criteria.params());
    int pages = pageRequest.pageCount(total);
    int current = pageRequest.currentPage(total);

    List<User> data =
        find(criteria.where(), criteria.sort(), criteria.params())
            .page(Page.of(current - 1, pageRequest.perPage()))
            .list();

    return new PageResponse<>(
        1,
        current > 1 ? current - 1 : null,
        current < pages ? current + 1 : null,
        pages,
        pages,
        total,
        data);
  }
}
