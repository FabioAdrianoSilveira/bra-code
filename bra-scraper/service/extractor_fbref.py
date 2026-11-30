# Serviço responsável pela extração de dados brutos do FBref usando nodriver.

import asyncio
from bs4 import BeautifulSoup, Tag
import nodriver as nd

from model.atleta import Atleta
from model.clube import Clube
from model.goleiro import Goleiro
from model.linha import Linha


class ExtratorFbref:
    # Extrai clubes e atletas (goleiros e jogadores de linha) do FBref.

    # Mapeamento de colunas (A=0, B=1, C=2...) conforme a especificação do UC 03.
    COL_CLUBE_NOME = 1
    COL_CLUBE_PJ = 2
    COL_CLUBE_V = 3
    COL_CLUBE_E = 4
    COL_CLUBE_D = 5
    COL_CLUBE_GM = 6
    COL_CLUBE_GS = 7

    COL_ATLETA_NOME = 0
    COL_ATLETA_NAC = 1
    COL_ATLETA_POS = 2
    COL_ATLETA_MP = 4
    COL_ATLETA_CA = 5
    COL_ATLETA_CV = 6
    COL_ATLETA_2CA = 7
    COL_ATLETA_FC = 8
    COL_ATLETA_FS = 9

    COL_ATLETA_IMP = 10  # Coluna K (tabela 6)
    COL_ATLETA_CRZ = 11  # Coluna L (tabela 6)
    COL_ATLETA_INT = 12  # Coluna M (tabela 6)
    COL_ATLETA_DES = 13  # Coluna N (tabela 6)

    COL_T1_GOLS = 8       # Coluna I (tabela 1)
    COL_T1_AST = 9        # Coluna J (tabela 1)

    COL_T3_GS = 8         # Coluna I (tabela 3)
    COL_T3_CS = 10        # Coluna K (tabela 3)
    COL_T3_DEF = 11       # Coluna L (tabela 3)
    COL_T3_DEF_PCT = 12   # Coluna M (tabela 3)
    COL_T3_CS_JOGOS = 16  # Coluna Q (tabela 3)
    COL_T3_PEN_ATT = 18   # Coluna S (tabela 3)
    COL_T3_PEN_GS = 19    # Coluna T (tabela 3)
    COL_T3_PEN_DEF = 20   # Coluna U (tabela 3)
    COL_T3_PEN_PCT = 22   # Coluna W (tabela 3)

    COL_T4_CHUTES = 6     # Coluna G (tabela 4)
    COL_T4_ALVO = 7       # Coluna H (tabela 4)
    COL_T4_PEN_GOLS = 13  # Coluna N (tabela 4)
    COL_T4_PEN_TENT = 14  # Coluna O (tabela 4)

    def __init__(self, pausa_entre_requisicoes: float = 6.0) -> None:
        # Inicializa o extrator com intervalo de cortesia entre páginas.
        self.pausa_entre_requisicoes = pausa_entre_requisicoes

    async def _obter_html(self, navegador: nd.Browser, url: str) -> str:
        # Abre a URL no navegador controlado pelo nodriver e retorna o HTML.
        pagina = await navegador.get(url)
        await asyncio.sleep(self.pausa_entre_requisicoes)
        return await pagina.get_content()

    @staticmethod
    def _extrair_linhas_corpo(tabela: Tag, excluir_ultimas: int = 0) -> list[list[str]]:
        # Extrai linhas de dados (ignorando cabeçalhos intermediários) de uma tabela.
        corpo = tabela.find("tbody")
        if not corpo:
            return []

        linhas_validas: list[list[str]] = []
        for tr in corpo.find_all("tr", recursive=False):
            classes = tr.get("class") or []
            if "thead" in classes:
                continue
            celulas = [c.get_text(strip=True) for c in tr.find_all(["th", "td"], recursive=False)]
            if celulas:
                linhas_validas.append(celulas)

        if excluir_ultimas > 0 and len(linhas_validas) > excluir_ultimas:
            linhas_validas = linhas_validas[:-excluir_ultimas]

        return linhas_validas

    @staticmethod
    def _parse_int(valor: str) -> int:
        # Converte texto numérico para int com segurança.
        limpo = "".join(ch for ch in valor if ch.isdigit() or ch == "-")
        if not limpo or limpo == "-":
            return 0
        return int(limpo)

    @staticmethod
    def _parse_float(valor: str) -> float:
        # Converte texto decimal (com vírgula ou ponto) para float com segurança.
        limpo = valor.replace(",", ".").strip()
        filtrada = "".join(ch for ch in limpo if ch.isdigit() or ch in ".-")
        if not filtrada or filtrada in {"-", "."}:
            return 0.0
        return float(filtrada)

    @staticmethod
    def _separar_posicoes(texto_posicao: str) -> list[str]:
        # Separa posições de 2 caracteres quando há vírgula ou string maior que 2.
        limpo = texto_posicao.strip().upper()
        if not limpo:
            return []
        if "," in limpo:
            return [parte.strip() for parte in limpo.split(",") if parte.strip()]
        if len(limpo) > 2:
            return [limpo[i : i + 2] for i in range(0, len(limpo), 2)]
        return [limpo]

    @staticmethod
    def _celula(linha: list[str], indice: int) -> str:
        # Acessa uma coluna por índice sem estourar IndexError se faltar coluna.
        return linha[indice] if 0 <= indice < len(linha) else ""

    def parse_clubes(self, html: str) -> list[Clube]:
        # Extrai os clubes da primeira tabela da página da Série A.
        sopa = BeautifulSoup(html, "html.parser")
        tabelas = sopa.find_all("table")
        if not tabelas:
            return []

        linhas = self._extrair_linhas_corpo(tabelas[0], excluir_ultimas=0)
        clubes: list[Clube] = []

        for cols in linhas:
            nome = self._celula(cols, self.COL_CLUBE_NOME).strip()
            if not nome:
                continue
            clubes.append(
                Clube(
                    nome=nome,
                    total_partidas=self._parse_int(self._celula(cols, self.COL_CLUBE_PJ)),
                    vitorias=self._parse_int(self._celula(cols, self.COL_CLUBE_V)),
                    empates=self._parse_int(self._celula(cols, self.COL_CLUBE_E)),
                    derrotas=self._parse_int(self._celula(cols, self.COL_CLUBE_D)),
                    gols_marcados=self._parse_int(self._celula(cols, self.COL_CLUBE_GM)),
                    gols_sofridos=self._parse_int(self._celula(cols, self.COL_CLUBE_GS)),
                )
            )
        return clubes

    def parse_elenco_clube(
        self, html: str, nome_clube: str
    ) -> tuple[list[Atleta], list[Goleiro], list[Linha]]:
        # Extrai atletas (tab. 6), goleiros (apenas GK) e linha (apenas não-GK).
        sopa = BeautifulSoup(html, "html.parser")
        tabelas = sopa.find_all("table")

        atletas: list[Atleta] = []
        goleiros: list[Goleiro] = []
        linhas_stats: list[Linha] = []

        if len(tabelas) < 6:
            return atletas, goleiros, linhas_stats

        # 1. Lê primeiro a Tabela 6 (índice 5) para identificar posições (GK vs Linha)
        # e guardar as colunas brutas da própria tabela 6 para os jogadores de linha.
        nomes_goleiros: set[str] = set()
        colunas_t6_linha: dict[str, list[str]] = {}

        for cols in self._extrair_linhas_corpo(tabelas[5], excluir_ultimas=2):
            jogador = self._celula(cols, self.COL_ATLETA_NOME).strip()
            if not jogador:
                continue

            nacionalidade_raw = self._celula(cols, self.COL_ATLETA_NAC).strip()
            nacionalidade = nacionalidade_raw[-3:] if nacionalidade_raw else ""

            posicoes_raw = self._celula(cols, self.COL_ATLETA_POS).strip()
            posicoes = self._separar_posicoes(posicoes_raw)

            atletas.append(
                Atleta(
                    nome=jogador,
                    clube_nome=nome_clube,
                    nacionalidade=nacionalidade,
                    posicoes=posicoes,
                    media_partidas=self._parse_float(
                        self._celula(cols, self.COL_ATLETA_MP)
                    ),
                    cartao_amarelo=self._parse_int(
                        self._celula(cols, self.COL_ATLETA_CA)
                    ),
                    cartao_vermelho=self._parse_int(
                        self._celula(cols, self.COL_ATLETA_CV)
                    ),
                    segundo_cartao_amarelo=self._parse_int(
                        self._celula(cols, self.COL_ATLETA_2CA)
                    ),
                    faltas_cometidas=self._parse_int(
                        self._celula(cols, self.COL_ATLETA_FC)
                    ),
                    faltas_sofridas=self._parse_int(
                        self._celula(cols, self.COL_ATLETA_FS)
                    ),
                )
            )

            # Separa estritamente quem possui "GK" de quem é jogador de linha.
            if "GK" in posicoes:
                nomes_goleiros.add(jogador)
            else:
                colunas_t6_linha[jogador] = cols

        # 2. Tabela 3 (índice 2): extrai APENAS jogadores identificados como GK.
        for cols in self._extrair_linhas_corpo(tabelas[2], excluir_ultimas=0):
            jogador = self._celula(cols, self.COL_ATLETA_NOME).strip()
            if not jogador or jogador not in nomes_goleiros:
                continue

            goleiros.append(
                Goleiro(
                    atleta_nome=jogador,
                    clube_nome=nome_clube,
                    gols_sofridos=self._parse_int(self._celula(cols, self.COL_T3_GS)),
                    chutes_sofridos=self._parse_int(self._celula(cols, self.COL_T3_CS)),
                    defesas=self._parse_int(self._celula(cols, self.COL_T3_DEF)),
                    porcentagem_defesa=self._parse_float(
                        self._celula(cols, self.COL_T3_DEF_PCT)
                    ),
                    jogos_sem_sofrer_gols=self._parse_int(
                        self._celula(cols, self.COL_T3_CS_JOGOS)
                    ),
                    penaltis_disputados=self._parse_int(
                        self._celula(cols, self.COL_T3_PEN_ATT)
                    ),
                    gols_sofridos_penalti=self._parse_int(
                        self._celula(cols, self.COL_T3_PEN_GS)
                    ),
                    defesas_penalti=self._parse_int(
                        self._celula(cols, self.COL_T3_PEN_DEF)
                    ),
                    porcentagem_defesa_penalti=self._parse_float(
                        self._celula(cols, self.COL_T3_PEN_PCT)
                    ),
                )
            )

        # 3. Tabela 1 (índice 0): gols e assistências APENAS para jogadores de linha.
        gols_por_jogador: dict[str, int] = {}
        ast_por_jogador: dict[str, int] = {}
        for cols in self._extrair_linhas_corpo(tabelas[0], excluir_ultimas=2):
            jogador = self._celula(cols, self.COL_ATLETA_NOME).strip()
            if not jogador or jogador in nomes_goleiros:
                continue
            gols_por_jogador[jogador] = self._parse_int(
                self._celula(cols, self.COL_T1_GOLS)
            )
            ast_por_jogador[jogador] = self._parse_int(
                self._celula(cols, self.COL_T1_AST)
            )

        # 4. Tabela 4 (índice 3): chutes e pênaltis APENAS para jogadores de linha.
        chutes_por_jogador: dict[str, dict[str, int]] = {}
        for cols in self._extrair_linhas_corpo(tabelas[3], excluir_ultimas=2):
            jogador = self._celula(cols, self.COL_ATLETA_NOME).strip()
            if not jogador or jogador in nomes_goleiros:
                continue
            chutes_por_jogador[jogador] = {
                "chutes": self._parse_int(self._celula(cols, self.COL_T4_CHUTES)),
                "chutes_no_gol": self._parse_int(self._celula(cols, self.COL_T4_ALVO)),
                "gols_penalti": self._parse_int(
                    self._celula(cols, self.COL_T4_PEN_GOLS)
                ),
                "tentativas_penalti": self._parse_int(
                    self._celula(cols, self.COL_T4_PEN_TENT)
                ),
            }

        # 5. Consolida estatísticas de Linha APENAS para jogadores não-GK.
        for jogador, cols_t6 in colunas_t6_linha.items():
            dados_chute = chutes_por_jogador.get(jogador, {})
            linhas_stats.append(
                Linha(
                    atleta_nome=jogador,
                    clube_nome=nome_clube,
                    impedimentos=self._parse_int(
                        self._celula(cols_t6, self.COL_ATLETA_IMP)
                    ),
                    cruzamentos=self._parse_int(
                        self._celula(cols_t6, self.COL_ATLETA_CRZ)
                    ),
                    interceptacoes=self._parse_int(
                        self._celula(cols_t6, self.COL_ATLETA_INT)
                    ),
                    desarmes=self._parse_int(
                        self._celula(cols_t6, self.COL_ATLETA_DES)
                    ),
                    gols=gols_por_jogador.get(jogador, 0),
                    assistencias=ast_por_jogador.get(jogador, 0),
                    chutes=dados_chute.get("chutes", 0),
                    chutes_no_gol=dados_chute.get("chutes_no_gol", 0),
                    gols_penalti=dados_chute.get("gols_penalti", 0),
                    tentativas_penalti=dados_chute.get("tentativas_penalti", 0),
                )
            )

        return atletas, goleiros, linhas_stats

    # Orquestra a extração completa de clubes, atletas, goleiros e linhas.
    async def executar_extracao(
        self, url_clubes: str, links_atletas: list[tuple[str, str]]
    ) -> dict[str, list[object]]:
        """Orquestra a extração completa de clubes, atletas, goleiros e linhas."""
        navegador = None
        try:
            navegador = await nd.start(headless=False)
            html_clubes = await self._obter_html(navegador, url_clubes)
            clubes = self.parse_clubes(html_clubes)

            todos_atletas: list[Atleta] = []
            todos_goleiros: list[Goleiro] = []
            todas_linhas: list[Linha] = []

            for url_elenco, nome_clube in links_atletas:
                clube_limpo = nome_clube.strip()
                html_elenco = await self._obter_html(navegador, url_elenco)
                atletas, goleiros, linhas = self.parse_elenco_clube(
                    html_elenco, clube_limpo
                )
                todos_atletas.extend(atletas)
                todos_goleiros.extend(goleiros)
                todas_linhas.extend(linhas)

            return {
                "clubes": clubes,
                "atletas": todos_atletas,
                "goleiros": todos_goleiros,
                "linhas": todas_linhas,
            }
        except Exception:
            raise
        finally:
            if navegador is not None:
                navegador.stop()
