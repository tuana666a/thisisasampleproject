package vn.parkngo.cloud.backend.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.repositories.SchemaRepository;

import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@Slf4j
@RequestMapping("/api")
@Profile("print-schema")
public class PrintSchemaController {
    private @Autowired SchemaRepository repo;

    @GetMapping(path = "/public/print-schema", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getAll() {
        return ResponseEntity.ok(repo.getEntities().values().stream().map(x -> String.format("<a href=\"/api/public/print-schema/" + x.getName() + "\">" + x.getName() + "</a><br>")).collect(Collectors.joining("\n")));
    }

    @GetMapping(value = "/{id}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getById(@PathVariable("id") String id) throws NotFoundException {
        return ResponseEntity.ok(Optional.ofNullable(repo.getEntities().get(id)).orElseThrow(() -> new NotFoundException(id))
                .getFields().stream()
                .map(x -> x.getName())
                .collect(Collectors.joining("\n")));
    }
}