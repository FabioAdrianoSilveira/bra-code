# Modelo de dados bruto extraído para estatísticas de goleiro.

from dataclasses import dataclass


@dataclass
class Goleiro:
    atleta_nome: str
    clube_nome: str
    gols_sofridos: int = 0
    chutes_sofridos: int = 0
    defesas: int = 0
    porcentagem_defesa: float = 0.0
    jogos_sem_sofrer_gols: int = 0
    penaltis_disputados: int = 0
    gols_sofridos_penalti: int = 0
    defesas_penalti: int = 0
    porcentagem_defesa_penalti: float = 0.0