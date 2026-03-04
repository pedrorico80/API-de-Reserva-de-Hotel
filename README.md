# 🏨 Atividade – API de Reserva de Hotel

###### ***** Enunciado feito com base em um exercício disponibilizado pela faculdade
### (Spring Boot + JdbcTemplate + H2)

### 🎯 Objetivo
Desenvolver uma API REST para gerenciamento de hóspedes, quartos e reservas, implementando um CRUD completo, utilizando Spring Boot, JdbcTemplate e banco H2.


# ⚠️ Atenção

#### Antes de iniciar o desenvolvimento:
* Leia todo o enunciado com atenção;
* Utilize apenas o que foi visto em aula;
* Não utilize bibliotecas externas além das já configuradas;
* O foco é correta implementação dos endpoints, regras de negócio, SQL e códigos HTTP.

# 📌 Requisitos Gerais
* A aplicação deve rodar em:
http://localhost:8080

* Recursos principais:
```
/hospedes
/quartos
/reservas
```
* As respostas devem usar códigos HTTP adequados.
* Em casos de erro, retorne apenas o status correto, sem objetos detalhados.



# 🧍 Hóspedes

### 📂 Modelo

| Campo            | Tipo    |
|:-----------------|:--------|
| id               | uuid    |
| nome             | string  |
| email            | string  |
| telefone         | string  |
| dataNascimento   | date    |
| isAtivo          | boolean |
| dataCadastro     | date    |



# 1️⃣ Listar hóspedes ativos
### GET ```/hospedes```
#### ✔ Retorna todos os hóspedes ativos.
#### ❌ Se não houver registros, retornar status adequado.




# 2️⃣ Buscar hóspede por ID
### GET ```/hospedes/{id}```
#### ✔ Retorna hóspede ativo pelo ID.
#### ❌ Se não existir ou estiver inativo → status adequado.



# 3️⃣ Cadastrar hóspede

### POST ```/hospedes```

### Validações:
* Nome: não pode ser vazio ou nulo
* Email:
  * não pode ser vazio
  * deve conter @ e .
  * deve ser único
* Telefone:
  * deve conter 11 caracteres numéricos
* Data nascimento:
  * não pode ser nula
  * deve estar no passado

### Regras automáticas:
* ```isAtivo = true```
* ```dataCadastro = data atual```



# 4️⃣ Atualizar hóspede

### PUT ```/hospedes/{id}```
### Regras:
* ID deve existir e estar ativo
* Todas validações de cadastro devem ser reaplicadas
* Não pode alterar:
  * id
  * isAtivo
  * dataCadastro


# 5️⃣ Excluir hóspede (exclusão lógica)

### DELETE ```/hospedes/{id}```

#### ✔ Apenas desativar (isAtivo = false)
#### ❌ Não remover do banco



# 6️⃣ Busca dinâmica de hóspedes

### GET ```/hospedes/search```

### Parâmetros:
| Parâmetro           | Descrição                        |
|---------------------|----------------------------------|
| nome                | busca parcial e case-insensitive |
| isAtivo             | true / false                     |
| dataNascimentoAntes | data                             |

### Exemplos:
```
/hospedes/search?nome=joao
/hospedes/search?isAtivo=true
/hospedes/search?dataNascimentoAntes=2000-01-01
```

#### ✔ Filtros combináveis
#### ❌ Nenhum resultado → status adequado



# 🏨 Quartos

### 📂 Modelo

| Campo         | Tipo      |
|:--------------|:----------|
| id            | uuid      |
| numero        | integer   |
| tipo          | string    |
| valorDiaria   | decimal   |
| isDisponivel  | boolean   |



# 7️⃣ Cadastrar quarto

### POST ```/quartos```

### Validações:
* Número:
  * não pode ser nulo
  * deve ser único
* Tipo:
  * não pode ser vazio
* Valor diária:
  * maior que zero

### Regra:
* Quarto inicia como disponível


# 8️⃣ Listar quartos disponíveis

### GET ```/quartos/disponiveis```

#### ✔ Retorna apenas quartos disponíveis
#### ❌ Nenhum → status adequado



# 📅 Reservas

### 📂 Modelo

| Campo        | Tipo    |
|--------------|---------|
| id           | uuid    |
| hospede_id   | uuid    |
| quarto_id    | uuid    |
| dataEntrada  | date    |
| dataSaida    | date    | 
| valorTotal   | decimal |


# 9️⃣ Criar reserva

### POST ```/reservas```

### Exemplo:
```
{
"hospedeId": "uuid",
"quartoId": "uuid",
"dataEntrada": "2026-03-10",
"dataSaida": "2026-03-15"
}
```
### Regras obrigatórias:

* Hóspede deve existir e estar ativo
* Quarto deve existir e estar disponível
* Data entrada:
  * deve ser futura
* Data saída:
  * deve ser posterior à data de entrada

### Regras automáticas:

* Calcular: ```valorTotal = quantidade de dias * valorDiaria```

* Ao criar reserva:
  * quarto deve virar indisponível

# 🔟 Listar reservas com dados completos

### GET ```/reservas```

### Retornar:
* Dados da reserva
* Nome do hóspede
* Número do quarto
* Valor total

# 1️⃣1️⃣ Relatório financeiro por mês

### GET ```/reservas/relatorio-mensal```

### Retornar:
* Mês / Ano
* Total faturado
* Total de reservas

### Exemplo:
```
[
    {
        "mes": "2026-03",
        "totalReservas": 18,
        "faturamento": 24500.00
    }
]
```
### 📌 Usar:
* GROUP BY
* COUNT
* SUM

# 🔥 Desafios extras
* Bloquear reserva se houver sobreposição de datas no mesmo quarto
* Criar endpoint: ```GET /reservas/hospede/{id}```
* Criar cancelamento de reserva que libera o quarto novamente