package vn.parkngo.cloud.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.parkngo.cloud.backend.repositories.SchemaRepository;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Profile("print-schema")
public class PrintFieldNamesController {
    private @Autowired() SchemaRepository repo;

    @GetMapping(path = "public/print-field-names", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getAll() {
        Set<String> names = new HashSet<>();
        repo.getEntities().values().stream().forEach(x -> x.getFields().forEach(y -> names.add(y.getName())));
        return ResponseEntity.ok(names.stream().collect(Collectors.joining("\n")));
    }
}
