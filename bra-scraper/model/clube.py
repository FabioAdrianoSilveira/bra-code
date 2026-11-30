# Modelo de dados bruto extraído para um clube do Brasileirão.

from dataclasses import dataclass


@dataclass
class Clube:
    nome: str
    total_partidas: int
    vitorias: int
    empates: int
    derrotas: int
    gols_marcados: int
    gols_sofridos: int