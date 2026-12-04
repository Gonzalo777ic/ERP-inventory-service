package com.valeerp.procurement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/purchasing/business-units")
public class BusinessUnitController {

    private final BusinessUnitService service;

    public BusinessUnitController(BusinessUnitService service) {
        this.service = service;
    }

    @GetMapping
    public List<View> list(@RequestParam Long legalEntityId) {
        return service.list(legalEntityId).stream().map(View::from).toList();
    }

    @PostMapping
    public ResponseEntity<View> open(@RequestBody Write request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(View.from(service.open(request.legalEntityId(), request.code(), request.name())));
    }

    @PutMapping("/{id}")
    public View rename(@PathVariable Long id, @RequestBody Write request) {
        return View.from(service.rename(id, request.code(), request.name()));
    }

    @PostMapping("/{id}/retire")
    public ResponseEntity<Void> retire(@PathVariable Long id) {
        service.retire(id);
        return ResponseEntity.noContent().build();
    }

    public record Write(Long legalEntityId, String code, String name) {
    }

    public record View(Long id, Long legalEntityId, String code, String name) {
        static View from(BusinessUnit unit) {
            return new View(unit.getId(), unit.getLegalEntityId(), unit.getCode(), unit.getName());
        }
    }
}
