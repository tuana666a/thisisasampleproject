package vn.parkngo.cloud.backend.repositories;

import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface ExistsByCodeRepository<T, ID> extends SimpleRepository<T, ID> {
    boolean existsByCode(String code);
}
