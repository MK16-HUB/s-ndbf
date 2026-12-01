# Cosmic Skeleton (Fabric, Minecraft 26.3)

Mod **client-side** que troca a sua skin por um esqueleto cujos ossos têm o efeito
cósmico animado da armadura do Infinito (Avaritia): nebulosa em movimento e estrelas piscando.

## Recursos
- Ossos animados (coluna, costelas, pelve, braços e pernas) com textura cósmica
- Crânio claro de osso (ou cósmico), com olhos brilhantes pulsando
- Capuz e manto com ombreiras (camada externa da skin, semitransparente)
- Paleta arco-íris (estilo Infinito)
- Modelo de braços finos (Alex)
- Opção de aplicar em todos os jogadores (só você vê)

## Como obter o .jar (escolha um caminho)

### A) Sem instalar nada: GitHub Actions
1. Crie um repositório no GitHub e envie todo o conteúdo desta pasta.
2. Abra a aba **Actions**, rode o workflow **build** (ou ele roda sozinho no push).
3. Baixe o artefato `cosmic-skeleton-jar` quando terminar.

### B) No seu computador
1. Instale o **JDK 25** e o **Gradle 9.7+**.
2. Nesta pasta: `gradle build`
3. O jar fica em `build/libs/cosmic-skeleton-1.0.0.jar`.
   (Opcional: `gradle wrapper` para gerar o `gradlew`.)

## Instalar no CurseForge (app)
1. Crie um perfil: **Minecraft → Create Custom Profile → versão 26.3 → Fabric**.
2. Em **Add More Content**, procure e instale o **Fabric API** (para 26.3).
3. No perfil: **⋯ → Open Folder → mods** e cole o `cosmic-skeleton-1.0.0.jar` ali.
4. Abra o jogo e use `/cosmicskeleton`.

## Se a sua versão não for a 26.3
Edite `gradle.properties` (`minecraft_version`, `fabric_version`, `loader_version`)
com os valores de https://fabricmc.net/develop/ e recompile. Se aparecer erro de
compilação, mande a mensagem completa.

## Comandos (`/cosmicskeleton ...`)
| Comando | O que faz |
|---|---|
| `enabled on/off` | liga/desliga o mod |
| `hood on/off` | capuz |
| `robe on/off` | manto e ombreiras |
| `slim on/off` | braços finos (Alex) |
| `everyone on/off` | aplica em todos os jogadores |
| `palette cosmic/rainbow` | paleta de cores |
| `skull bone/cosmic` | crânio claro ou cósmico |
| `speed <0.1-5>` | velocidade da animação |

As opções ficam salvas em `config/cosmicskeleton.json`.
