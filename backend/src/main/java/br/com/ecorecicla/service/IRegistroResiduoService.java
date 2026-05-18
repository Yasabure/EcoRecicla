package br.com.ecorecicla.service;

import br.com.ecorecicla.model.RegistroResiduo;
import com.opencsv.exceptions.CsvException;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface IRegistroResiduoService {

    List<RegistroResiduo> listarTodos();

    Optional<RegistroResiduo> buscarPorId(Long id);

    List<RegistroResiduo> buscarPorEstado(String estado);

    List<RegistroResiduo> buscarComTaxaAbaixoDaMeta(Double meta);

    List<RegistroResiduo> buscarComTaxaAcimaDe(Double taxa);

    RegistroResiduo salvar(RegistroResiduo registroResiduo);

    Optional<RegistroResiduo> atualizar(Long id, RegistroResiduo dadosAtualizados);

    boolean excluir(Long id);

    List<RegistroResiduo> carregarCsvInicial() throws IOException, CsvException;
}
