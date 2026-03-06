package school.sptech.hotel.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import school.sptech.hotel.entity.HospedeRequestDto;
import school.sptech.hotel.entity.HospedeResponseDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hospedes")
public class HospedeController {

    JdbcTemplate jdbcTemplate;
    public HospedeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------------------------------------------------------------------- 1
    @GetMapping
    public ResponseEntity<List<HospedeResponseDto>> listarHospedesAtivos(){
        String sql = """
                SELECT
                    id,
                    nome,
                    email,
                    telefone,
                    data_nascimento,
                    data_cadastro
                FROM hospede
                WHERE is_ativo = true;
        """;
        List<HospedeResponseDto> listaHospedes = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(HospedeResponseDto.class)
        );
        if (listaHospedes.isEmpty()) {return ResponseEntity.status(204).build();}
        return ResponseEntity.status(200).body(listaHospedes);
    }

    // ---------------------------------------------------------------------- 2
    @GetMapping("/{id}")
    public ResponseEntity<HospedeResponseDto> listarHospedeAtivoById(
            @PathVariable UUID id
    ){
        if (!hospedeExistsById(id)) {return ResponseEntity.status(404).build();}

        String sql = """
            SELECT
                id,
                nome,
                email,
                telefone,
                data_nascimento,
                data_cadastro
            FROM hospede
            WHERE is_ativo = true AND id = ?;
        """;
        HospedeResponseDto h = jdbcTemplate.queryForObject(
                sql,
                new BeanPropertyRowMapper<>(HospedeResponseDto.class),
                id
        );
        return ResponseEntity.status(200).body(h);
    }

    // ---------------------------------------------------------------------- 3
    @PostMapping
    public ResponseEntity<HospedeResponseDto> cadastrarHospede(
            @RequestBody HospedeRequestDto h
    ){
        if (!isBodyValido(h)) {return ResponseEntity.status(400).build();}
        if (!isEmailUnico(h.getEmail())) {return ResponseEntity.status(409).build();}

        String sqlInsert = """
            INSERT INTO hospede
            (id,nome,email,telefone,data_nascimento,is_ativo,data_cadastro)
            VALUES
            (?,?,?,?,?,?,?);
        """;
        UUID newId = UUID.randomUUID();
        int qtdLinhas = jdbcTemplate.update(
                sqlInsert,
                newId,
                h.getNome(),
                h.getEmail(),
                h.getTelefone(),
                h.getDataNascimento(),
                true,
                LocalDate.now()
        );

        if (qtdLinhas != 1) {return ResponseEntity.status(500).build();}

        String sqlSelect = "SELECT * FROM hospede WHERE id = ?;";
        HospedeResponseDto hospedeResponse = jdbcTemplate.queryForObject(
                sqlSelect,
                new BeanPropertyRowMapper<>(HospedeResponseDto.class),
                newId
        );
        return ResponseEntity.status(201).body(hospedeResponse);
    }

    // ---------------------------------------------------------------------- 4
    @PutMapping("/{id}")
    public ResponseEntity<HospedeResponseDto> atualizarHospedeById(
            @PathVariable("id") UUID id,
            @RequestBody HospedeRequestDto newHospede
    ){
        if (!hospedeExistsById(id)) {
            return ResponseEntity.status(404).build();
        }
        if(!isBodyValido(newHospede)){
            return ResponseEntity.status(400).build();
        }
        if(!isEmailMesmaConta(id, newHospede.getEmail())){
            return ResponseEntity.status(409).build();
        }

        String sqlUpdate = """
            UPDATE hospede
            SET nome = ?,
                email = ?,
                telefone = ?,
                data_nascimento = ?
            WHERE id = ?;
        """;

        int qtdLinhas = jdbcTemplate.update(
                sqlUpdate,
                newHospede.getNome(),
                newHospede.getEmail(),
                newHospede.getTelefone(),
                newHospede.getDataNascimento(),
                id
        );

        if (qtdLinhas != 1) {return ResponseEntity.status(500).build();}

        String sqlSelect = "SELECT * FROM hospede WHERE id = ?;";

        HospedeResponseDto h = jdbcTemplate.queryForObject(
                sqlSelect,
                new BeanPropertyRowMapper<>(HospedeResponseDto.class),
                id
        );
        return ResponseEntity.status(200).body(h);
    }

    // ---------------------------------------------------------------------- 5
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarById(@PathVariable UUID id){
        if (!hospedeExistsById(id)) return ResponseEntity.status(404).build();

        String sql = "UPDATE hospede SET is_ativo = false WHERE id = ?;";
        int qtdLinhas = jdbcTemplate.update(
                sql,
                id
        );
        if (qtdLinhas != 1) {
            return ResponseEntity.status(500).build();
        }
        return ResponseEntity.status(204).build();
    }

    // ---------------------------------------------------------------------- 6

    // ---------------------------------------------------------------------- MÉTODOS
    private Boolean hospedeExistsById(UUID id){
        String sql = "SELECT COUNT(*) FROM hospede WHERE is_ativo = true AND id = ?";
        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                id
        );
        return count == 1;
    }

    private Boolean isBodyValido(HospedeRequestDto h){
        return (
                h.getNome() != null && !h.getNome().isBlank()
                && h.getEmail() != null && !h.getEmail().isBlank()
                && h.getEmail().contains("@") && h.getEmail().contains(".")
                && h.getTelefone().length() == 11
                && h.getDataNascimento() != null
                && isDataNascimentoValida(h.getDataNascimento())

        );
    }

    private Boolean isDataNascimentoValida(LocalDate d){
        return d.isBefore(LocalDate.now());
    }

    private Boolean isEmailUnico(String email){
        String sql = "SELECT COUNT(*) FROM hospede WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql,Integer.class,email);
        return count == 0;
    }

    private Boolean isEmailMesmaConta(UUID id, String email){
        String sql = "SELECT COUNT(*) FROM hospede WHERE id = ? AND email = ?;";
        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                id,
                email
        );
        return (isEmailUnico(email) || count == 1);
    }

}
