package inpt.master.data.ai.modelregistry.repository;

import inpt.master.data.ai.modelregistry.entity.MLModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ModelRepository extends JpaRepository<MLModel, Long> {

    @Override
    @EntityGraph(attributePaths = {"tags", "owner"})
    Page<MLModel> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"tags", "owner"})
    Optional<MLModel> findById(Long id);

    @EntityGraph(attributePaths = {"tags", "owner"})
    Page<MLModel> findAllByOrderByPublishDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"tags", "owner"})
    Page<MLModel> findByOwnerIdOrderByPublishDateDesc(
            Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = {"tags", "owner"})
    Page<MLModel> findDistinctByTagsContainingOrderByPublishDateDesc(
            String tag, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("select distinct t from MLModel m join m.tags t order by t")
    java.util.List<String> findAllTags();

    boolean existsByOwnerId(Long ownerId);
}
