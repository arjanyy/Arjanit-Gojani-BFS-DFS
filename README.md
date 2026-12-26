# Arjanit Gojani | Projekti BFS dhe DFS

Aplikacion në Java për të krahasuar përshkimin në gjerësi (BFS) dhe në thellësi (DFS). Animacioni tregon hap pas hapi kulmet e vizituara, radhën e BFS-së dhe stivën e DFS-së.

**Autorët e punimit** janë Eliona Mulaj dhe Arjanit Gojani, Fakulteti i Shkencave Matematike-Natyrore, Universiteti i Prishtinës.

## Si ta hapësh

Me Java 17 ose më të re dhe një mjedis grafik, ekzekuto nga dosja kryesore e projektit

```sh
java -jar app/BFS_DFS.jar
```

Në Ubuntu mund të përdorësh edhe `./app/Hap_BFS_DFS.sh`.

## Provo një shembull

Zgjidh nisjen **0**, cakun **5** dhe hap skedën **Krahasimi**.

| Algoritmi | Rruga | Numri i brinjëve |
| --- | --- | --- |
| BFS | 0 → 2 → 5 | 2 |
| DFS | 0 → 1 → 3 → 5 | 3 |

Në grafet pa pesha, BFS gjen rrugën me më pak brinjë. Rruga e DFS-së varet nga rendi i fqinjëve. Provo edhe cakun **6** për të parë si sillet secili algoritëm kur kulmi është i izoluar.

## Kompilimi nga kodi burimor

Me JDK 17 ose më të ri, ekzekuto

```sh
javac --release 17 -encoding UTF-8 -d bin src/*.java
java -cp bin GraphTraversal
```

## Materialet

- [Kodi burimor](src/)
- [Aplikacioni dhe skripti për Linux](app/)
- [Udhëzimet e përdorimit](docs/Udhezime.txt)
- [Punimi në PDF](docs/Punimi_BFS_DFS.pdf) dhe [në Word](docs/Punimi_BFS_DFS.docx)
- [Rezultatet e eksperimenteve](docs/Rezultatet.txt)
