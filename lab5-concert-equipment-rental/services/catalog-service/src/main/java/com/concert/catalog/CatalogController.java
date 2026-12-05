package com.concert.catalog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
public class CatalogController {

    private final EquipmentRepository repository;

    @GetMapping("/api/v1/equipment")
    public Map<String, Object> getCatalog(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("Запрос каталога: category={}, page={}, size={}", category, page, size);

        List<Equipment> items = (category != null && !category.isBlank())
                ? repository.findByCategoryAndActiveTrue(category)
                : repository.findByActiveTrue();

        Map<String, Object> response = new HashMap<>();
        response.put("page", page);
        response.put("size", size);
        response.put("totalElements", items.size());
        response.put("items", items);
        return response;
    }

    @GetMapping({"/api/v1/equipment/{id}", "/internal/v1/equipment/{id}"})
    public Equipment getById(@PathVariable String id) {
        log.info("Запрос оборудования по id={}", id);
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Оборудование {} не найдено", id);
                    ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Equipment not found: " + id);
                    pd.setTitle("Not Found");
                    return new org.springframework.web.ErrorResponseException(HttpStatus.NOT_FOUND, pd, null);
                });
    }
}
