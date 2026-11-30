package br.com.livrariamm.config;

import br.com.livrariamm.model.Cliente;
import br.com.livrariamm.model.Produto;
import br.com.livrariamm.repository.ClienteRepository;
import br.com.livrariamm.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Na primeira vez que a API sobe (banco vazio), cadastra os 10 livros da loja
 * e um cliente de teste. Os códigos 1..10 batem com as capas public/1.jpg ... 10.jpg do front.
 */
@Component
public class CargaInicial implements CommandLineRunner {

    private final ProdutoRepository repo;
    private final ClienteRepository clientes;
    private final BCryptPasswordEncoder encoder;

    public CargaInicial(ProdutoRepository repo, ClienteRepository clientes, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.clientes = clientes;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (clientes.count() == 0) {
            Cliente teste = new Cliente();
            teste.setNome("Cliente Teste");
            teste.setEmail("teste@livraria.com");
            teste.setSenha(encoder.encode("Teste@123"));
            teste.setCpf("123.456.789-09");
            teste.setTelefone("(11) 99999-9999");
            clientes.save(teste);
        }

        if (repo.count() > 0) return;

        livro("Hábitos Atômicos", "James Clear",
                "Um método prático para criar bons hábitos e abandonar os ruins, com pequenas mudanças no dia a dia.",
                69.90, 54.90, 25, 1);
        livro("O Pequeno Príncipe", "Antoine de Saint-Exupéry",
                "O clássico sobre um pequeno príncipe que viaja entre planetas e fala sobre amizade e sobre o que é essencial.",
                29.90, 0.00, 40, 1);
        livro("É Assim que Acaba", "Colleen Hoover",
                "Romance sobre Lily, uma jovem que precisa tomar decisões difíceis sobre o amor e sobre a própria vida.",
                49.90, 39.90, 18, 1);
        livro("Pai Rico, Pai Pobre", "Robert T. Kiyosaki",
                "Lições de educação financeira contadas a partir de dois pais com visões opostas sobre dinheiro.",
                59.90, 0.00, 22, 0);
        livro("A Biblioteca da Meia-Noite", "Matt Haig",
                "Entre a vida e a morte, Nora encontra uma biblioteca onde cada livro é uma versão diferente da sua vida.",
                54.90, 44.90, 15, 1);
        livro("Dom Casmurro", "Machado de Assis",
                "Bentinho conta a sua história com Capitu e a dúvida que atravessa gerações de leitores.",
                24.90, 0.00, 30, 0);
        livro("O Hobbit", "J.R.R. Tolkien",
                "Bilbo Bolseiro deixa a vida tranquila no Condado para uma aventura com anões e um dragão.",
                64.90, 0.00, 10, 0);
        livro("1984", "George Orwell",
                "Distopia sobre um governo que vigia tudo e todos, onde até os pensamentos são controlados.",
                39.90, 34.90, 20, 1);
        livro("Torto Arado", "Itamar Vieira Junior",
                "A história de duas irmãs no sertão da Bahia, marcada pela terra, pela família e pela luta por direitos.",
                59.90, 0.00, 12, 0);
        livro("A Psicologia Financeira", "Morgan Housel",
                "Histórias curtas que mostram como o comportamento pesa mais nas finanças do que a matemática.",
                54.90, 49.90, 16, 0);
    }

    private void livro(String nome, String autor, String descritivo,
                       double valor, double valorPromo, int estoque, int destaque) {
        Produto p = new Produto();
        p.setNome(nome);
        p.setAutor(autor);
        p.setDescritivo(descritivo);
        p.setValor(valor);
        p.setValorPromo(valorPromo);
        p.setEstoque(estoque);
        p.setDestaque(destaque);
        repo.save(p);
    }
}
