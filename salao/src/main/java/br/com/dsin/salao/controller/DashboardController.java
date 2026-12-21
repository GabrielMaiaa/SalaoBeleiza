package br.com.dsin.salao.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.dsin.salao.dto.HistoricoDTO;
import br.com.dsin.salao.services.DashboardService;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

	@Autowired
	private DashboardService service;

	@GetMapping
	public HistoricoDTO resumo() {
		return service.resumo();
	}
}
