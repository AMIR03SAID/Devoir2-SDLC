package inpt.master.data.ai.modelregistry.controller;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.service.EvaluationService;
import inpt.master.data.ai.modelregistry.service.ModelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelService modelService;
    private final EvaluationService evaluationService;

    public ModelController(ModelService modelService, EvaluationService evaluationService) {
        this.modelService = modelService;
        this.evaluationService = evaluationService;
    }

    @GetMapping
    public ListResponse<ModelPreview> getAllModels(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "10") int limit) {
        return modelService.getAllModels(page, limit);
    }

    @GetMapping("/{id}")
    public ModelFull getModelById(@PathVariable Long id) {
        return modelService.getModelById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModelFull createModel(@Valid @RequestBody ModelCreateRequest request) {
        return modelService.createModel(request);
    }

    @PatchMapping("/{id}")
    public ModelFull updateModel(@PathVariable Long id, @Valid @RequestBody ModelUpdateRequest request) {
        return modelService.updateModel(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, Long> deleteModel(@PathVariable Long id) {
        return Map.of("id", modelService.deleteModel(id));
    }

    @GetMapping("/{id}/evaluations")
    public ListResponse<EvaluationResponse> getEvaluationsByModel(@PathVariable Long id,
                                                                  @RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam(defaultValue = "10") int limit) {
        return evaluationService.getEvaluationsByModel(id, page, limit);
    }
}
