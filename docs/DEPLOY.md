# Hospedagem do back-end no Render

O back-end roda no [Render](https://render.com) no plano grátis, usando o `Dockerfile` da raiz. O banco continua no Supabase. O front-end fica na Vercel (`https://portal-da-filarmonica.vercel.app`).

## Arquivos

| Arquivo | Para que serve |
|---|---|
| `Dockerfile` | Compila com Maven + Java 25 e roda o `.jar` com memória limitada a 350 MB |
| `.dockerignore` | Deixa de fora da imagem o que não é necessário (target, docs, Postman) |
| `render.yaml` | Cria o serviço no Render já configurado (Blueprint) |

## Variáveis de ambiente

| Variável | Uso | Valor no Render |
|---|---|---|
| `PORT` | Porta do servidor | O Render preenche sozinho |
| `DB_URL`, `DB_USUARIO`, `DB_SENHA` | Conexão com o Supabase | Você define no painel (os mesmos valores do seu `.env`) |
| `BREVO_API_KEY`, `EMAIL_REMETENTE` | Envio do e-mail de recuperação de senha (Brevo) | Você define no painel. Vazias, o sistema só registra um aviso no log |
| `JWT_SEGREDO` | Chave que assina os tokens | Gerada pelo Render (`generateValue`) |
| `APP_ADMIN_SENHA` | Senha do primeiro administrador, usada só se o banco ainda não tiver nenhum ADMIN | Você define no painel |
| `CORS_ORIGENS` | Endereços que podem chamar a API pelo navegador | Vercel e localhost |

Como o repositório é público, nenhum segredo fica no código. No computador, eles ficam no arquivo `.env` da raiz (fora do Git; modelo em `.env.example`), que o `application.properties` importa. No Render, ficam no painel do serviço (Environment).

## Passo a passo

1. Faça o push deste repositório para o GitHub.
2. Em render.com, entre com a conta do GitHub.
3. **New → Blueprint** e escolha o repositório `prg03gestaodefilarmonicas`. O Render lê o `render.yaml`.
4. Preencha `APP_ADMIN_SENHA`, `DB_URL`, `DB_USUARIO` e `DB_SENHA` quando pedir (copie do seu `.env`) e confirme.
5. A primeira compilação leva alguns minutos. Quando terminar, a API fica em um endereço como `https://gestao-filarmonicas-api.onrender.com`.
6. Teste no navegador: `https://<endereço>/teoria/listarlicoes` deve devolver `[]` ou a lista de lições.
7. No projeto do front, coloque esse endereço na variável `VITE_API_URL` da Vercel.

## Limitações do plano grátis

- **O serviço dorme** depois de 15 minutos sem requisições. A primeira chamada depois disso leva cerca de 1 minuto.
- **Os PDFs enviados somem** quando o serviço reinicia ou é publicado de novo, porque o disco do plano grátis não é permanente. Para guardar de vez, o próximo passo é mandar os PDFs para o Supabase Storage.
- **O banco é o mesmo** usado no IntelliJ. O administrador criado localmente (`admin@f25.com`) também vale no servidor, então troque a senha dele em `PUT /minhaconta/senha` antes de divulgar o link.
