package br.com.dsin.salao.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.dsin.salao.model.Servico;
import br.com.dsin.salao.model.Usuario;
import br.com.dsin.salao.model.enums.PerfilUsuario;
import br.com.dsin.salao.repository.ServicoRepository;
import br.com.dsin.salao.repository.UsuarioRepository;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner carregarDadosIniciais(UsuarioRepository usuarios, ServicoRepository servicos,
			PasswordEncoder encoder) {
		return args -> {
			if (!usuarios.existsByEmailIgnoreCase("admin@salao.com")) {
				Usuario admin = new Usuario();
				admin.setNome("Leila");
				admin.setEmail("admin@salao.com");
				admin.setSenha(encoder.encode("admin123"));
				admin.setTelefone("(18) 99639-3030");
				admin.setPerfil(PerfilUsuario.ADMIN);
				admin.setAtivo(true);
				usuarios.save(admin);
			}
			if (servicos.count() == 0) {
				criar(servicos, "Corte feminino", "Corte com lavagem", "80.00", 60);
				criar(servicos, "Escova", "Escova modelada", "50.00", 40);
				criar(servicos, "Hidratação", "Hidratação profunda", "90.00", 50);
			}
		};
	}

	private void criar(ServicoRepository repo, String nome, String desc, String valor, int minutos) {
		Servico s = new Servico();
		s.setNome(nome);
		s.setDescricao(desc);
		s.setValor(new BigDecimal(valor));
		s.setDuracaoMinutos(minutos);
		s.setAtivo(true);
		repo.save(s);
	}
}
