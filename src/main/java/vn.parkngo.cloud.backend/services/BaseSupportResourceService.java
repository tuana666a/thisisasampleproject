package vn.parkngo.cloud.backend.services;

import vn.parkngo.cloud.backend.payloads.IdAndCode;
import vn.parkngo.cloud.backend.exceptions.ResourceCodeExistedException;
import vn.parkngo.cloud.backend.repositories.ExistsByCodeRepository;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Example;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @param <T>  type of class
 * @param <ID> id of class
 */
@Setter
@Slf4j
public class BaseSupportResourceService<T, ID> {
    @Getter
    protected String name;
    private ExistsByCodeRepository<T, ID> repository;
    private List<String> availableCodeList;
    private List<T> availableList;

    @Getter
    private Function<T, String> toCode;
    @Getter
    private Function<String, T> fromCode;
    private Function<IdAndCode<ID>, T> fromIdAndCode;
    private Function<String, ID> stringToId;

    public BaseSupportResourceService(String name) {
        this.name = name;
    }

    @PostConstruct
    public void updateCache() {
        availableList = this.findAll();
        availableCodeList = availableList.stream().map(toCode).collect(Collectors.toList());
        log.info(name + "(s): " + availableCodeList.stream().map(String::valueOf).collect(Collectors.joining(",")));
    }

    public boolean doesContainsCode(String code) {
        return availableCodeList.contains(code);
    }

    public List<String> availableCodes() {
        return availableCodeList;
    }

    public List<T> available() {
        return availableList;
    }

    public T upsert(T data) {
        return this.repository.save(data);
    }

    public T insert(String code) throws ResourceCodeExistedException {
        if (isCodeExists(code)) {
            throw new ResourceCodeExistedException(code);
        }
        T o = fromCode.apply(code);
        return this.repository.save(o);
    }

    public List<T> insertMany(List<String> codes) {
        List<T> oList = codes.stream().map(fromCode).collect(Collectors.toList());
        return this.repository.saveAll(oList);
    }

    public T update(String idString, String code) {
        ID id = stringToId.apply(idString);
        T o = fromIdAndCode.apply(new IdAndCode<>(id, code));
        return this.repository.save(o);
    }

    public boolean isCodeExists(String code) {
        return this.repository.existsByCode(code);
    }

    public T findById(ID id) {
        return this.repository.findById(id).orElse(null);
    }

    public List<T> findAll(Example<T> example) {
        return this.repository.findAll(example);
    }

    public List<T> findAll() {
        return this.repository.findAll();
    }

    public T delete(String idString) {
        ID id = stringToId.apply(idString);
        T o = this.findById(id);
        if (o == null) return null;
        this.repository.deleteById(id);
        return o;
    }
}
