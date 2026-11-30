package br.com.livrariamm.controller;

import br.com.livrariamm.model.Cliente;
import br.com.livrariamm.repository.ClienteRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;

@RestController
@RequestMapping("/api/cliente")
public class ClienteController {

    private final ClienteRepository repo;
    private final BCryptPasswordEncoder encoder;

    public ClienteController(ClienteRepository repo, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping("/{codigo}")
    public Cliente carregar(@PathVariable int codigo) {
        return repo.findById(codigo).orElse(Cliente.vazio());
    }

    /** Cadastro. Devolve o cliente com código > 0, ou código 0 se o e-mail já existe / faltam dados. */
    @PostMapping
    @Transactional
    public Cliente gravar(@RequestBody Cliente obj) {
        String email = normalizar(obj.getEmail());
        if (email.isEmpty() || obj.getSenha() == null || obj.getSenha().isBlank()) {
            return Cliente.vazio();
        }
        if (repo.findByEmail(email) != null) {
            return Cliente.vazio();
        }
        Cliente novo = new Cliente();
        novo.setNome(obj.getNome());
        novo.setEmail(email);
        novo.setCpf(obj.getCpf());
        novo.setTelefone(obj.getTelefone());
        novo.setEndereco(obj.getEndereco());
        novo.setSenha(encoder.encode(obj.getSenha()));
        novo.setAtivo(1);
        return repo.save(novo);
    }

    /** Alteração. A senha só muda se vier preenchida. */
    @PutMapping
    @Transactional
    public Cliente alterar(@RequestBody Cliente obj) {
        Cliente atual = obj.getCodigo() == null ? null : repo.findById(obj.getCodigo()).orElse(null);
        if (atual == null) {
            return Cliente.vazio();
        }
        String email = normalizar(obj.getEmail());
        Cliente dono = repo.findByEmail(email);
        if (email.isEmpty() || (dono != null && !dono.getCodigo().equals(atual.getCodigo()))) {
            return Cliente.vazio();
        }
        atual.setNome(obj.getNome());
        atual.setEmail(email);
        atual.setCpf(obj.getCpf());
        atual.setTelefone(obj.getTelefone());
        atual.setEndereco(obj.getEndereco());
        atual.setAtivo(obj.getAtivo());
        if (obj.getSenha() != null && !obj.getSenha().isBlank()) {
            atual.setSenha(encoder.encode(obj.getSenha()));
        }
        return repo.save(atual);
    }

    @DeleteMapping("/{codigo}")
    @Transactional
    public String remover(@PathVariable int codigo) {
        if (!repo.existsById(codigo)) {
            return "Cliente não existe!";
        }
        repo.deleteById(codigo);
        return "Cliente removido com sucesso!";
    }

    /** Login: devolve o cliente (sem a senha) ou um cliente com código 0. */
    @PostMapping("/login")
    public Cliente login(@RequestBody Cliente obj) {
        Cliente c = repo.findByEmail(normalizar(obj.getEmail()));
        if (c == null || c.getAtivo() != 1 || obj.getSenha() == null
                || !encoder.matches(obj.getSenha(), c.getSenha())) {
            return Cliente.vazio();
        }
        return c;
    }

    /**
     * Esqueci a senha: gera uma senha temporária.
     * Como o trabalho não envia e-mail, a senha temporária volta na própria mensagem.
     */
    @PatchMapping("/resetarSenha")
    @Transactional
    public String resetarSenha(@RequestBody Cliente obj) {
        Cliente c = repo.findByEmail(normalizar(obj.getEmail()));
        if (c == null) {
            return "E-mail não cadastrado!";
        }
        String temporaria = gerarSenhaTemporaria();
        c.setSenha(encoder.encode(temporaria));
        repo.save(c);
        return "Senha temporária definida! Sua senha temporária é " + temporaria + " (use-a para entrar no login).";
    }

    /** Alterar senha: o front manda a senha temporária (ou atual) no campo cpf e a nova no campo senha. */
    @PatchMapping("/alterarSenha")
    @Transactional
    public String alterarSenha(@RequestBody Cliente obj) {
        Cliente c = repo.findByEmail(normalizar(obj.getEmail()));
        if (c == null || obj.getCpf() == null || !encoder.matches(obj.getCpf(), c.getSenha())) {
            return "E-mail ou senha temporária inválidos!";
        }
        if (obj.getSenha() == null || obj.getSenha().length() < 8) {
            return "A nova senha precisa ter no mínimo 8 caracteres!";
        }
        c.setSenha(encoder.encode(obj.getSenha()));
        repo.save(c);
        return "Senha alterada com sucesso!";
    }

    private String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String gerarSenhaTemporaria() {
        String letras = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(letras.charAt(random.nextInt(letras.length())));
        }
        return sb.toString();
    }
}
