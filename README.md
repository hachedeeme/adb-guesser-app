# adb-guesser-app

App de Android para adivinar personajes a partir de las imágenes de un pack. El pack de One Piece lo arma [opw-scraper](https://github.com/hachedeeme/opw-scraper/blob/main/README.md).

## Qué hace

1. Pide una franquicia y después Manga o Anime. Carga el pack elegido y mezcla las cartas.
2. Muestra las imágenes de la carta actual. Un toque abre el zoom: pellizco para acercar, doble toque para el zoom fijo, un toque sin zoom cierra.
3. Compara lo escrito con la respuesta. Si está bien, suma un acierto. "Rendirme" muestra el nombre sin sumar.
4. El nombre revelado abre `source` en el navegador cuando la carta lo trae, `source` debe ser un link a la wiki del personaje en cuestion.
5. El marcador es aciertos sobre cartas jugadas. Al terminar el mazo vuelve a empezar.

La semilla del mazo y el progreso se guardan mientras la activity vive, así una rotación no reinicia la partida.

## Requisitos

- JDK 11
- Android SDK, con `minSdk` 26

## Uso

Desde `adb-guesser-app/`, con un dispositivo o emulador conectado:

```bash
./gradlew :app:installDebug
./gradlew :app:test
```

## El pack

`assets/catalog.json` lista las franquicias y, dentro de cada una, Manga y Anime. `PackRepository` carga el JSON del modo elegido. Esos JSON van en el repo. Las imágenes no: `app/src/main/assets/packs/*/images/` está en `.gitignore`.

Para armar el directorio a partir de una corrida del scraper:

```bash
mkdir -p app/src/main/assets/packs/one-piece
cp ../opw-scraper/data/pack-manga.json app/src/main/assets/packs/one-piece/pack-manga.json
cp ../opw-scraper/data/pack-anime.json app/src/main/assets/packs/one-piece/pack-anime.json
cp -a ../opw-scraper/data/images app/src/main/assets/packs/one-piece/
```

Las rutas de `images` en cada JSON son relativas a ese directorio (`images/manga/<archivo>.webp` o `images/anime/<archivo>.webp`).

```json
{
  "id": "one-piece",
  "title": "One Piece",
  "prompt": "¿Quién es?",
  "cards": [
    {
      "id": "3f9a1c2e",
      "answer": "Monkey D. Luffy",
      "images": [
        "images/manga/3f9a1c2e_manga_pre_timeskip.webp",
        "images/manga/3f9a1c2e_manga_post_timeskip.webp"
      ],
      "source": "https://onepiece.fandom.com/wiki/Monkey_D._Luffy"
    }
  ]
}
```

`prompt` es la etiqueta del campo de texto. `source` es opcional. Un pack sin cartas muestra "El pack no tiene cartas."

## Qué cuenta como acierto

La comparación pasa el texto a minúsculas, saca tildes y convierte lo que no sea letra o número en espacio.

- El nombre completo normalizado siempre acierta: `monkey d luffy` vale para `Monkey D. Luffy`, y `Jose` para `José`.
- Si no es el nombre completo, cada palabra escrita tiene que aparecer en exactamente una carta del mazo. `luffy` acierta porque nadie más lo tiene. `monkey` no, porque también está en `Monkey D. Dragon`.
- Por eso `Bob` acierta en la carta `Bob` y falla en `Bob Smith`: el texto normalizado coincide con la carta corta.
- Un campo vacío no acierta. Un intento fallido se puede repetir y no cuenta como carta jugada hasta acertar o rendirse.
