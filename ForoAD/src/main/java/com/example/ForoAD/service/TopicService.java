package com.example.ForoAD.service;

import com.example.ForoAD.dto.TopicCreate;
import com.example.ForoAD.dto.TopicUpdate;
import com.example.ForoAD.dto.TopicView;
import com.example.ForoAD.entity.Topic;
import com.example.ForoAD.entity.TopicStatus;
import com.example.ForoAD.entity.User;
import com.example.ForoAD.repository.TopicRepo;
import com.example.ForoAD.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
@Transactional
public class TopicService {

    private final TopicRepo topicRepo;
    private final UserRepository userRepository;

    public TopicService(TopicRepo topicRepo, UserRepository userRepository){
        this.topicRepo = topicRepo;
        this.userRepository = userRepository;
    }

    private User currentUser(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    private boolean isAdmin() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a != null && a.toUpperCase().contains("ADMIN"));
    }

    /** Crear topic usando el usuario del JWT */
    public TopicView create(TopicCreate dto){
        User author = currentUser();

        if (topicRepo.existsByTitleAndAuthorId(dto.title(), author.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ya existe un topic con ese título para este autor");
        }

        Topic t = new Topic();
        t.setTitle(dto.title());
        t.setMessage(dto.message());
        t.setCourse(dto.course());
        t.setStatus(TopicStatus.OPEN);
        t.setAuthor(author);
        t.setCreatedAt(Instant.now());

        return TopicView.from(topicRepo.save(t));
    }

    public Page<TopicView> listAll(Pageable pageable) {
        return topicRepo.findAll(pageable).map(TopicView::from);
    }

    public Page<TopicView> listMine(Pageable pageable) {
        Long me = currentUser().getId();
        return topicRepo.findByAuthorId(me, pageable).map(TopicView::from);
    }

    /** Update (autor o admin; si CLOSED, solo admin) */
    public TopicView update(Long id, TopicUpdate dto) {
        Topic t = topicRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic no encontrado"));

        Long me = currentUser().getId();
        boolean owner = t.getAuthor().getId().equals(me);

        if (!owner && !isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes editar este topic");
        }
        if (t.getStatus() == TopicStatus.CLOSED && !isAdmin()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El topic está cerrado");
        }

        // Como los campos son @NotBlank, vienen completos. (Si quieres parcial, valida nulls)
        t.setTitle(dto.title().trim());
        t.setMessage(dto.message().trim());
        t.setCourse(dto.course().trim());

        return TopicView.from(topicRepo.save(t));
    }

    /** Cerrar (solo autor) */
    public void close(Long id) {
        Topic t = topicRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic no encontrado"));

        if (!t.getAuthor().getId().equals(currentUser().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes cerrar este topic");
        }

        t.setStatus(TopicStatus.CLOSED);
        topicRepo.save(t);
    }

    public TopicView get(Long id) {
        Topic t = topicRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic no encontrado"));
        return TopicView.from(t);
    }

    /** Borrar (autor o admin) */
    public void delete(Long id) {
        Topic t = topicRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic no encontrado"));

        Long me = currentUser().getId();
        if (!isAdmin() && !t.getAuthor().getId().equals(me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes borrar este topic");
        }
        topicRepo.delete(t);
    }

    /** Listado con filtros (q: busca en título/mensaje; course: exacto, case-insensitive) */
    public Page<TopicView> list(Pageable pageable, String q, String course) {
        if (q != null && !q.isBlank()) {
            return topicRepo
                    .findByTitleContainingIgnoreCaseOrMessageContainingIgnoreCase(q, q, pageable)
                    .map(TopicView::from);
        }
        if (course != null && !course.isBlank()) {
            return topicRepo.findByCourseIgnoreCase(course, pageable).map(TopicView::from);
        }
        return topicRepo.findAll(pageable).map(TopicView::from);
    }
}