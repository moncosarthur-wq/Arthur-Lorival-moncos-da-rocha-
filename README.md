# ANIME STRIKE: LEGENDS

Protótipo Android em desenvolvimento, com foco em um lobby de tiro em terceira pessoa e apresentação 3D original.

## Estado atual do protótipo
- Aplicativo Android nativo em Kotlin, orientação horizontal.
- Lobby renderizado com OpenGL ES 2.0.
- Cenário 3D básico com plataforma, estruturas futuristas e câmera em perspectiva.
- Personagem estilizado construído com geometria 3D provisória.
- Giro da câmera ao arrastar o dedo horizontalmente.
- Seleção de dez heróis na interface.
- Pet Hawk estilizado flutuando ao lado do herói.
- Aba Arsenal com prévia geométrica de um rifle 3D.
- Interface de lobby com menus de Jogar, Personagens, Arsenal, Pets e Loja.
- GitHub Actions gera um APK de depuração automaticamente a cada push na branch main.

## O que ainda NÃO está implementado
Este projeto é um protótipo visual/técnico, não um jogo completo nem uma réplica de Blood Strike. Os modelos são formas geométricas provisórias. Ainda faltam modelos 3D detalhados, materiais e texturas PBR, animações esqueléticas, personagens e armas completos, controles de combate, movimentação do jogador, mapas, bots/multiplayer, áudio, progressão, loja funcional e otimização/perfil de desempenho em aparelhos reais.

A referência é a apresentação e a sensação de um jogo moderno de tiro. Os recursos, código, modelos e identidade visual devem ser originais ou devidamente licenciados; não copiar arquivos ou assets proprietários de outros jogos/animes.

## Permissões Android
O protótipo atual não precisa de permissões perigosas/runtime. OpenGL ES e a tela horizontal são declarados no manifesto. Quando forem adicionados recursos que realmente precisem de acesso externo — por exemplo internet para multiplayer, microfone para chat de voz ou notificações — a permissão correspondente será incluída e explicada antes de solicitar ao usuário. Não conceder permissões aleatórias.

## Gerar o APK
1. Abra a aba **Actions** deste repositório.
2. Selecione **Build Android APK**.
3. Se necessário, use **Run workflow**.
4. Aguarde a execução terminar com conclusão **success**.
5. Abra a execução e baixe o artefato **anime-strike-legends-debug**.
6. Extraia o ZIP e instale `app-debug.apk` no Android.

O APK de depuração é destinado a testes. Uma compilação bem-sucedida não substitui testes de instalação, desempenho e funcionamento em aparelhos reais.
