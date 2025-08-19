package com.example.ForoAD.controller;

import com.example.ForoAD.dto.TopicCreate;
import com.example.ForoAD.dto.TopicUpdate;
import com.example.ForoAD.dto.TopicView;
import com.example.ForoAD.service.TopicService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/topics")
public class TopicController {

    private final TopicService service;

    public TopicController(TopicService service) {
        this.service = service;
    }

    // ---------- CREATE ----------
    @PostMapping
    public ResponseEntity<TopicView> create(@Valid @RequestBody TopicCreate dto) {
        var view = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(view);
    }

    // ---------- READ ----------
    @GetMapping
    public Page<TopicView> list(Pageable pageable,
                                @RequestParam(required = false) String q,
                                @RequestParam(required = false) String course) {
        return service.list(pageable, q, course);
    }

    @GetMapping("/mine")
    public Page<TopicView> listMine(Pageable pageable) {
        return service.listMine(pageable);
    }

    @GetMapping("/{id}")
    public TopicView get(@PathVariable Long id) {
        return service.get(id);
    }

    // ---------- UPDATE ----------
    @PutMapping("/{id}")
    public TopicView update(@PathVariable Long id, @RequestBody @Valid TopicUpdate dto) {
        return service.update(id, dto);
    }

    @PostMapping("/{id}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@PathVariable Long id) {
        service.close(id);
    }

    // ---------- DELETE ----------
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}