# Requisitos

## Requisitos Funcionais

### Cadastro e Autenticação

#### - US001 - Cadastro de Solicitante
**História:**  
Como Visitante  
eu quero me cadastrar como Solicitante  
para poder postar missões no quadro da guilda.

**Regras de Negócio:**
* **RN01:** O formulário deve conter os campos: Nome completo, E-mail, Cidade, Senha e Confirmar Senha.
* **RN02:** A senha inserida deve respeitar a política de segurança do sistema descrita no documento RNF001.

**Critérios de Aceite:**

**Cenário 1: Cadastro com sucesso**  
Dado que o usuário preencheu todos os campos obrigatórios com dados válidos e senhas coincidentes,  
Quando ele clicar em "Cadastrar",  
Então o sistema deve criar a conta do usuário  
E direcioná-lo para a tela de login com uma mensagem de sucesso.

**Cenário 2: Tentativa de cadastro com e-mail já existente**  
Dado que o usuário inseriu um e-mail já registrado no banco de dados,  
Quando ele clicar em "Cadastrar",  
Então o sistema deve impedir a criação da conta  
E exibir a mensagem de erro: "Este e-mail já está em uso por outro usuário".

**Cenário 3: Tentativa de cadastro com campos obrigatórios vazios**  
Dado que o usuário deixou um ou mais campos obrigatórios em branco,  
Quando ele clicar em "Cadastrar",  
Então o sistema não deve enviar o formulário  
E deve exibir mensagens de alerta abaixo dos campos não preenchidos.

**Cenário 4: E-mail em formato inválido**  
Dado que o usuário inseriu um e-mail fora do padrão (ex: sem o "@" ou domínio incompleto),  
Quando ele sair do campo de e-mail ou clicar em "Cadastrar",  
Então o sistema deve exibir a mensagem de erro: "Insira um endereço de e-mail válido".

---

#### - US002 - Cadastro de Aventureiro
**História:**  
Como Visitante  
Eu quero me cadastrar como Aventureiro  
Para poder assumir missões da guilda, formar grupos e ganhar recompensas.

**Regras de Negócio:**
* **RN03:** O formulário deve conter os campos: Nome completo, E-mail, Senha, Confirmar Senha e Classe (ex: Guerreiro, Mago, Ladino, Clérigo).
* **RN04:** A senha inserida deve respeitar a política de segurança do sistema descrita no documento RNF001.
* **RN05:** Ao ter o cadastro efetivado, o sistema deve inicializar as métricas do aventureiro (quantidade de missões aceitas e realizadas) como zero.
* **RN06:** Todo novo aventureiro deve ser automaticamente vinculado a um "grupo solo" recém-criado, no qual ele é o único integrante e o chefe do grupo.

**Critérios de Aceite:**

**Cenário 1: Cadastro com sucesso e criação de grupo solo**  
Dado que o usuário preencheu todos os campos obrigatórios (Nome, E-mail, Senha, Classe) com dados válidos e senhas coincidentes,  
Quando ele clicar em "Cadastrar",  
Então o sistema deve criar a conta do aventureiro,  
E gerar automaticamente um grupo solo associado a ele,  
E direcioná-lo para a tela de login com a mensagem: "Cadastro realizado com sucesso! Bem-vindo à guilda."

**Cenário 2: Tentativa de cadastro com e-mail já existente**  
Dado que o usuário inseriu um e-mail já registrado no banco de dados (seja por um Solicitante ou outro Aventureiro),  
Quando ele clicar em "Cadastrar",  
Então o sistema deve impedir a criação da conta  
E exibir a mensagem de erro: "Este e-mail já está em uso por outro usuário."

**Cenário 3: Tentativa de cadastro com campos obrigatórios vazios**  
Dado que o usuário deixou um ou mais campos obrigatórios (incluindo a seleção de Classe) em branco,  
Quando ele clicar em "Cadastrar",  
Então o sistema não deve enviar o formulário  
E deve exibir mensagens de alerta abaixo dos campos não preenchidos.

**Cenário 4: E-mail em formato inválido**  
Dado que o usuário inseriu um e-mail fora do padrão (ex: sem o "@" ou domínio incompleto),  
Quando ele sair do campo de e-mail ou clicar em "Cadastrar",  
Então o sistema deve exibir a mensagem de erro: "Insira um endereço de e-mail válido."

---

#### - US003 - Autenticação (Login) de Solicitante
**História:**  
Como Solicitante cadastrado,  
eu quero fazer login no sistema,  
para poder acessar o meu painel, criar novas missões e gerenciar as que já postei.

**Regras de Negócio:**
* **RN07:** A autenticação deve ser realizada mediante o fornecimento do E-mail e da Senha previamente cadastrados.
* **RN08:** Após o login bem-sucedido, o sistema (Back-end) deve gerar e retornar um token de acesso (JWT), que o Front-end utilizará para manter a sessão ativa.
* **RN09:** Por questões de segurança, mensagens de erro de autenticação devem ser genéricas, não revelando se a falha ocorreu no e-mail ou na senha.

**Critérios de Aceite:**

**Cenário 1: Login com credenciais válidas**  
Dado que o Solicitante inseriu seu E-mail e Senha corretos na tela de login,  
Quando ele clicar em "Entrar",  
Então o sistema deve validar as credenciais,  
E gerar o token de sessão (JWT),  
E redirecionar o usuário para o "Painel do Solicitante" (Dashboard).

**Cenário 2: Login com e-mail incorreto ou não cadastrado**  
Dado que o usuário inseriu um E-mail que não existe no banco de dados e uma senha qualquer,  
Quando ele clicar em "Entrar",  
Então o sistema deve negar o acesso,  
E exibir a mensagem de erro genérica: "E-mail ou senha incorretos."

**Cenário 3: Login com senha incorreta**  
Dado que o usuário inseriu um E-mail válido, mas uma Senha que não confere com o cadastro,  
Quando ele clicar em "Entrar",  
Então o sistema deve negar o acesso,  
E exibir a mensagem de erro genérica: "E-mail ou senha incorretos."

**Cenário 4: Tentativa de login com campos vazios**  
Dado que o usuário tentou fazer o login sem preencher o campo de E-mail ou o campo de Senha,  
Quando ele clicar em "Entrar",  
Então o sistema não deve processar a requisição para o servidor,  
E deve exibir um alerta no front-end indicando que ambos os campos são obrigatórios.

---

#### - US004 - Autenticação (Login) de Aventureiro
**História:**  
Como Aventureiro cadastrado,  
eu quero fazer login no sistema,  
para poder acessar o quadro da guilda, buscar missões e gerenciar meu grupo.

**Regras de Negócio:**
* **RN07:** A autenticação deve ser realizada mediante o fornecimento do E-mail e da Senha previamente cadastrados.
* **RN09:** Por questões de segurança, mensagens de erro de autenticação devem ser genéricas, não revelando se a falha ocorreu no e-mail ou na senha.
* **RN10:** Após o login bem-sucedido, o sistema (Back-end) deve gerar e retornar um token de acesso (JWT), que o Front-end utilizará para manter a sessão ativa e identificar as permissões de Aventureiro.

**Critérios de Aceite:**

**Cenário 1: Login com credenciais válidas**  
Dado que o Aventureiro inseriu seu E-mail e Senha corretos na tela de login,  
Quando ele clicar em "Entrar",  
Então o sistema deve validar as credenciais,  
E gerar o token de sessão (JWT),  
E redirecionar o usuário para o "Quadro de Missões / Painel do Aventureiro".

**Cenário 2: Login com e-mail incorreto ou não cadastrado**  
Dado que o usuário inseriu um E-mail que não existe no banco de dados e uma senha qualquer,  
Quando ele clicar em "Entrar",  
Então o sistema deve negar o acesso,  
E exibir a mensagem de erro genérica: "E-mail ou senha incorretos."

**Cenário 3: Login com senha incorreta**  
Dado que o usuário inseriu um E-mail válido, mas uma Senha que não confere com o cadastro,  
Quando ele clicar em "Entrar",  
Então o sistema deve negar o acesso,  
E exibir a mensagem de erro genérica: "E-mail ou senha incorretos."

**Cenário 4: Tentativa de login com campos vazios**  
Dado que o usuário tentou fazer o login sem preencher o campo de E-mail ou o campo de Senha,  
Quando ele clicar em "Entrar",  
Então o sistema não deve processar a requisição para o servidor,  
E deve exibir um alerta no front-end indicando que ambos os campos são obrigatórios.

---

#### - US005 - Encerrar Sessão (Logout)
**História:**  
Como Usuário Autenticado,  
eu quero encerrar minha sessão no sistema,  
para poder proteger minha conta e evitar acessos não autorizados quando eu não estiver utilizando a plataforma.

**Regras de Negócio:**
* **RN11:** A ação de logout deve remover/invalidar o token de autenticação (JWT) armazenado no lado do cliente (Front-end).
* **RN12:** Após o logout, o usuário não deve mais ter acesso a nenhuma rota protegida do sistema, sendo tratado novamente como um Visitante.

**Critérios de Aceite:**

**Cenário 1: Logout com sucesso**  
Dado que o usuário está logado e navegando em uma área restrita do sistema,  
Quando ele clicar no botão "Sair",  
Então o sistema deve encerrar a sessão (excluindo o token JWT),  
E redirecioná-lo para a tela inicial (ou tela de login).

**Cenário 2: Tentativa de acesso a rotas protegidas pós-logout**  
Dado que o usuário acabou de realizar o logout,  
Quando ele tentar usar o botão "Voltar" do navegador ou acessar diretamente a URL de um painel restrito,  
Então o sistema deve bloquear o acesso,  
E redirecioná-lo para a tela de login exigindo uma nova autenticação.

---

#### - US013 - Recuperação de Senha
**História:**  
Como Usuário Cadastrado (Solicitante ou Aventureiro),  
eu quero solicitar a recuperação e redefinição da minha senha de acesso,  
para poder recuperar o controle da minha conta caso eu esqueça a senha atual.

**Regras de Negócio:**
* **RN35:** O fluxo de recuperação de senha deve operar de forma isolada da edição de perfil e da alteração de senha autenticada.
* **RN36:** Por questões de segurança, ao informar um e-mail para recuperação, o sistema deve exibir uma mensagem neutra sem confirmar se o endereço existe no banco de dados.
* **RN37:** O token de redefinição deve ser temporário (expirando em 30 minutos) e de uso único, e a nova senha deve atender integralmente à política RNF001.

**Critérios de Aceite:**

**Cenário 1: Solicitação de recuperação de senha**  
Dado que o usuário está na tela de login e clicou em "Esqueci minha senha",  
Quando ele informar um e-mail em formato válido e clicar em "Enviar instruções",  
Então o sistema deve gerar um token temporário caso a conta exista  
E exibir a mensagem neutra: "Se o e-mail estiver cadastrado, enviaremos instruções para redefinição de senha."

**Cenário 2: Redefinição com token válido**  
Dado que o usuário acessou o link com um token válido e dentro do prazo,  
Quando preencher "Nova Senha" e "Confirmar Nova Senha" atendendo à política RNF001 e clicar em "Redefinir Senha",  
Então o sistema deve atualizar a senha no banco de dados, invalidar o token utilizado  
E redirecionar para a tela de login com mensagem de sucesso.

**Cenário 3: Token expirado ou inválido**  
Dado que o usuário tentou redefinir a senha usando um token expirado ou já utilizado,  
Quando ele tentar concluir a operação,  
Então o sistema deve negar a redefinição  
E exibir uma mensagem informando que o link é inválido ou expirou, permitindo nova solicitação.

---

### Gerenciamento de Perfil e Conta

#### - US008 - Visualização do Perfil do Aventureiro
**História:**  
Como Usuário da Plataforma,  
eu quero visualizar o perfil detalhado de um aventureiro,  
para poder conhecer suas habilidades, histórico de missões e meios de contato.

**Regras de Negócio:**
* **RN19:** A página de perfil deve exibir obrigatoriamente as seguintes informações do banco de dados: Foto de perfil, nome completo, classe, e-mail de contato, descrição pessoal, lista de grupos aos quais o aventureiro pertence, total de Missões aceitas e total de Missões bem sucedidas.
* **RN20:** O perfil de qualquer aventureiro é de visualização pública, podendo ser acessado por usuários não autenticados (Visitantes) e autenticados.
* **RN21:** Caso o aventureiro não tenha preenchido o campo opcional de "Descrição" durante o cadastro ou edição de perfil, a área deve exibir "Este herói é de poucas palavras".

**Critérios de Aceite:**

**Cenário 1: Visualização completa de um perfil preenchido**  
Dado que o usuário clicou no link/card de um aventureiro,  
Quando a página de perfil carregar,  
Então o sistema deve exibir corretamente a foto, métricas numéricas, nome, classe, contato, texto descritivo e a lista hierárquica de grupos do qual ele faz parte.

**Cenário 2: Renderização de aventureiro sem grupos adicionais**  
Dado que o aventureiro visualizado não aceitou convites para outros grupos,  
Quando a área de "Grupos" for carregada na tela,  
Então o sistema deve exibir apenas o nome do seu "grupo solo" padrão.

**Cenário 3: Tentativa de acesso a um perfil inexistente**  
Dado que o usuário tentou acessar o perfil de um aventureiro por uma URL direta com um ID inválido ou de um herói que foi excluído,  
Quando o sistema processar a requisição,  
Então o site deve exibir uma tela de "Aventureiro não encontrado (Erro 404)"  
E disponibilizar um botão para retornar ao quadro de buscas da guilda.

---

#### - US009 - Visualização do Perfil do Solicitante
**História:**  
Como Usuário da Plataforma (Visitante, Solicitante ou Aventureiro),  
eu quero visualizar o perfil detalhado de um solicitante,  
para poder verificar suas informações de contato e explorar o histórico de missões postadas por ele.

**Regras de Negócio:**
* **RN22:** A página de perfil deve exibir obrigatoriamente as seguintes informações do banco de dados: Foto de perfil, nome completo, cidade, e-mail de contato, total de "Missões postadas".
* **RN23:** O perfil deve apresentar uma listagem (em formato de cards) de todas as missões vinculadas a este solicitante. Cada card de missão deve exibir: Título, Local, Recompensa e o Status atual (ex: "Ativa" ou "Completa").
* **RN24:** O perfil de qualquer solicitante é de visualização pública, podendo ser acessado por usuários não autenticados (Visitantes) e autenticados.

**Critérios de Aceite:**

**Cenário 1: Visualização completa de um perfil com histórico de missões**  
Dado que o usuário clicou no link/nome de um solicitante,  
Quando a página de perfil carregar,  
Então o sistema deve exibir corretamente a foto, os dados de contato (Cidade e E-mail), a quantidade de missões postadas  
E renderizar os cards com o resumo de cada missão associada a ele, ordenadas por padrão das ativas até as completas e seguidamente das mais recentes para as mais antigas.

**Cenário 2: Renderização de solicitante sem missões postadas (Novo usuário)**  
Dado que o usuário acessou o perfil de um solicitante recém-cadastrado que ainda não criou nenhuma missão,  
Quando a área de listagem de missões for carregada na tela,  
Então o sistema deve exibir o contador "Missões postadas" como 0,  
E exibir uma mensagem amigável no lugar dos cards "Este solicitante ainda não postou nenhuma missão no quadro da guilda".

**Cenário 3: Tentativa de acesso a um perfil inexistente**  
Dado que o usuário tentou acessar o perfil de um solicitante por uma URL direta com um ID inválido ou de uma conta deletada,  
Quando o sistema processar a requisição,  
Então o site deve exibir uma tela de "Solicitante não encontrado (Erro 404)"  
E disponibilizar um botão para retornar ao quadro geral da guilda.

---

#### - US010 - Edição de Perfil do Aventureiro
**História:**  
Como Aventureiro Autenticado,  
eu quero editar meus dados pessoais,  
para poder manter meu perfil atualizado para a guilda e outros usuários.

**Regras de Negócio:**
* **RN26:** O aventureiro só pode alterar os seguintes campos diretamente em seu perfil: Nome completo, E-mail, Descrição Pessoal e Foto de Perfil.
* **RN27:** Alterações de grupo não são feitas por este formulário (dependem do sistema de convites) e a alteração de senha possui um fluxo de segurança próprio.
* **RN28:** O campo "E-mail" continua tendo a restrição de ser único no banco de dados. Caso o aventureiro altere seu e-mail, o sistema deve validar se o novo endereço já não pertence a outro usuário.

**Critérios de Aceite:**

**Cenário 1: Atualização de dados com sucesso**  
Dado que o aventureiro alterou as informações permitidas (como Nome, Descrição ou Foto) com dados válidos,  
Quando ele clicar em "Salvar Alterações",  
Então o sistema deve atualizar os dados no banco de dados,  
E exibir a mensagem de sucesso: "Perfil atualizado com sucesso!", mantendo o usuário na página.

**Cenário 2: Tentativa de alteração para um e-mail já em uso**  
Dado que o aventureiro alterou seu campo de E-mail para um endereço que já está cadastrado por outro usuário,  
Quando ele clicar em "Salvar Alterações",  
Então o sistema deve barrar a atualização,  
E exibir a mensagem de erro: "Este e-mail já está em uso por outro usuário."

**Cenário 3: Tentativa de salvar com campos obrigatórios vazios**  
Dado que o aventureiro apagou o conteúdo do campo "Nome" ou "E-mail" (deixando-os em branco),  
Quando ele tentar clicar em "Salvar Alterações",  
Então o sistema não deve enviar a requisição,  
E deve exibir um alerta indicando que "Nome" e "E-mail" são campos obrigatórios.

---

#### - US011 - Edição de Perfil do Solicitante
**História:**  
Como Solicitante Autenticado,  
eu quero editar meus dados pessoais (Nome, E-mail, Cidade e Foto de Perfil),  
para poder manter minhas informações de contato e localização atualizadas para os aventureiros que buscam minhas missões.

**Regras de Negócio:**
* **RN29:** O solicitante só pode alterar os seguintes campos diretamente no formulário do seu perfil: Nome completo, E-mail, Cidade e Foto de Perfil.
* **RN30:** A alteração ou recuperação de senha não é realizada por este formulário, possuindo um fluxo de segurança isolado.
* **RN31:** O campo "E-mail" deve permanecer único em todo o sistema. Se houver tentativa de alteração, o banco de dados deve garantir que o novo e-mail não pertença a nenhuma outra conta.

**Critérios de Aceite:**

**Cenário 1: Atualização de dados com sucesso**  
Dado que o solicitante preencheu as informações permitidas (como alterar sua Cidade ou Foto) com dados válidos,  
Quando ele clicar em "Salvar Alterações",  
Então o sistema deve atualizar os dados cadastrais no banco de dados,  
E exibir a mensagem de sucesso: "Perfil atualizado com sucesso!", mantendo o usuário na página de configurações.

**Cenário 2: Tentativa de alteração para um e-mail já em uso**  
Dado que o solicitante alterou seu campo de E-mail para um endereço que já pertence a outro usuário (seja aventureiro ou solicitante),  
Quando ele clicar em "Salvar Alterações",  
Então o sistema deve barrar a atualização no banco de dados,  
E exibir a mensagem de erro: "Este e-mail já está em uso por outro usuário."

**Cenário 3: Tentativa de salvar com campos obrigatórios vazios**  
Dado que o solicitante apagou o conteúdo de campos obrigatórios (Nome, E-mail ou Cidade),  
Quando ele tentar clicar em "Salvar Alterações",  
Então o sistema não deve disparar a requisição para o servidor,  
E deve exibir mensagens de validação abaixo dos respectivos campos indicando que eles são obrigatórios.

---

#### - US012 - Alteração de Senha
**História:**  
Como Usuário Autenticado,  
eu quero alterar minha senha atual através do painel de configurações,  
para poder garantir a segurança da minha conta na guilda.

**Regras de Negócio:**
* **RN32:** O formulário de alteração de senha deve conter três campos obrigatórios: "Senha Atual", "Nova Senha" e "Confirmar Nova Senha".
* **RN33:** Para que a troca seja efetivada no banco de dados, a "Senha Atual" informada deve coincidir com a senha ativa do usuário.
* **RN34:** A "Nova Senha" inserida deve obrigatoriamente respeitar a política de segurança do sistema descrita no documento RNF001.

**Critérios de Aceite:**

**Cenário 1: Alteração de senha com sucesso**  
Dado que o usuário preencheu corretamente a sua "Senha Atual",  
E preencheu os campos "Nova Senha" e "Confirmar Nova Senha" com valores idênticos e válidos,  
Quando ele clicar em "Atualizar Senha",  
Então o sistema deve substituir a senha no banco de dados,  
E exibir a mensagem de sucesso: "Sua senha foi alterada com segurança".

**Cenário 2: Tentativa de alteração com "Senha Atual" incorreta**  
Dado que o usuário inseriu uma senha que não confere com o seu cadastro no campo "Senha Atual",  
Quando ele clicar em "Atualizar Senha",  
Então o sistema deve bloquear a operação,  
E exibir a mensagem de erro: "A senha atual informada está incorreta."

**Cenário 3: Confirmação de senha divergente**  
Dado que o usuário inseriu valores diferentes nos campos "Nova Senha" e "Confirmar Nova Senha",  
Quando ele tentar submeter o formulário,  
Então o sistema não deve processar a requisição,  
E deve exibir o alerta: "A nova senha e a confirmação não coincidem."

**Cenário 4: Nova senha fora do padrão de segurança**  
Dado que o usuário inseriu uma "Nova Senha" que não atende à política RNF001,  
Quando ele tentar submeter o formulário,  
Então o sistema não deve processar a requisição,  
E deve exibir uma mensagem indicando quais os requisitos de senha estão faltando.

---

#### - US014 - Exclusão de Conta
**História:**  
Como Usuário Autenticado (Solicitante ou Aventureiro),  
eu quero excluir minha conta do sistema mediante confirmação,  
para poder encerrar minha participação na plataforma quando desejar.

**Regras de Negócio:**
* **RN38:** Para confirmar a exclusão da conta, o usuário deve informar sua senha atual.
* **RN39:** Ao excluir a conta de um Solicitante, suas missões ativas (ainda não concluídas) devem ser automaticamente canceladas e os grupos participantes devem ser notificados.
* **RN40:** Ao excluir a conta de um Aventureiro, o seu grupo solo deve ser desfeito/inativado e ele deve ser removido dos grupos multiusuário dos quais participa; caso seja Chefe de algum grupo com outros integrantes, o sistema deve transferir a chefia automaticamente para o membro mais antigo do grupo (ou exigir transferência prévia).
* **RN41:** Após a exclusão, o acesso ao perfil por URL direta deve retornar Erro 404 (conforme US008 e US009) e a sessão JWT deve ser encerrada imediatamente.

**Critérios de Aceite:**

**Cenário 1: Exclusão de conta com sucesso**  
Dado que o usuário autenticado acessou as configurações da conta e solicitou a exclusão informando sua senha atual correta,  
Quando ele confirmar a ação,  
Então o sistema deve remover/inativar a conta, aplicar os tratamentos de grupos e missões vinculados, encerrar a sessão  
E redirecionar o usuário para a tela inicial com confirmação de exclusão.

**Cenário 2: Tentativa de exclusão com senha incorreta**  
Dado que o usuário inseriu uma senha incorreta na confirmação de exclusão,  
Quando ele tentar confirmar,  
Então o sistema deve impedir a operação  
E exibir a mensagem: "Senha incorreta. Não foi possível excluir a conta."

---

### Gerenciamento de Grupos de Aventureiros

#### - US006 - Criação de Grupo de Aventureiros
**História:**  
Como Aventureiro,  
Eu quero criar um novo grupo convidando outros heróis da guilda,  
Para poder realizar missões em equipe e gerenciar nossos contratos.

**Regras de Negócio:**
* **RN13:** O formulário de criação deve conter os campos: Nome do Grupo (obrigatório), Descrição (opcional) e Membros Adicionais (obrigatório, devendo selecionar pelo menos um aventureiro já cadastrado no sistema por meio de pesquisa por nome, classe ou ID, exibindo foto, nome, classe e `#ID`).
* **RN14:** O aventureiro que submete o formulário de criação é automaticamente designado com o cargo de "Chefe" do grupo.
* **RN15:** Não é permitido criar um grupo sem convidar ninguém, visto que todo aventureiro já possui um "grupo solo" por padrão.
* **RN16:** Se todos os convites enviados durante a criação do grupo expirarem ou forem recusados, de modo que o Chefe seja o único membro restante, o sistema deve desfazer (excluir ou inativar) o grupo automaticamente.

**Critérios de Aceite:**

**Cenário 1: Criação do grupo e envio de convites**  
Dado que o aventureiro preencheu o Nome do Grupo, uma Descrição (opcional) e adicionou pelo menos um membro na lista de convites,  
Quando ele clicar em "Criar Grupo",  
Então o sistema deve salvar o grupo no banco de dados,  
E definir o criador como Chefe,  
E disparar os convites para os aventureiros selecionados,  
E redirecionar o criador para a página de gerenciamento do grupo com uma mensagem de sucesso.

**Cenário 2: Tentativa de criação sem membros adicionais**  
Dado que o aventureiro preencheu os dados do grupo, mas não selecionou nenhum outro herói para convidar,  
Quando ele tentar submeter o formulário,  
Então o sistema deve bloquear a ação,  
E exibir a mensagem de erro: "Você precisa convidar pelo menos um aventureiro para formar um novo grupo."

**Cenário 3: Dissolução automática por recusa de convites**  
Dado que um grupo foi recém-criado e possui convites pendentes,  
Quando todos os aventureiros convidados recusarem o convite (ou o prazo expirar),  
Então o sistema deve desfazer o grupo no banco de dados,  
E enviar uma notificação ao Chefe informando que o grupo foi desfeito por falta de membros.

---

#### - US007 - Responder Convite de Grupo
**História:**  
Como Aventureiro Convidado,  
Eu quero aceitar ou recusar convites de grupos pendentes,  
Para poder decidir com quem irei me aventurar.

**Regras de Negócio:**
* **RN17:** O prazo máximo para um aventureiro aceitar ou recusar um convite é de 1 semana (7 dias corridos) a partir do momento do envio.
* **RN18:** Após esse prazo, o convite deve expirar automaticamente, sendo tratado pelo sistema como uma "recusa".

**Critérios de Aceite:**

**Cenário 1: Aceitar convite**  
Dado que o aventureiro possui um convite pendente,  
Quando ele clicar em "Aceitar",  
Então o sistema deve adicioná-lo ao grupo,  
E notificar o Chefe do grupo.

**Cenário 2: Recusar convite**  
Dado que o aventureiro possui um convite pendente,  
Quando ele clicar em "Recusar",  
Então o sistema deve remover o convite,  
E notificar o Chefe do grupo.

**Cenário 3: Dissolução automática por recusa total**  
Dado que um convite acabou de ser recusado,  
Quando o sistema verificar que aquele era o último convite pendente e que o grupo possui apenas o Chefe,  
Então o sistema deve excluir (ou inativar) o grupo,  
E enviar um alerta ao Chefe: "Infelizmente, todos recusaram seu convite e o grupo foi desfeito."

---

#### - US015 - Visualização do Perfil do Grupo de Aventureiros
**História:**  
Como Usuário da Plataforma (Visitante, Solicitante ou Aventureiro),  
eu quero visualizar o perfil detalhado de um grupo de aventureiros,  
para conhecer sua composição, liderança e histórico de missões.

**Regras de Negócio:**
* **RN42:** A página de perfil do grupo é pública e deve exibir: Foto do Grupo (ou ícone padrão caso não enviada), Nome do Grupo, `#ID`, Descrição (ou texto padrão caso vazia), identificação do Chefe do Grupo, lista de Aventureiros membros (com foto, nome, `#ID`, classe e link para seus perfis), quantidade de missões aceitas e quantidade de missões realizadas com sucesso.
* **RN43:** A listagem de missões do grupo deve separar ou indicar claramente missões em andamento e missões concluídas.
* **RN44:** Grupos inativos/dissolvidos ou com ID inválido devem retornar Erro 404 ("Grupo não encontrado").

**Critérios de Aceite:**

**Cenário 1: Visualização de grupo existente**  
Dado que o usuário clicou no nome/card de um grupo no ranking, na busca ou no perfil de um aventureiro,  
Quando a página do grupo carregar,  
Então o sistema deve exibir o nome, descrição, destaque ao Chefe, lista de membros e métricas de missões aceitas e bem-sucedidas.

**Cenário 2: Acesso a grupo inexistente ou dissolvido**  
Dado que o usuário acessou uma URL com ID de grupo inválido ou dissolvido,  
Quando a página processar a requisição,  
Então o sistema deve exibir a tela "Grupo não encontrado (Erro 404)" com opção para retornar à busca de grupos.

---

#### - US016 - Gerenciamento e Edição de Grupo pelo Chefe
**História:**  
Como Chefe de Grupo,  
eu quero editar as informações do grupo, convidar novos aventureiros, remover integrantes e transferir a liderança,  
para manter meu grupo organizado e ativo na guilda.

**Regras de Negócio:**
* **RN45:** Apenas o Chefe do Grupo tem permissão para editar Nome e Descrição, atualizar a Foto do Grupo, enviar novos convites (pesquisando aventureiros por nome, classe ou ID), remover membros ou transferir o cargo de Chefe para outro membro ativo.
* **RN46:** Grupos do tipo "grupo solo" não podem receber convites de novos membros; para formar equipe, o aventureiro deve criar um novo grupo (US006).
* **RN47:** Não é permitido remover membros de forma que o grupo fique apenas com o Chefe e sem convites pendentes, salvo se o Chefe optar pela dissolução manual do grupo (US018).
* **RN48:** Todo novo convite enviado segue o prazo de expiração de 7 dias corridos (RN17 e RN18).

**Critérios de Aceite:**

**Cenário 1: Edição dos dados do grupo**  
Dado que o Chefe do Grupo alterou o Nome ou Descrição do grupo na página de gerenciamento,  
Quando clicar em "Salvar Alterações",  
Então o sistema deve persistir as alterações e exibir mensagem de confirmação.

**Cenário 2: Envio de novo convite para aventureiro**  
Dado que o Chefe selecionou um aventureiro cadastrado que ainda não pertence ao grupo nem possui convite pendente para ele,  
Quando clicar em "Enviar Convite",  
Então o sistema deve criar o convite com validade de 7 dias e notificar o aventureiro convidado.

**Cenário 3: Transferência de chefia**  
Dado que o Chefe selecionou um membro ativo do grupo para assumir a liderança,  
Quando confirmar "Transferir Liderança",  
Então o membro escolhido passa a ser o novo Chefe, o antigo Chefe torna-se membro comum e o grupo é notificado.

**Cenário 4: Tentativa de acesso por não-chefe**  
Dado que um membro comum ou usuário externo tenta acessar ou acionar ações de gerenciamento do grupo (como edição ou upload de foto do grupo),  
Quando a requisição for processada,  
Então o sistema deve bloquear a ação com erro de autorização (HTTP 403).

**Cenário 5: Upload da foto do grupo pelo Chefe**  
Dado que o Chefe do Grupo acessou a página do grupo e selecionou uma imagem válida (PNG, JPEG ou WebP até 2 MB),  
Quando o upload for enviado,  
Então o sistema deve salvar a foto vinculada ao grupo e exibi-la no perfil, busca e ranking.

---

#### - US017 - Sair de um Grupo de Aventureiros
**História:**  
Como Aventureiro Membro de um Grupo,  
eu quero sair de um grupo do qual faço parte,  
para gerenciar minha participação nas equipes da guilda.

**Regras de Negócio:**
* **RN49:** Um aventureiro não pode sair de seu próprio "grupo solo" padrão (ele só é desfeito caso a conta seja excluída).
* **RN50:** Se um membro comum sair de um grupo com mais de 2 integrantes, ele é apenas removido e o Chefe é notificado.
* **RN51:** Se a saída de um membro comum deixar o Chefe como único integrante restante (sem convites pendentes), o grupo deve ser automaticamente dissolvido e o Chefe notificado.
* **RN52:** Se o Chefe quiser sair de um grupo multiusuário que continuará existindo, ele deve antes transferir a liderança para outro membro ativo (US016).

**Critérios de Aceite:**

**Cenário 1: Membro comum sai de grupo com outros integrantes**  
Dado que um membro comum está na página de um grupo com 3 ou mais membros,  
Quando ele clicar em "Sair do Grupo" e confirmar,  
Então o sistema deve removê-lo do grupo e notificar o Chefe.

**Cenário 2: Saída de último membro adicional dissolve o grupo**  
Dado que o grupo possui apenas o Chefe e 1 membro comum (sem convites pendentes),  
Quando esse membro comum sair do grupo,  
Então o sistema deve dissolver/inativar o grupo e notificar o Chefe.

**Cenário 3: Tentativa do Chefe sair sem transferir liderança**  
Dado que o Chefe tenta sair de um grupo com outros membros ativos sem ter transferido a liderança,  
Quando clicar em "Sair do Grupo",  
Então o sistema deve impedir a saída e alertar: "Transfira a liderança para outro membro ou dissolva o grupo antes de sair."

---

#### - US018 - Dissolução Manual de Grupo
**História:**  
Como Chefe de Grupo,  
eu quero dissolver manualmente um grupo que lidero,  
para encerrar a equipe quando ela não estiver mais ativa.

**Regras de Negócio:**
* **RN53:** Não é possível dissolver manualmente o "grupo solo" padrão do aventureiro.
* **RN54:** Ao dissolver o grupo, todos os convites pendentes são cancelados, a participação do grupo em missões ainda ativas é encerrada e todos os membros são notificados.

**Critérios de Aceite:**

**Cenário 1: Dissolução manual com sucesso**  
Dado que o Chefe de um grupo multiusuário clicou em "Dissolver Grupo" e confirmou a ação,  
Quando o sistema processar a requisição,  
Então o grupo deve ser inativado/excluído, convites pendentes cancelados, participações em missões abertas removidas e todos os integrantes notificados.

---

### Gerenciamento de Missões (Solicitante)

#### - US019 - Criação e Publicação de Missão
**História:**  
Como Solicitante Autenticado,  
eu quero criar e publicar uma nova missão com suas recompensas,  
para que grupos de aventureiros possam aceitá-la e resolver meu problema.

**Regras de Negócio:**
* **RN55:** O formulário de criação de missão deve conter os campos obrigatórios: Nome da Missão, Objetivo e Local, além de uma lista opcional/dinâmica de Recompensas (`0..n`).
* **RN56:** Uma única missão pode oferecer múltiplas recompensas simultâneas (ex: moedas de ouro, itens, favores).
* **RN57:** Ao ser criada, a missão é inicializada com `foiRealizada = false`, `realizadaComSucesso = false`, `grupoQueConcluiu = null` e incrementa o contador de "Missões postadas" do Solicitante.

**Critérios de Aceite:**

**Cenário 1: Publicação de missão com múltiplas recompensas**  
Dado que o Solicitante preencheu Nome, Objetivo, Local e adicionou duas recompensas distintas,  
Quando ele clicar em "Publicar Missão",  
Então o sistema deve salvar a missão no banco de dados vinculada ao Solicitante,  
E disponibilizá-la imediatamente no Quadro de Missões com status "Ativa".

**Cenário 2: Publicação de missão sem recompensas cadastradas**  
Dado que o Solicitante preencheu Nome, Objetivo e Local sem adicionar recompensas (multiplicidade `0..n`),  
Quando ele clicar em "Publicar Missão",  
Então o sistema deve permitir a criação normalmente exibindo "Sem recompensa informada" (ou equivalente) nos cards.

**Cenário 3: Tentativa de publicação com campos obrigatórios vazios**  
Dado que o Solicitante deixou Nome, Objetivo ou Local em branco,  
Quando clicar em "Publicar Missão",  
Então o sistema não deve enviar o formulário e deve exibir alertas abaixo dos campos obrigatórios.

---

#### - US020 - Visualização de Detalhes da Missão
**História:**  
Como Usuário da Plataforma (Visitante, Solicitante ou Aventureiro),  
eu quero visualizar os detalhes completos de uma missão,  
para entender o objetivo, as recompensas, o solicitante e os grupos envolvidos.

**Regras de Negócio:**
* **RN58:** A página de detalhes da missão é de acesso público e deve exibir: Nome, `#ID`, Objetivo, Local, lista de Recompensas, bloco "Publicado por" com foto, nome, `#ID`, cidade do Solicitante e botão para acessar o perfil público do autor, Status atual (`Ativa`, `Em andamento`, `Concluída com sucesso` ou `Realizada sem sucesso`), lista de Grupos que aceitaram a missão (com foto e `#ID`) e, quando houver, o Grupo que concluiu. Para o Chefe autenticado de um grupo que recebeu sugestões de colegas para esta missão, deve exibir também a seção de sugestões com o comentário enviado e atalho de aceite.
* **RN59:** Caso o ID da missão seja inválido ou a missão tenha sido excluída, o sistema deve exibir Erro 404 ("Missão não encontrada").

**Critérios de Aceite:**

**Cenário 1: Visualização completa de missão ativa**  
Dado que o usuário clicou em um card de missão no quadro ou no perfil de um solicitante,  
Quando a página de detalhes carregar,  
Então o sistema deve exibir todas as informações da missão, as recompensas, o link do solicitante e os grupos que já a aceitaram.

**Cenário 2: Visualização de missão já concluída**  
Dado que o usuário acessou uma missão com `foiRealizada = true`,  
Quando a página carregar,  
Então o sistema deve exibir o resultado (`realizadaComSucesso`), destacar o único Grupo que concluiu (quando houver) e desabilitar ações de aceite.

---

#### - US021 - Edição e Cancelamento/Exclusão de Missão
**História:**  
Como Solicitante Autenticado,  
eu quero editar ou cancelar/excluir uma missão que publiquei,  
para corrigir informações ou retirar contratos que não são mais necessários.

**Regras de Negócio:**
* **RN60:** Apenas o Solicitante autor da missão pode editá-la ou cancelá-la/excluí-la.
* **RN61:** Missões que já foram finalizadas (`foiRealizada = true`) não podem mais ser editadas nem canceladas/excluídas.
* **RN62:** Caso uma missão já aceita por um ou mais grupos seja editada em seus campos principais ou cancelada, todos os grupos que a aceitaram devem ser notificados.

**Critérios de Aceite:**

**Cenário 1: Edição de missão ativa com sucesso**  
Dado que o Solicitante acessou uma missão própria que ainda não foi concluída (`foiRealizada = false`),  
Quando ele alterar o Objetivo, Local ou Recompensas e clicar em "Salvar Alterações",  
Então o sistema deve atualizar os dados e notificar eventuais grupos que já tenham aceito a missão.

**Cenário 2: Cancelamento/Exclusão de missão ativa**  
Dado que o Solicitante decidiu cancelar uma missão própria ainda não finalizada,  
Quando ele confirmar a exclusão/cancelamento,  
Então o sistema deve remover/cancelar a missão, atualizar a contagem no perfil e notificar os grupos participantes.

**Cenário 3: Bloqueio de edição em missão já concluída**  
Dado que a missão já foi marcada como realizada (`foiRealizada = true`),  
Quando o Solicitante visualizar a missão em seu painel,  
Então os botões de editar e excluir devem estar indisponíveis e qualquer tentativa via API deve ser bloqueada.

---

#### - US022 - Ofertar Missão Diretamente para Grupos Específicos
**História:**  
Como Solicitante Autenticado,  
eu quero ofertar uma das minhas missões ativas diretamente para grupos de aventureiros específicos,  
para convidar equipes de confiança para resolver meu pedido.

**Regras de Negócio:**
* **RN63:** Apenas o Solicitante dono da missão pode enviar ofertas diretas, e somente enquanto a missão não tiver sido finalizada (`foiRealizada = false`).
* **RN64:** A oferta direta deve permitir selecionar grupos pesquisando por nome ou ID (exibindo foto, nome, chefe e `#ID`), sendo enviada ao Chefe do grupo selecionado por meio de notificação e exibida na lista de ofertas recebidas do grupo.
* **RN65:** Não é permitido enviar oferta duplicada para um grupo que já aceitou a missão ou que já possui uma oferta pendente para a mesma missão.

**Critérios de Aceite:**

**Cenário 1: Envio de oferta direta com sucesso**  
Dado que o Solicitante possui uma missão ativa e selecionou um ou mais grupos na busca de grupos ou no painel da missão,  
Quando ele clicar em "Ofertar Missão",  
Então o sistema deve registrar a oferta direta e enviar uma notificação ao Chefe de cada grupo selecionado.

**Cenário 2: Tentativa de oferta duplicada**  
Dado que o grupo escolhido já aceitou a missão ou possui oferta pendente para ela,  
Quando o Solicitante tentar ofertar novamente,  
Então o sistema deve impedir o envio duplicado e informar que o grupo já está vinculado ou convidado.

---

#### - US023 - Gerenciar Status e Conclusão de Missão em Andamento
**História:**  
Como Solicitante Autenticado,  
eu quero registrar a conclusão de uma missão em andamento e indicar qual grupo a realizou com sucesso,  
para encerrar o contrato e atualizar o histórico e o ranking da guilda.

**Regras de Negócio:**
* **RN66:** Apenas o Solicitante autor da missão pode alterar o status de conclusão (`foiRealizada`, `realizadaComSucesso` e `grupoQueConcluiu`).
* **RN67:** Somente um único grupo pode ser vinculado ao campo `grupoQueConcluiu` de uma missão, e este deve obrigatoriamente fazer parte da lista de `gruposQueAceitaram` aquela missão.
* **RN68:** Ao marcar a missão como realizada com sucesso (`foiRealizada = true` e `realizadaComSucesso = true`), o campo `grupoQueConcluiu` é obrigatório e o sistema deve incrementar automaticamente o contador de "Missões realizadas com sucesso" do grupo vencedor e de cada aventureiro membro desse grupo.
* **RN69:** Caso a missão seja encerrada sem sucesso (`foiRealizada = true` e `realizadaComSucesso = false`), `grupoQueConcluiu` deve permanecer nulo e nenhum grupo recebe ponto de conclusão bem-sucedida.
* **RN70:** Após a conclusão, todos os grupos que aceitaram a missão devem ser notificados do desfecho.

**Critérios de Aceite:**

**Cenário 1: Encerramento de missão com sucesso e seleção do grupo vencedor**  
Dado que a missão foi aceita por um ou mais grupos e o Solicitante acessou "Gerenciar Status",  
Quando ele marcar "Realizada com sucesso", selecionar um dos grupos que aceitaram como `grupoQueConcluiu` e confirmar,  
Então o sistema deve atualizar `foiRealizada = true`, `realizadaComSucesso = true`, vincular o grupo escolhido,  
E incrementar as métricas de missões bem-sucedidas do grupo e de seus membros (refletindo no ranking),  
E notificar todos os grupos participantes.

**Cenário 2: Encerramento de missão sem sucesso**  
Dado que a missão precisa ser encerrada sem êxito,  
Quando o Solicitante marcar "Realizada sem sucesso" e confirmar,  
Então o sistema deve definir `foiRealizada = true`, `realizadaComSucesso = false`, manter `grupoQueConcluiu` vazio  
E notificar os grupos participantes sobre o encerramento.

**Cenário 3: Tentativa de concluir com sucesso sem selecionar grupo vencedor**  
Dado que o Solicitante marcou "Realizada com sucesso", mas não selecionou nenhum grupo vencedor,  
Quando tentar confirmar,  
Então o sistema deve bloquear a operação e exigir a seleção de um grupo participante.

---

### Participação em Missões (Aventureiro e Grupos)

#### - US024 - Aceitar Missão (Grupo Solo ou Grupo Liderado)
**História:**  
Como Aventureiro Autenticado (em meu Grupo Solo ou como Chefe de um Grupo),  
eu quero aceitar formalmente uma missão disponível no quadro,  
para assumir o contrato e buscar suas recompensas.

**Regras de Negócio:**
* **RN71:** A ação de aceitar formalmente uma missão em nome de um grupo é exclusiva do Chefe do Grupo (incluindo o próprio aventureiro em seu "grupo solo").
* **RN72:** Uma mesma missão ativa (`foiRealizada = false`) pode ser aceita por vários grupos diferentes simultaneamente, gerando concorrência entre eles.
* **RN73:** Um aventureiro e seus grupos não possuem limite de exclusividade: podem aceitar múltiplas missões simultaneamente.
* **RN74:** Um mesmo grupo não pode aceitar a mesma missão mais de uma vez.
* **RN75:** Ao aceitar a missão, o sistema deve incrementar o contador de "Missões aceitas" do grupo e de seus integrantes (ou atualizar a métrica vinculada às missões aceitas) e notificar o Solicitante.

**Critérios de Aceite:**

**Cenário 1: Chefe aceita missão em nome de um grupo**  
Dado que o Aventureiro autenticado está nos detalhes de uma missão ativa (`foiRealizada = false`),  
Quando ele clicar em "Aceitar Missão", selecionar seu grupo solo ou um grupo em que seja Chefe e confirmar,  
Então o sistema deve adicionar o grupo à lista de `gruposQueAceitaram` da missão, atualizar as métricas  
E notificar o Solicitante e os membros do grupo.

**Cenário 2: Membro comum tenta aceitar missão pelo grupo**  
Dado que o Aventureiro é apenas membro comum de um grupo (não é o Chefe),  
Quando ele visualizar as opções para aquele grupo,  
Então a opção "Aceitar Missão" não deve estar disponível para esse grupo, restando apenas a função "Sugerir Missão" (US025).

**Cenário 3: Tentativa de aceitar missão já concluída ou já aceita pelo mesmo grupo**  
Dado que a missão já foi concluída (`foiRealizada = true`) ou o grupo escolhido já a aceitou anteriormente,  
Quando o usuário tentar aceitar,  
Então o sistema deve bloquear a ação e exibir mensagem informativa apropriada.

---

#### - US025 - Sugerir Missão ao Chefe do Grupo
**História:**  
Como Aventureiro Membro Comum de um Grupo,  
eu quero sugerir uma missão do quadro para o Chefe do meu grupo,  
para propor novos trabalhos para nossa equipe sem precisar ter o cargo de liderança.

**Regras de Negócio:**
* **RN76:** Membros comuns de um grupo não podem aceitar missões em nome do grupo, podendo apenas utilizar a função "Sugerir Missão".
* **RN77:** A sugestão deve ser vinculada à missão e ao grupo selecionado, gerando uma notificação direta para o Chefe do Grupo.
* **RN78:** Não é permitido sugerir uma missão já concluída ou que o grupo já tenha aceitado.

**Critérios de Aceite:**

**Cenário 1: Envio de sugestão com sucesso**  
Dado que um membro comum visualiza uma missão ativa e seleciona um grupo onde não é Chefe,  
Quando clicar em "Sugerir Missão" (podendo incluir uma breve observação opcional),  
Então o sistema deve registrar a sugestão e notificar o Chefe do Grupo com o link da missão e o nome do aventureiro que sugeriu.

**Cenário 2: Chefe visualiza e age sobre a sugestão**  
Dado que o Chefe recebeu uma sugestão de missão de um membro,  
Quando ele acessar a notificação (clicando em "Abrir") ou abrir os detalhes da missão,  
Então ele poderá visualizar a missão sugerida junto ao comentário do colega de equipe e decidir aceitá-la pelo grupo sugerido.

---

#### - US026 - Responder Oferta Direta de Missão
**História:**  
Como Chefe de Grupo,  
eu quero aceitar ou recusar ofertas diretas de missão enviadas por Solicitantes,  
para decidir se minha equipe assumirá o trabalho ofertado.

**Regras de Negócio:**
* **RN79:** Apenas o Chefe do grupo destinatário (incluindo o dono do grupo solo, se ofertado) pode aceitar ou recusar uma oferta direta de missão.
* **RN80:** Ao aceitar uma oferta direta, o grupo é automaticamente adicionado aos `gruposQueAceitaram` da missão (desde que ela ainda esteja ativa).
* **RN81:** Tanto no aceite quanto na recusa da oferta, o Solicitante deve ser notificado.

**Critérios de Aceite:**

**Cenário 1: Aceitar oferta direta**  
Dado que o Chefe visualiza uma oferta direta pendente de uma missão ativa,  
Quando clicar em "Aceitar Oferta",  
Então o grupo passa a participar da missão, a oferta é marcada como aceita e o Solicitante é notificado.

**Cenário 2: Recusar oferta direta**  
Dado que o Chefe visualiza uma oferta direta pendente,  
Quando clicar em "Recusar Oferta",  
Então a oferta é encerrada como recusada e o Solicitante recebe uma notificação.

**Cenário 3: Missão concluída antes da resposta da oferta**  
Dado que o Solicitante encerrou a missão antes do Chefe responder à oferta,  
Quando o Chefe tentar aceitá-la,  
Então o sistema deve informar que a missão já foi encerrada e invalidar a oferta pendente.

---

#### - US027 - Desistir de Missão Aceita
**História:**  
Como Chefe de Grupo,  
eu quero desistir de uma missão que meu grupo aceitou mas ainda não foi concluída,  
para retirar nossa participação quando não pudermos mais cumpri-la.

**Regras de Negócio:**
* **RN82:** Apenas o Chefe do grupo pode cancelar a participação do grupo em uma missão, e somente enquanto `foiRealizada = false`.
* **RN83:** Ao desistir, o grupo é removido da lista `gruposQueAceitaram` e o Solicitante e os membros do grupo são notificados.

**Critérios de Aceite:**

**Cenário 1: Desistência com sucesso**  
Dado que um grupo participa de uma missão ainda não finalizada (`foiRealizada = false`),  
Quando o Chefe clicar em "Desistir da Missão" e confirmar,  
Então o grupo é desvinculado da missão e o Solicitante e os membros do grupo são notificados.

**Cenário 2: Bloqueio após conclusão**  
Dado que a missão já teve `foiRealizada = true`,  
Quando o Chefe tentar desistir,  
Então o sistema deve impedir a operação.

---

#### - US028 - Painel do Aventureiro (Missões, Grupos e Convites)
**História:**  
Como Aventureiro Autenticado,  
eu quero acessar um painel centralizado com minhas missões em andamento, meus grupos, convites pendentes, sugestões e ofertas recebidas,  
para acompanhar rapidamente todas as minhas atividades na guilda.

**Regras de Negócio:**
* **RN84:** O painel deve exibir os grupos em que o aventureiro participa (destacando onde é Chefe e seu grupo solo), as missões aceitas por esses grupos, os convites de grupo pendentes e, nos grupos onde é Chefe, as sugestões de missão e ofertas diretas pendentes.

**Critérios de Aceite:**

**Cenário 1: Carregamento do painel do aventureiro**  
Dado que o Aventureiro está autenticado e acessou seu painel principal,  
Quando a página carregar,  
Então o sistema deve listar seus grupos, missões em andamento/concluídas, convites pendentes e ações pendentes de chefia.

---

### Quadro de Missões, Busca Avançada e Ranking

#### - US029 - Navegação e Busca Avançada de Missões com Filtros
**História:**  
Como Usuário da Plataforma (Visitante, Solicitante ou Aventureiro),  
eu quero navegar pelo quadro de missões, pesquisar por palavras-chave e aplicar filtros avançados,  
para encontrar rapidamente missões adequadas ao meu interesse ou equipe.

**Regras de Negócio:**
* **RN85:** O quadro de missões é público e deve suportar busca textual (por nome ou objetivo da missão) e filtros combinados por: Local, Status (`Ativa`, `Em andamento`, `Concluída com sucesso`, `Realizada sem sucesso`), presença/tipo de Recompensa e ordenação (mais recentes, mais antigas, maior número de grupos participantes).
* **RN86:** A listagem deve ser paginada para garantir desempenho e boa leitura.

**Critérios de Aceite:**

**Cenário 1: Busca e filtragem com resultados**  
Dado que o usuário está no Quadro de Missões,  
Quando ele digitar um termo de busca e/ou selecionar filtros de Local e Status e aplicar,  
Então o sistema deve consultar a API (`GET /missoes`) com os parâmetros informados e exibir apenas os cards de missão correspondentes.

**Cenário 2: Busca sem resultados correspondentes**  
Dado que a combinação de filtros aplicada não possui nenhuma missão compatível,  
Quando a consulta retornar vazia,  
Então o sistema deve exibir uma mensagem amigável ("Nenhuma missão encontrada com os filtros selecionados") e oferecer um botão "Limpar Filtros".

---

#### - US030 - Busca Avançada de Grupos de Aventureiros
**História:**  
Como Usuário da Plataforma (Visitante, Solicitante ou Aventureiro),  
eu quero pesquisar e filtrar grupos de aventureiros cadastrados,  
para encontrar equipes específicas para conhecer, acompanhar ou ofertar missões.

**Regras de Negócio:**
* **RN87:** A busca de grupos é pública e deve permitir pesquisa por Nome ou ID do Grupo e filtros por: Classe de integrantes presentes no grupo, quantidade mínima de missões realizadas com sucesso e tipo de grupo (multi-membro ou solo, com opção de ocultar grupos solo por padrão ou filtrar por eles). De forma complementar, a busca de aventureiros deve permitir localizar perfis por nome, classe ou ID para uso em convites e seleção.
* **RN88:** Cada resultado deve exibir foto do grupo, nome, `#ID`, resumo da descrição, chefe, quantidade de membros, total de missões bem-sucedidas e link para o perfil do grupo.

**Critérios de Aceite:**

**Cenário 1: Filtragem de grupos por nome e classe**  
Dado que o usuário acessou a página de Grupos,  
Quando informar um nome parcial ou filtrar por uma classe (ex: "Mago"),  
Então o sistema deve retornar os grupos compatíveis de forma paginada.

**Cenário 2: Limpar filtros**  
Dado que existem filtros aplicados na listagem de grupos,  
Quando o usuário clicar em "Limpar Filtros",  
Então a listagem padrão de grupos deve ser restaurada.

---

#### - US031 - Visualização do Ranking Geral de Grupos
**História:**  
Como Usuário da Plataforma (Visitante, Solicitante ou Aventureiro),  
eu quero visualizar o ranking geral dos grupos de aventureiros,  
para identificar as equipes mais bem-sucedidas e prestigiadas da guilda.

**Regras de Negócio:**
* **RN89:** O ranking geral de grupos é de acesso público e deve classificar os grupos em ordem decrescente pelo total de missões realizadas com sucesso.
* **RN90:** Em caso de empate na quantidade de missões realizadas com sucesso, o critério de desempate deve ser a maior taxa de sucesso (missões realizadas com sucesso / missões aceitas) e, persistindo o empate, a menor quantidade de missões aceitas ou ordem alfabética do nome do grupo.
* **RN91:** Cada linha/card do ranking deve apresentar: Posição, Nome do Grupo (link para o perfil), Chefe, Quantidade de Membros, Missões Realizadas com Sucesso e Missões Aceitas.

**Critérios de Aceite:**

**Cenário 1: Exibição ordenada do ranking**  
Dado que existem grupos com diferentes quantidades de missões concluídas com sucesso,  
Quando o usuário acessar a página "Ranking",  
Então o sistema deve exibir a classificação ordenada corretamente conforme os critérios de pontuação e desempate.

**Cenário 2: Ranking sem grupos com missões concluídas**  
Dado que nenhum grupo ainda concluiu missões com sucesso,  
Quando o usuário acessar o Ranking,  
Então o sistema deve exibir os grupos cadastrados empatados com 0 missões concluídas ou mensagem informativa apropriada.

---

### Notificações

#### - US032 - Central de Notificações
**História:**  
Como Usuário Autenticado (Solicitante ou Aventureiro),  
eu quero visualizar e gerenciar minhas notificações dentro da plataforma,  
para ficar ciente de convites, sugestões de missão, ofertas diretas e atualizações de contratos.

**Regras de Negócio:**
* **RN92:** O sistema deve gerar notificações para eventos relevantes: envio/aceite/recusa/expiração de convites de grupo, dissolução de grupo, saída/remoção de membro, transferência de liderança, sugestão de missão ao Chefe, oferta direta de missão, aceite/desistência em missão, edição/cancelamento de missão e conclusão de missão.
* **RN93:** O usuário pode visualizar suas notificações, identificar quantas estão não lidas e marcá-las individualmente, automaticamente ao clicar em "Abrir" na notificação ou todas de uma vez como lidas.

**Critérios de Aceite:**

**Cenário 1: Visualização e leitura de notificações**  
Dado que o usuário possui novas notificações não lidas,  
Quando abrir a Central de Notificações (ou o menu do sino no cabeçalho),  
Então o sistema deve listar as notificações da mais recente para a mais antiga, destacando as não lidas.

**Cenário 2: Marcar notificações como lidas**  
Dado que o usuário possui notificações não lidas,  
Quando ele clicar em "Abrir" em uma notificação, no botão individual de leitura ou em "Marcar todas como lidas",  
Então o sistema deve marcar como lida(s) e atualizar o contador de não lidas imediatamente.

---

### Integração API RESTful (Fase 2 - RPG em Texto)

#### - US033 - Documentação e Consumo da API RESTful via JWT
**História:**  
Como Desenvolvedor / Cliente Externo (Jogo de RPG em Texto),  
eu quero consultar a documentação OpenAPI/Swagger e autenticar clientes na API RESTful,  
para integrar o jogo de texto ao mesmo banco de dados e regras de negócio do Hub da Guilda.

**Regras de Negócio:**
* **RN94:** Todos os endpoints públicos (leitura de missões, grupos, perfis e ranking) e autenticados (login, gestão de grupos, aceite e conclusão de missões) devem estar documentados via Swagger/OpenAPI.
* **RN95:** Clientes externos devem utilizar o mesmo fluxo de autenticação JWT e obedecer exatamente às mesmas regras de autorização e validação de negócio do portal web.

**Critérios de Aceite:**

**Cenário 1: Consulta à documentação Swagger/OpenAPI**  
Dado que o servidor Back-end está em execução,  
Quando um desenvolvedor acessar a rota da documentação OpenAPI/Swagger,  
Então o sistema deve exibir os endpoints, schemas de requisição/resposta e esquemas de autenticação Bearer JWT.

**Cenário 2: Requisição autenticada de cliente externo**  
Dado que o Jogo de RPG em Texto autenticou um aventureiro e obteve um JWT válido,  
Quando enviar uma requisição protegida com o cabeçalho `Authorization: Bearer <token>`,  
Então a API deve validar o token e executar a operação aplicando as regras de negócio da guilda.

---

#### - US034 - Sincronização de Missões entre o Jogo de RPG em Texto e o Hub Web
**História:**  
Como Jogador do RPG em Texto (Aventureiro),  
eu quero consultar missões disponíveis e aceitar ou acompanhar missões diretamente pelo jogo de texto,  
para que minhas ações no jogo sejam refletidas instantaneamente no portal web da guilda.

**Regras de Negócio:**
* **RN96:** As operações executadas via API pelo jogo (ex: `GET /missoes`, `POST /missoes/{id}/aceitar`) devem persistir no mesmo banco relacional PostgreSQL utilizado pelo portal web.
* **RN97:** Qualquer alteração de estado realizada pelo jogo deve respeitar todas as restrições de perfil e chefia de grupo (ex: apenas o Chefe pode aceitar pelo grupo).

**Critérios de Aceite:**

**Cenário 1: Missão aceita no jogo reflete no portal web**  
Dado que o jogador aceitou uma missão no RPG em Texto via `POST /missoes/{id}/aceitar`,  
Quando um usuário consultar a mesma missão no portal web,  
Então o grupo do jogador deve aparecer imediatamente na lista de grupos que aceitaram e suas métricas devem estar atualizadas.

---

## Requisitos Não Funcionais

### - RNF001 - Política de senha
**Descrição:** Todas as senhas cadastradas no sistema devem conter no mínimo 8 e no máximo 100 caracteres. A composição da senha deve incluir obrigatoriamente: pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial. O uso do caractere "espaço" não é permitido.

### - RNF002 - Segurança, Criptografia e Autenticação Stateless (JWT)
**Descrição:** As senhas devem ser armazenadas no banco de dados exclusivamente em formato hash criptográfico seguro (ex: BCrypt), nunca em texto puro. A autenticação entre clientes (Portal Web e Jogo de RPG em Texto) e o Back-end deve ser stateless utilizando JSON Web Token (JWT) via Spring Security, com validação rigorosa de permissões por perfil (`Visitante`, `Solicitante`, `Aventureiro`) e propriedade de recursos (ex: apenas o Chefe do Grupo aceita missões; apenas o Solicitante autor gerencia sua missão).

### - RNF003 - Arquitetura Desacoplada e Comunicação REST/JSON
**Descrição:** O sistema deve seguir a arquitetura Client-Server desacoplada: o Front-end (SPA em React com TypeScript, comunicando via Axios ou Fetch API) não pode acessar o banco de dados diretamente, realizando todas as operações por meio da API RESTful do Back-end (Java com Spring Boot) utilizando JSON como formato padrão de troca de dados.

### - RNF004 - Persistência, Integridade Relacional e Controle de Concorrência
**Descrição:** Todos os dados do sistema devem ser persistidos em banco de dados relacional PostgreSQL utilizando Spring Data JPA, garantindo integridade referencial, unicidade global do campo E-mail entre Solicitantes e Aventureiros, e atomicidade transacional em operações concorrentes (como múltiplos grupos aceitando a mesma missão e definição exclusiva de um único `grupoQueConcluiu`).

### - RNF005 - Documentação Interativa da API (Swagger/OpenAPI)
**Descrição:** Todos os endpoints REST expostos pelo Back-end devem estar documentados com Swagger/OpenAPI, especificando parâmetros, códigos de status HTTP, formatos de payload e requisitos de autenticação JWT, garantindo interoperabilidade com a Fase 2 (RPG em Texto).

### - RNF006 - Usabilidade, Responsividade e Feedback Visual
**Descrição:** A interface SPA deve ser responsiva (adaptável a desktops, tablets e dispositivos móveis), fluida e reativa, fornecendo feedback claro ao usuário para estados de carregamento, sucesso, validação inline em formulários e mensagens de erro amigáveis (incluindo páginas de Erro 404 para recursos inexistentes).

### - RNF007 - Desempenho e Paginação de Consultas
**Descrição:** Listagens potencialmente extensas — como Quadro de Missões, Busca de Grupos, Ranking Geral e Central de Notificações — devem utilizar paginação no Back-end para manter baixo consumo de memória e tempos de resposta adequados.

### - RNF008 - Validação e Armazenamento de Imagens (Perfil e Grupos)
**Descrição:** O upload de foto de perfil de usuários e de foto de grupos deve validar o formato do arquivo (aceitando formatos padrão de imagem web como PNG, JPEG e WebP) e respeitar limite máximo de tamanho (2 MB), exibindo avatar/ícone padrão sempre que não houver imagem cadastrada.

### - RNF009 - Rotina Automática de Expiração de Convites
**Descrição:** O Back-end deve possuir mecanismo agendado (ou verificação combinada com rotina periódica) para expirar automaticamente convites de grupo após 7 dias corridos do envio, tratando-os como recusa e executando a dissolução automática do grupo caso o Chefe reste como único membro sem convites pendentes.

---

## Regras de Negócio

### Contas e Autenticação

#### RN001 - Formulário Solicitante
**Descrição:** O formulário de criação de contas do Solicitante deve conter os campos obrigatórios: Nome completo, E-mail, Cidade e criar uma senha seguindo a RN002.

#### RN002 - Política de senha
**Descrição:** A senha deve conter no mínimo 8 caracteres máximo 100 caracteres, incluindo pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial com exceção do espaço.

#### RN003 - Formulário Aventureiro
**Descrição:** O formulário de criação de contas do Aventureiro deve conter os campos obrigatórios: Nome completo, E-mail, Classe e criar uma senha seguindo a RN002, além de inicializar as métricas de missões aceitas e bem-sucedidas com valor zero.

#### RN004 - Unicidade Global de E-mail
**Descrição:** O endereço de e-mail deve ser único em toda a plataforma, não podendo ser compartilhado nem reutilizado entre contas de Solicitantes e Aventureiros, tanto no cadastro quanto na edição de perfil.

#### RN005 - Segurança na Autenticação, Logout e Fluxo Isolado de Senha
**Descrição:** Mensagens de erro de login devem ser sempre genéricas ("E-mail ou senha incorretos."). O logout deve remover/invalidar o token JWT no cliente, bloqueando acesso subsequente a rotas protegidas. A alteração e a recuperação de senha devem ocorrer em fluxos isolados do formulário de edição de perfil.

---

### Perfis e Visualização Pública

#### RN006 - Acesso Público aos Perfis e Páginas de Erro
**Descrição:** Os perfis de Solicitantes, Aventureiros e Grupos de Aventureiros são de visualização pública (acessíveis a Visitantes e usuários autenticados). Tentativas de acesso a IDs inexistentes ou contas/grupos excluídos devem exibir tela de Erro 404.

#### RN007 - Campos Editáveis e Valores Padrão de Exibição
**Descrição:** Aventureiros podem editar apenas Nome completo, E-mail, Descrição Pessoal e Foto de Perfil (não alteram Classe nem Grupos pelo formulário de perfil); caso a Descrição esteja vazia, exibe-se "Este herói é de poucas palavras". Solicitantes podem editar apenas Nome completo, E-mail, Cidade e Foto de Perfil.

---

### Grupos de Aventureiros e Hierarquia

#### RN008 - Grupo Solo Padrão
**Descrição:** Todo aventureiro recém-cadastrado recebe automaticamente um "grupo solo" no qual é o único integrante e Chefe. Não é permitido sair ou dissolver manualmente o grupo solo, nem convidar outros membros para ele.

#### RN009 - Criação de Grupos Multiusuário e Cargo de Chefe
**Descrição:** O aventureiro que cria um novo grupo é automaticamente designado como "Chefe do Grupo". É obrigatório convidar pelo menos um outro aventureiro cadastrado no momento da criação.

#### RN010 - Prazo de Convites e Dissolução Automática
**Descrição:** Convites de grupo têm validade de 7 dias corridos; após esse prazo, expiram automaticamente e são tratados como recusa. Se todos os convites de um grupo forem recusados ou expirarem (ou se membros saírem), deixando o Chefe como único integrante restante sem convites pendentes, o sistema deve dissolver automaticamente o grupo e notificar o Chefe.

#### RN011 - Multipertencimento Sem Exclusividade
**Descrição:** Aventureiros e grupos não possuem limite de exclusividade: um aventureiro pode participar de múltiplos grupos e aceitar diversas missões ao mesmo tempo.

#### RN012 - Governança e Transferência de Chefia
**Descrição:** Apenas o Chefe do Grupo pode editar dados do grupo, enviar novos convites, remover membros, transferir liderança, dissolver o grupo manualmente ou aceitar/desistir de missões em nome do grupo. O Chefe não pode sair de um grupo com outros membros sem antes transferir a chefia.

---

### Missões, Recompensas e Concorrência

#### RN013 - Múltiplas Recompensas por Missão
**Descrição:** Uma única missão pode oferecer múltiplas recompensas simultâneas (`0..n`).

#### RN014 - Concorrência e Aceite Exclusivo pelo Chefe
**Descrição:** Uma mesma missão ativa pode ser aceita por vários grupos diferentes ao mesmo tempo, gerando concorrência. A ação de aceitar formalmente uma missão em nome de um grupo é exclusiva do Chefe do Grupo; membros comuns podem apenas utilizar a função "Sugerir Missão" para notificar seu Chefe.

#### RN015 - Oferta Direta de Missões
**Descrição:** O Solicitante pode ofertar suas missões ativas diretamente para grupos específicos, cabendo exclusivamente ao Chefe do grupo ofertado aceitar ou recusar a oferta.

#### RN016 - Conclusão Única e Atualização de Métricas
**Descrição:** Somente um único grupo pode ser relacionado ao campo "Grupo que concluiu" de uma missão, devendo pertencer obrigatoriamente aos grupos que a aceitaram. Ao encerrar uma missão como realizada com sucesso, as métricas de "Missões realizadas com sucesso" do grupo vencedor e de seus membros são incrementadas automaticamente; após `foiRealizada = true`, a missão não pode mais ser editada, excluída, aceita ou abandonada.

---

### Ranking, Busca, Notificações e Integração API

#### RN017 - Critérios do Ranking Geral
**Descrição:** O Ranking Geral de Grupos ordena os grupos pelo maior número de missões realizadas com sucesso, utilizando como desempate a maior taxa de sucesso (realizadas com sucesso / aceitas) e, em seguida, ordem alfabética.

#### RN018 - Notificações e Consistência entre Web e Fase 2 (RPG em Texto)
**Descrição:** Todos os eventos de convite, sugestão, oferta direta, alteração/cancelamento e conclusão de missão geram notificações aos envolvidos. As operações realizadas pelo cliente externo (Jogo de RPG em Texto) por meio da API RESTful devem obedecer integralmente às mesmas regras de negócio e refletir em tempo real no portal web.

---

## Requisitos de Interface

Os requisitos de interface definem o comportamento visual, a organização das telas e a experiência do usuário na Single Page Application (React + TypeScript), adotando por padrão **tema escuro com estética medieval** (superfícies escuras em tons de obsidiana/ferro, acentos em ouro/âmbar envelhecido, tipografia de destaque medieval para títulos e ícones temáticos) e mantendo fidelidade aos esboços iniciais de perfil de Solicitante e Aventureiro.

### - RI001 - Estrutura Global de Navegação, Tema Escuro Medieval e Feedback
* **Cabeçalho persistente fixo no topo:** Disposto em três regiões no desktop:
  * **Esquerda:** Identidade visual e título **"Aves de Rapina"**.
  * **Centro:** Links principais de navegação (**Quadro de Missões**, **Grupos**, **Ranking** e, quando autenticado, **Meu Painel** e **Nova Missão** / **Criar Grupo**).
  * **Direita:** Para **Visitante**, botões **Entrar** e **Cadastrar**; para **Solicitante / Aventureiro autenticado**, ícone de **Notificações** (com badge de não lidas), link para **Meu Perfil** (com nome e `#ID`), **Configurações** e botão **Sair**.
* **Botão de Voltar:** Todas as telas internas, perfis públicos, detalhes de missão/grupo, formulários de criação/edição, configurações, notificações, recuperação de senha e tela de Erro 404 devem apresentar botão **Voltar** para retornar à tela anterior (com fallback seguro).
* **Identificadores visíveis e feedback:** IDs (`#id`) devem ficar visíveis em perfis, cards, listagens e seletores; mensagens de validação devem aparecer inline abaixo dos campos inválidos; ações concluídas ou bloqueadas devem exibir alertas claros; acessos a recursos inexistentes devem renderizar página dedicada de **Erro 404**.

### - RI002 - Telas de Cadastro, Login e Segurança da Conta
* **Seleção de tipo de cadastro:** Permitir alternância clara entre cadastro de **Solicitante** (Nome completo, E-mail, Cidade, Senha, Confirmar Senha) e **Aventureiro** (Nome completo, E-mail, Classe, Senha, Confirmar Senha).
* **Indicador de requisitos de senha:** Nos formulários de cadastro, alteração de senha e redefinição de senha, exibir de forma clara os critérios da RNF001 (8–100 caracteres, maiúscula, minúscula, número, caractere especial, sem espaços) destacando o que ainda falta preencher.
* **Tela de Login e Recuperação:** Campos de E-mail e Senha com link "Esqueci minha senha" para fluxo isolado de recuperação.

### - RI003 - Tela de Perfil do Solicitante
Baseada no wireframe visual de perfil do Solicitante:
* **Cabeçalho do perfil em duas colunas:**
  * **Coluna esquerda:** Moldura quadrada destinada à **Foto de Perfil** do solicitante (exibindo avatar padrão caso não possua imagem enviada).
  * **Coluna direita:** Nome completo com `#ID` em destaque na mesma linha da localização (`Cidade: <cidade>`), e logo abaixo o e-mail de contato (`Contato: <email>`).
* **Indicador de histórico:** Logo abaixo do cabeçalho, exibir o contador `Missões postadas: <quantidade>`.
* **Grade de cards de missões:** Exibir as missões postadas em grid responsivo (3 colunas em desktop, ajustando para 2 ou 1 coluna em telas menores), ordenadas por padrão das missões `Ativa`s para as `Completa`s e das mais recentes para as mais antigas.
* **Estrutura de cada card de missão:** Deve conter obrigatoriamente **Título/Nome da Missão** (com `#ID`), **Local**, **Recompensa(s)** e **Status atual** (`Ativa`, `Completa`, etc.), sendo clicável para abrir os detalhes da missão.
* **Estado vazio e ações do dono:** Caso o solicitante tenha 0 missões, exibir no lugar da grade a mensagem amigável `"Este solicitante ainda não postou nenhuma missão no quadro da guilda"`. Quando visualizado pelo próprio solicitante autenticado, exibir atalho para editar perfil e gerenciar missões.

### - RI004 - Tela de Perfil do Aventureiro
Baseada no wireframe visual de perfil do Aventureiro:
* **Layout principal em três colunas (responsivo em telas menores):**
  * **Coluna esquerda:** Moldura quadrada da **Foto de Perfil** (com avatar padrão caso não haja imagem) e, imediatamente abaixo da moldura, as métricas numéricas: `Missões aceitas: <N>` e `Missões bem sucedidas: <N>`.
  * **Coluna central:** Linha superior com **Nome completo**, `#ID` e **Classe** em destaque; abaixo, `Contato: <email>`; abaixo, bloco `Descrição:` exibindo o texto pessoal do aventureiro (ou `"Este herói é de poucas palavras"` caso não preenchida).
  * **Coluna direita:** Bloco `Grupos:` listando todos os grupos dos quais o aventureiro faz parte (com miniatura de foto do grupo, `#ID`, selo de Chefe quando aplicável e links clicáveis para o perfil de cada grupo).
* **Ações do dono:** Quando visualizado pelo próprio aventureiro autenticado, exibir atalho para **Editar Perfil** e **Criar Novo Grupo**.

### - RI005 - Quadro de Missões e Página de Detalhes da Missão
* **Quadro de Missões:** Campo de busca textual no topo, painel de filtros (Local, Status, Recompensa, Ordenação) com botão "Limpar Filtros", grade paginada de cards de missões e estado vazio amigável quando não houver correspondências.
* **Detalhes da Missão:** Exibição completa de Nome, `#ID`, Objetivo, Local, lista completa de Recompensas, bloco destacado **"Publicado por"** (foto, nome, `#ID` e cidade do Solicitante com botão **"Ver Perfil do Solicitante"**), Status atual, lista de Grupos que aceitaram (com foto, `#ID` e destaque ao Grupo vencedor quando concluída), seção **"Sugestões da Equipe"** (exibindo comentário do colega e botão rápido de aceite para o Chefe destinatário) e botões de ação contextuais:
  * **Chefe de Grupo (ou grupo solo):** Seletor de grupo liderado e botão **Aceitar Missão** (ou **Desistir** se já aceita).
  * **Membro comum de grupo:** Seletor de grupo, campo de observação opcional e botão **Sugerir Missão**.
  * **Solicitante autor:** Botões para **Editar**, componente de pesquisa interativa para **Ofertar Diretamente para Grupos** (pesquisa por nome ou ID exibindo foto, nome, chefe e `#ID`), **Gerenciar Status / Concluir** e **Cancelar Missão**.

### - RI006 - Painel e Perfil de Grupo de Aventureiros
* **Perfil público do Grupo:** Exibição da **Foto do Grupo** (ou ícone de escudo padrão), Nome, `#ID`, Descrição, identificação do **Chefe do Grupo** (`#ID`), lista de integrantes (com foto miniatura, nome, `#ID`, classe e link para perfil), contadores de missões aceitas e realizadas com sucesso, e listas de missões em andamento e concluídas.
* **Área de gerenciamento (apenas membros/Chefe):** Controle exclusivo do Chefe para alterar a **Foto do Grupo**, editar dados, convidar aventureiros através de busca interativa (por nome, classe ou ID exibindo foto, nome, classe e `#ID`), remover membros, transferir liderança e dissolver o grupo; além de botão **Sair do Grupo** para integrantes.

### - RI007 - Painel do Solicitante e Formulário de Criação/Conclusão de Missão
* **Painel do Solicitante:** Lista das missões criadas com `#ID`, status, botão **Nova Missão** e ações diretas por item.
* **Formulário de Missão:** Inputs para Nome, Objetivo, Local e construtor dinâmico de Recompensas (botão "+ Adicionar Recompensa" e remoção individual).
* **Conclusão de Missão:** Seletor de desfecho (`Realizada com sucesso` vs. `Realizada sem sucesso`) e seletor obrigatório dos grupos que aceitaram a missão para escolha do único `Grupo que concluiu` quando marcada com sucesso.

### - RI008 - Ranking Geral de Grupos e Central de Notificações
* **Ranking Geral:** Tabela ordenada exibindo Posição, Grupo (com miniatura de foto, nome clicável e `#ID`), Chefe, Quantidade de Membros, Missões Realizadas com Sucesso, Missões Aceitas e Taxa de Sucesso.
* **Central de Notificações:** Ícone de sino no cabeçalho com badge de não lidas e página dedicada listando alertas cronológicos com marcação visual de não lidas, botões **Abrir** (que navega até o destino e marca automaticamente a notificação como lida), leitura individual e **Marcar todas como lidas**.
