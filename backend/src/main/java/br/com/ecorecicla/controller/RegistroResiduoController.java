package br.com.ecorecicla.controller;

import br.com.ecorecicla.model.RegistroResiduo;
import br.com.ecorecicla.service.IRegistroResiduoService;
import com.opencsv.exceptions.CsvException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/registros")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"})
public class RegistroResiduoController {

    private final IRegistroResiduoService service;

    @Autowired
    public RegistroResiduoController(IRegistroResiduoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<RegistroResiduo>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroResiduo> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<RegistroResiduo>> buscarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(service.buscarPorEstado(estado));
    }

    // meta padrão de 30% conforme critério definido no trabalho
    @GetMapping("/abaixo-meta")
    public ResponseEntity<List<RegistroResiduo>> buscarAbaixoDaMeta(@RequestParam(defaultValue = "30") Double meta) {
        return ResponseEntity.ok(service.buscarComTaxaAbaixoDaMeta(meta));
    }

    @GetMapping("/acima-taxa")
    public ResponseEntity<List<RegistroResiduo>> buscarAcimaDaTaxa(@RequestParam Double taxa) {
        return ResponseEntity.ok(service.buscarComTaxaAcimaDe(taxa));
    }

    @PostMapping
    public ResponseEntity<RegistroResiduo> cadastrar(@Valid @RequestBody RegistroResiduo registroResiduo) {
        RegistroResiduo registroSalvo = service.salvar(registroResiduo);
        return ResponseEntity.status(HttpStatus.CREATED).body(registroSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RegistroResiduo> atualizar(@PathVariable Long id, @Valid @RequestBody RegistroResiduo registroResiduo) {
        return service.atualizar(id, registroResiduo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!service.excluir(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/carga-csv")
    public ResponseEntity<List<RegistroResiduo>> carregarCsv() throws IOException, CsvException {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.carregarCsvInicial());
    }
}
