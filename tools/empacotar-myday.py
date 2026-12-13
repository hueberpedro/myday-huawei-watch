#!/usr/bin/env python3
"""Empacota o myday.json em pacotes de ate 1 KB para o Wear Engine P2P.

Protocolo (definido pelo MyDay, nao e formato da Huawei):
  {"tipo": "myday", "parte": 1, "total": N, "dados": "<trecho do JSON>"}
Concatenando os campos "dados" na ordem das partes, volta o JSON original.
Cada pacote serializado tem no maximo 1024 bytes em UTF-8 (limite de
mensagem P2P de 1 KB documentado pela Huawei para lite wearable).

Uso:
  python3 empacotar-myday.py [myday.json] [pacotes.json]
Sem arquivo de saida, imprime um pacote por linha.
"""
import json
import sys

LIMITE = 1024


def tamanho(pacote):
    return len(json.dumps(pacote, ensure_ascii=False, separators=(",", ":")).encode("utf-8"))


def empacotar(texto):
    # Parte o texto garantindo que o pacote final caiba em 1 KB.
    # Reserva margem para "parte"/"total" com ate 3 digitos.
    trechos = []
    resto = texto
    while resto:
        trecho = ""
        for caractere in resto:
            candidato = trecho + caractere
            pacote = {"tipo": "myday", "parte": 999, "total": 999, "dados": candidato}
            if tamanho(pacote) > LIMITE:
                break
            trecho = candidato
        if not trecho:
            raise ValueError("caractere nao cabe em um pacote de 1 KB")
        trechos.append(trecho)
        resto = resto[len(trecho):]
    total = len(trechos)
    if total > 999:
        raise ValueError("JSON grande demais: mais de 999 pacotes")
    pacotes = [
        {"tipo": "myday", "parte": i + 1, "total": total, "dados": trecho}
        for i, trecho in enumerate(trechos)
    ]
    for pacote in pacotes:
        assert tamanho(pacote) <= LIMITE
    return pacotes


def main():
    entrada = sys.argv[1] if len(sys.argv) > 1 else "myday.json"
    saida = sys.argv[2] if len(sys.argv) > 2 else None
    with open(entrada, encoding="utf-8") as arquivo:
        dados = json.load(arquivo)  # valida que e JSON
    texto = json.dumps(dados, ensure_ascii=False, separators=(",", ":"))
    pacotes = empacotar(texto)
    # Conferencia: remontar tem que dar o JSON original.
    remontado = "".join(p["dados"] for p in pacotes)
    assert json.loads(remontado) == dados
    linhas = [json.dumps(p, ensure_ascii=False, separators=(",", ":")) for p in pacotes]
    if saida:
        with open(saida, "w", encoding="utf-8") as arquivo:
            arquivo.write("\n".join(linhas) + "\n")
        print("OK: %d pacote(s) de ate 1 KB em %s" % (len(pacotes), saida))
    else:
        for linha in linhas:
            print(linha)
        print("# %d pacote(s), maior com %d bytes" % (len(pacotes), max(tamanho(p) for p in pacotes)), file=sys.stderr)
    return 0


if __name__ == "__main__":
    sys.exit(main())
