package jp.co.monocrea.user;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import jp.co.monocrea.common.PageRequest;
import jp.co.monocrea.common.PageResponse;

@ApplicationScoped
@Transactional
public class UserService {

  private final UserRepository repository;

  public UserService(UserRepository repository) {
    this.repository = repository;
  }

  @Transactional(Transactional.TxType.SUPPORTS)
  public List<UserResponse> search(UserSearchCriteria criteria) {
    return repository.search(criteria).stream().map(UserResponse::from).toList();
  }

  @Transactional(Transactional.TxType.SUPPORTS)
  public PageResponse<UserResponse> search(UserSearchCriteria criteria, PageRequest page) {
    return repository.search(criteria, page).map(UserResponse::from);
  }

  @Transactional(Transactional.TxType.SUPPORTS)
  public Optional<UserResponse> findById(long id) {
    return repository.findByIdOptional(id).map(UserResponse::from);
  }

  public UserResponse create(UserRequest request) {
    User user = new User(request.name(), request.email());
    repository.persist(user);
    repository.flush(); // assigns the generated ID before it is returned
    return UserResponse.from(user);
  }

  public Optional<UserResponse> update(long id, UserRequest request) {
    return repository
        .findByIdOptional(id)
        .map(
            user -> {
              user.setName(request.name());
              user.setEmail(request.email());
              return UserResponse.from(user);
            });
  }

  public Optional<UserResponse> patch(long id, UserPatchRequest request) {
    return repository
        .findByIdOptional(id)
        .map(
            user -> {
              if (request.name() != null) {
                user.setName(request.name());
              }
              if (request.email() != null) {
                user.setEmail(request.email());
              }
              return UserResponse.from(user);
            });
  }

  public Optional<UserResponse> delete(long id) {
    return repository
        .findByIdOptional(id)
        .map(
            user -> {
              UserResponse deleted = UserResponse.from(user);
              repository.delete(user);
              return deleted;
            });
  }
}
