# Configurações de origem dos dados e integração com a API Spring Boot.

from dataclasses import dataclass

URL_CLUBES: str = "https://fbref.com/en/comps/24/Serie-A-Stats"

# Lista de tuplas (url_elenco, nome_clube) conforme especificado no UC 03.
LINKS_ATLETAS: list[tuple[str, str]] = [
    ("https://fbref.com/en/squads/639950ae/Flamengo-Stats", "Flamengo"),
    ("https://fbref.com/en/squads/abdce579/Palmeiras-Stats", "Palmeiras"),
    ("https://fbref.com/en/squads/2091c619/Athletico-Paranaense-Stats", "Athletico–PR"),
    ("https://fbref.com/en/squads/84d9701c/Fluminense-Stats", "Fluminense"),
    ("https://fbref.com/en/squads/157b7fee/Bahia-Stats", "Bahia"),
    ("https://fbref.com/en/squads/03ff5eeb/Cruzeiro-Stats", "Cruzeiro"),
    ("https://fbref.com/en/squads/422bb734/Atletico-Mineiro-Stats", "Atlético Mineiro"),
    ("https://fbref.com/en/squads/712c528f/Santos-Stats", "Santos"),
    ("https://fbref.com/en/squads/d680d257/Coritiba-Stats", "Coritiba"),
    ("https://fbref.com/en/squads/f98930d1/Red-Bull-Bragantino-Stats", "RB Bragantino"),
    ("https://fbref.com/en/squads/5f232eb1/Sao-Paulo-Stats", "São Paulo"),
    ("https://fbref.com/en/squads/d9fdd9d9/Botafogo-RJ-Stats", "Botafogo–RJ"),
    ("https://fbref.com/en/squads/33f95fe0/Vitoria-Stats", "Vitória"),
    ("https://fbref.com/en/squads/bf4acd28/Corinthians-Stats", "Corinthians"),
    ("https://fbref.com/en/squads/289e8847/Mirassol-Stats", "Mirassol"),
    ("https://fbref.com/en/squads/83f55dbe/Vasco-da-Gama-Stats", "Vasco da Gama"),
    ("https://fbref.com/en/squads/d5ae3703/Gremio-Stats", "Grêmio"),
    ("https://fbref.com/en/squads/6f7e1f03/Internacional-Stats", "Internacional"),
    ("https://fbref.com/en/squads/2d4d7b6a/Remo-Stats", "Remo"),
    ("https://fbref.com/en/squads/baa296ad/Chapecoense-Stats", "Chapecoense"),
]


@dataclass(frozen=True)
class ConfiguracaoApi:
    """Parâmetros de conexão com a camada de manipulação (Java Spring Boot)."""

    base_url: str = "http://localhost:8081"
    endpoint_ingestao: str = "/api/v1/ingestoes-brasileirao"
    timeout_segundos: float = 180.0