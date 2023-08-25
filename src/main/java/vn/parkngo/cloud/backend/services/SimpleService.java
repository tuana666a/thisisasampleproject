package vn.parkngo.cloud.backend.services;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import vn.parkngo.cloud.backend.constants.RoutingKey;
import vn.parkngo.cloud.backend.repositories.SimpleRepository;

import java.util.List;

public class SimpleService<T, ID> {
    private final String NAMESPACE;

    @Autowired
    protected SimpleRepository<T, ID> simpleRepository;

    @Autowired
    protected RabbitTemplate rabbitTemplate;

    public SimpleService(String namespaceName) {
        NAMESPACE = namespaceName;
    }

    public T save(T o) {
        T saved = simpleRepository.save(o);
        rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.SAVED, o);
        return saved;
    }

    public List<T> saveAll(Iterable<T> list) {
        List<T> savedList = simpleRepository.saveAll(list);
        savedList.forEach(o -> rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.SAVED, o));
        return savedList;
    }

    public T delete(T o) {
        simpleRepository.delete(o);
        rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.DELETED, o);
        return o;
    }

    public Iterable<T> deleteAll(Iterable<T> list) {
        simpleRepository.deleteAll(list);
        list.forEach(o -> rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.DELETED, o));
        return list;
    }

    public T update(T o) {
        T s = simpleRepository.save(o);
        rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.UPDATED, o);
        return s;
    }

    public List<T> updateAll(List<T> list) {
        List<T> savedList = simpleRepository.saveAll(list);
        savedList.forEach(o -> rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.UPDATED, o));
        return savedList;
    }

    public T insert(T o) {
        T s = simpleRepository.save(o);
        rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.CREATED, o);
        return s;
    }

    public List<T> insertAll(List<T> list) {
        List<T> savedList = simpleRepository.saveAll(list);
        savedList.forEach(o -> rabbitTemplate.convertAndSend(NAMESPACE, RoutingKey.CREATED, o));
        return savedList;
    }
}
