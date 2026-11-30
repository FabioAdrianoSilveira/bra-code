# Modelo de dados bruto extraído para estatísticas de jogador de linha.

from dataclasses import dataclass


@dataclass
class Linha:
    atleta_nome: str
    clube_nome: str
    impedimentos: int = 0
    cruzamentos: int = 0
    interceptacoes: int = 0
    desarmes: int = 0
    gols: int = 0
    assistencias: int = 0
    chutes: int = 0
    chutes_no_gol: int = 0
    gols_penalti: int = 0
    tentativas_penalti: int = 0