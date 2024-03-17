package vn.parkngo.cloud.backend.repositories;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;

@Getter
@Service
@Profile("print-schema")
public class SchemaRepository implements BeanDefinitionRegistryPostProcessor {
    private final Map<String, Entity> entities = new HashMap<>();

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry beanDefinitionRegistry) throws BeansException {
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory configurableListableBeanFactory) throws BeansException {
        ClassPathScanningCandidateComponentProvider provider = new ClassPathScanningCandidateComponentProvider(false);
        final String basePackage = "vn.parkngo.cloud.backend.models";
        provider.addIncludeFilter(new AnnotationTypeFilter(Document.class));
        provider.findCandidateComponents(basePackage)
                .stream()
                .filter(x -> x instanceof AnnotatedBeanDefinition)
                .map(x -> (AnnotatedBeanDefinition) x)
                .map(x -> {
                    try {
                        return Class.forName(x.getBeanClassName());
                    } catch (ClassNotFoundException e) {
                        e.printStackTrace();
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .forEach(clazz -> {
                    Entity entity = new Entity();
                    entity.setName(clazz.getSimpleName());
                    Field[] fields = clazz.getDeclaredFields();
                    for (Field field : fields) {
                        Entity.F f = new Entity.F();
                        f.setName(field.getName());
                        f.setType(field.getType().getSimpleName());
                        entity.getFields().add(f);
                    }
                    entities.put(entity.getName(), entity);
                });
    }

    @Setter
    @Getter
    public static class Entity {
        private String name;
        private List<F> fields = new LinkedList<>();

        @Getter
        @Setter
        public static class F {
            private String name;
            private String type;
        }
    }
}
