package ma.inpt.mlregistry.dao;

import ma.inpt.mlregistry.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface ModelDAO extends JpaRepository<Model, UUID> {

    Page<Model> findAllByOwner_Id(UUID ownerId, Pageable pageable);

    List<Model> findAllByOwner_Id(UUID ownerId);

    @Query(value = "select distinct m from Model m join m.tags t where t = :tag",
           countQuery = "select count(distinct m) from Model m join m.tags t where t = :tag")
    Page<Model> findDistinctByTagsContaining(@Param("tag") String tag, Pageable pageable);

    @Query(value = "select distinct t from Model m join m.tags t order by t",
           countQuery = "select count(distinct t) from Model m join m.tags t")
    Page<String> findAllDistinctTags(Pageable pageable);
}