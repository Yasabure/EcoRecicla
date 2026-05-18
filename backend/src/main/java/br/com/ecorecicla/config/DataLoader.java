package br.com.ecorecicla.config;

import br.com.ecorecicla.service.IRegistroResiduoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final IRegistroResiduoService service;

    @Autowired
    public DataLoader(IRegistroResiduoService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) throws Exception {
        service.carregarCsvInicial();
    }
}
