package inpt.master.data.ai.modelregistry.controller;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.service.EvaluationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @GetMapping
    public ListResponse<EvaluationResponse> getAllEvaluations(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "10") int limit) {
        return evaluationService.getAllEvaluations(page, limit);
    }

    @GetMapping("/{id}")
    public EvaluationResponse getEvaluationById(@PathVariable Long id) {
        return evaluationService.getEvaluationById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationResponse createEvaluation(@Valid @RequestBody EvaluationCreateRequest request) {
        return evaluationService.createEvaluation(request);
    }

    @DeleteMapping("/{id}")
    public Map<String, Long> deleteEvaluation(@PathVariable Long id) {
        return Map.of("id", evaluationService.deleteEvaluation(id));
    }
}
