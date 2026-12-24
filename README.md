# Server Pulse: TPS & RAM

Plugin leggero per Paper e Purpur, per Minecraft 1.20.4 e versioni successive compatibili:

- `/bartps` attiva o nasconde una bossbar TPS aggiornata in tempo reale.
- `/barram` attiva o nasconde una bossbar con memoria JVM usata, massima e percentuale.
- Le barre diventano verdi quando i valori sono buoni, gialle in zona intermedia e rosse quando sono critici.
- Le soglie e l'intervallo di aggiornamento sono configurabili in `config.yml`.

La memoria mostrata è quella dell'heap JVM, non la RAM totale dell'host.

## Installazione

1. Scarica il JAR dalla pagina [Releases](https://github.com/yv1cs/server-pulse-tps-ram/releases).
2. Copialo nella cartella `plugins` del server Paper o Purpur.
3. Riavvia il server. I comandi sono disponibili a tutti per impostazione predefinita.

## Build

Richiede Java 17 e Maven:

```text
mvn package
```

Il plugin compilato si trova in `target/tps-ram-bars-1.0.0.jar`.
