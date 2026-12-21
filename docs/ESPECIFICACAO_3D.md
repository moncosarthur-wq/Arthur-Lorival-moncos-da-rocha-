# ANIME STRIKE: LEGENDS — especificação 3D

Este documento define a direção de desenvolvimento do jogo. Não representa assets 3D já concluídos.

## Requisito visual geral
O jogo deve usar cenários e personagens tridimensionais reais, com malhas 3D, materiais/texturas, iluminação, câmera em perspectiva e animações. Não substituir os modelos finais por retratos 2D ou apenas cubos/esferas.

## Personagens
- Os Sete Pecados Capitais: Meliodas, Ban, King, Diane, Gowther, Merlin e Escanor.
- Diane: aparência original do anime em sua forma pequena, após a transformação feita por Merlin.
- Os Dez Mandamentos: incluir todos os integrantes, incluindo Zeldris, Estarossa, Derrier e Monspeet.
- Todos os Dez Mandamentos devem ser modelados sem chifres.
- Preservar os visuais aprovados de Meliodas e Merlin como referência.
- Cada personagem precisa de malha, materiais, rig esquelético e animações próprias (idle, andar, correr, mirar, atacar e receber dano), conforme aplicável.

## Lobby 3D
- Lobby inteiramente tridimensional, com câmera que pode girar ao redor do personagem.
- Plataforma de apresentação, cenário com profundidade, iluminação e elementos de ambiente.
- Seleção de personagens, arsenal 3D, loja e área de pets.
- Hawk é um porquinho rosa falante, não um pássaro.

## Mapas 3D
1. Floresta do Reino das Fadas.
2. Reino dos Demônios (Purgatório).
3. Castelo de Liones.
4. Camelot.

Cada mapa deve ser um ambiente navegável 3D com terreno, estruturas, colisões, iluminação e pontos de interesse.

## Direção técnica
- Preparar pipeline para importar modelos .glb/.gltf com texturas e animações.
- Separar assets por personagem, mapa, armas e interface.
- Otimizar malhas, texturas e níveis de detalhe para Android.
- Oferecer configurações gráficas Baixo, Médio e Alto.
- Manter o protótipo geométrico atual identificado como provisório até os assets reais serem integrados e testados.

## Critério de conclusão
Um item só pode ser marcado como concluído depois que o asset 3D real estiver no repositório, importado no jogo e testado no dispositivo.