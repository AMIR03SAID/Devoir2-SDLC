package inpt.master.data.ai.modelregistry.controller;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.service.ModelService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final ModelService modelService;

    public TagController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping
    public ListResponse<String> getAllTags() {
        return modelService.getAllTags();
    }

    @GetMapping("/{tag}/models")
    public ListResponse<ModelPreview> getModelsByTag(@PathVariable String tag,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int limit) {
        return modelService.getModelsByTag(tag, page, limit);
    }
}
