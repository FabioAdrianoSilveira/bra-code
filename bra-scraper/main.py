"""Ponto de entrada da camada de extração (UC 03)."""

import asyncio
import json
import logging

from config import ConfiguracaoApi, LINKS_ATLETAS, URL_CLUBES
from service.cliente_api import ClienteApi
from service.extractor_fbref import ExtratorFbref

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s - %(message)s",
)
LOGGER = logging.getLogger("uc03_extracao")


async def main() -> None:
    # Executa a extração no FBref e envia os dados brutos para a API Java.
    extrator = ExtratorFbref(pausa_entre_requisicoes=12.0)
    cliente_api = ClienteApi(ConfiguracaoApi())

    LOGGER.info("Iniciando extração dos clubes da Série A...")
    dados = await extrator.executar_extracao(URL_CLUBES, LINKS_ATLETAS)

    LOGGER.info(
        "Extraídos: %d clubes, %d atletas, %d goleiros, %d registros de linha.",
        len(dados["clubes"]),
        len(dados["atletas"]),
        len(dados["goleiros"]),
        len(dados["linhas"]),
    )

    LOGGER.info("Enviando dados brutos para a API Spring Boot...")
    retorno_api = cliente_api.enviar_lote_bruto(dados)
    LOGGER.info("Ingestão concluída pela API: %s", json.dumps(retorno_api, ensure_ascii=False))


if __name__ == "__main__":
    asyncio.run(main())