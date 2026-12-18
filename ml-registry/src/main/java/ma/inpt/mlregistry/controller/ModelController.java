package ma.inpt.mlregistry.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import ma.inpt.mlregistry.dao.EvaluationDAO;
import ma.inpt.mlregistry.dao.ModelDAO;
import ma.inpt.mlregistry.dao.UserDAO;
import ma.inpt.mlregistry.model.Model;
import ma.inpt.mlregistry.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ModelController {

    private final ModelDAO modelDAO;
    private final UserDAO userDAO;
    private final EvaluationDAO evaluationDAO;
    private final Validator validator;

    public ModelController(ModelDAO modelDAO, UserDAO userDAO,
                           EvaluationDAO evaluationDAO, Validator validator) {
        this.modelDAO = modelDAO;
        this.userDAO = userDAO;
        this.evaluationDAO = evaluationDAO;
        this.validator = validator;
    }

    // ---------- méthodes utilitaires ----------

    private Pageable buildPageable(int page, int limit) {
        if (page < 1 || limit < 1 || limit > 100) {
            throw new ApiException("PARAMS_NOT_VALID", 400,
                    "page must be >= 1 and limit between 1 and 100");
        }
        return PageRequest.of(page - 1, limit, Sort.by("publishDate").descending());
    }

    private Map<String, Object> buildList(Page<Model> result, int page, int limit) {
        List<Model> previews = result.getContent().stream().map(Model::toPreview).toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("data", previews);
        body.put("total", result.getTotalElements());
        body.put("page", page);
        body.put("limit", limit);
        return body;
    }

    private Model findModelOrFail(UUID id) {
        return modelDAO.findById(id)
                .orElseThrow(() -> new ApiException("RESOURCE_NOT_FOUND", 404, "Model not found"));
    }

    private String asString(Object value) {
        if (value instanceof String s) {
            return s;
        }
        throw new ApiException("BODY_NOT_VALID", 400, "A field must be a string");
    }

    private List<String> asStringList(Object value) {
        if (!(value instanceof List<?> list)) {
            throw new ApiException("BODY_NOT_VALID", 400, "tags must be an array of strings");
        }
        List<String> result = new ArrayList<>();
        for (Object item : list) {
            result.add(asString(item));
        }
        return result;
    }

    // ---------- 1. GET /api/models ----------
    @GetMapping("/models")
    public Map<String, Object> getModels(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int limit) {
        Page<Model> result = modelDAO.findAll(buildPageable(page, limit));
        return buildList(result, page, limit);
    }

    // ---------- 2. GET /api/models/{id} ----------
    @GetMapping("/models/{id}")
    public Model getModel(@PathVariable UUID id) {
        return findModelOrFail(id);
    }

    // ---------- 3. POST /api/models ----------
    @PostMapping("/models")
    public ResponseEntity<Model> createModel(@Valid @RequestBody Model model) {
        if (model.getOwner() == null || model.getOwner().getId() == null) {
            throw new ApiException("BODY_NOT_VALID", 400, "owner is required");
        }
        User owner = userDAO.findById(model.getOwner().getId())
                .orElseThrow(() -> new ApiException("RESOURCE_NOT_FOUND", 404, "Owner not found"));

        model.setId(null);        // l'id est généré par le serveur
        model.setOwner(owner);
        model.setDownloads(0);    // valeur initiale
        Model saved = modelDAO.save(model);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ---------- 4. PATCH /api/models/{id} ----------
    @PatchMapping("/models/{id}")
    public Model updateModel(@PathVariable UUID id, @RequestBody Map<String, Object> changes) {
        Model model = findModelOrFail(id);

        for (Map.Entry<String, Object> entry : changes.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            switch (key) {
                case "name" -> model.setName(asString(value));
                case "description" -> model.setDescription(asString(value));
                case "framework" -> model.setFramework(asString(value));
                case "version" -> model.setVersion(asString(value));
                case "artifactUrl" -> model.setArtifactUrl(asString(value));
                case "tags" -> model.setTags(asStringList(value));
                case "downloads" -> {
                    if (!(value instanceof Integer n) || n < 0) {
                        throw new ApiException("BODY_NOT_VALID", 400,
                                "downloads must be a positive integer");
                    }
                    model.setDownloads(n);
                }
                case "owner" -> throw new ApiException("BODY_NOT_VALID", 400,
                        "owner cannot be modified");
                default -> throw new ApiException("BODY_NOT_VALID", 400,
                        "Field not allowed: " + key);
            }
        }

        Set<ConstraintViolation<Model>> errors = validator.validate(model);
        if (!errors.isEmpty()) {
            throw new ConstraintViolationException(errors);
        }
        return modelDAO.save(model);
    }

    // ---------- 5. DELETE /api/models/{id} ----------
    @DeleteMapping("/models/{id}")
    @Transactional
    public Map<String, Object> deleteModel(@PathVariable UUID id) {
        Model model = findModelOrFail(id);
        evaluationDAO.deleteAllByModel_Id(id);   // d'abord ses évaluations
        modelDAO.delete(model);
        return Map.of("id", id);
    }

    // ---------- 6. GET /api/users/{id}/models ----------
    @GetMapping("/users/{id}/models")
    public Map<String, Object> getModelsOfUser(@PathVariable UUID id,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int limit) {
        if (!userDAO.existsById(id)) {
            throw new ApiException("RESOURCE_NOT_FOUND", 404, "User not found");
        }
        Page<Model> result = modelDAO.findAllByOwner_Id(id, buildPageable(page, limit));
        return buildList(result, page, limit);
    }

    // ---------- 7. GET /api/tags/{tag}/models ----------
    @GetMapping("/tags/{tag}/models")
    public Map<String, Object> getModelsOfTag(@PathVariable String tag,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int limit) {
        Page<Model> result = modelDAO.findDistinctByTagsContaining(tag, buildPageable(page, limit));
        return buildList(result, page, limit);
    }
}