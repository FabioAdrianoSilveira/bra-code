# Cliente HTTP para enviar os dados brutos extraídos à API Spring Boot.

from dataclasses import asdict
import httpx

from config import ConfiguracaoApi


class ClienteApi:
    # Envia o lote de dados brutos para a camada de negócio resolver relacionamentos.

    def __init__(self, configuracao: ConfiguracaoApi) -> None:
        # Inicializa o cliente com a configuração da API.
        self.configuracao = configuracao

    def enviar_lote_bruto(self, dados_extraidos: dict[str, list[object]]) -> dict[str, object]:
        # Serializa os dataclasses e faz POST na API Spring Boot.
        payload = {
            "clubes": [asdict(item) for item in dados_extraidos.get("clubes", [])],
            "atletas": [asdict(item) for item in dados_extraidos.get("atletas", [])],
            "goleiros": [asdict(item) for item in dados_extraidos.get("goleiros", [])],
            "linhas": [asdict(item) for item in dados_extraidos.get("linhas", [])],
        }
        url = f"{self.configuracao.base_url}{self.configuracao.endpoint_ingestao}"

        with httpx.Client(timeout=self.configuracao.timeout_segundos) as cliente:
            resposta = cliente.post(url, json=payload)
            if resposta.is_error:
                print(f"Erro {resposta.status_code} da API: {resposta.text}")
            resposta.raise_for_status()
            return resposta.json() if resposta.content else {"status": resposta.status_code}