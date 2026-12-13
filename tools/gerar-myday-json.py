#!/usr/bin/env python3
"""Gera o myday.json no formato do contrato do MyDay.

Uso:
  python3 gerar-myday-json.py [entrada.json] [saida.json]

Sem entrada, usa os dados de exemplo genéricos.
A entrada pode ser parcial: campos ausentes são completados
com o exemplo. Validação básica de tipos e faixas.
"""
import json
import sys

EXEMPLO = {
    "versao": 1,
    "atualizadoEm": "08/12 19:30",
    "hoje": {
        "diaSemana": "TER",
        "data": "08/12",
        "compromissos": [
            {"hora": "09:00", "titulo": "Compromisso de exemplo"},
            {"hora": "18:30", "titulo": "Atividade de exemplo"},
        ],
    },
    "sono": {"horas": "7h 30min", "despertares": 2, "qualidade": "Boa", "resumo": "Sono bom, poucos despertares"},
    "corpo": {"passos": 8432, "batimentos": 72, "spo2": 98, "estresse": 35, "nivelEstresse": "Baixo"},
    "contas": [
        {"nome": "Conta de exemplo A", "valor": "R$ 100,00", "vence": "hoje"},
        {"nome": "Conta de exemplo B", "valor": "R$ 250,00", "vence": "em 3 dias"},
    ],
    "meta": {
        "titulo": "Reserva mensal",
        "guardado": "R$ 1.200,00",
        "alvo": "R$ 2.000,00",
        "percentual": 60,
    },
}


def mesclar(base, extra):
    if isinstance(base, dict) and isinstance(extra, dict):
        saida = dict(base)
        for chave, valor in extra.items():
            saida[chave] = mesclar(base.get(chave), valor)
        return saida
    return extra


def validar(dados):
    erros = []
    if dados.get("versao") != 1:
        erros.append("versao deve ser 1")
    for secao in ("hoje", "sono", "corpo", "contas", "meta"):
        if secao not in dados:
            erros.append("falta secao: " + secao)
    corpo = dados.get("corpo", {})
    for campo in ("passos", "batimentos", "spo2", "estresse"):
        valor = corpo.get(campo)
        if not isinstance(valor, (int, float)) or valor < 0:
            erros.append("corpo.%s deve ser numero >= 0" % campo)
    if isinstance(corpo.get("spo2"), (int, float)) and corpo["spo2"] > 100:
        erros.append("corpo.spo2 deve ser <= 100")
    percentual = dados.get("meta", {}).get("percentual")
    if not isinstance(percentual, (int, float)) or not 0 <= percentual <= 100:
        erros.append("meta.percentual deve estar entre 0 e 100")
    if not isinstance(dados.get("contas"), list):
        erros.append("contas deve ser uma lista")
    if not isinstance(dados.get("hoje", {}).get("compromissos"), list):
        erros.append("hoje.compromissos deve ser uma lista")
    return erros


def main():
    entrada = sys.argv[1] if len(sys.argv) > 1 else None
    saida = sys.argv[2] if len(sys.argv) > 2 else "myday.json"
    dados = EXEMPLO
    if entrada:
        with open(entrada, encoding="utf-8") as arquivo:
            dados = mesclar(EXEMPLO, json.load(arquivo))
    erros = validar(dados)
    if erros:
        for erro in erros:
            print("ERRO:", erro, file=sys.stderr)
        return 1
    with open(saida, "w", encoding="utf-8") as arquivo:
        json.dump(dados, arquivo, ensure_ascii=False, indent=2)
        arquivo.write("\n")
    print("OK: %s gerado e validado" % saida)
    return 0


if __name__ == "__main__":
    sys.exit(main())
