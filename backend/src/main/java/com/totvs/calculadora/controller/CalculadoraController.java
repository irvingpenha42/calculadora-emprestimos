package com.totvs.calculadora.controller;

import com.totvs.calculadora.dto.CalculoRequest;
import com.totvs.calculadora.dto.LinhaResultado;
import com.totvs.calculadora.service.CalculadoraService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * Endpoint REST da calculadora de emprestimos.
 */
@RestController
@RequestMapping("/api/calculadora")
@CrossOrigin(origins = "*")
public class CalculadoraController {

    private final CalculadoraService calculadoraService;

    public CalculadoraController(CalculadoraService calculadoraService) {
        this.calculadoraService = calculadoraService;
    }

    /**
     * Calcula a tabela de amortizacao do emprestimo.
     */
    @PostMapping("/calcular")
    public ResponseEntity<List<LinhaResultado>> calcular(@Valid @RequestBody CalculoRequest request) {
        return ResponseEntity.ok(calculadoraService.calcular(request));
    }
}
