package inpt.master.data.ai.modelregistry.repository;

import inpt.master.data.ai.modelregistry.entity.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationRepository
        extends JpaRepository<Evaluation, Long> {

    Page<Evaluation> findAllByOrderByPublishDateDesc(Pageable pageable);

    Page<Evaluation> findByModelIdOrderByPublishDateDesc(
            Long modelId, Pageable pageable);

    Page<Evaluation> findByAuthorIdOrderByPublishDateDesc(
            Long authorId, Pageable pageable);

    boolean existsByModelId(Long modelId);

    boolean existsByAuthorId(Long authorId);
}
