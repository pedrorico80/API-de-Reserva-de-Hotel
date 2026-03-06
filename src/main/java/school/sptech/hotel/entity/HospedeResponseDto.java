package school.sptech.hotel.entity;

import java.time.LocalDate;
import java.util.UUID;

public class HospedeResponseDto {

    private UUID id;
    private String nome;
    private String email;
    private String telefone;
    private LocalDate dataNascimento;
    private LocalDate dataCadastro;

    public HospedeResponseDto() {
    }

    public HospedeResponseDto(UUID id,
                              String nome,
                              String email,
                              String telefone,
                              LocalDate dataNascimento,
                              LocalDate dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.dataNascimento = dataNascimento;
        this.dataCadastro = dataCadastro;
    }

    public UUID getId() {return id;}

    public void setId(UUID id) {this.id = id;}

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public LocalDate getDataCadastro() {return dataCadastro;}

    public void setDataCadastro(LocalDate dataCadastro) {this.dataCadastro = dataCadastro;}
}
