# AI kasutus selles projektis

Dokumenteerin siin, kus ja kuidas kasutasin AI-d (Claude Code) projekti arendamisel — läbipaistvus AI kasutuse kohta on osa töökuulutuse boonuspunktist ("Kogemus AI kasutamisega oma töös").

## Arhitektuuri planeerimine
Kasutasin AI-d kogu projekti arhitektuuri (teenuste piirid, andmemudel, tehnoloogiavalikud) esimese versiooni visandamiseks ja alternatiivide kaalumiseks (nt Maven vs Gradle, üks Postgres konteinerites mitu loogilist andmebaasi vs mitu konteinerit). Otsused ja põhjendused vaatasin ise läbi ja kohandasin oma kandideerimiskonteksti järgi.

## Boilerplate'i genereerimine
Entity/repository/controller skeletonid, Dockerfile'id, GitHub Actions workflow'd — AI genereeris esialgse versiooni, mille ma käsitsi läbi vaatasin ja vajadusel korrigeerisin (nimed, väljad, valideerimisreeglid äridomeeni järgi).

## Mida tegin ise
- Äriloogika otsused (staatuse masin, valideerimisreeglid, mis konkreetselt iga teenus vastutab)
- Koodi läbivaatus ja testimine — kontrollisin, et genereeritud kood vastab plaanile ja töötab
- Lõplikud tehnoloogia- ja struktuuriotsused
