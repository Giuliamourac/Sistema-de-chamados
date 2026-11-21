package com.sabesp.chamados.repository;

import com.sabesp.chamados.model.Saq;
import com.sabesp.chamados.model.StatusSaq;
import com.sabesp.chamados.model.TipoSaq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SaqRepository extends JpaRepository<Saq, Integer> {

    List<Saq> findByStatusOrderByDataAberturaAsc(StatusSaq status);

    List<Saq> findByStatusAndTipoInOrderByDataAberturaAsc(StatusSaq status, Collection<TipoSaq> tipos);
}