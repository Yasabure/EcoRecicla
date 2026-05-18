package br.com.ecorecicla.service;

import br.com.ecorecicla.model.RegistroResiduo;
import br.com.ecorecicla.repository.RegistroResiduoRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RegistroResiduoServiceImpl implements IRegistroResiduoService {

    private final RegistroResiduoRepository repository;

    @Autowired
    public RegistroResiduoServiceImpl(RegistroResiduoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<RegistroResiduo> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Optional<RegistroResiduo> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<RegistroResiduo> buscarPorEstado(String estado) {
        return repository.findByEstadoIgnoreCase(estado);
    }

    @Override
    public List<RegistroResiduo> buscarComTaxaAbaixoDaMeta(Double meta) {
        return repository.findByTaxaReciclagemLessThan(meta);
    }

    @Override
    public List<RegistroResiduo> buscarComTaxaAcimaDe(Double taxa) {
        return repository.findByTaxaReciclagemGreaterThan(taxa);
    }

    @Override
    public RegistroResiduo salvar(RegistroResiduo registroResiduo) {
        // normaliza antes de salvar pra evitar duplicatas tipo "sp" e "SP"
        registroResiduo.setEstado(registroResiduo.getEstado().trim().toUpperCase());
        registroResiduo.setMunicipio(registroResiduo.getMunicipio().trim());
        return repository.save(registroResiduo);
    }

    @Override
    public Optional<RegistroResiduo> atualizar(Long id, RegistroResiduo dadosAtualizados) {
        return repository.findById(id).map(registroExistente -> {
            registroExistente.setMunicipio(dadosAtualizados.getMunicipio().trim());
            registroExistente.setEstado(dadosAtualizados.getEstado().trim().toUpperCase());
            registroExistente.setQuantidadeGerada(dadosAtualizados.getQuantidadeGerada());
            registroExistente.setTaxaReciclagem(dadosAtualizados.getTaxaReciclagem());
            registroExistente.setAno(dadosAtualizados.getAno());
            return repository.save(registroExistente);
        });
    }

    @Override
    public boolean excluir(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    @Override
    public List<RegistroResiduo> carregarCsvInicial() throws IOException, CsvException {
        // evita recarregar o CSV toda vez que a aplicação sobe
        if (repository.count() > 0) {
            return repository.findAll();
        }

        ClassPathResource resource = new ClassPathResource("dados/residuos.csv");
        List<RegistroResiduo> registros = new ArrayList<>();

        try (CSVReader csvReader = new CSVReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            List<String[]> linhas = csvReader.readAll();

            for (int i = 1; i < linhas.size(); i++) {
                String[] linha = linhas.get(i);
                RegistroResiduo registro = new RegistroResiduo(
                        linha[0],
                        linha[1].toUpperCase(),
                        Double.parseDouble(linha[2]),
                        Double.parseDouble(linha[3]),
                        Integer.parseInt(linha[4])
                );
                registros.add(registro);
            }
        }

        return repository.saveAll(registros);
    }
}
