package br.com.ecorecicla.repository;

import br.com.ecorecicla.model.RegistroResiduo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistroResiduoRepository extends JpaRepository<RegistroResiduo, Long> {

    List<RegistroResiduo> findByEstadoIgnoreCase(String estado);

    List<RegistroResiduo> findByTaxaReciclagemGreaterThan(Double taxaReciclagem);

    List<RegistroResiduo> findByTaxaReciclagemLessThan(Double taxaReciclagem);
}
