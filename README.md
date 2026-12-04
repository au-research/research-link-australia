# Research Link Australia (RLA) Portal

The RLA Portal is the public website of
[Research Link Australia](https://researchlink.ardc.edu.au/), developed by the
[Australian Research Data Commons (ARDC)](https://ardc.edu.au/). It lets people
search and explore Australian researchers, organisations and funded
activities (grants), and the links between them.

It is a Java 11 / Spring Boot application with server-side Thymeleaf pages, plus
a small JSON search API.

## How it fits together

```
 RLA registry (separate repository: "cerium")           RLA Portal (this repository)
 ┌──────────────────────────────────────────┐          ┌───────────────────────────┐
 │ Neo4j graph ──► indexers ──► Elasticsearch│ ◄─reads──│  web pages  /, /search,   │
 │                               researcher  │          │  /view/researcher|grant|  │
 │                               grant       │          │  organisation, /about ... │
 │                               organisation│          │                           │
 │ JWT service ──► Redis (issued tokens)     │ ◄─checks─│  JSON API /search/*       │
 └──────────────────────────────────────────┘          └───────────────────────────┘
```

- The portal has **no data store of its own**. It reads the `researcher`,
  `grant` and `organisation` Elasticsearch indices that the **RLA registry**
  builds from its research graph.
- The web pages are public. The JSON API (`/search/researchers`,
  `/search/grants`, `/search/organisations`, `/search/{target}/{id}`) needs a
  Bearer token issued by the registry. The portal checks it with the shared
  `JWT_SECRET` and the registry's Redis.

So you need the **RLA registry running, with some data indexed**, before the
portal has anything to show.

---

## Quick start (Docker)

**Prerequisites:**
- Docker with Compose v2.
- The RLA registry's Docker stack running. Follow the registry repository's
  README: load the research graph, start the stack, then pre-process and index
  some records (its "processing pipeline" section).

The portal's compose file joins the registry stack's Docker network
(`rla_default`) and uses its Elasticsearch and Redis.

```shell
git clone <this-repository-url> rla-portal
cd rla-portal

# 1. Local settings. JWT_SECRET must equal the registry's JWT_SECRET
#    (the defaults of both .env.example files already match).
cp .env.example .env

# 2. Build and start the portal
docker compose up -d --build

# 3. Wait for "Started RLAApplication", then Ctrl+C
docker compose logs -f portal
```

Open **http://localhost:8090**.

Stop the portal with `docker compose down`. This doesn't touch the registry
stack.

---

## Developer setup

**Prerequisites:** **JDK 11** and **Maven 3.8+**, plus the registry stack
running as above. It publishes Elasticsearch on `localhost:9200` and Redis on
`localhost:6379`.

> Use JDK 11. The Lombok version used doesn't compile on newer JDKs. With
> jenv: `jenv shell 11`. With SDKMAN: `sdk use java 11.0.x-tem`.

```shell
# 1. Local config (gitignored). The defaults point at localhost and match the registry stack.
cp src/main/resources/application.properties.sample src/main/resources/application.properties

# 2. Build (includes the unit tests)
mvn -B package

# 3. Run from the repository root (vocabulary CSVs are read relative to it)
java -jar target/rla_portal.jar
```

Open http://localhost:8090. To run from an IDE, use `au.edu.ardc.rla.RLAApplication`
as the main class with the **repository root** as the working directory.

> Whatever is in `src/main/resources/application.properties` when you build is
> packaged **inside** the jar. Pass real secrets as environment variables
> instead.

### Front-end assets

The compiled assets (`static/js/bundle.js`, `static/js/vendor.js`,
`static/css/main.css`) are committed, so the Java build and Docker image don't
need Node. If you change anything in `src/main/resources/js`, `css` or
`static/sass`, rebuild them with **Node 20** and Yarn 1:

```shell
yarn install --pure-lockfile --ignore-engines   # don't rewrite yarn.lock
yarn build          # gulp build: bundles JS and CSS, copies vendor libraries
```

On an unchanged checkout `yarn build` reproduces the committed assets
byte-for-byte, so any diff after a rebuild comes from your change.

Or without installing Node locally:

```shell
docker run --rm -v "$PWD:/app" -v rla-portal-node-modules:/app/node_modules -w /app node:20 \
  sh -c "yarn install --pure-lockfile --ignore-engines && yarn build"
```

Commit the rebuilt files with your change.

---

## Using the site

| Page | URL |
|---|---|
| Home | http://localhost:8090/ |
| Search (researchers, funded activities, organisations) | http://localhost:8090/search?target=researcher, `target=funding`, `target=company` |
| Record pages | `/view/researcher?id=…`, `/view/grant?id=…`, `/view/organisation?id=…` (linked from search results) |
| Search guide, About | `/searchGuide`, `/about` |
| API documentation (Swagger UI) | http://localhost:8090/swagger-ui/index.html |
| Health | http://localhost:8090/actuator/health |

### JSON API

Get a token from the **registry** (it needs the registry's API key), then call
the portal:

```shell
# Issue a token for any email address (registry, port 8097)
TOKEN=$(curl -s -X POST -H 'X-API-KEY: local-dev-api-key-change-me' \
  'http://localhost:8097/rla/api/admin/jwt/generate?email=me@example.org' \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["data"]["token"])')

# Search the portal
curl -s -H "Authorization: Bearer $TOKEN" \
  'http://localhost:8090/search/researchers?value=health&pageSize=5'
```

Each search endpoint takes `value`, `filterQuery`, `advancedSearchQuery`,
`pageNumber` and `pageSize`. Requests without a valid token get `401`.

---

## Configuration

All settings are in `src/main/resources/application.properties.sample`. Each
one can be overridden with the environment variable shown below. In Docker they
come from `.env` and `docker-compose.yml`.

| Variable | Default | Purpose |
|---|---|---|
| `ES_HOST` / `ES_PORT` | `localhost` / `9200` | Elasticsearch with the registry's indices. It must be reachable when the portal starts |
| `JWT_SECRET` | local dev value | Must equal the registry's `JWT_SECRET`. Used to verify JSON API tokens |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | The registry's Redis, where issued tokens are stored |
| `APP_ENVIRONMENT` | `Local` | `production` allows search engines in `robots.txt` and hides the environment banner |
| `KIBANA_URL` / `KIBANA_INTERNAL_URL` | `http://localhost:5601/kibana/` | Optional Kibana for the dashboard pages |
| `RLA_CODE_FILES_DIR` | `src/main/resources/codeFiles` | Folder with the ANZSRC/SEO/country vocabulary CSVs |
| `RLA_PORTAL_DATA_PATH` | `/tmp/rla-portal/` | Folder served for `/sitemap*` and `/robots.txt` overrides |
| `SERVER_PORT` | `8090` | HTTP port |

Search tabs, facets and advanced-search fields are configured in the same file
(`app.target_filters`, `app.portal_facet_*`, `app.advanced_search_*`,
`app.max_facet_size`).

---

## Running the tests

```shell
mvn -B test
mvn -B test -Dtest=CSVUtilTest      # a single test class
```

Run them from the repository root; the vocabulary tests read the CSVs relative
to it.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `network rla_default declared as external, but could not be found` | Start the RLA registry stack first, or set `RLA_REGISTRY_NETWORK` in `.env` to its network name |
| The portal exits with an Elasticsearch connection error | The registry's Elasticsearch isn't up yet. The container restarts automatically (`restart: on-failure`), or run `docker compose up -d` again |
| Pages load but searches show 0 results | Nothing is indexed yet. Index records with the registry (pre-process, then index grants, organisations and researchers) |
| JSON API returns `401` with a token | `JWT_SECRET` differs between the portal and the registry, or the token was issued by a different registry/Redis |
| `KibanaService … Connection refused` in the logs | Harmless without Kibana. The dashboard lists are simply empty |
| `FileNotFoundException … codeFiles` when running the jar | Start it from the repository root, or set `RLA_CODE_FILES_DIR` |
| Port 8090 already in use | Set `PORTAL_HOST_PORT` in `.env` (Docker) or `SERVER_PORT` (jar) |

---

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md). Please report security issues as
described in [SECURITY.md](SECURITY.md), not in public issues.

## Licence

Copyright 2023-2026 Australian Research Data Commons (ARDC).

Licensed under the [Apache License, Version 2.0](LICENSE), like all ARDC
open-source software. Third-party components are listed in [NOTICE](NOTICE).
