# 📅 Agendamento de Laboratórios — IFPB

Bem-vindo(a)! Este é um sistema desktop para solucionar as reservas dos laboratórios do IFPB: **5 laboratórios**, turmas de **ensino médio e graduação** e vários professores, todos olhando a mesma agenda.

![Agenda semanal de um laboratório](docs/agenda-semana.png)

## ✨ O que o sistema faz

- **Agenda semanal por laboratório** e **visão do dia com todos os laboratórios lado a lado** (para achar rápido um lab livre).
- **Reserva em um clique**: clique num horário livre, escolha disciplina e turma, confirme.
- **Aula dupla/tripla**: reserva vários horários seguidos de uma vez, sem passar de um turno para o outro.
- **Repetição semanal**: "toda terça às 13h até o fim do semestre". As semanas que já estiverem ocupadas são puladas, e o sistema avisa quais foram.
- **Sem conflitos**. O sistema não deixa:
  - duas reservas no mesmo laboratório e horário;
  - o mesmo professor em dois laboratórios ao mesmo tempo;
  - a mesma turma em dois laboratórios ao mesmo tempo;
  - reservar horário que já passou ou no fim de semana.
- **Cores por nível de ensino** (médio, graduação, outros) e destaque das suas reservas.
- **Minhas reservas**: lista das suas reservas futuras, com cancelamento de várias de uma vez.
- **Cancelamento**: só quem fez a reserva ou a coordenação podem cancelar. Dá para cancelar um horário ou o agendamento inteiro.
- **Coordenação (administradores)**: renomeia ou cria laboratórios, gerencia turmas, promove professores, desativa cadastros e redefine senhas.
- **Vários computadores ao mesmo tempo**: com a pasta de dados num compartilhamento de rede, todos veem as mesmas reservas. A tela se atualiza sozinha a cada 15 s, e duas pessoas nunca conseguem reservar o mesmo horário, mesmo clicando no mesmo instante.
- **Segurança dos dados**: senhas guardadas com hash (PBKDF2), gravação atômica, backup diário automático (últimos 30 dias) e um arquivo danificado **nunca é sobrescrito**.

<p float="left">
  <img src="docs/agenda-dia.png" width="62%" alt="Visão do dia com todos os laboratórios">
  <img src="docs/nova-reserva.png" width="36%" alt="Formulário de nova reserva">
</p>

## 🚀 Como usar

Requisito: **Java 17 ou mais novo**.

```bash
./build.sh            # gera dist/agendamento-laboratorio.jar
java -jar dist/agendamento-laboratorio.jar
```

No Windows, use `build.bat` (ou rode a classe `ifpb.edu.br.main.App` pelo IntelliJ). O `.jar` gerado também abre com dois cliques.

**Primeiro acesso:** a primeira pessoa que criar conta vira **administradora**, de preferência alguém da coordenação. Depois:

1. Em **Administração**, ajuste os nomes dos 5 laboratórios e cadastre as turmas. Os professores também podem cadastrar turmas na hora de reservar.
2. Cada professor cria a própria conta e cadastra as suas disciplinas em **Minhas disciplinas**.
3. Pronto: clique num horário livre para reservar.

### Usando em vários computadores (rede)

Por padrão, os dados ficam na pasta `dados/`, ao lado do programa. Para todos compartilharem a mesma agenda, crie um `agendamento.properties` ao lado do `.jar`. Há um modelo em [`agendamento.properties.exemplo`](agendamento.properties.exemplo).

```properties
pasta.dados=//servidor-ifpb/compartilhado/agendamento-labs
```

Também dá para usar a variável de ambiente `AGENDAMENTO_DADOS` ou `java -Dagendamento.dados=... -jar ...`.

Dentro da pasta de dados ficam:

| Arquivo | Para quê |
|---|---|
| `dados.json` | Todas as informações (laboratórios, horários, professores, turmas, disciplinas, reservas) em JSON legível |
| `backups/` | Uma cópia por dia dos últimos 30 dias. Para restaurar, copie uma delas por cima de `dados.json` |
| `.trava` | Arquivo de controle usado para evitar gravações simultâneas. Pode ignorar |

### Horários de aula

A grade padrão parte dos horários que o projeto já usava. A primeira aula da tarde e o turno da noite são uma sugestão: **confira com o horário oficial do campus**.

- **Manhã**: 07:00–12:20 (6 aulas, intervalo às 09:30)
- **Tarde**: 13:00–17:30 (5 aulas, intervalo às 15:30)
- **Noite**: 19:00–22:30 (4 aulas)

Para ajustar, edite a lista `"horarios"` em `dados.json` com o programa fechado. Mude só `inicio`/`fim` e mantenha os `id` (as reservas apontam para eles).

## 🧪 Testes

```bash
./build.sh test
```

Os testes cobrem as regras de negócio: conflitos de laboratório, professor e turma, aula dupla, repetição semanal com semanas puladas, permissões de cancelamento e administração, senhas, persistência, acesso simultâneo por dois "computadores" e proteção contra arquivo danificado.

## 🗂️ Estrutura

```
src/ifpb/edu/br/main/
├── App.java                 ponto de entrada
├── model/                   entidades: Professor, Laboratorio, Turma, Disciplina, Reserva, HorarioAula...
├── dao/                     persistência: RepositorioDados (JSON + trava + backup), Json, ConversorJson
├── service/                 regras de negócio: ServicoAgenda, ServicoCadastros, ServicoAutenticacao
├── controller/              Controlador: o que as telas usam para falar com os serviços
└── view/                    interface Swing: telas, grade de horários, diálogos e tema visual
test/                        testes das regras (sem dependências externas)
```

As camadas só conversam "para baixo": a `view` usa o `controller`, que usa os `service`s, que usam o `dao`. As regras ficam todas nos serviços, então dá para trocar a interface (por uma versão web, por exemplo) sem reescrevê-las.

## 🛠️ Tecnologias

- **Java 17+** e **Swing**, sem bibliotecas externas: basta o JDK.
- Persistência em **JSON**, com leitor/escritor próprio e trava de arquivo para uso em rede.

---

🖤 Projeto acadêmico do IFPB.
