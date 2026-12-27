package inpt.master.data.ai.modelregistry.controller;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.service.EvaluationService;
import inpt.master.data.ai.modelregistry.service.ModelService;
import inpt.master.data.ai.modelregistry.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ModelService modelService;
    private final EvaluationService evaluationService;

    public UserController(UserService userService, ModelService modelService, EvaluationService evaluationService) {
        this.userService = userService;
        this.modelService = modelService;
        this.evaluationService = evaluationService;
    }

    @GetMapping
    public ListResponse<UserPreview> getAllUsers(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int limit) {
        return userService.getAllUsers(page, limit);
    }

    @GetMapping("/{id}")
    public UserFull getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserFull createUser(@Valid @RequestBody UserCreateRequest request) {
        return userService.createUser(request);
    }

    @PatchMapping("/{id}")
    public UserFull updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, Long> deleteUser(@PathVariable Long id) {
        return Map.of("id", userService.deleteUser(id));
    }

    @GetMapping("/{id}/models")
    public ListResponse<ModelPreview> getModelsByUser(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int limit) {
        return modelService.getModelsByOwner(id, page, limit);
    }

    @GetMapping("/{id}/evaluations")
    public ListResponse<EvaluationResponse> getEvaluationsByUser(@PathVariable Long id,
                                                                 @RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "10") int limit) {
        return evaluationService.getEvaluationsByAuthor(id, page, limit);
    }
}
