# Contributing

Thanks for your interest in the Research Link Australia (RLA) Portal.

## Getting set up

Follow the [developer setup](README.md#developer-setup) in the README. You
need JDK 11, Maven 3.8+, Docker, and the RLA registry stack running locally.
Front-end changes also need Node 20 and Yarn 1.

## Making a change

1. Fork the repository and create a branch from `main`.
2. Keep changes focused. One logical change per pull request.
3. Build and run the tests before you open a pull request:
   ```shell
   mvn -B package
   ```
4. If you change anything under `src/main/resources/js`, `css` or
   `static/sass`, rebuild the committed front-end assets (see the README) and
   include them in the pull request.
5. Never commit real configuration or secrets. `application.properties` and
   `.env` are gitignored for that reason. Add new settings to
   `application.properties.sample` and `.env.example` with safe local
   defaults, and document them in the README's configuration table.
6. Open a pull request that describes what changed and why, and how you
   tested it.

## Reporting bugs and requesting features

Open an issue with steps to reproduce, what you expected, and what happened,
including logs where relevant. Report security vulnerabilities privately as
described in [SECURITY.md](SECURITY.md).
