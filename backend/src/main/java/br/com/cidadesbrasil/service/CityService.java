package br.com.cidadesbrasil.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CityService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CityService.class);

    public record StoryDto(
            Long id,
            String title,
            String content,
            String authorName,
            String createdAt
    ) {}

    public record CityDto(
            Long id,
            String name,
            String stateUf,
            String region,
            int foundedYear,
            String summary,
            String historyText,
            String curiosities,
            String landmarks,
            String contributedBy,
            int storyCount,
            List<StoryDto> stories
    ) {}

    private final JdbcTemplate jdbc;

    public CityService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer existing = jdbc.queryForObject("SELECT COUNT(*) FROM cities", Integer.class);
        if (existing != null && existing > 0) return;

        String now = Instant.now().toString();
        long ouroPreto = insertCity(
                "Ouro Preto", "MG", "Sudeste", 1711,
                "Antiga Vila Rica, coração do Ciclo do Ouro e palco da Inconfidência Mineira.",
                "Fundada a partir de arraiais de bandeirantes no final do século XVII, Vila Rica tornou-se a capital da capitania de Minas Gerais e um dos maiores centros urbanos das Américas no século XVIII. Seu conjunto arquitetônico barroco, marcado pelas obras de Aleijadinho e Mestre Ataíde, foi o primeiro bem brasileiro declarado Patrimônio Mundial pela UNESCO em 1980.",
                "O nome 'Ouro Preto' vem das pedras de ouro recobertas por óxido de ferro escuro encontradas nos córregos da região.",
                "Igreja de São Francisco de Assis, Praça Tiradentes, Museu da Inconfidência",
                "Acervo Inicial", now
        );

        insertCity(
                "Salvador", "BA", "Nordeste", 1549,
                "Primeira capital do Brasil, berço de rica herança afro-brasileira e arquitetura colonial.",
                "Fundada por Tomé de Sousa em 1549 sob o nome de São Salvador da Bahia de Todos os Santos, foi sede da administração colonial portuguesa até 1763. Construída em dois níveis (Cidade Alta e Cidade Baixa) para defesa estratégica, tornou-se referência cultural, musical, gastronômica e religiosa no país.",
                "O Elevador Lacerda, inaugurado em 1873, foi o primeiro elevador urbano do mundo.",
                "Pelourinho, Elevador Lacerda, Farol da Barra, Igreja do Bonfim",
                "Acervo Inicial", now
        );

        insertCity(
                "Manaus", "AM", "Norte", 1669,
                "Metrópole no coração da Floresta Amazônica e símbolo do Ciclo da Borracha.",
                "Originada ao redor do Forte de São José do Rio Negro em 1669, Manaus viveu uma transformação urbana impressionante no final do século XIX durante a chamada Belle Époque amazônica, impulsionada pela exportação da borracha. Foi uma das primeiras cidades brasileiras a ter energia elétrica e bondes elétricos.",
                "O famoso Encontro das Águas ocorre onde os rios Negro e Solimões correm lado a lado por quilômetros sem se misturar.",
                "Teatro Amazonas, Mercado Adolpho Lisboa, Encontro das Águas",
                "Acervo Inicial", now
        );

        insertCity(
                "Cidade de Goiás", "GO", "Centro-Oeste", 1727,
                "Antiga Vila Boa de Goiás, berço histórico do estado e terra da poetisa Cora Coralina.",
                "Surgida durante o avanço dos bandeirantes em busca de ouro no interior do Brasil, Vila Boa foi capital de Goiás por mais de dois séculos até a inauguração de Goiânia na década de 1930. Preserva ruas de pedra, igrejas coloniais e forte tradição cultural, sendo Patrimônio Mundial pela UNESCO.",
                "A Casa de Cora Coralina, às margens do Rio Vermelho, guarda os manuscritos e doces cristalizados da poetisa.",
                "Museu Casa de Cora Coralina, Chafariz de Cauda, Igreja da Boa Morte",
                "Acervo Inicial", now
        );

        insertCity(
                "Gramado", "RS", "Sul", 1954,
                "Cidade serrana marcada pela imigração europeia e pelo tradicional Festival de Cinema.",
                "Colonizada inicialmente por imigrantes açorianos e posteriormente por famílias alemãs e italianas no final do século XIX, Gramado emancipou-se em 1954. O clima ameno da Serra Gaúcha e a preservação das tradições europeias transformaram o município em um dos principais destinos culturais e turísticos do país.",
                "O nome nasceu de um pequeno campo de grama verde onde tropeiros costumavam descansar durante as travessias da serra.",
                "Lago Negro, Palácio dos Festivais, Rua Coberta, Igreja Matriz São Pedro",
                "Acervo Inicial", now
        );

        insertCity(
                "Olinda", "PE", "Nordeste", 1535,
                "Uma das cidades mais antigas do Brasil, famosa pelas ladeiras coloridas e pelo frevo.",
                "Fundada por Duarte Coelho em 1535, Olinda prosperou rapidamente com a economia açucareira no século XVI. Após ser incendiada durante as invasões holandesas em 1631, foi reconstruída e preservou um dos mais belos conjuntos barrocos e casarios coloniais do país.",
                "Segundo a tradição popular, o nome viria da exclamação de Duarte Coelho ao ver a colina: 'Ó linda situação para se construir uma vila!'.",
                "Alto da Sé, Mosteiro de São Bento, Ladeiras do Sítio Histórico",
                "Acervo Inicial", now
        );

        jdbc.update("""
                INSERT INTO city_stories (city_id, title, content, author_name, created_at)
                VALUES (?, 'As repúblicas estudantis históricas', 'Muitos casarões coloniais do centro de Ouro Preto funcionam há décadas como repúblicas federais ligadas à UFOP, mantendo viva a tradição estudantil e cultural da cidade.', 'Pesquisador Local', ?)
                """, ouroPreto, now);

        log.info("Histórias das Cidades do Brasil: 6 cidades iniciais carregadas no SQLite.");
    }

    private long insertCity(
            String name, String uf, String region, int year, String summary,
            String history, String curiosities, String landmarks, String by, String now
    ) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO cities (name, state_uf, region, founded_year, summary, history_text, curiosities, landmarks, contributed_by, created_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, uf);
            ps.setString(3, region);
            ps.setInt(4, year);
            ps.setString(5, summary);
            ps.setString(6, history);
            ps.setString(7, curiosities);
            ps.setString(8, landmarks);
            ps.setString(9, by);
            ps.setString(10, now);
            return ps;
        }, kh);
        return kh.getKey() != null ? kh.getKey().longValue() : 0L;
    }

    public Map<String, Object> getStats() {
        Integer cities = jdbc.queryForObject("SELECT COUNT(*) FROM cities", Integer.class);
        Integer stories = jdbc.queryForObject("SELECT COUNT(*) FROM city_stories", Integer.class);
        Integer states = jdbc.queryForObject("SELECT COUNT(DISTINCT state_uf) FROM cities", Integer.class);
        return Map.of(
                "status", "ok",
                "totalCities", cities != null ? cities : 0,
                "totalStories", stories != null ? stories : 0,
                "statesCovered", states != null ? states : 0
        );
    }

    public List<CityDto> listCities(String region, String search) {
        StringBuilder sql = new StringBuilder("""
                SELECT c.*, COUNT(s.id) AS story_count
                FROM cities c
                LEFT JOIN city_stories s ON s.city_id = c.id
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (region != null && !region.isBlank() && !"TODAS".equalsIgnoreCase(region)) {
            sql.append(" AND c.region = ?");
            params.add(region.trim());
        }
        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(c.name) LIKE ? OR LOWER(c.state_uf) LIKE ? OR LOWER(c.summary) LIKE ?)");
            String q = "%" + search.trim().toLowerCase() + "%";
            params.add(q);
            params.add(q);
            params.add(q);
        }
        sql.append(" GROUP BY c.id ORDER BY c.name ASC");

        return jdbc.query(sql.toString(), (rs, n) -> new CityDto(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("state_uf"),
                rs.getString("region"),
                rs.getInt("founded_year"),
                rs.getString("summary"),
                rs.getString("history_text"),
                rs.getString("curiosities"),
                rs.getString("landmarks"),
                rs.getString("contributed_by"),
                rs.getInt("story_count"),
                List.of()
        ), params.toArray());
    }

    public CityDto getCity(Long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM cities WHERE id = ?", id);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cidade não encontrada.");
        }
        Map<String, Object> r = rows.get(0);
        List<StoryDto> stories = jdbc.query("""
                SELECT id, title, content, author_name, created_at
                FROM city_stories WHERE city_id = ? ORDER BY id DESC
                """, (rs, n) -> new StoryDto(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("content"),
                rs.getString("author_name"),
                rs.getString("created_at")
        ), id);

        return new CityDto(
                ((Number) r.get("id")).longValue(),
                (String) r.get("name"),
                (String) r.get("state_uf"),
                (String) r.get("region"),
                ((Number) r.get("founded_year")).intValue(),
                (String) r.get("summary"),
                (String) r.get("history_text"),
                (String) r.get("curiosities"),
                (String) r.get("landmarks"),
                (String) r.get("contributed_by"),
                stories.size(),
                stories
        );
    }

    public CityDto createCity(
            String name, String stateUf, String region, Integer foundedYear,
            String summary, String historyText, String curiosities, String landmarks, String contributedBy
    ) {
        if (name == null || name.isBlank() || stateUf == null || stateUf.isBlank() || historyText == null || historyText.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome, UF e história da cidade são obrigatórios.");
        }
        long id = insertCity(
                name.trim(),
                stateUf.trim().toUpperCase(),
                region != null && !region.isBlank() ? region.trim() : "Sudeste",
                foundedYear != null ? foundedYear : 1900,
                summary != null && !summary.isBlank() ? summary.trim() : historyText.substring(0, Math.min(120, historyText.length())),
                historyText.trim(),
                curiosities != null ? curiosities.trim() : "",
                landmarks != null ? landmarks.trim() : "",
                (contributedBy == null || contributedBy.isBlank()) ? "Colaborador" : contributedBy.trim(),
                Instant.now().toString()
        );
        return getCity(id);
    }

    public CityDto addStory(Long cityId, String title, String content, String authorName) {
        Integer exists = jdbc.queryForObject("SELECT COUNT(*) FROM cities WHERE id = ?", Integer.class, cityId);
        if (exists == null || exists == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cidade não encontrada.");
        }
        if (title == null || title.isBlank() || content == null || content.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Título e relato são obrigatórios.");
        }
        jdbc.update("""
                INSERT INTO city_stories (city_id, title, content, author_name, created_at)
                VALUES (?, ?, ?, ?, ?)
                """,
                cityId,
                title.trim(),
                content.trim(),
                (authorName == null || authorName.isBlank()) ? "Morador / Colaborador" : authorName.trim(),
                Instant.now().toString()
        );
        return getCity(cityId);
    }
}
