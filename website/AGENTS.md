# Writing the manual (agents)

Read this file only for a website task. The website is the manual of the player of Swell Window: how to play, and nothing
else. It is not a contract: [docs/game.md](../docs/game.md) stays the source of truth, and the manual follows it.

## Reader and tone

- The reader plays the game and does not know its code: no class, no file, no requirement number, no value the player
  cannot see.
- Short sentences, plain words, the second person ("you"). Tables rather than long paragraphs.
- Say what the game does today. What the design marks as open or not there yet is not described as existing.

## Layout

```text
website/
  .vitepress/config.mts      languages (read from the folders), base, search
  .vitepress/locales/*.json  interface labels of each language
  .vitepress/sidebar.mts     navigation built from the folders: never list pages by hand
  .vitepress/theme/          colours of the panels of the game (style.css) and the picture viewer (viewer.ts)
  src/index.md               home page
  src/NN-chapter/index.md    a chapter; src/NN-chapter/NN-page.md a page
  src/public/shots/          pictures, each with its entry in provenance.json
```

A translation is added as a folder and a file, and nothing to list: the languages are read from the folders.

- `src/<lang>/` (two letters) holds every page of the English site, at the same path and no other, with the same `Sources`
  comment, pictures, link targets, headings and table rows. Translate the texts, the titles and the alternative texts.
  A link of the site written from its root starts with `/<lang>/`; anchors follow the translated headings.
- `.vitepress/locales/<lang>.json` holds the keys of `en.json`, its `nav` links starting with `/<lang>/`, and the name of
  the language in `label`, shown in the language menu.
- The words are those of the game in each language, `strings/<lang>.json` of the game: buttons, tabs, slots, boards,
  manoeuvres, messages and gauges are quoted as the game writes them.
- Address and region, as the game: French "tu", Spanish "tú" (Spain), German "du", Portuguese "tu" (Portugal), Italian
  "tu". Numbers follow the language: a decimal comma outside English.

English is the root: a change of an English page changes its translations in the same pull request. A change of the game
that a player sees changes the manual too.

## A page

- Front-matter: `title` and `description`. Then a comment `<!-- Sources: file, file -->` with the repository files every
  fact of the page comes from. Do not write a fact that none gives.
- Link pages with relative `.md` links. Write pictures as `<img src="/shots/<name>.png" alt="...">`, never as a
  Markdown image with an absolute path (scripts/check-docs.py follows those). `<div class="shots">` lays figures side by
  side.

## Pictures

Frames of the game at its logical size, whole, cropped, halved or doubled: never drawn nor generated otherwise. At most
300 KiB each, lowercase hyphenated, with an entry (author, source, licence, tools) in `src/public/shots/provenance.json`.
They are shared by all the languages, so their texts are in English. Take them again when what they show changes.

## External addresses

Only the repository of the game and the repository of LionEngine. The site offers no file to download. The game itself
is at `/play/`, put there by the workflow: link it with `withBase('/play/')` and `target="_self"`.

## Before committing

```sh
python3 -I scripts/check-website.py
```

```sh
python3 -I scripts/check-docs.py
```

```sh
cd website && npm ci && npm run build && npm run test:smoke
```

The smoke test serves the built site and visits every page with Chromium. Set `PW_CHROMIUM_PATH` to use a Chromium that
is already installed. The workflow [website.yml](../.github/workflows/website.yml) checks and builds the site on a pull
request that changes it, and deploys it to GitHub Pages from main.
