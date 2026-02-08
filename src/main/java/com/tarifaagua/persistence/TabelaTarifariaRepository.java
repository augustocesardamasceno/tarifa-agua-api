package com.tarifaagua.persistence;

import com.tarifaagua.persistence.entity.TabelaTarifariaEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TabelaTarifariaRepository extends JpaRepository<TabelaTarifariaEntity, Long> {

    @Override
    @EntityGraph(attributePaths = {"categorias"})
    List<TabelaTarifariaEntity> findAll();

    @Override
    @EntityGraph(attributePaths = {"categorias"})
    Optional<TabelaTarifariaEntity> findById(Long id);

    @Query("""
            select t from TabelaTarifariaEntity t
            where t.vigente = true and t.deletedAt is null
            order by t.createdAt desc
            """)
    List<TabelaTarifariaEntity> buscarTabelaTarifariaVigente(Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update TabelaTarifariaEntity t set t.vigente = false where t.vigente = true and t.deletedAt is null")
    int desativarTodasVigentes();

    default Optional<TabelaTarifariaEntity> buscarTabelaTarifariaVigente() {
        return buscarTabelaTarifariaVigente(PageRequest.of(0, 1)).stream().findFirst();
    }
}
