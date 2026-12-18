package ma.inpt.mlregistry.dao;

import ma.inpt.mlregistry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EvaluationDAO extends JpaRepository<Evaluation, UUID> {

    Page<Evaluation> findAllByAuthor_Id(UUID authorId, Pageable pageable);

    Page<Evaluation> findAllByModel_Id(UUID modelId, Pageable pageable);

    void deleteAllByAuthor_Id(UUID authorId);

    void deleteAllByModel_Id(UUID modelId);
}