package ma.inpt.mlregistry.controller;

import ma.inpt.mlregistry.dao.ModelDAO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class TagController {

    private final ModelDAO modelDAO;

    public TagController(ModelDAO modelDAO) {
        this.modelDAO = modelDAO;
    }

    @GetMapping("/api/tags")
    public Map<String, Object> getTags(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int limit) {
        if (page < 1 || limit < 1 || limit > 100) {
            throw new ApiException("PARAMS_NOT_VALID", 400,
                    "page must be >= 1 and limit between 1 and 100");
        }
        Page<String> result = modelDAO.findAllDistinctTags(PageRequest.of(page - 1, limit));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("data", result.getContent());
        body.put("total", result.getTotalElements());
        body.put("page", page);
        body.put("limit", limit);
        return body;
    }
}