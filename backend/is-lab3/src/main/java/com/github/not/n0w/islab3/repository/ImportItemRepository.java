package com.github.not.n0w.islab3.repository;

import com.github.not.n0w.islab3.model.core.ImportItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImportItemRepository extends CrudRepository<ImportItem, Integer> {
    List<ImportItem> findAllByOrderByIdDesc();
    List<ImportItem> findAllByUser_IdOrderByIdDesc(Integer id);

    @Query(value = """
            SELECT * FROM import_item
            WHERE id = :id AND status IN ('PENDING', 'FAILED') AND object_key IS NOT NULL
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<ImportItem> lockUnfinished(@Param("id") Integer id);

    @Query(value = """
            SELECT id FROM import_item
            WHERE object_key IS NOT NULL
              AND (status = 'FAILED' OR (status = 'PENDING' AND created_at < NOW() - INTERVAL '5 minutes'))
            """, nativeQuery = true)
    List<Integer> findUnfinishedIds();
}
