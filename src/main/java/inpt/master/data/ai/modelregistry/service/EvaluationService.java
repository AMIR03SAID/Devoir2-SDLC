package inpt.master.data.ai.modelregistry.service;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.entity.*;
import inpt.master.data.ai.modelregistry.repository.EvaluationRepository;
import inpt.master.data.ai.modelregistry.repository.ModelRepository;
import inpt.master.data.ai.modelregistry.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@Transactional
public class EvaluationService {

    private static final Set<String> RATIO_METRICS = Set.of("accuracy", "f1", "auc");

    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    public EvaluationService(EvaluationRepository evaluationRepository, UserRepository userRepository,
                             ModelRepository modelRepository) {
        this.evaluationRepository = evaluationRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public ListResponse<EvaluationResponse> getAllEvaluations(int page, int limit) {
        return toList(evaluationRepository.findAllByOrderByPublishDateDesc(PageUtil.of(page, limit)), page, limit);
    }

    @Transactional(readOnly = true)
    public EvaluationResponse getEvaluationById(Long id) {
        return toResponse(findEvaluation(id));
    }

    @Transactional(readOnly = true)
    public ListResponse<EvaluationResponse> getEvaluationsByModel(Long modelId, int page, int limit) {
        if (!modelRepository.existsById(modelId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found: " + modelId);
        }
        return toList(evaluationRepository.findByModelIdOrderByPublishDateDesc(modelId, PageUtil.of(page, limit)),
                page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponse<EvaluationResponse> getEvaluationsByAuthor(Long authorId, int page, int limit) {
        if (!userRepository.existsById(authorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + authorId);
        }
        return toList(evaluationRepository.findByAuthorIdOrderByPublishDateDesc(authorId, PageUtil.of(page, limit)),
                page, limit);
    }

    public EvaluationResponse createEvaluation(EvaluationCreateRequest r) {
        checkValue(r.metric(), r.value());
        User author = userRepository.findById(r.author()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + r.author()));
        MLModel model = modelRepository.findById(r.model()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found: " + r.model()));
        Evaluation e = new Evaluation();
        e.setMetric(r.metric());
        e.setValue(r.value());
        e.setDatasetName(r.datasetName());
        e.setComment(r.comment());
        e.setAuthor(author);
        e.setModel(model);
        return toResponse(evaluationRepository.save(e));
    }

    public Long deleteEvaluation(Long id) {
        evaluationRepository.delete(findEvaluation(id));
        return id;
    }

    /** accuracy/f1/auc : [0,1] ; rmse/mae : >= 0. */
    private void checkValue(String metric, Double value) {
        if (value < 0 || (RATIO_METRICS.contains(metric) && value > 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, RATIO_METRICS.contains(metric)
                    ? "value must be between 0 and 1 for " + metric : "value must be >= 0 for " + metric);
        }
    }

    private Evaluation findEvaluation(Long id) {
        return evaluationRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Evaluation not found: " + id));
    }

    private ListResponse<EvaluationResponse> toList(Page<Evaluation> result, int page, int limit) {
        return new ListResponse<>(result.getContent().stream().map(this::toResponse).toList(),
                result.getTotalElements(), page, limit);
    }

    private EvaluationResponse toResponse(Evaluation e) {
        User a = e.getAuthor();
        UserPreview author = new UserPreview(a.getId().toString(), a.getTitle(), a.getFirstName(), a.getLastName(), a.getPicture());
        return new EvaluationResponse(e.getId().toString(), e.getMetric(), e.getValue(), e.getDatasetName(),
                e.getComment(), author, e.getModel().getId().toString(), e.getPublishDate());
    }
}
