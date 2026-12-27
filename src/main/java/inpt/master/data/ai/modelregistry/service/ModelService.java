package inpt.master.data.ai.modelregistry.service;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.entity.*;
import inpt.master.data.ai.modelregistry.repository.ModelRepository;
import inpt.master.data.ai.modelregistry.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;

@Service
@Transactional
public class ModelService {

    private final ModelRepository modelRepository;
    private final UserRepository userRepository;

    public ModelService(ModelRepository modelRepository, UserRepository userRepository) {
        this.modelRepository = modelRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ListResponse<ModelPreview> getAllModels(int page, int limit) {
        return toList(modelRepository.findAllByOrderByPublishDateDesc(PageUtil.of(page, limit)), page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponse<ModelPreview> getModelsByOwner(Long ownerId, int page, int limit) {
        if (!userRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + ownerId);
        }
        return toList(modelRepository.findByOwnerIdOrderByPublishDateDesc(ownerId, PageUtil.of(page, limit)), page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponse<ModelPreview> getModelsByTag(String tag, int page, int limit) {
        return toList(modelRepository.findDistinctByTagsContainingOrderByPublishDateDesc(tag, PageUtil.of(page, limit)),
                page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponse<String> getAllTags() {
        var tags = modelRepository.findAllTags();
        return new ListResponse<>(tags, tags.size(), 0, tags.size());
    }

    @Transactional(readOnly = true)
    public ModelFull getModelById(Long id) {
        return toFull(findModel(id));
    }

    public void checkModelExists(Long id) {
        if (!modelRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found: " + id);
        }
    }

    public ModelFull createModel(ModelCreateRequest r) {
        User owner = userRepository.findById(r.owner()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found: " + r.owner()));
        MLModel m = new MLModel();
        m.setName(r.name());
        m.setDescription(r.description());
        m.setFramework(r.framework());
        m.setVersion(r.version());
        m.setArtifactUrl(r.artifactUrl());
        m.setDownloads(r.downloads() == null ? 0L : r.downloads());
        m.setTags(r.tags() == null ? new ArrayList<>() : new ArrayList<>(r.tags()));
        m.setOwner(owner);
        return toFull(modelRepository.save(m));
    }

    /** Mise à jour partielle ; owner absent du DTO donc non modifiable. */
    public ModelFull updateModel(Long id, ModelUpdateRequest r) {
        MLModel m = findModel(id);
        if (r.name() != null) m.setName(r.name());
        if (r.description() != null) m.setDescription(r.description());
        if (r.framework() != null) m.setFramework(r.framework());
        if (r.version() != null) m.setVersion(r.version());
        if (r.artifactUrl() != null) m.setArtifactUrl(r.artifactUrl());
        if (r.downloads() != null) m.setDownloads(r.downloads());
        if (r.tags() != null) m.setTags(new ArrayList<>(r.tags()));
        return toFull(modelRepository.save(m));
    }

    /** Supprime aussi (cascade JPA) les évaluations du modèle. */
    public Long deleteModel(Long id) {
        modelRepository.delete(findModel(id));
        return id;
    }

    private MLModel findModel(Long id) {
        return modelRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found: " + id));
    }

    private ListResponse<ModelPreview> toList(Page<MLModel> result, int page, int limit) {
        return new ListResponse<>(result.getContent().stream().map(this::toPreview).toList(),
                result.getTotalElements(), page, limit);
    }

    private ModelPreview toPreview(MLModel m) {
        String d = m.getDescription();
        if (d != null && d.length() > 50) d = d.substring(0, 50);
        return new ModelPreview(m.getId().toString(), m.getName(), d, m.getFramework(), m.getVersion(),
                m.getDownloads(), m.getTags(), m.getPublishDate(), toUserPreview(m.getOwner()));
    }

    private ModelFull toFull(MLModel m) {
        return new ModelFull(m.getId().toString(), m.getName(), m.getDescription(), m.getFramework(), m.getVersion(),
                m.getArtifactUrl(), m.getDownloads(), m.getTags(), m.getPublishDate(), toUserPreview(m.getOwner()));
    }

    private UserPreview toUserPreview(User u) {
        return new UserPreview(u.getId().toString(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture());
    }
}
